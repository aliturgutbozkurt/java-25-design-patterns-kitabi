package com.jdp.creational.factorymethod;

/**
 * Gönderi türlerini kapalı bir hiyerarşi (sealed interface) olarak tanımlar.
 * Java 25 switch ifadelerinde derleyici tüm alt türlerin kapsandığını garanti eder.
 */
public sealed interface Shipment permits RoadShipment, AirShipment, CourierShipment {

    String deliver(String packageCode);

    double calculateCost(double weightKg);

    String modeName();
}
