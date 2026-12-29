package com.jdp.behavioral.memento;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MementoTest {

    @Test
    void savesAndRestoresCharacterStateAcrossCheckpoints() {
        GameCharacter hero = new GameCharacter("Alparslan", "Başlangıç Köyü");
        SaveManager saveManager = new SaveManager();

        hero.collectItem("Tahta Kılıç");
        saveManager.saveCheckpoint(hero.save("Köy Çıkışı"));

        hero.moveTo("Karanlık Orman");
        hero.levelUp();
        hero.collectItem("Şifa İksiri");
        saveManager.saveCheckpoint(hero.save("Boss Öncesi"));

        hero.moveTo("Ejderha Mağarası");
        hero.takeDamage(100);
        hero.collectItem("Lanetli Taş");
        assertEquals(0, hero.health());

        GameStateSnapshot bossCheckpoint = saveManager.loadLastCheckpoint().orElseThrow();
        hero.restore(bossCheckpoint);

        assertEquals(2, hero.level());
        assertEquals(100, hero.health());
        assertEquals("Karanlık Orman", hero.location());
        assertEquals(List.of("Tahta Kılıç", "Şifa İksiri"), hero.inventory());

        GameStateSnapshot villageCheckpoint = saveManager.loadLastCheckpoint().orElseThrow();
        hero.restore(villageCheckpoint);

        assertEquals(1, hero.level());
        assertEquals("Başlangıç Köyü", hero.location());
        assertEquals(List.of("Tahta Kılıç"), hero.inventory());
        assertTrue(saveManager.loadLastCheckpoint().isEmpty());
    }

    @Test
    void snapshotInventoryIsImmutable() {
        GameCharacter hero = new GameCharacter("Elif", "Liman");
        hero.collectItem("Pusula");
        GameStateSnapshot snapshot = hero.save("Liman Kaydı");

        hero.collectItem("Harita");
        assertEquals(List.of("Pusula"), snapshot.inventory());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.inventory().add("Hile"));
    }
}
