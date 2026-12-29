package com.jdp.structural.facade;

import java.math.BigDecimal;

public class PaymentService {

    public String charge(String customerId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Geçersiz ödeme tutarı");
        }
        return "PAY-" + customerId + "-" + amount.toPlainString();
    }
}
