package com.jdp.creational.factorymethod;

public final class RoadLogistics extends LogisticsCenter {

    private final String plateNumber;

    public RoadLogistics(String plateNumber) {
        this.plateNumber = plateNumber;
    }

    @Override
    protected Shipment createShipment() {
        return new RoadShipment(plateNumber);
    }
}
