package com.jdp.behavioral.observer;

/**
 * Aboneliği iptal etmek (unsubscribe) için hafif fonksiyonel tutamaç.
 */
@FunctionalInterface
public interface Subscription {
    void unsubscribe();
}
