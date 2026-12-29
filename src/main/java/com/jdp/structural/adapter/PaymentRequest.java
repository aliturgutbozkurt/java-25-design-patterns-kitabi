package com.jdp.structural.adapter;

import java.math.BigDecimal;
import java.util.Objects;

public record PaymentRequest(
        String orderId,
        BigDecimal amountTry,
        String customerEmail
) {
    public PaymentRequest {
        Objects.requireNonNull(orderId, "orderId boş olamaz");
        Objects.requireNonNull(amountTry, "amountTry boş olamaz");
        Objects.requireNonNull(customerEmail, "customerEmail boş olamaz");
        if (amountTry.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Ödeme tutarı pozitif olmalıdır: " + amountTry);
        }
    }
}
