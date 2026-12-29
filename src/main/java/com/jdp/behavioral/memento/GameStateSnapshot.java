package com.jdp.behavioral.memento;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Oyun karakterinin belirli bir andaki durumunu değiştiremez (immutable) biçimde donduran Memento.
 */
public record GameStateSnapshot(
        String checkpointName,
        int level,
        int health,
        String location,
        List<String> inventory,
        Instant savedAt
) {
    public GameStateSnapshot {
        Objects.requireNonNull(checkpointName, "Kayıt noktası adı boş olamaz");
        Objects.requireNonNull(location, "Konum boş olamaz");
        Objects.requireNonNull(inventory, "Envanter boş olamaz");
        Objects.requireNonNull(savedAt, "Kayıt zamanı boş olamaz");
        // Savunmacı kopya: sonradan dışarıdan değiştirilemez
        inventory = List.copyOf(inventory);
    }
}
