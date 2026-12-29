package com.jdp.structural.bridge;

public final class PushChannel implements NotificationChannel {

    @Override
    public String channelName() {
        return "PUSH";
    }

    @Override
    public DeliveryResult send(String recipient, String title, String body) {
        String payload = "PUSH(" + recipient + ") {" + title + " - " + body + "}";
        return new DeliveryResult(channelName(), recipient, payload, true);
    }
}
