
package com.cfs.flowpay.analytics;

import java.time.LocalDate;

public record DailyAnalyticsResponse(
        LocalDate date,
        long totalTransactions,
        long successfulPayments,
        long failedPayments,
        long successfulVolume
) {}
