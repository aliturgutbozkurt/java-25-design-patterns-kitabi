package com.jdp.creational.builder;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BuilderTest {

    @Test
    void fluentBuilderShouldConstructImmutableCoffeeOrderWithExpectedPrice() {
        CoffeeOrder order = CoffeeOrder.builder("Latte")
                .size(CoffeeSize.LARGE)
                .milk(MilkType.OAT)
                .extraShots(2)
                .iced(true)
                .addSyrup("Karamel")
                .addSyrup("Vanilya")
                .customerNote("  Az buzlu olsun  ")
                .build();

        assertEquals("Latte", order.drinkName());
        assertEquals(CoffeeSize.LARGE, order.size());
        assertEquals(MilkType.OAT, order.milk());
        assertEquals(2, order.extraShots());
        assertTrue(order.iced());
        assertFalse(order.decaf());
        assertEquals(List.of("Karamel", "Vanilya"), order.syrups());
        assertEquals("Az buzlu olsun", order.customerNote());
        // 135 (LARGE) + 20 (OAT) + 50 (2 shots) + 30 (2 syrups) = 235
        assertEquals(235.0, order.calculatePriceTry(), 0.01);

        assertThrows(UnsupportedOperationException.class, () -> order.syrups().add("Fındık"));
    }

    @Test
    void builderShouldApplySensibleDefaults() {
        CoffeeOrder order = CoffeeOrder.builder("Americano").build();

        assertEquals(CoffeeSize.MEDIUM, order.size());
        assertEquals(MilkType.WHOLE, order.milk());
        assertEquals(0, order.extraShots());
        assertTrue(order.syrups().isEmpty());
        assertEquals(115.0, order.calculatePriceTry(), 0.01);
    }

    @Test
    void builderShouldValidateInvariants() {
        assertThrows(IllegalArgumentException.class, () -> CoffeeOrder.builder("   "));
        assertThrows(IllegalArgumentException.class, () ->
                CoffeeOrder.builder("Espresso").extraShots(5).build());
    }
}
