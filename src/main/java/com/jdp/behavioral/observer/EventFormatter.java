package com.jdp.behavioral.observer;

/**
 * Olayları insan-okunur bildirim mesajlarına dönüştüren yardımcı sınıf.
 * Exhaustive switch pattern matching ile tüm MarketEvent türlerini güvenli işler.
 */
public final class EventFormatter {

    private EventFormatter() {
    }

    public static String format(MarketEvent event) {
        return switch (event) {
            case MarketEvent.PriceDropped pd ->
                    String.format("İNDİRİM: %s %.2f TL -> %.2f TL (%%%.1f indirim)",
                            pd.productName(), pd.oldPrice(), pd.newPrice(), pd.discountPercent());
            case MarketEvent.BackInStock(var product, var quantity) ->
                    String.format("STOKTA: %s yeniden stokta (%d adet)", product, quantity);
            case MarketEvent.FlashSaleStarted(var campaign, var duration) ->
                    String.format("FLAŞ KAMPANYA: %s başladı (%d dakika sürecek)", campaign, duration);
        };
    }
}
