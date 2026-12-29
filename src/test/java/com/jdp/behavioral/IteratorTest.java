package com.jdp.behavioral.iterator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IteratorTest {

    private Playlist playlist;

    @BeforeEach
    void setUp() {
        playlist = new Playlist("Kodlama Modu");
        playlist.addSong(new Song("Fırtına", "Şebnem Ferah", "Rock", 265));
        playlist.addSong(new Song("Dönence", "Barış Manço", "Anadolu Rock", 310));
        playlist.addSong(new Song("Sarı Çizmeli Mehmet Ağa", "Barış Manço", "Anadolu Rock", 230));
        playlist.addSong(new Song("Kufi", "Duman", "Rock", 240));
    }

    @Test
    void supportsEnhancedForEachIteration() {
        List<String> titles = new ArrayList<>();
        for (Song song : playlist) {
            titles.add(song.title());
        }

        assertEquals(List.of("Fırtına", "Dönence", "Sarı Çizmeli Mehmet Ağa", "Kufi"), titles);
    }

    @Test
    void customGenreIteratorFiltersWithoutExposingInternalStructure() {
        List<String> rockTitles = new ArrayList<>();
        for (Song song : playlist.byGenre("rock")) {
            rockTitles.add(song.title());
        }

        assertEquals(List.of("Fırtına", "Kufi"), rockTitles);
    }

    @Test
    void leveragesSequencedCollectionAndStreamApi() {
        playlist.addFirst(new Song("Giriş Müziği", "JDP Orkestrası", "Enstrümantal", 90));

        assertEquals("Giriş Müziği", playlist.firstSong().title());
        assertEquals("Kufi", playlist.lastSong().title());
        assertEquals("Kufi", playlist.reversedView().getFirst().title());

        int totalDuration = playlist.stream()
                .mapToInt(Song::durationSeconds)
                .sum();
        assertEquals(90 + 265 + 310 + 230 + 240, totalDuration);
    }
}
