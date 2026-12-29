package com.jdp.creational.factorymethod;

public record RoadShipment(String plateNumber) implements Shipment {

    public RoadShipment {
        if (plateNumber == null || plateNumber.isBlank()) {
            throw new IllegalArgumentException("Plaka bilgisi boş olamaz");
        }
    }

    @Override
    public String deliver(String packageCode) {
        return "Paket [%s] %s plakalı kamyon ile karayolundan teslim edildi."
                .formatted(packageCode, plateNumber);
    }

    @Override
    public double calculateCost(double weightKg) {
        return 45.0 + (weightKg * 12.0);
    }

    @Override
    public String modeName() {
        return "KARAYOLU";
    }
}
