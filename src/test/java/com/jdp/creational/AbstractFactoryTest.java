package com.jdp.creational.abstractfactory;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AbstractFactoryTest {

    @Test
    void lightThemeFactoryShouldProduceConsistentLightComponents() {
        CheckoutScreen screen = new CheckoutScreen(new LightThemeFactory());

        assertInstanceOf(LightButton.class, screen.payButton());
        assertInstanceOf(LightModalDialog.class, screen.confirmationModal());
        assertEquals("#F9FAFB", screen.payButton().backgroundColor());
        assertEquals("#FFFFFF", screen.confirmationModal().surfaceColor());

        String output = screen.renderScreen();
        assertTrue(output.contains("Tema: LIGHT"));
        assertTrue(output.contains("LightButton"));
        assertTrue(output.contains("LightModal"));
    }

    @Test
    void darkThemeFactoryShouldProduceConsistentDarkComponents() {
        CheckoutScreen screen = new CheckoutScreen(new DarkThemeFactory());

        assertInstanceOf(DarkButton.class, screen.payButton());
        assertInstanceOf(DarkModalDialog.class, screen.confirmationModal());
        assertEquals("#1F2937", screen.payButton().backgroundColor());
        assertEquals("#111827", screen.confirmationModal().surfaceColor());

        String output = screen.renderScreen();
        assertTrue(output.contains("Tema: DARK"));
        assertTrue(output.contains("DarkButton"));
        assertTrue(output.contains("DarkModal"));
    }
}
