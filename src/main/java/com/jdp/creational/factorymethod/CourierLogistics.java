package com.jdp.creational.factorymethod;

public final class CourierLogistics extends LogisticsCenter {

    private final String courierName;

    public CourierLogistics(String courierName) {
        this.courierName = courierName;
    }

    @Override
    protected Shipment createShipment() {
        return new CourierShipment(courierName);
    }
}
