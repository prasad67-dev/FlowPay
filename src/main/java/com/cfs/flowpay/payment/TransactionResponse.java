package com.cfs.flowpay.payment;

public record TransactionResponse(
        String id,
        String orderId,
        String method,
        String status,
        long amount,
        long fee,
        long refunded
) {
    public static TransactionResponse from(Payment payment) {
        return new TransactionResponse(
                payment.id,
                payment.orderId,
                payment.method,
                payment.status,
                payment.amount,
                payment.fee,
                payment.refunded
        );
    }
}