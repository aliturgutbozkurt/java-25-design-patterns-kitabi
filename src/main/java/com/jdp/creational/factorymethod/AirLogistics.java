package com.jdp.creational.factorymethod;

public final class AirLogistics extends LogisticsCenter {

    private final String flightCode;

    public AirLogistics(String flightCode) {
        this.flightCode = flightCode;
    }

    @Override
    protected Shipment createShipment() {
        return new AirShipment(flightCode);
    }
}
