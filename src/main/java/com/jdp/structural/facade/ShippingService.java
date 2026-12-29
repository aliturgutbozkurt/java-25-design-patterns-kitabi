package com.jdp.structural.facade;

public class ShippingService {

    public String scheduleDelivery(String orderId, String address) {
        return "TRK-" + orderId + "-" + Math.abs(address.hashCode() % 10000);
    }
}
