package com.jdp.creational.factorymethod;

/**
 * Modern Java 25 Statik Fabrika Metodu:
 * Switch ifadesi ile tüm DeliveryType değerlerinin eksiksiz işlendiğini
 * derleme zamanında garanti eder.
 */
public final class ShipmentFactory {

    private ShipmentFactory() {
    }

    public static Shipment create(DeliveryType type) {
        return switch (type) {
            case ROAD -> new RoadShipment("34 JDP 25");
            case AIR -> new AirShipment("TK-2025");
            case EXPRESS_COURIER -> new CourierShipment("Hızlı Kurye #1");
        };
    }

    public static String describe(Shipment shipment) {
        return switch (shipment) {
            case RoadShipment(var plate) -> "Karayolu aracı: " + plate;
            case AirShipment(var flight) -> "Kargo uçağı: " + flight;
            case CourierShipment(var name) -> "Motorlu kurye: " + name;
        };
    }
}
