package com.jdp.behavioral.mediator;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Kule (Mediator) üzerinden haberleşen her bir uçak (Colleague).
 * Uçaklar diğer uçakların referansını tutmaz; yalnızca kule ile konuşur.
 */
public final class Aircraft {

    public enum Status {
        AIRBORNE,
        WAITING_TO_LAND,
        ON_RUNWAY,
        LANDED
    }

    private final String callSign;
    private final ControlTower tower;
    private final List<String> radioLog = new ArrayList<>();
    private Status status;

    public Aircraft(String callSign, ControlTower tower, Status initialStatus) {
        this.callSign = Objects.requireNonNull(callSign, "Çağrı kodu boş olamaz");
        this.tower = Objects.requireNonNull(tower, "Kontrol kulesi boş olamaz");
        this.status = Objects.requireNonNull(initialStatus, "Başlangıç durumu boş olamaz");
        this.tower.register(this);
    }

    public String callSign() {
        return callSign;
    }

    public Status status() {
        return status;
    }

    void updateStatus(Status newStatus) {
        this.status = newStatus;
    }

    public boolean requestLanding() {
        return tower.requestLanding(this);
    }

    public boolean requestTakeoff() {
        return tower.requestTakeoff(this);
    }

    public void clearRunway() {
        tower.notifyRunwayCleared(this);
    }

    public void sendRadioMessage(String message) {
        tower.broadcast(this, message);
    }

    public void receive(String message) {
        radioLog.add(message);
    }

    public List<String> radioLog() {
        return List.copyOf(radioLog);
    }
}
