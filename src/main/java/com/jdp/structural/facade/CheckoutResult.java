package com.jdp.structural.facade;

public record CheckoutResult(
        boolean success,
        String orderId,
        String paymentRef,
        String trackingCode,
        String invoiceNo,
        String message
) {}
