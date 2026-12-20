
package com.cfs.flowpay.analytics;

public record AnalyticsResponse(

        long totalTransactions,

        long successfulPayments,

        long failedPayments,

        long pendingPayments,

        long totalPaymentVolume,

        long totalFees,

        long currentBalance

) {}
