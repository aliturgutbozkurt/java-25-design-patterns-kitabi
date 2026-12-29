package com.jdp.behavioral.state;

/**
 * Sipariş durum makinesini tetikleyen olaylar (Events / Commands).
 */
public sealed interface OrderEvent
        permits OrderEvent.Confirm,
                OrderEvent.Dispatch,
                OrderEvent.CompleteDelivery,
                OrderEvent.Cancel {

    record Confirm(String kitchenNote) implements OrderEvent {
    }

    record Dispatch(String courierName) implements OrderEvent {
    }

    record CompleteDelivery(String receivedBy) implements OrderEvent {
    }

    record Cancel(String reason) implements OrderEvent {
    }
}
