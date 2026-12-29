package com.jdp.creational.factorymethod;

public record AirShipment(String flightCode) implements Shipment {

    public AirShipment {
        if (flightCode == null || flightCode.isBlank()) {
            throw new IllegalArgumentException("Uçuş kodu boş olamaz");
        }
    }

    @Override
    public String deliver(String packageCode) {
        return "Paket [%s] %s sefer sayılı kargo uçağı ile havayolundan teslim edildi."
                .formatted(packageCode, flightCode);
    }

    @Override
    public double calculateCost(double weightKg) {
        return 180.0 + (weightKg * 45.0);
    }

    @Override
    public String modeName() {
        return "HAVAYOLU";
    }
}
