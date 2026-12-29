# Bölüm 17: Mediator (Arabulucu)

> **Kategori:** Davranışsal (Behavioral) | **Zorluk:** Orta | **Kod:** `src/main/java/com/jdp/behavioral/mediator/`

---

## 1. Günlük Hayattan Hikaye

İstanbul Havalimanı'nın en yoğun saatindesiniz. Gökyüzünde iniş bekleyen 15 uçak, yerde kalkış sırası bekleyen 10 uçak var. Şimdi korkunç bir senaryo hayal edin: **Kontrol Kulesi yok!**

`TK101` uçağı iniş yapmak için `PC202`, `AJ303`, `LH404` ve diğer 22 uçağın hepsine tek tek telsizden soruyor: *"Arkadaşlar pist boş mu? İniyorum, kimse çıkmasın!"* Aynı anda `PC202` de diğer 24 uçağa mesaj atıyor. 25 uçak birbirleriyle doğrudan konuşmaya kalkarsa ortaya **300 ayrı iletişim hattı** ve tam bir kaos çıkar!

Gerçek hayatta nasıl çözülür? Hiçbir uçak diğer uçakla doğrudan anlaşmaz. **Her uçak yalnızca Hava Trafik Kontrol Kulesi ile konuşur.** Pistin boş olup olmadığını, kimin sırada beklediğini ve kime iniş izni verileceğini tek bir merkez (Kule) yönetir. İşte yazılım mimarisindeki **Mediator (Arabulucu)** deseni tam olarak bu Kontrol Kulesi'dir.

---

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

`N` tane nesnenin birbiriyle doğrudan haberleştiği bir tasarımda bağlantı sayısı `N × (N - 1) / 2` hızıyla büyür (spagetti ağı):

```java
// Kötü Tasarım: Her uçak diğer tüm uçakları tanımak zorunda!
class Aircraft {
    private List<Aircraft> allOtherAircraft;

    void land() {
        for (Aircraft other : allOtherAircraft) {
            if (other.isOnRunway()) {
                // Peki aynı anda iki uçak birden inişe geçerse?
                return;
            }
        }
        // Tüm diğer uçaklara tek tek haber ver...
    }
}
```

Bu yaklaşımın bedeli ağırdır:
- **Yüksek bağımlılık (High Coupling):** Bir uçağı tek başına test etmek için bile diğer tüm uçakları oluşturmanız gerekir.
- **Kural değişikliği kabusu:** "Acil durum uçaklarına iniş önceliği ver" dediğinizde bu kuralı her uçak sınıfına ayrı ayrı işlemeniz gerekir.
- **Yeniden kullanılamazlık:** `Aircraft` sınıfı diğer uçaklara göbekten bağlı olduğu için başka bir senaryoda tek başına kullanılamaz.

---

## 3. Çözüm ve Mimari Bakış

Mediator deseni, nesneler arasındaki **çoktan-çoka (many-to-many)** kaotik ağı, **yıldız topolojisine (one-to-many)** çevirir. Nesneler (`Aircraft` — Colleague) birbirlerinin referansını tutmaz; sadece `ControlTower` (Mediator) arayüzünü tanır.

```text
   Kaos (Mediator Yok)                 Düzen (Mediator Var)
   -------------------                 --------------------
    TK101 <-------> PC202                  TK101         PC202
      ^  \         /  ^                      \             /
      |   \       /   |                       \           /
      |    \     /    |                        v         v
      |     \   /     |                +-------------------------+
      v      \ /      v                |  IstanbulControlTower   |
    AJ303 <-------> LH404              |       (Mediator)        |
                                       +-------------------------+
                                              ^           ^
                                             /             \
                                          AJ303           LH404
```

---

## 4. Java 25 ile Modern Uygulama

Uygulamamızda `ControlTower` arayüzü koordinasyon sözleşmesini tanımlar. `IstanbulControlTower` pistin kimde olduğunu (`runwayOccupant`) ve iniş kuyruğunu (`ArrayDeque<Aircraft>`) yönetir. Bir uçak `clearRunway()` dediğinde kule otomatik olarak sıradaki uçağa iniş izni verir!

### Arabulucu Arayüzü (`ControlTower`)

