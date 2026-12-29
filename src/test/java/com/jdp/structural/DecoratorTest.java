package com.jdp.structural;

import com.jdp.structural.decorator.CaramelDecorator;
import com.jdp.structural.decorator.Coffee;
import com.jdp.structural.decorator.Espresso;
import com.jdp.structural.decorator.ExtraShotDecorator;
import com.jdp.structural.decorator.MilkDecorator;
import com.jdp.structural.decorator.TextProcessor;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class DecoratorTest {

    @Test
    void classicRecordDecoratorsWrapCoffeeDescriptionAndPrice() {
        Coffee order = new ExtraShotDecorator(
                new CaramelDecorator(
                        new MilkDecorator(new Espresso())
                )
        );

        assertEquals("Espresso + Yulaf Sütü + Karamel Şurubu + Ekstra Shot", order.description());
        assertEquals(new BigDecimal("130.00"), order.price());
    }

    @Test
    void functionalDecoratorComposesPipelineCleanly() {
        TextProcessor pipeline = TextProcessor.trim()
                .with(TextProcessor.maskDigits())
                .with(TextProcessor.lowercase())
                .with(TextProcessor.prefix("AUDIT"));

        String result = pipeline.apply("   Kart: 4543-1234-5678-9012 Odeme OK   ");

        assertEquals("[AUDIT] kart: ****-****-****-9012 odeme ok", result);
    }
}
