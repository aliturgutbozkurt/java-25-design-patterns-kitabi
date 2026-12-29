package com.jdp.behavioral.strategy;

/**
 * Standart kampanya stratejilerini tek bir merkezde toplayan Enum kayıt defteri (Registry).
 * Her enum sabiti kendi {@link DiscountStrategy} davranışını taşır.
 */
public enum CampaignType implements DiscountStrategy {

    STANDARD("Standart Fiyat", DiscountStrategy.none()),
    STUDENT("Öğrenci İndirimi (%15)", DiscountStrategy.percentage(15)),
    EFSANE_CUMA("Efsane Cuma (%30)", DiscountStrategy.percentage(30)),
    WELCOME_COUPON("Hoş Geldin Kuponu (100 TL)", DiscountStrategy.fixedAmount(100)),
    VIP_COMBO("VIP Kombine (%20 + 50 TL)",
            DiscountStrategy.percentage(20).andThen(DiscountStrategy.fixedAmount(50)));

    private final String label;
    private final DiscountStrategy strategy;

    CampaignType(String label, DiscountStrategy strategy) {
        this.label = label;
        this.strategy = strategy;
    }

    public String label() {
        return label;
    }

    @Override
    public double apply(double amount) {
        return strategy.apply(amount);
    }
}
