package com.jdp.behavioral.strategy;

import java.util.Objects;

/**
 * Modern Java 25 Strategy arayüzü.
 * {@link FunctionalInterface} olduğu için tek satırlık lambda, metot referansı
 * veya {@code andThen} ile zincirlenebilir stratejiler olarak kullanılabilir.
 */
@FunctionalInterface
public interface DiscountStrategy {

    double apply(double amount);

    default DiscountStrategy andThen(DiscountStrategy next) {
        Objects.requireNonNull(next, "Sonraki strateji boş olamaz");
        return amount -> next.apply(this.apply(amount));
    }

    static DiscountStrategy none() {
        return amount -> amount;
    }

    static DiscountStrategy percentage(double percent) {
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("İndirim yüzdesi 0-100 arasında olmalıdır: " + percent);
        }
        return amount -> amount * (1.0 - percent / 100.0);
    }

    static DiscountStrategy fixedAmount(double discount) {
        if (discount < 0) {
            throw new IllegalArgumentException("Sabit indirim negatif olamaz: " + discount);
        }
        return amount -> Math.max(0.0, amount - discount);
    }
}
