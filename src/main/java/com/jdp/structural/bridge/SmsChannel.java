package com.jdp.structural.bridge;

public final class SmsChannel implements NotificationChannel {

    @Override
    public String channelName() {
        return "SMS";
    }

    @Override
    public DeliveryResult send(String recipient, String title, String body) {
        String payload = "[SMS -> " + recipient + "] " + title + ": " + body;
        return new DeliveryResult(channelName(), recipient, payload, true);
    }
}
