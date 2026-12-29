package com.jdp.structural.bridge;

public record DeliveryResult(
        String channelName,
        String recipient,
        String formattedPayload,
        boolean delivered
) {}
