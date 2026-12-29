package com.jdp.creational.factorymethod;

/**
 * Klasik GoF Factory Method Creator sınıfı.
 * İş akışı (dispatch) burada sabit kalır; hangi Shipment nesnesinin
 * üretileceğine alt sınıflar (createShipment) karar verir.
 */
public abstract class LogisticsCenter {

    protected abstract Shipment createShipment();

    public final DeliveryReceipt dispatch(String packageCode, double weightKg) {
        if (packageCode == null || packageCode.isBlank()) {
            throw new IllegalArgumentException("Paket kodu boş olamaz");
        }
        if (weightKg <= 0) {
            throw new IllegalArgumentException("Ağırlık sıfırdan büyük olmalıdır");
        }

        Shipment shipment = createShipment();
        double cost = shipment.calculateCost(weightKg);
        String summary = shipment.deliver(packageCode);
        return new DeliveryReceipt(packageCode, shipment.modeName(), cost, summary);
    }
}
