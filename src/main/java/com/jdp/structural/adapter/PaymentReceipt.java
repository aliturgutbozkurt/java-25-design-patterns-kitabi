package com.jdp.structural.adapter;

import java.math.BigDecimal;

public record PaymentReceipt(
        String transactionId,
        String orderId,
        BigDecimal amountTry,
        String provider,
        boolean success
) {}
