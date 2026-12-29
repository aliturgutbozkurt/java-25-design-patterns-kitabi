package com.jdp.behavioral.state;

import java.util.Objects;

/**
 * Saf (pure) durum geçiş motoru.
 * Java 25 sealed interface + exhaustive switch + record pattern matching ile
 * tüm geçerli ve geçersiz geçişler tek bir yerde, derleyici güvencesiyle tanımlanır.
 */
public final class OrderStateMachine {

    private OrderStateMachine() {
    }

    public static OrderState transition(OrderState current, OrderEvent event) {
        Objects.requireNonNull(current, "Mevcut durum boş olamaz");
        Objects.requireNonNull(event, "Olay boş olamaz");

        return switch (current) {
            case OrderState.Pending(var id, _) -> switch (event) {
                case OrderEvent.Confirm(var note) -> new OrderState.Preparing(id, note);
                case OrderEvent.Cancel(var reason) -> new OrderState.Cancelled(id, reason);
                case OrderEvent.Dispatch _, OrderEvent.CompleteDelivery _ ->
                        throw new IllegalStateException("Onaylanmamış sipariş yola çıkarılamaz veya teslim edilemez.");
            };
            case OrderState.Preparing(var id, _) -> switch (event) {
                case OrderEvent.Dispatch(var courier) -> new OrderState.OnTheWay(id, courier);
                case OrderEvent.Cancel(var reason) -> new OrderState.Cancelled(id, reason);
                case OrderEvent.Confirm _ ->
                        throw new IllegalStateException("Sipariş zaten hazırlanıyor.");
                case OrderEvent.CompleteDelivery _ ->
                        throw new IllegalStateException("Yola çıkmamış sipariş teslim edilemez.");
            };
            case OrderState.OnTheWay(var id, _) -> switch (event) {
                case OrderEvent.CompleteDelivery(var receiver) -> new OrderState.Delivered(id, receiver);
                case OrderEvent.Cancel _, OrderEvent.Confirm _, OrderEvent.Dispatch _ ->
                        throw new IllegalStateException("Yoldaki sipariş yalnızca teslim edilebilir; iptal edilemez.");
            };
            case OrderState.Delivered(var id, _) ->
                    throw new IllegalStateException("Teslim edilmiş sipariş (%s) üzerinde işlem yapılamaz.".formatted(id));
            case OrderState.Cancelled(var id, _) ->
                    throw new IllegalStateException("İptal edilmiş sipariş (%s) üzerinde işlem yapılamaz.".formatted(id));
        };
    }

    public static String describe(OrderState state) {
        return switch (state) {
            case OrderState.Pending(var id, var amount) ->
                    "Sipariş #%s onay bekliyor (%.2f TL)".formatted(id, amount);
            case OrderState.Preparing(var id, var note) ->
                    "Sipariş #%s hazırlanıyor (%s)".formatted(id, note);
            case OrderState.OnTheWay(var id, var courier) ->
                    "Sipariş #%s yolda - Kurye: %s".formatted(id, courier);
            case OrderState.Delivered(var id, var receiver) ->
                    "Sipariş #%s teslim edildi - Teslim alan: %s".formatted(id, receiver);
            case OrderState.Cancelled(var id, var reason) ->
                    "Sipariş #%s iptal edildi - Sebep: %s".formatted(id, reason);
        };
    }
}
