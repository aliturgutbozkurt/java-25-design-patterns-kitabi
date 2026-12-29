package com.jdp.behavioral.mediator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MediatorTest {

    @Test
    void coordinatesRunwayAccessAndLandingQueue() {
        IstanbulControlTower tower = new IstanbulControlTower();
        Aircraft tk101 = new Aircraft("TK101", tower, Aircraft.Status.AIRBORNE);
        Aircraft pc202 = new Aircraft("PC202", tower, Aircraft.Status.AIRBORNE);

        assertTrue(tk101.requestLanding());
        assertEquals(Aircraft.Status.ON_RUNWAY, tk101.status());
        assertEquals(tk101, tower.runwayOccupant());

        assertFalse(pc202.requestLanding());
        assertEquals(Aircraft.Status.WAITING_TO_LAND, pc202.status());
        assertEquals(1, tower.waitingCount());

        tk101.clearRunway();
        assertEquals(pc202, tower.runwayOccupant());
        assertEquals(Aircraft.Status.ON_RUNWAY, pc202.status());
        assertEquals(0, tower.waitingCount());
    }

    @Test
    void broadcastsRadioMessagesToOtherAircraftOnly() {
        IstanbulControlTower tower = new IstanbulControlTower();
        Aircraft tk101 = new Aircraft("TK101", tower, Aircraft.Status.AIRBORNE);
        Aircraft pc202 = new Aircraft("PC202", tower, Aircraft.Status.AIRBORNE);
        Aircraft aj303 = new Aircraft("AJ303", tower, Aircraft.Status.LANDED);

        tk101.sendRadioMessage("Türbülans bildirimi: 10.000 feet.");

        assertTrue(pc202.radioLog().stream().anyMatch(m -> m.contains("[TK101] Türbülans")));
        assertTrue(aj303.radioLog().stream().anyMatch(m -> m.contains("[TK101] Türbülans")));
        assertFalse(tk101.radioLog().stream().anyMatch(m -> m.contains("Türbülans")));
    }
}
