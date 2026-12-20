
package com.cfs.flowpay.analytics;

public record PaymentMethodResponse(
        String method,
        long totalTransactions,
        long successfulPayments,
        long successfulVolume
) {}
