package com.jdp.behavioral.iterator;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.SequencedCollection;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Özel Iterable + Iterator, Java 21+ SequencedCollection ve Stream desteği sunan çalma listesi.
 */
public final class Playlist implements Iterable<Song> {

    private final String name;
    private final SequencedCollection<Song> songs = new ArrayList<>();

    public Playlist(String name) {
        this.name = Objects.requireNonNull(name, "Liste adı boş olamaz");
    }

    public String name() {
        return name;
    }

    public void addSong(Song song) {
        songs.addLast(Objects.requireNonNull(song, "Şarkı null olamaz"));
    }

    public void addFirst(Song song) {
        songs.addFirst(Objects.requireNonNull(song, "Şarkı null olamaz"));
    }

    public Song firstSong() {
        return songs.getFirst();
    }

    public Song lastSong() {
        return songs.getLast();
    }

    public int size() {
        return songs.size();
    }

    public SequencedCollection<Song> reversedView() {
        return songs.reversed();
    }

    /**
     * Standart ileri yönlü yineleyici (enhanced for-each döngüsü ile uyumlu).
     */
    @Override
    public Iterator<Song> iterator() {
        return List.copyOf(songs).iterator();
    }

    /**
     * Belirli bir müzik türüne göre filtreleme yapan özel Iterator döndürür.
     */
    public Iterable<Song> byGenre(String genre) {
        Objects.requireNonNull(genre, "Tür boş olamaz");
        List<Song> snapshot = List.copyOf(songs);
        return () -> new GenreIterator(snapshot, genre);
    }

    /**
     * Spliterator üzerinden standart Java Stream API desteği sağlar.
     */
    public Stream<Song> stream() {
        return StreamSupport.stream(spliterator(), false);
    }

    private static final class GenreIterator implements Iterator<Song> {

        private final List<Song> snapshot;
        private final String targetGenre;
        private int cursor = 0;

        private GenreIterator(List<Song> snapshot, String targetGenre) {
            this.snapshot = snapshot;
            this.targetGenre = targetGenre;
            advanceToNextMatch();
        }

        private void advanceToNextMatch() {
            while (cursor < snapshot.size()
                    && !snapshot.get(cursor).genre().equalsIgnoreCase(targetGenre)) {
                cursor++;
            }
        }

        @Override
        public boolean hasNext() {
            return cursor < snapshot.size();
        }

        @Override
        public Song next() {
            if (!hasNext()) {
                throw new NoSuchElementException("Bu türde başka şarkı kalmadı: " + targetGenre);
            }
            Song current = snapshot.get(cursor++);
            advanceToNextMatch();
            return current;
        }
    }
}
