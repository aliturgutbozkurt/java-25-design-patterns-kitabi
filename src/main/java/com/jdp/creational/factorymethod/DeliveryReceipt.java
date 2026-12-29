package com.jdp.creational.factorymethod;

public record DeliveryReceipt(
        String packageCode,
        String modeName,
        double costTry,
        String summary
) {
}
