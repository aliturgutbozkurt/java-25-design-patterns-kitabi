package com.jdp.behavioral.observer;

/**
 * Tip-güvenli (type-safe) olay hiyerarşisi.
 * Sealed interface sayesinde sistemde hangi olayların dolaşabileceği
 * derleme zamanında (compile-time) kesin olarak bilinir.
 */
public sealed interface MarketEvent
        permits MarketEvent.PriceDropped, MarketEvent.BackInStock, MarketEvent.FlashSaleStarted {

    record PriceDropped(String productName, double oldPrice, double newPrice) implements MarketEvent {
        public PriceDropped {
            if (productName == null || productName.isBlank()) {
                throw new IllegalArgumentException("Ürün adı boş olamaz.");
            }
            if (newPrice < 0 || oldPrice <= 0) {
                throw new IllegalArgumentException("Fiyatlar geçerli pozitif değerler olmalıdır.");
            }
        }

        public double discountPercent() {
            return Math.round(((oldPrice - newPrice) / oldPrice) * 1000.0) / 10.0;
        }
    }

    record BackInStock(String productName, int quantity) implements MarketEvent {
        public BackInStock {
            if (productName == null || productName.isBlank()) {
                throw new IllegalArgumentException("Ürün adı boş olamaz.");
            }
            if (quantity <= 0) {
                throw new IllegalArgumentException("Stok adedi pozitif olmalıdır.");
            }
        }
    }

    record FlashSaleStarted(String campaignName, int durationMinutes) implements MarketEvent {
        public FlashSaleStarted {
            if (campaignName == null || campaignName.isBlank()) {
                throw new IllegalArgumentException("Kampanya adı boş olamaz.");
            }
            if (durationMinutes <= 0) {
                throw new IllegalArgumentException("Kampanya süresi pozitif olmalıdır.");
            }
        }
    }
}
