package com.jdp.behavioral.memento;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Kendi iç durumunu yöneten ve anlık görüntü (Memento) üretip geri yükleyebilen Originator sınıfı.
 */
public final class GameCharacter {

    private final String name;
    private int level;
    private int health;
    private String location;
    private final List<String> inventory = new ArrayList<>();

    public GameCharacter(String name, String startingLocation) {
        this.name = Objects.requireNonNull(name, "Karakter adı boş olamaz");
        this.location = Objects.requireNonNull(startingLocation, "Başlangıç konumu boş olamaz");
        this.level = 1;
        this.health = 100;
    }

    public void moveTo(String newLocation) {
        this.location = Objects.requireNonNull(newLocation);
    }

    public void takeDamage(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Hasar negatif olamaz");
        }
        this.health = Math.max(0, this.health - amount);
    }

    public void heal(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("İyileştirme negatif olamaz");
        }
        this.health = Math.min(100, this.health + amount);
    }

    public void levelUp() {
        this.level++;
        this.health = 100;
    }

    public void collectItem(String item) {
        inventory.add(Objects.requireNonNull(item));
    }

    /**
     * Mevcut karakter durumundan immutable bir Memento (kayıt noktası) üretir.
     */
    public GameStateSnapshot save(String checkpointName) {
        return new GameStateSnapshot(
                checkpointName,
                level,
                health,
                location,
                inventory,
                Instant.now()
        );
    }

    /**
     * Verilen Memento kaydındaki duruma karakteri eksiksiz geri döndürür.
     */
    public void restore(GameStateSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "Geri yüklenecek kayıt null olamaz");
        this.level = snapshot.level();
        this.health = snapshot.health();
        this.location = snapshot.location();
        this.inventory.clear();
        this.inventory.addAll(snapshot.inventory());
    }

    public String name() {
        return name;
    }

    public int level() {
        return level;
    }

    public int health() {
        return health;
    }

    public String location() {
        return location;
    }

    public List<String> inventory() {
        return List.copyOf(inventory);
    }
}
