package com.cfs.flowpay.settlement;

import com.cfs.flowpay.audit.AuditLogService;
import com.cfs.flowpay.common.ApiException;
import com.cfs.flowpay.common.Idempotency;
import com.cfs.flowpay.common.Ids;
import com.cfs.flowpay.kafka.EventService;
import com.cfs.flowpay.merchant.Merchant;
import com.cfs.flowpay.merchant.MerchantService;
import com.cfs.flowpay.transaction.LedgerService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SettlementService {

    private final SettlementRepository repo;
    private final MerchantService merchants;
    private final LedgerService ledger;
    private final EventService events;
    private final AuditLogService audit;

    public SettlementService(SettlementRepository repo, MerchantService merchants, LedgerService ledger, EventService events, AuditLogService audit) {
        this.repo = repo;
        this.merchants = merchants;
        this.ledger = ledger;
        this.events = events;
        this.audit = audit;
    }

    @Transactional
    public Settlement create(String m,String key)
    {
        Idempotency.validate(key);
        Merchant merchant=merchants.lock(m);
        Settlement old=repo.findByMerchantIdAndIdempotencyKey(m,key).orElse(null);
        if(old!=null) return old;
        if (merchant.balance <= 0) throw ApiException.conflict("No avaiable balnce to settle");
        Settlement s=new Settlement();
        s.id= Ids.next("stl");
        s.merchantId=m;
        s.idempotencyKey=key;
        s.amount=merchant.balance;
        repo.save(s);
        ledger.record(merchant,s.id,"SETTLEMENT",-s.amount);
        events.create(
                m,
                "settlement.created",
                s.id,
                s.amount
        );
        audit.record(
                m,
                "SETTLEMENT_CREATED",
                s.id,
                "Settlement created for amount " + s.amount
        );
        return s;
    }

    public List<Settlement> list(String s)
    {
        return repo.findByMerchantIdOrderByCreatedAtDesc(s);
    }
}



















