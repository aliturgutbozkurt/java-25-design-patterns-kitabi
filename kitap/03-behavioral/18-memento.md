# Bölüm 18: Memento (Hatıra / Geri Al)

> **Kategori:** Davranışsal (Behavioral) | **Zorluk:** Kolay-Orta | **Kod:** `src/main/java/com/jdp/behavioral/memento/`

---

## 1. Günlük Hayattan Hikaye

Bir RPG oyununda saatlerdir karakterinizi geliştiriyorsunuz. Seviye 2'ye çıktınız, çantanızda *Tahta Kılıç* ve *Şifa İksiri* var, *Karanlık Orman*'ın kapısındasınız. Az sonra içerideki dev ejderhayla (Boss) kapışacaksınız. Kapıdan girmeden önce ne yaparsınız?

Elbette **"Oyunu Kaydet (Save / Checkpoint)"** tuşuna basarsınız!

Ejderha sizi tek hamlede yere serip canınızı sıfırladığında panik yok: **"Son Kaydı Yükle"** dersiniz. Karakteriniz bir anda canı 100, seviyesi 2, çantasında sadece eski eşyalarıyla *Karanlık Orman*'ın kapısına ışınlanır. Kayıt yöneticisi (Save Manager), oyunun iç değişkenlerinin nasıl hesaplandığını bilmez; sadece o anın **mühürlü bir fotoğrafını** saklar ve istendiğinde geri verir.

İşte bir nesnenin iç yapısını (encapsulation) bozmadan geçmişteki bir durumunu kaydedip geri yükleme desenine **Memento (Hatıra)** denir.

---

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

Karakterin durumunu dışarıdan bir `SaveManager` sınıfında saklamaya çalıştığınızı düşünün:

```java
// Kötü Tasarım: Encapsulation yerle bir!
saveManager.savedHealth = hero.health;
saveManager.savedLevel = hero.level;
saveManager.savedInventory = hero.inventory; // Aynı liste referansı!
```

Burada iki büyük tehlike vardır:
1. **Kapsülleme (Encapsulation) ihlali:** `GameCharacter` sınıfının tüm özel alanlarını dışarıya `public` veya `setter` ile açmak zorunda kalırsınız. Yarın karaktere `mana` veya `experiencePoints` eklediğinizde `SaveManager` kodunu da değiştirmek zorunda kalırsınız.
2. **Sessiz bozulma (Aliasing bug):** `hero.inventory` listesini doğrudan saklarsanız, karakter sonradan yeni bir eşya topladığında **eski kaydın içindeki envanter de gizlice değişir!**

---

## 3. Çözüm ve Mimari Bakış

Memento deseni üç net rolden oluşur:
- **Originator (`GameCharacter`):** Gerçek durumu tutar. `save()` ile bir anlık görüntü üretir, `restore(snapshot)` ile o duruma geri döner.
- **Memento (`GameStateSnapshot`):** Durumun **değiştirilemez (immutable)** fotoğrafıdır.
- **Caretaker (`SaveManager`):** Fotoğrafları bir yığında (`ArrayDeque`) saklar ama içlerini kurcalamaz.

```text
  +--------------------+       save()        +------------------------+
  |   GameCharacter    | ------------------> |   GameStateSnapshot    |
  |    (Originator)    |                     |   (Memento / record)   |
  | - level, health    | <------------------ | - immutable değerler   |
  | - location         |    restore(snap)    | - List.copyOf(inv)     |
  | - inventory        |                     +-----------+------------+
  +--------------------+                                 ^
                                                         | saklar / verir
                                                         | (ArrayDeque)
                                             +-----------+------------+
                                             |      SaveManager       |
                                             |      (Caretaker)       |
                                             +------------------------+
```

---

## 4. Java 25 ile Modern Uygulama

Java 25'in **`record`** yapısı, Memento deseni için adeta biçilmiş kaftandır! `GameStateSnapshot` bir `record` olarak tanımlandığında tüm alanlar otomatik olarak `private final` olur. Compact constructor içinde yaptığımız `inventory = List.copyOf(inventory);` savunmacı kopyası ise, karakterin envanteri sonradan değişse bile eski kaydın **asla bozulmamasını** garanti eder.

