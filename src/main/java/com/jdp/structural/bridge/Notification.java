package com.jdp.structural.bridge;

import java.util.Objects;

/**
 * Bridge'in "Soyutlama (Abstraction)" tarafı.
 * Kanal referansını (köprüyü) tutar; bildirim türleri ve kanallar birbirinden bağımsız büyüyebilir.
 */
public sealed abstract class Notification permits UrgentAlertNotification, MarketingNotification {

    protected final NotificationChannel channel;

    protected Notification(NotificationChannel channel) {
        this.channel = Objects.requireNonNull(channel, "channel boş olamaz");
    }

    public abstract DeliveryResult dispatch(String recipient, String message);
}
