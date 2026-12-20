
package com.cfs.flowpay.reconciliation;

import com.cfs.flowpay.audit.AuditLogService;
import com.cfs.flowpay.common.ApiException;
import com.cfs.flowpay.common.Ids;
import com.cfs.flowpay.payment.Payment;
import com.cfs.flowpay.payment.PaymentRepository;
import com.cfs.flowpay.refund.Refund;
import com.cfs.flowpay.refund.RefundRepository;
import com.cfs.flowpay.settlement.Settlement;
import com.cfs.flowpay.settlement.SettlementRepository;
import com.cfs.flowpay.transaction.LedgerEntry;
import com.cfs.flowpay.transaction.LedgerEntryRepository;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ReconciliationService {

    private final ReconciliationRepository reconciliations;
    private final PaymentRepository payments;
    private final RefundRepository refunds;
    private final SettlementRepository settlements;
    private final LedgerEntryRepository ledger;
    private final AuditLogService audit;

    public ReconciliationService(
            ReconciliationRepository reconciliations,
            PaymentRepository payments,
            RefundRepository refunds,
            SettlementRepository settlements,
            LedgerEntryRepository ledger, AuditLogService audit
    ) {
        this.reconciliations = reconciliations;
        this.payments = payments;
        this.refunds = refunds;
        this.settlements = settlements;
        this.ledger = ledger;
        this.audit = audit;
    }

    @Transactional
    public List<Reconciliation> run(String merchantId) {

        List<Reconciliation> results = new ArrayList<>();

        // Load merchant ledger entries once.
        List<LedgerEntry> entries =
                ledger.findByMerchantIdOrderByCreatedAtDesc(merchantId);

        // 1. Reconcile successful payments.
        List<Payment> merchantPayments =
                payments.findByMerchantIdOrderByCreatedAtDesc(merchantId);

        for (Payment payment : merchantPayments) {

            if (!"SUCCESS".equals(payment.status)) {
                continue;
            }

            long expected = payment.amount - payment.fee;

            results.add(check(
                    merchantId,
                    payment.id,
                    "PAYMENT",
                    expected,
                    entries
            ));
        }

        // 2. Reconcile successful refunds.
        List<Refund> merchantRefunds =
                refunds.findByMerchantIdOrderByCreatedAtAsc(merchantId);

        // Keep cumulative refund amount for each payment.
        java.util.Map<String, Long> refundedAmounts =
                new java.util.HashMap<>();

        java.util.Map<String, Payment> paymentMap =
                new java.util.HashMap<>();

        for (Payment payment : merchantPayments) {
            paymentMap.put(payment.id, payment);
        }

        for (Refund refund : merchantRefunds) {

            if (!"SUCCESS".equals(refund.status)) {
                continue;
            }

            Payment payment = paymentMap.get(refund.paymentId);

            if (payment == null || payment.amount <= 0) {
                results.add(missingPaymentReference(
                        merchantId, refund.id
                ));
                continue;
            }

            long before = refundedAmounts.getOrDefault(
                    payment.id, 0L
            );

            long after = Math.addExact(before, refund.amount);

            long feeBefore =
                    Math.multiplyExact(payment.fee, before)
                            / payment.amount;

            long feeAfter =
                    Math.multiplyExact(payment.fee, after)
                            / payment.amount;

            long feeReturned = feeAfter - feeBefore;

            long debit = refund.amount - feeReturned;

            // Refund ledger entries are negative.
            long expected = -debit;

            results.add(check(
                    merchantId,
                    refund.id,
                    "REFUND",
                    expected,
                    entries
            ));

            refundedAmounts.put(payment.id, after);
        }

        // 3. Reconcile settled transactions.
        List<Settlement> merchantSettlements =
                settlements.findByMerchantIdOrderByCreatedAtDesc(
                        merchantId
                );

        for (Settlement settlement : merchantSettlements) {

            if (!"SETTLED".equals(settlement.status)) {
                continue;
            }

            long expected = -settlement.amount;

            results.add(check(
                    merchantId,
                    settlement.id,
                    "SETTLEMENT",
                    expected,
                    entries
            ));
        }
        audit.record(
                merchantId,
                "RECONCILIATION_RUN",
                merchantId,
                "Reconciliation completed. Records checked: " + results.size()
        );

        return results;
    }

    private Reconciliation check(
            String merchantId,
            String referenceId,
            String type,
            long expected,
            List<LedgerEntry> entries
    ) {

        List<LedgerEntry> matching = entries.stream()
                .filter(e -> e.referenceId.equals(referenceId))
                .filter(e -> e.type.equals(type))
                .toList();

        long actual = matching.stream()
                .mapToLong(e -> e.amount)
                .sum();

        Reconciliation result = new Reconciliation();

        result.id = Ids.next("rec");
        result.merchantId = merchantId;
        result.referenceId = referenceId;
        result.referenceType = type;
        result.expectedAmount = expected;
        result.actualAmount = actual;
        result.entryCount = matching.size();

        if (matching.isEmpty()) {
            result.status = "MISSING";
            result.details = "No matching ledger entry found";

        } else if (matching.size() > 1) {
            result.status = "DUPLICATE";
            result.details = "Multiple ledger entries found";

        } else if (actual != expected) {
            result.status = "AMOUNT_MISMATCH";
            result.details = "Expected and actual amounts differ";

        } else {
            result.status = "MATCHED";
            result.details = "Ledger entry verified successfully";
        }

        return reconciliations.save(result);
    }

    private Reconciliation missingPaymentReference(
            String merchantId,
            String refundId
    ) {
        Reconciliation result = new Reconciliation();

        result.id = Ids.next("rec");
        result.merchantId = merchantId;
        result.referenceId = refundId;
        result.referenceType = "REFUND";
        result.expectedAmount = 0;
        result.actualAmount = 0;
        result.entryCount = 0;
        result.status = "REFERENCE_MISSING";
        result.details = "Associated payment was not found";

        return reconciliations.save(result);
    }

    public List<Reconciliation> list(String merchantId) {
        return reconciliations
                .findByMerchantIdOrderByCreatedAtDesc(merchantId);
    }

    public Reconciliation get(String merchantId, String id) {
        Reconciliation result = reconciliations.findById(id)
                .orElseThrow(ApiException::missing);

        if (!result.merchantId.equals(merchantId)) {
            throw ApiException.missing();
        }

        return result;
    }
}
