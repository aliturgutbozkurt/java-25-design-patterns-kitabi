package com.jdp.structural.bridge;

import java.util.Locale;

public final class UrgentAlertNotification extends Notification {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");

    public UrgentAlertNotification(NotificationChannel channel) {
        super(channel);
    }

    @Override
    public DeliveryResult dispatch(String recipient, String message) {
        return channel.send(recipient, "[ACİL UYARI]", message.toUpperCase(TR));
    }
}
