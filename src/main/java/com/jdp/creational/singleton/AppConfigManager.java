package com.jdp.creational.singleton;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Enum Singleton: Joshua Bloch'un önerdiği, JVM garantili en güvenli Singleton yaklaşımı.
 * Reflection ve Serialization saldırılarına karşı doğuştan korumalıdır.
 */
public enum AppConfigManager {
    INSTANCE;

    private final Map<String, String> settings = new ConcurrentHashMap<>();

    AppConfigManager() {
        loadDefaults();
    }

    private void loadDefaults() {
        settings.put("app.name", "Java 25 Design Patterns");
        settings.put("app.locale", "tr-TR");
        settings.put("http.timeout.ms", "5000");
    }

    public String get(String key) {
        Objects.requireNonNull(key, "Ayar anahtarı null olamaz");
        return settings.get(key);
    }

    public String getOrDefault(String key, String defaultValue) {
        Objects.requireNonNull(key, "Ayar anahtarı null olamaz");
        return settings.getOrDefault(key, defaultValue);
    }

    public void set(String key, String value) {
        Objects.requireNonNull(key, "Ayar anahtarı null olamaz");
        Objects.requireNonNull(value, "Ayar değeri null olamaz");
        settings.put(key, value);
    }

    public void resetDefaults() {
        settings.clear();
        loadDefaults();
    }
}
