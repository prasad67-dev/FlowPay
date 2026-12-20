package com.cfs.flowpay.payment;

import com.cfs.flowpay.audit.AuditLogService;
import com.cfs.flowpay.bank.MockBankService;
import com.cfs.flowpay.common.ApiException;
import com.cfs.flowpay.common.Idempotency;
import com.cfs.flowpay.common.Ids;
import com.cfs.flowpay.kafka.EventService;
import com.cfs.flowpay.merchant.Merchant;
import com.cfs.flowpay.merchant.MerchantService;
import com.cfs.flowpay.order.OrderService;
import com.cfs.flowpay.order.PaymentOrder;
import com.cfs.flowpay.transaction.LedgerService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository repo;
    private final MerchantService merchants;
    private final OrderService orders;
    private final MockBankService bank;
    private final EventService event;
    private final LedgerService ledger;
    private final AuditLogService audit;


    public PaymentService(PaymentRepository repo, MerchantService merchants, OrderService orders, MockBankService bank, EventService event, LedgerService ledger, AuditLogService audit) {
        this.repo = repo;
        this.merchants = merchants;
        this.orders = orders;
        this.bank = bank;
        this.event = event;
        this.ledger = ledger;
        this.audit = audit;
    }

    public static long fee(long amount)
    {
        return (Math.multiplyExact(amount, 2) +99)/100;
    }

    @Transactional
    public Payment create(String m,String key,PaymentDtos.Create r)
    {
        Idempotency.validate(key);
        merchants.lock(m);
        Payment existing =  repo.findByMerchantIdAndIdempotencyKey(m,key).orElse(null);
        if(existing!=null)
        {
            if(!existing.orderId.equals(r.orderId())
                    || !existing.method.equals(r.method().name())
                    || !existing.scenario.equals(r.scenario().name()))
            {
                throw ApiException.conflict("Idempotency key resued with different request");
            }
            return existing;
        }

        PaymentOrder o=orders.get(m,r.orderId());
        if(o.status.equals("PAID") ||
                repo.existsByOrderIdAndStatusIn(o.id, List.of("CREATED","PENDING","SUCCESS")))
        {
            throw ApiException.conflict("Order already paid or has an active payment");
        }
        Payment p=new Payment();
        p.id= Ids.next("pay");
        p.merchantId=m;
        p.orderId=o.id;
        p.amount=o.amount;
        p.idempotencyKey=key;
        p.method=r.method().name();
        p.scenario=r.scenario().name();
        Payment saved = repo.save(p);

        audit.record(
                m,
                "PAYMENT_CREATED",
                saved.id,
                "Payment created with amount " + saved.amount
        );

        return saved;
    }

    public Payment get(String m,String id)
    {
        Payment p=repo.findById(id).orElseThrow(ApiException::missing);
        if(!p.merchantId.equals(m)) throw ApiException.missing();
        return p;
    }

    @Transactional
    public Payment process(String m,String id)
    {
        Merchant merchant=merchants.lock(m);
        Payment p =get(m,id);
        if(!p.status.equals("CREATED")) return p;
        MockBankService.Result result=bank.initiate(p.scenario);
        p.resolveAt=result.resolveAt();
        finish(merchant,p,result.status());
        return p;
    }



    private void finish(Merchant m,Payment p,String status)
    {
        p.status=status;
        if (status.equals("SUCCESS")) {
            audit.record(
                    m.id,
                    "PAYMENT_SUCCESS",
                    p.id,
                    "Payment successfully processed"
            );

            p.fee = fee(p.amount);
            orders.get(m.id, p.orderId).status = "PAID";

            ledger.record(m,p.id,"PAYMENT",p.amount-p.fee);

            event.create(
                    m.id,
                    "payment.success",
                    p.id,
                    p.amount
            );
        }
        else if (status.equals("FAILED")) {

            audit.record(
                    m.id,
                    "PAYMENT_FAILED",
                    p.id,
                    "Payment processing failed"
            );

            event.create(
                    m.id,
                    "payment.failed",
                    p.id,
                    p.amount
            );
        }
    }

    @Transactional
    public Payment reconcile(String m,String id)
    {
        Merchant merchant=merchants.lock(m);
        Payment p=get(m,id);
        if(p.status.equals("PENDING"))
        {
            finish(merchant,p, bank.check(p.resolveAt));
        }
        return p;
    }

    public List<Payment> list(String m)
    {
        return repo.findByMerchantIdOrderByCreatedAtDesc(m);
    }
}