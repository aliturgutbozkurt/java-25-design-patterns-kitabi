package com.jdp.structural.bridge;

public final class EmailChannel implements NotificationChannel {

    @Override
    public String channelName() {
        return "EMAIL";
    }

    @Override
    public DeliveryResult send(String recipient, String title, String body) {
        String payload = "To: " + recipient + " | Subject: " + title + " | Body: " + body;
        return new DeliveryResult(channelName(), recipient, payload, true);
    }
}
