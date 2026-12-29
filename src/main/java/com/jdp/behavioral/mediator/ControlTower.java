package com.jdp.behavioral.mediator;

/**
 * Uçaklar arasındaki tüm iletişimi ve pist koordinasyonunu yöneten Arabulucu (Mediator) arayüzü.
 */
public interface ControlTower {

    void register(Aircraft aircraft);

    boolean requestLanding(Aircraft aircraft);

    boolean requestTakeoff(Aircraft aircraft);

    void notifyRunwayCleared(Aircraft aircraft);

    void broadcast(Aircraft sender, String message);
}
