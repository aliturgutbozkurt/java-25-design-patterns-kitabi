package com.jdp.structural.bridge;

/**
 * Bridge'in "Uygulama (Implementor)" tarafı: Bildirimin hangi kanaldan gideceğini belirler.
 */
public interface NotificationChannel {
    String channelName();
    DeliveryResult send(String recipient, String title, String body);
}
