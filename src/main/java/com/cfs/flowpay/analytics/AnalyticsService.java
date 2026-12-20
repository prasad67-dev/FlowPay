
package com.cfs.flowpay.analytics;

import com.cfs.flowpay.payment.PaymentRepository;
import com.cfs.flowpay.merchant.Merchant;

import org.springframework.stereotype.Service;

import com.cfs.flowpay.payment.Payment;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;


@Service
public class AnalyticsService {

    private final PaymentRepository paymentRepository;

    public AnalyticsService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public AnalyticsResponse overview(Merchant merchant) {

        String merchantId = merchant.id;

        long total = paymentRepository.countByMerchantId(merchantId);

        long successful =
                paymentRepository.countByMerchantIdAndStatus(
                        merchantId, "SUCCESS"
                );

        long failed =
                paymentRepository.countByMerchantIdAndStatus(
                        merchantId, "FAILED"
                );

        long pending =
                paymentRepository.countByMerchantIdAndStatus(
                        merchantId, "CREATED"
                );

        long volume =
                paymentRepository.getSuccessfulVolume(merchantId);

        long fees =
                paymentRepository.getTotalFees(merchantId);

        return new AnalyticsResponse(
                total,
                successful,
                failed,
                pending,
                volume,
                fees,
                merchant.balance
        );
    }


    public List<DailyAnalyticsResponse> dailyTrends(
            Merchant merchant,
            LocalDate from,
            LocalDate to
    ) {

        Instant start = from.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = to.plusDays(1)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();

        List<Payment> payments =
                paymentRepository
                        .findByMerchantIdAndCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtAsc(
                                merchant.id, start, end
                        );

        Map<LocalDate, List<Payment>> grouped = new TreeMap<>();

        for (Payment payment : payments) {

            LocalDate date = payment.createdAt
                    .atZone(ZoneOffset.UTC)
                    .toLocalDate();

            grouped.computeIfAbsent(date, k -> new ArrayList<>())
                    .add(payment);
        }

        List<DailyAnalyticsResponse> result = new ArrayList<>();

        for (Map.Entry<LocalDate, List<Payment>> entry
                : grouped.entrySet()) {

            List<Payment> dailyPayments = entry.getValue();

            long successful = dailyPayments.stream()
                    .filter(p -> "SUCCESS".equals(p.status))
                    .count();

            long failed = dailyPayments.stream()
                    .filter(p -> "FAILED".equals(p.status))
                    .count();

            long volume = dailyPayments.stream()
                    .filter(p -> "SUCCESS".equals(p.status))
                    .mapToLong(p -> p.amount)
                    .sum();

            result.add(new DailyAnalyticsResponse(
                    entry.getKey(),
                    dailyPayments.size(),
                    successful,
                    failed,
                    volume
            ));
        }

        return result;
    }

    public List<PaymentMethodResponse> paymentMethodBreakdown(
            Merchant merchant,
            LocalDate from,
            LocalDate to
    ) {

        Instant start = from.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = to.plusDays(1)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();

        List<Payment> payments =
                paymentRepository
                        .findByMerchantIdAndCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtAsc(
                                merchant.id, start, end
                        );

        Map<String, List<Payment>> grouped = new TreeMap<>();

        for (Payment payment : payments) {

            grouped.computeIfAbsent(payment.method, k -> new ArrayList<>())
                    .add(payment);
        }

        List<PaymentMethodResponse> result = new ArrayList<>();

        for (Map.Entry<String, List<Payment>> entry
                : grouped.entrySet()) {

            List<Payment> methodPayments = entry.getValue();

            long successful = methodPayments.stream()
                    .filter(p -> "SUCCESS".equals(p.status))
                    .count();

            long volume = methodPayments.stream()
                    .filter(p -> "SUCCESS".equals(p.status))
                    .mapToLong(p -> p.amount)
                    .sum();

            result.add(new PaymentMethodResponse(
                    entry.getKey(),
                    methodPayments.size(),
                    successful,
                    volume
            ));
        }

        return result;
    }

}
