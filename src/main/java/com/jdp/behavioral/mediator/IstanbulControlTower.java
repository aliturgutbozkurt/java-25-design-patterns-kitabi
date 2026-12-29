package com.jdp.behavioral.mediator;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

/**
 * İstanbul Havalimanı Kontrol Kulesi (Concrete Mediator).
 * Pist müsaitliğini, iniş kuyruğunu ve telsiz yayınlarını merkezi olarak yönetir.
 */
public final class IstanbulControlTower implements ControlTower {

    private final List<Aircraft> registeredAircraft = new ArrayList<>();
    private final Deque<Aircraft> landingQueue = new ArrayDeque<>();
    private Aircraft runwayOccupant;

    @Override
    public void register(Aircraft aircraft) {
        Objects.requireNonNull(aircraft);
        if (!registeredAircraft.contains(aircraft)) {
            registeredAircraft.add(aircraft);
            aircraft.receive("[KULE] %s frekansa hoş geldiniz.".formatted(aircraft.callSign()));
        }
    }

    @Override
    public boolean requestLanding(Aircraft aircraft) {
        if (runwayOccupant == null) {
            grantLanding(aircraft);
            return true;
        }
        if (!landingQueue.contains(aircraft)) {
            landingQueue.addLast(aircraft);
        }
        aircraft.updateStatus(Aircraft.Status.WAITING_TO_LAND);
        aircraft.receive("[KULE] Pist dolu (%s kullanıyor). İniş sırasına alındınız (Sıra: %d)."
                .formatted(runwayOccupant.callSign(), landingQueue.size()));
        return false;
    }

    @Override
    public boolean requestTakeoff(Aircraft aircraft) {
        if (runwayOccupant == null) {
            runwayOccupant = aircraft;
            aircraft.updateStatus(Aircraft.Status.ON_RUNWAY);
            aircraft.receive("[KULE] Kalkış izni verildi, pist sizin.");
            return true;
        }
        aircraft.receive("[KULE] Kalkış beklemeye alındı, pist şu an %s tarafından kullanılıyor."
                .formatted(runwayOccupant.callSign()));
        return false;
    }

    @Override
    public void notifyRunwayCleared(Aircraft aircraft) {
        if (!Objects.equals(runwayOccupant, aircraft)) {
            return;
        }
        boolean wasLanding = aircraft.status() == Aircraft.Status.ON_RUNWAY;
        runwayOccupant = null;
        if (wasLanding) {
            aircraft.receive("[KULE] Pistten ayrıldığınız teyit edildi, teşekkürler.");
        }

        Aircraft nextInLine = landingQueue.pollFirst();
        if (nextInLine != null) {
            grantLanding(nextInLine);
        }
    }

    @Override
    public void broadcast(Aircraft sender, String message) {
        String formatted = "[%s] %s".formatted(sender.callSign(), message);
        for (Aircraft target : registeredAircraft) {
            if (!target.equals(sender)) {
                target.receive(formatted);
            }
        }
    }

    public Aircraft runwayOccupant() {
        return runwayOccupant;
    }

    public int waitingCount() {
        return landingQueue.size();
    }

    private void grantLanding(Aircraft aircraft) {
        runwayOccupant = aircraft;
        aircraft.updateStatus(Aircraft.Status.ON_RUNWAY);
        aircraft.receive("[KULE] İniş izni verildi, pist müsait.");
    }
}
