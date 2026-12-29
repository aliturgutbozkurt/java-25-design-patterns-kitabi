package com.jdp.behavioral.memento;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Memento kayıtlarını ArrayDeque yığınında saklayan Caretaker sınıfı.
 * Kayıtların iç detayını değiştirmez; sadece saklar ve sırayla geri verir.
 */
public final class SaveManager {

    private final Deque<GameStateSnapshot> history = new ArrayDeque<>();

    public void saveCheckpoint(GameStateSnapshot snapshot) {
        history.push(Objects.requireNonNull(snapshot, "Kayıt null olamaz"));
    }

    public Optional<GameStateSnapshot> loadLastCheckpoint() {
        return Optional.ofNullable(history.poll());
    }

    public Optional<GameStateSnapshot> peekLastCheckpoint() {
        return Optional.ofNullable(history.peek());
    }

    public int checkpointCount() {
        return history.size();
    }

    public List<String> checkpointNames() {
        return history.stream()
                .map(GameStateSnapshot::checkpointName)
                .toList();
    }
}
