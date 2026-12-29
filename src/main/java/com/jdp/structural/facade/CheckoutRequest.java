package com.jdp.structural.facade;

import java.math.BigDecimal;
import java.util.Objects;

public record CheckoutRequest(
        String orderId,
        String customerId,
        String productId,
        int quantity,
        BigDecimal unitPrice,
        String shippingAddress
) {
    public CheckoutRequest {
        Objects.requireNonNull(orderId, "orderId boş olamaz");
        Objects.requireNonNull(customerId, "customerId boş olamaz");
        Objects.requireNonNull(productId, "productId boş olamaz");
        Objects.requireNonNull(unitPrice, "unitPrice boş olamaz");
        Objects.requireNonNull(shippingAddress, "shippingAddress boş olamaz");
    }

    public BigDecimal totalAmount() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
