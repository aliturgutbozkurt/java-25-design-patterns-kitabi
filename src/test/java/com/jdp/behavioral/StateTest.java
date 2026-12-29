package com.jdp.behavioral.state;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StateTest {

    @Test
    void fullHappyPathOrderLifecycle() {
        Order order = new Order("SIP-101", 245.50);

        assertInstanceOf(OrderState.Pending.class, order.currentState());
        assertTrue(order.statusSummary().contains("onay bekliyor"));

        order.apply(new OrderEvent.Confirm("Acısız olsun"));
        assertInstanceOf(OrderState.Preparing.class, order.currentState());

        order.apply(new OrderEvent.Dispatch("Mehmet Kurye"));
        assertInstanceOf(OrderState.OnTheWay.class, order.currentState());

        order.apply(new OrderEvent.CompleteDelivery("Ayşe Yılmaz"));
        assertInstanceOf(OrderState.Delivered.class, order.currentState());

        assertEquals(4, order.history().size());
        assertTrue(order.statusSummary().contains("Ayşe Yılmaz"));
    }

    @Test
    void pendingOrPreparingOrderCanBeCancelled() {
        Order order = new Order("SIP-102", 180.0);
        order.apply(new OrderEvent.Confirm("Bol soslu"));
        order.apply(new OrderEvent.Cancel("Müşteri vazgeçti"));

        assertInstanceOf(OrderState.Cancelled.class, order.currentState());
        assertTrue(order.statusSummary().contains("Müşteri vazgeçti"));
    }

    @Test
    void invalidTransitionsThrowIllegalStateException() {
        Order order = new Order("SIP-103", 320.0);

        // Onaylanmamış sipariş doğrudan yola çıkamaz
        assertThrows(IllegalStateException.class,
                () -> order.apply(new OrderEvent.Dispatch("Ali")));

        order.apply(new OrderEvent.Confirm("Normal"));
        order.apply(new OrderEvent.Dispatch("Ali"));

        // Yoldaki sipariş iptal edilemez
        assertThrows(IllegalStateException.class,
                () -> order.apply(new OrderEvent.Cancel("Geç kaldı")));

        order.apply(new OrderEvent.CompleteDelivery("Veli"));

        // Teslim edilmiş sipariş üzerinde başka işlem yapılamaz
        assertThrows(IllegalStateException.class,
                () -> order.apply(new OrderEvent.Cancel("İade")));
    }
}
