package com.jdp.behavioral.strategy;

import java.util.Objects;

/**
 * Sepet ödeme hesaplayıcısı (Context).
 * Hangi indirim algoritmasının çalıştığını bilmez; yalnızca {@link DiscountStrategy}
 * sözleşmesine güvenir.
 */
public final class CheckoutCalculator {

    private DiscountStrategy strategy;

    public CheckoutCalculator(DiscountStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "Strateji boş olamaz");
    }

    public void changeStrategy(DiscountStrategy newStrategy) {
        this.strategy = Objects.requireNonNull(newStrategy, "Strateji boş olamaz");
    }

    public PriceBreakdown calculate(double subtotal) {
        if (subtotal < 0) {
            throw new IllegalArgumentException("Ara toplam negatif olamaz: " + subtotal);
        }
        double finalPrice = roundToTwoDecimals(strategy.apply(subtotal));
        double savings = roundToTwoDecimals(subtotal - finalPrice);
        return new PriceBreakdown(subtotal, finalPrice, savings);
    }

    private static double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public record PriceBreakdown(double subtotal, double finalPrice, double savings) {
    }
}