```java
package com.jdp.behavioral.mediator;

public interface ControlTower {

    void register(Aircraft aircraft);

    boolean requestLanding(Aircraft aircraft);

    boolean requestTakeoff(Aircraft aircraft);

    void notifyRunwayCleared(Aircraft aircraft);

    void broadcast(Aircraft sender, String message);
}
```

### İletişim Kuran Nesne (`Aircraft` — Colleague)

```java
package com.jdp.behavioral.mediator;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Aircraft {

    public enum Status {
        AIRBORNE,
        WAITING_TO_LAND,
        ON_RUNWAY,
        LANDED
    }

    private final String callSign;
    private final ControlTower tower;
    private final List<String> radioLog = new ArrayList<>();
    private Status status;

    public Aircraft(String callSign, ControlTower tower, Status initialStatus) {
        this.callSign = Objects.requireNonNull(callSign, "Çağrı kodu boş olamaz");
        this.tower = Objects.requireNonNull(tower, "Kontrol kulesi boş olamaz");
        this.status = Objects.requireNonNull(initialStatus, "Başlangıç durumu boş olamaz");
        this.tower.register(this);
    }

    public String callSign() {
        return callSign;
    }

    public Status status() {
        return status;
    }

    void updateStatus(Status newStatus) {
        this.status = newStatus;
    }

    public boolean requestLanding() {
        return tower.requestLanding(this);
    }

    public boolean requestTakeoff() {
        return tower.requestTakeoff(this);
    }

    public void clearRunway() {
        tower.notifyRunwayCleared(this);
    }

    public void sendRadioMessage(String message) {
        tower.broadcast(this, message);
    }

    public void receive(String message) {
        radioLog.add(message);
    }

    public List<String> radioLog() {
        return List.copyOf(radioLog);
    }
}
```

### Somut Arabulucu (`IstanbulControlTower`)

```java
package com.jdp.behavioral.mediator;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

public final class IstanbulControlTower implements ControlTower {

    private final List<Aircraft> registeredAircraft = new ArrayList<>();
    private final Deque<Aircraft> landingQueue = new ArrayDeque<>();
    private Aircraft runwayOccupant;

    @Override
    public void register(Aircraft aircraft) {
        Objects.requireNonNull(aircraft);
        if (!registeredAircraft.contains(aircraft)) {
            registeredAircraft.add(aircraft);
            aircraft.receive("[KULE] %s frekansa hoş geldiniz.".formatted(aircraft.callSign()));
        }
    }

    @Override
    public boolean requestLanding(Aircraft aircraft) {
        if (runwayOccupant == null) {
            grantLanding(aircraft);
            return true;
        }
        if (!landingQueue.contains(aircraft)) {
            landingQueue.addLast(aircraft);
        }
        aircraft.updateStatus(Aircraft.Status.WAITING_TO_LAND);
        aircraft.receive("[KULE] Pist dolu (%s kullanıyor). İniş sırasına alındınız (Sıra: %d)."
                .formatted(runwayOccupant.callSign(), landingQueue.size()));
        return false;
    }

    @Override
    public boolean requestTakeoff(Aircraft aircraft) {
        if (runwayOccupant == null) {
            runwayOccupant = aircraft;
            aircraft.updateStatus(Aircraft.Status.ON_RUNWAY);
            aircraft.receive("[KULE] Kalkış izni verildi, pist sizin.");
            return true;
        }
        aircraft.receive("[KULE] Kalkış beklemeye alındı, pist şu an %s tarafından kullanılıyor."
                .formatted(runwayOccupant.callSign()));
        return false;
    }

    @Override
    public void notifyRunwayCleared(Aircraft aircraft) {
        if (!Objects.equals(runwayOccupant, aircraft)) {
            return;
        }
        boolean wasLanding = aircraft.status() == Aircraft.Status.ON_RUNWAY;
        runwayOccupant = null;
        if (wasLanding) {
            aircraft.receive("[KULE] Pistten ayrıldığınız teyit edildi, teşekkürler.");
        }

        Aircraft nextInLine = landingQueue.pollFirst();
        if (nextInLine != null) {
            grantLanding(nextInLine);
        }
    }

    @Override
    public void broadcast(Aircraft sender, String message) {
        String formatted = "[%s] %s".formatted(sender.callSign(), message);
        for (Aircraft target : registeredAircraft) {
            if (!target.equals(sender)) {
                target.receive(formatted);
            }
        }
    }

    public Aircraft runwayOccupant() {
        return runwayOccupant;
    }

    public int waitingCount() {
        return landingQueue.size();
    }

    private void grantLanding(Aircraft aircraft) {
        runwayOccupant = aircraft;
        aircraft.updateStatus(Aircraft.Status.ON_RUNWAY);
        aircraft.receive("[KULE] İniş izni verildi, pist müsait.");
    }
}
```