### Immutable Memento (`GameStateSnapshot`)

```java
package com.jdp.behavioral.memento;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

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
```

### Originator (`GameCharacter`)

```java
package com.jdp.behavioral.memento;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

    public void restore(GameStateSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "Geri yüklenecek kayıt null olamaz");
        this.level = snapshot.level();
        this.health = snapshot.health();
        this.location = snapshot.location();
        this.inventory.clear();
        this.inventory.addAll(snapshot.inventory());
    }

    public String name() { return name; }
    public int level() { return level; }
    public int health() { return health; }
    public String location() { return location; }
    public List<String> inventory() { return List.copyOf(inventory); }
}
```

### Caretaker (`SaveManager`)

```java
package com.jdp.behavioral.memento;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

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
```

---

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Özellik | Klasik Java | Modern Java 25 |
|---|---|---|
| **Memento sınıfı** | Tüm alanlar `private final`, constructor + getter'lar + `equals`/`hashCode` (60+ satır) | Tek bir `record` + compact constructor (~20 satır) |
| **Derin / Savunmacı kopya** | `Collections.unmodifiableList(new ArrayList<>(inv))` | `List.copyOf(inventory)` (hem kopyalar hem değiştirilemez yapar) |
| **Boş geçmiş kontrolü** | `null` dönüşü ve `NullPointerException` riski | `Optional.ofNullable(history.poll())` ile güvenli API |
| **Command vs. Memento** | Command "işlemin tersini" yapar (delta); Memento "tüm anlık fotoğrafı" saklar | İkisini birlikte kullanmak (Command + Memento) profesyonel editörlerin sırrıdır |

---

## 6. Gerçek Hayattan & JDK Örnekleri

- **Veritabanı `SAVEPOINT` ve `ROLLBACK TO SAVEPOINT`:** Bir transaction içinde belirli bir noktayı işaretleyip hata durumunda tam o ana dönmek saf bir Memento uygulamasıdır.
- **Git Commit'leri / Docker Snapshot'ları:** Her commit veya katman, dosya sisteminin belirli bir andaki değişmez fotoğrafıdır.
- **Java Serialization (`Serializable`) & `java.util.Date` / `Instant` anlık kopyaları:** Nesne durumunu dondurup sonradan geri canlandırma mekanizmaları.
- **Tasarım Araçları (Photoshop / Figma History):** Katman ve tuval durumlarının belirli aralıklarla snapshot'ını alarak hızlı geri dönüş sağlar.

---

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

**Ne Zaman Kullanmalı?**
- Nesnenin durumunu belirli kontrol noktalarında (checkpoint, taslak kaydetme, geri alma) tamamen geri yüklemek istiyorsanız.
- İşlemin matematiksel tersini (`undo`) yazmak çok zorsa (örneğin bir görsel filtre uygulandıktan sonra pikselleri geri hesaplamak yerine eski fotoğrafı geri yüklemek çok daha kolaydır).

**Ne Zaman Uzak Durmalı?**
- Nesne yüzlerce megabaytlık dev veri tutuyorsa her küçük değişiklikte tam snapshot almak belleği hızla tüketir. Bu durumda **Command** (sadece farkı/delta'yı saklamak) veya belirli bir maksimum geçmiş boyutu (örneğin son 20 kayıt) kullanın.
- Çok sık değişen ve geri alınmasına gerek olmayan geçici durumlarda gereksiz bellek yükü oluşturur.

---

## 8. Mini Meydan Okuma

1. `SaveManager` sınıfına en fazla `maxCheckpoints` (örneğin 5) kayıt tutma sınırı ekleyin; 6. kayıt geldiğinde en eski kayıt (`removeLast()`) otomatik olarak silinsin.
2. İsimle belirli bir kontrol noktasına geri dönmeyi sağlayan `loadByName(String checkpointName)` metodunu yazın.
3. **Command vs. Memento Karşılaştırması:** Bölüm 14'teki metin editörünü bu kez `Command` yerine `Memento` (`TextSnapshot(String content)`) ile yazsaydınız, 10 MB'lık bir dosyada 1000 harf yazarken bellek tüketimi nasıl değişirdi? Tartışın!
