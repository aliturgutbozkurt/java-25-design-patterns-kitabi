package com.jdp.behavioral.state;

/**
 * Siparişin bulunabileceği tüm durumları (State) modelleyen sealed interface.
 * Her durum yalnızca kendi yaşam döngüsüne ait verileri taşır (illegal state unrepresentable!).
 */
public sealed interface OrderState
        permits OrderState.Pending,
                OrderState.Preparing,
                OrderState.OnTheWay,
                OrderState.Delivered,
                OrderState.Cancelled {

    String orderId();

    record Pending(String orderId, double amount) implements OrderState {
    }

    record Preparing(String orderId, String kitchenNote) implements OrderState {
    }

    record OnTheWay(String orderId, String courierName) implements OrderState {
    }

    record Delivered(String orderId, String receivedBy) implements OrderState {
    }

    record Cancelled(String orderId, String reason) implements OrderState {
    }
}
