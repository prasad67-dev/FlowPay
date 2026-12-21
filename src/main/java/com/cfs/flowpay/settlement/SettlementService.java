
package com.cfs.flowpay.settlement;


import com.cfs.flowpay.audit.AuditLogService;
import com.cfs.flowpay.bankaccounts.MerchantBankAccount;
import com.cfs.flowpay.bankaccounts.MerchantBankAccountService;
import com.cfs.flowpay.common.ApiException;
import com.cfs.flowpay.common.Idempotency;
import com.cfs.flowpay.common.Ids;
import com.cfs.flowpay.merchant.Merchant;
import com.cfs.flowpay.merchant.MerchantService;
import com.cfs.flowpay.transaction.LedgerService;
import com.cfs.flowpay.kafka.EventService;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SettlementService {

    private final SettlementRepository repo;
    private final MerchantService merchants;
    private final MerchantBankAccountService bankAccounts;
    private final LedgerService ledger;
    private final EventService events;
    private final AuditLogService audit;

    public SettlementService(
            SettlementRepository repo,
            MerchantService merchants,
            MerchantBankAccountService bankAccounts,
            LedgerService ledger,
            EventService events,
            AuditLogService audit
    ) {
        this.repo = repo;
        this.merchants = merchants;
        this.bankAccounts = bankAccounts;
        this.ledger = ledger;
        this.events = events;
        this.audit = audit;
    }

    @Transactional
    public Settlement create(
            String merchantId,
            String key,
            String bankAccountId
    ) {
        Idempotency.validate(key);

        Merchant merchant = merchants.lock(merchantId);

        Settlement old = repo.findByMerchantIdAndIdempotencyKey(
                merchantId, key
        ).orElse(null);

        if (old != null) {
            return old;
        }

        if (merchant.balance <= 0) {
            throw ApiException.conflict(
                    "No available balance to settle"
            );
        }

        MerchantBankAccount account =
                bankAccounts.getVerifiedAccount(
                        merchantId, bankAccountId
                );

        Settlement settlement = new Settlement();

        settlement.id = Ids.next("stl");
        settlement.merchantId = merchantId;
        settlement.idempotencyKey = key;
        settlement.amount = merchant.balance;
        settlement.status = "SETTLED";

        // Save the selected bank details with the settlement.
        settlement.bankCode = account.ifscCode;
        settlement.bankName = account.bankName;
        settlement.bankAccountNumber =
                "XXXX XXXX " + account.accountNumber.substring(
                        account.accountNumber.length() - 4
                );

        repo.save(settlement);

        // Deduct the settlement amount from merchant balance.
        ledger.record(
                merchant,
                settlement.id,
                "SETTLEMENT",
                -settlement.amount
        );

        events.create(
                merchantId,
                "settlement.created",
                settlement.id,
                settlement.amount
        );

        audit.record(
                merchantId,
                "SETTLEMENT_CREATED",
                settlement.id,
                "Settlement created for amount " + settlement.amount
        );

        return settlement;
    }

    public List<Settlement> list(String merchantId) {
        return repo.findByMerchantIdOrderByCreatedAtDesc(merchantId);
    }
}
