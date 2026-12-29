package com.jdp.behavioral.observer;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Modern Java 25 tip-güvenli EventBus (Observer / Pub-Sub) implementasyonu.
 * Klasik Observer arayüzü yerine {@link Consumer} kullanır; abonelikler
 * lambda veya metot referansı ile tek satırda kaydedilir.
 */
public final class EventBus {

    private final Map<Class<? extends MarketEvent>, List<Consumer<? extends MarketEvent>>> listeners =
            new ConcurrentHashMap<>();
    private final List<Consumer<MarketEvent>> globalListeners = new CopyOnWriteArrayList<>();

    public <T extends MarketEvent> Subscription subscribe(Class<T> eventType, Consumer<T> listener) {
        Objects.requireNonNull(eventType, "eventType boş olamaz");
        Objects.requireNonNull(listener, "listener boş olamaz");

        List<Consumer<? extends MarketEvent>> list =
                listeners.computeIfAbsent(eventType, _ -> new CopyOnWriteArrayList<>());
        list.add(listener);

        return () -> list.remove(listener);
    }

    public Subscription subscribeAll(Consumer<MarketEvent> listener) {
        Objects.requireNonNull(listener, "listener boş olamaz");
        globalListeners.add(listener);
        return () -> globalListeners.remove(listener);
    }

    @SuppressWarnings("unchecked")
    public <T extends MarketEvent> void publish(T event) {
        Objects.requireNonNull(event, "event boş olamaz");

        List<Consumer<? extends MarketEvent>> specific = listeners.getOrDefault(event.getClass(), List.of());
        for (Consumer<? extends MarketEvent> rawListener : specific) {
            ((Consumer<T>) rawListener).accept(event);
        }

        for (Consumer<MarketEvent> globalListener : globalListeners) {
            globalListener.accept(event);
        }
    }

    public int subscriberCount(Class<? extends MarketEvent> eventType) {
        return listeners.getOrDefault(eventType, List.of()).size();
    }

    public int globalSubscriberCount() {
        return globalListeners.size();
    }
}
