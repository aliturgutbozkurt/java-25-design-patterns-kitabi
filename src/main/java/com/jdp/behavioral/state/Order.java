package com.jdp.behavioral.state;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Durum makinesini yöneten bağlam (Context) sınıfı.
 * Durum geçmişini (audit trail) de saklar.
 */
public final class Order {

    private OrderState currentState;
    private final List<OrderState> history = new ArrayList<>();

    public Order(String orderId, double amount) {
        this.currentState = new OrderState.Pending(orderId, amount);
        this.history.add(this.currentState);
    }

    public OrderState apply(OrderEvent event) {
        this.currentState = OrderStateMachine.transition(this.currentState, event);
        this.history.add(this.currentState);
        return this.currentState;
    }

    public OrderState currentState() {
        return currentState;
    }

    public List<OrderState> history() {
        return Collections.unmodifiableList(history);
    }

    public String statusSummary() {
        return OrderStateMachine.describe(currentState);
    }
}
