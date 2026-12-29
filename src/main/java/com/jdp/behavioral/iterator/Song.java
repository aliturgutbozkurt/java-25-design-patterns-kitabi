package com.jdp.behavioral.iterator;

import java.util.Objects;

/**
 * Çalma listesindeki tek bir şarkıyı temsil eden immutable veri modeli.
 */
public record Song(
        String title,
        String artist,
        String genre,
        int durationSeconds
) {
    public Song {
        Objects.requireNonNull(title, "Şarkı adı boş olamaz");
        Objects.requireNonNull(artist, "Sanatçı adı boş olamaz");
        Objects.requireNonNull(genre, "Tür boş olamaz");
        if (durationSeconds <= 0) {
            throw new IllegalArgumentException("Şarkı süresi pozitif olmalıdır: " + durationSeconds);
        }
    }
}