---

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Özellik | Klasik Java | Modern Java 25 |
|---|---|---|
| **Kuyruk yönetimi** | `LinkedList` veya senkronize `Vector` | Hafif ve hızlı `ArrayDeque` |
| **Olay / Mesaj modelleri** | `String` veya gevşek `Object` parametreleri | Tip-güvenli `sealed interface TowerEvent` + `record` mesajları ile genişletilebilir |
| **Okunabilir log döndürme** | `Collections.unmodifiableList(radioLog)` (canlı görünüm sızıntısı) | `List.copyOf(radioLog)` (gerçek immutable kopya) |
| **Modern eşzamanlılık** | Ağır `synchronized` blokları | Çoklu uçak simülasyonunda Virtual Threads + `ReentrantLock` / `ConcurrentLinkedQueue` |

---

## 6. Gerçek Hayattan & JDK Örnekleri

- **`java.util.Timer` ve `ScheduledExecutorService`:** Görevlerin (Task) birbirinin zamanlamasını bilmesine gerek yoktur; merkezi zamanlayıcı hepsini koordine eder.
- **Spring `ApplicationEventPublisher` / MediatR / Axon:** Modüller birbirini doğrudan çağırmak yerine olay veya komutları merkezi bir veri yoluna (Event Bus / Mediator) bırakır.
- **UI Form Diyalogları (JavaFX / Swing / React):** Bir formda "Kurumsal Fatura" kutucuğu işaretlendiğinde "Vergi No" alanının açılması, "TCKN" alanının gizlenmesi ve "Kaydet" butonunun güncellenmesi bileşenler arasında doğrudan değil, tek bir Form Mediator/Controller üzerinden yönetilir.
- **Mesaj Kuyrukları (Kafka, RabbitMQ):** Mikroservisler arasındaki en büyük ölçekli Mediator örnekleridir.

---

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

**Ne Zaman Kullanmalı?**
- Çok sayıda nesne birbirleriyle karmaşık ve çift yönlü kurallar üzerinden haberleşiyorsa.
- Bir bileşeni diğerlerinden bağımsız olarak yeniden kullanmak ve test etmek istiyorsanız.
- Koordinasyon kuralları sık sık değişiyorsa ve hepsini tek bir merkezde görmek istiyorsanız.

**Ne Zaman Uzak Durmalı?**
- **God Object (Tanrı Nesne) tuzağına dikkat!** Zamanla bütün iş mantığını Mediator sınıfının içine doldurursanız, bu kez spagetti bağımlılıklar yerine 3.000 satırlık dev bir canavar sınıfınız olur.
- Sadece 2-3 nesne basit bir tek yönlü haberleşme yapıyorsa araya Mediator koymak gereksiz dolaylama (indirection) yaratır.

---

## 8. Mini Meydan Okuma

1. `IstanbulControlTower` sınıfına **Acil İniş (`requestEmergencyLanding(Aircraft)`)** desteği ekleyin: Acil durum bildiren uçak kuyruğun sonuna değil **en başına (`addFirst`)** geçsin ve tüm diğer uçaklara telsiz uyarısı yayınlansın.
2. Tek pist yerine **2 pistli** (`Pist-1`, `Pist-2`) bir kule tasarlayın; boş pist hangisiyse uçağı oraya yönlendirsin.
3. Aynı deseni kullanarak bu kez bir **Sohbet Odası (`ChatRoom`)** ve `User` sınıfları yazın; özel mesaj (`sendDirectMessage`) ve genel mesaj (`broadcast`) desteği ekleyin.
