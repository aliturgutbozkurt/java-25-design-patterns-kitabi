package com.jdp.behavioral.strategy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StrategyTest {

    @Test
    void enumCampaignStrategiesCalculateCorrectly() {
        CheckoutCalculator calculator = new CheckoutCalculator(CampaignType.STUDENT);
        var studentResult = calculator.calculate(1000.0);
        assertEquals(850.0, studentResult.finalPrice());
        assertEquals(150.0, studentResult.savings());

        calculator.changeStrategy(CampaignType.VIP_COMBO);
        var vipResult = calculator.calculate(1000.0);
        // %20 indirim -> 800, ardından 50 TL indirim -> 750
        assertEquals(750.0, vipResult.finalPrice());
        assertEquals(250.0, vipResult.savings());
    }

    @Test
    void customLambdaAndComposedStrategiesWorkSeamlessly() {
        // 500 TL üzerine ekstra %10 indirim yapan özel lambda stratejisi
        DiscountStrategy thresholdDiscount = amount -> amount >= 500.0 ? amount * 0.90 : amount;
        DiscountStrategy combined = thresholdDiscount.andThen(DiscountStrategy.fixedAmount(25.0));

        CheckoutCalculator calculator = new CheckoutCalculator(combined);
        var result = calculator.calculate(600.0);
        // 600 * 0.90 = 540, - 25 = 515
        assertEquals(515.0, result.finalPrice());
        assertEquals(85.0, result.savings());
    }

    @Test
    void fixedDiscountNeverProducesNegativePrice() {
        CheckoutCalculator calculator = new CheckoutCalculator(CampaignType.WELCOME_COUPON);
        var result = calculator.calculate(60.0);
        assertEquals(0.0, result.finalPrice());
        assertEquals(60.0, result.savings());
    }
}
