package com.cfs.flowpay.refund;

import com.cfs.flowpay.audit.AuditLogService;
import com.cfs.flowpay.common.ApiException;
import com.cfs.flowpay.common.Idempotency;
import com.cfs.flowpay.common.Ids;
import com.cfs.flowpay.kafka.EventService;
import com.cfs.flowpay.merchant.Merchant;
import com.cfs.flowpay.merchant.MerchantService;
import com.cfs.flowpay.payment.Payment;
import com.cfs.flowpay.payment.PaymentService;
import com.cfs.flowpay.transaction.LedgerService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RefundService {

    private final RefundRepository repo;
    private final MerchantService merchants;
    private final PaymentService payments;
    private final EventService events;
    private final LedgerService ledger;
    private final AuditLogService audit;


    public RefundService(RefundRepository repo, MerchantService merchants, PaymentService payments, EventService events, LedgerService ledger, AuditLogService audit) {
        this.repo = repo;
        this.merchants = merchants;
        this.payments = payments;
        this.events = events;
        this.ledger = ledger;
        this.audit = audit;
    }

    @Transactional
    public Refund create(String m,String key,RefundDtos.Create request)
    {
        Idempotency.validate(key);
        Merchant merchant=merchants.lock(m);
        Refund old=repo.findByMerchantIdAndIdempotencyKey(m,key).orElse(null);
        if(old!=null)
        {
            if(!old.paymentId.equals(request.paymentId()) || old.amount!=request.amount()){
                throw ApiException.conflict("Idempotency key reused with different refund");
            }
            return old;
        }

        Payment p=payments.get(m, request.paymentId());
        if(!p.status.equals("SUCCESS"))
            throw ApiException.conflict("Only Success payment can be refunded");

        if(request.amount()<1 || request.amount()>p.amount-p.refunded)
            throw ApiException.conflict("Refund exceeds remaining payment amount");

        long before=p.refunded;
        long after=before+request.amount();
        long feeBefore = p.fee * before / p.amount;
        long feeAfter = p.fee * after / p.amount;
        long feeReturned = feeAfter - feeBefore;
        long debit= request.amount()-feeReturned;
        if(merchant.balance<debit)
        {
            throw ApiException.conflict("Insufficient available balance");
        }

        Refund r=new Refund();
        r.id= Ids.next("rfnd");
        r.merchantId=m;
        r.paymentId=p.id;
        r.idempotencyKey=key;
        r.amount=request.amount();
        p.refunded=after;
        repo.save(r);
        ledger.record(merchant,r.id,"REFUND",-debit);
        events.create(
                m,
                "refund.created",
                r.id,
                r.amount
        );
        audit.record(
                m,
                "REFUND_CREATED",
                r.id,
                "Refund created for payment " + r.paymentId
        );
        return r;


    }

    public List<Refund> list(String s)
    {
        return repo.findByMerchantIdOrderByCreatedAtDesc(s);
    }


}






















