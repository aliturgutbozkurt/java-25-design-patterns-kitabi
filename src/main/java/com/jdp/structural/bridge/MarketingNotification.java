package com.jdp.structural.bridge;

public final class MarketingNotification extends Notification {

    private final String campaignTag;

    public MarketingNotification(NotificationChannel channel, String campaignTag) {
        super(channel);
        this.campaignTag = campaignTag;
    }

    @Override
    public DeliveryResult dispatch(String recipient, String message) {
        String body = message + " (Kampanya: #" + campaignTag + ")";
        return channel.send(recipient, "Fırsat Duyurusu", body);
    }
}
