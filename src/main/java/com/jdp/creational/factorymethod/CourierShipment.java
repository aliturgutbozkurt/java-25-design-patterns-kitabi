package com.jdp.creational.factorymethod;

public record CourierShipment(String courierName) implements Shipment {

    public CourierShipment {
        if (courierName == null || courierName.isBlank()) {
            throw new IllegalArgumentException("Kurye adı boş olamaz");
        }
    }

    @Override
    public String deliver(String packageCode) {
        return "Paket [%s] %s adlı ekspres motorlu kurye ile kapıya teslim edildi."
                .formatted(packageCode, courierName);
    }

    @Override
    public double calculateCost(double weightKg) {
        return 90.0 + (weightKg * 20.0);
    }

    @Override
    public String modeName() {
        return "EKSPRES_KURYE";
    }
}
