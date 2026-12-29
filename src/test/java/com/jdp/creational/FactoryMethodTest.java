package com.jdp.creational.factorymethod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FactoryMethodTest {

    @Test
    void logisticsCentersShouldCreateMatchingShipmentsAndCalculateCosts() {
        LogisticsCenter road = new RoadLogistics("34 ABC 123");
        LogisticsCenter air = new AirLogistics("TK-900");
        LogisticsCenter courier = new CourierLogistics("Ahmet");

        DeliveryReceipt roadReceipt = road.dispatch("PKG-001", 5.0);
        DeliveryReceipt airReceipt = air.dispatch("PKG-002", 5.0);
        DeliveryReceipt courierReceipt = courier.dispatch("PKG-003", 2.0);

        assertEquals("KARAYOLU", roadReceipt.modeName());
        assertEquals(105.0, roadReceipt.costTry(), 0.01);
        assertTrue(roadReceipt.summary().contains("34 ABC 123"));

        assertEquals("HAVAYOLU", airReceipt.modeName());
        assertEquals(405.0, airReceipt.costTry(), 0.01);
        assertTrue(airReceipt.summary().contains("TK-900"));

        assertEquals("EKSPRES_KURYE", courierReceipt.modeName());
        assertEquals(130.0, courierReceipt.costTry(), 0.01);
        assertTrue(courierReceipt.summary().contains("Ahmet"));
    }

    @Test
    void staticFactoryAndPatternMatchingShouldHandleAllSealedTypes() {
        Shipment road = ShipmentFactory.create(DeliveryType.ROAD);
        Shipment air = ShipmentFactory.create(DeliveryType.AIR);
        Shipment courier = ShipmentFactory.create(DeliveryType.EXPRESS_COURIER);

        assertInstanceOf(RoadShipment.class, road);
        assertInstanceOf(AirShipment.class, air);
        assertInstanceOf(CourierShipment.class, courier);

        assertEquals("Karayolu aracı: 34 JDP 25", ShipmentFactory.describe(road));
        assertEquals("Kargo uçağı: TK-2025", ShipmentFactory.describe(air));
        assertEquals("Motorlu kurye: Hızlı Kurye #1", ShipmentFactory.describe(courier));
    }

    @Test
    void dispatchShouldRejectInvalidWeight() {
        LogisticsCenter road = new RoadLogistics("06 JDP 01");
        assertThrows(IllegalArgumentException.class, () -> road.dispatch("PKG-999", 0));
    }
}
