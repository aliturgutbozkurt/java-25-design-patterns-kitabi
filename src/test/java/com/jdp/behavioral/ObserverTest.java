package com.jdp.behavioral.observer;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ObserverTest {

    @Test
    void specificSubscribersReceiveOnlyTheirEventType() {
        EventBus bus = new EventBus();
        List<String> priceAlerts = new ArrayList<>();
        List<String> stockAlerts = new ArrayList<>();

        bus.subscribe(MarketEvent.PriceDropped.class,
                e -> priceAlerts.add(e.productName() + ":" + e.discountPercent()));
        bus.subscribe(MarketEvent.BackInStock.class,
                e -> stockAlerts.add(e.productName() + ":" + e.quantity()));

        bus.publish(new MarketEvent.PriceDropped("Türk Kahvesi Makinesi", 2000.0, 1500.0));
        bus.publish(new MarketEvent.BackInStock("Çaydanlık Seti", 12));
        bus.publish(new MarketEvent.FlashSaleStarted("Gece İndirimi", 60));

        assertEquals(List.of("Türk Kahvesi Makinesi:25.0"), priceAlerts);
        assertEquals(List.of("Çaydanlık Seti:12"), stockAlerts);
    }

    @Test
    void unsubscribeStopsReceivingEvents() {
        EventBus bus = new EventBus();
        List<String> received = new ArrayList<>();

        Subscription sub = bus.subscribe(MarketEvent.FlashSaleStarted.class,
                e -> received.add(e.campaignName()));

        assertEquals(1, bus.subscriberCount(MarketEvent.FlashSaleStarted.class));
        bus.publish(new MarketEvent.FlashSaleStarted("Sabah Fırsatı", 30));

        sub.unsubscribe();
        assertEquals(0, bus.subscriberCount(MarketEvent.FlashSaleStarted.class));
        bus.publish(new MarketEvent.FlashSaleStarted("Akşam Fırsatı", 45));

        assertEquals(List.of("Sabah Fırsatı"), received);
    }

    @Test
    void globalSubscriberReceivesAllEventsAndFormatsCorrectly() {
        EventBus bus = new EventBus();
        List<String> auditLog = new ArrayList<>();

        Subscription sub = bus.subscribeAll(event -> auditLog.add(EventFormatter.format(event)));
        assertEquals(1, bus.globalSubscriberCount());

        bus.publish(new MarketEvent.PriceDropped("Kulaklık", 1000.0, 800.0));
        bus.publish(new MarketEvent.BackInStock("Klavye", 5));

        assertEquals(2, auditLog.size());
        assertTrue(auditLog.get(0).contains("İNDİRİM"));
        assertTrue(auditLog.get(1).contains("STOKTA"));

        sub.unsubscribe();
        assertEquals(0, bus.globalSubscriberCount());
    }
}
