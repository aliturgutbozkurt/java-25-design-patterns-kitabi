# Bölüm 02: Factory Method (Fabrika Metodu)

> **Kategori:** Yaratımsal (Creational) | **Zorluk:** Kolay–Orta | **Kod:** `src/main/java/com/jdp/creational/factorymethod/`

---

## 1. Günlük Hayattan Hikaye

İstanbul'dan bir paket göndermek için kargo şubesine girdiniz. Gişedeki görevliye paketi verdiniz.
Sizin derdiniz şu: *"Bu paket sağ salim adrese ulaşsın ve faturasını alayım."*

Paketin hangi araçla gideceği — şehir içi hızlı **motorlu kurye** mi, Ankara'ya giden **kamyon** mu, yoksa yurt dışına uçacak **kargo uçağı** mı — sizi hiç ilgilendirmez. Siz şubeye "Gönderi başlat (`dispatch`)" dersiniz; şube kendi uzmanlığına göre doğru taşıma aracını (`createShipment`) üretir ve yola çıkarır.

İşte **Factory Method** tam olarak budur: Üst sınıf iş akışını yönetir, ancak **hangi somut nesnenin yaratılacağına alt sınıflar (veya fabrika metodu) karar verir**.

---

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

Eğer lojistik kodunuzun her yerine doğrudan `new RoadShipment(...)` yazsaydınız:
- Yarın şirket **havayolu kargo** veya **ekspres motorlu kurye** hizmetini eklediğinde, tüm iş kurallarının içine `if (type.equals("AIR")) ... else if (type.equals("COURIER")) ...` blokları yayılırdı.
- Yeni bir taşıma türü eklemek için mevcut, çalışan iş akışını (`dispatch`) sürekli açıp değiştirmek zorunda kalırdınız. Bu da **Open/Closed Principle (OCP)** ihlalidir!

---

## 3. Çözüm ve Mimari Bakış

Nesne üretme işini (`new`) iş mantığından ayırıp soyut bir `createShipment()` metoduna devrediyoruz:

```text
                ┌─────────────────────────────┐
                │  <<abstract>>               │
                │  LogisticsCenter            │
                ├─────────────────────────────┤
                │ + dispatch(code, weight)    │──────► Shipment (sealed)
                │ # createShipment()          │           ▲
                └──────────────┬──────────────┘           │
                               │                          │
        ┌──────────────────────┼──────────────────┐       │
        ▼                      ▼                  ▼       │
┌───────────────┐      ┌───────────────┐  ┌──────────────────┐
│ RoadLogistics │      │ AirLogistics  │  │ CourierLogistics │
├───────────────┤      ├───────────────┤  ├──────────────────┤
│ createShipment│      │ createShipment│  │ createShipment() │
└───────┬───────┘      └───────┬───────┘  └────────┬─────────┘
        │ üretir               │ üretir            │ üretir
        ▼                      ▼                   ▼
  RoadShipment            AirShipment       CourierShipment
   (record)                (record)            (record)
```

`LogisticsCenter.dispatch()` metodu somut sınıfların adını bile bilmez; sadece `Shipment` arayüzüyle konuşur.

---

## 4. Java 25 ile Modern Uygulama

### Ürün Hiyerarşisi: `sealed interface` + `record`

Java 25'te ürün ailesini `sealed interface` ve değişmez `record` sınıflarıyla tanımladığımızda hem sıfır boilerplate elde ederiz hem de derleyiciye tüm alt türleri tanıtmış oluruz:

```java
package com.jdp.creational.factorymethod;

public sealed interface Shipment permits RoadShipment, AirShipment, CourierShipment {
    String deliver(String packageCode);
    double calculateCost(double weightKg);
    String modeName();
}
```

Somut ürünlerden biri (`RoadShipment.java`):

```java
package com.jdp.creational.factorymethod;

public record RoadShipment(String plateNumber) implements Shipment {

    public RoadShipment {
        if (plateNumber == null || plateNumber.isBlank()) {
            throw new IllegalArgumentException("Plaka bilgisi boş olamaz");
        }
    }

    @Override
    public String deliver(String packageCode) {
        return "Paket [%s] %s plakalı kamyon ile karayolundan teslim edildi."
                .formatted(packageCode, plateNumber);
    }

    @Override
    public double calculateCost(double weightKg) {
        return 45.0 + (weightKg * 12.0);
    }

    @Override
    public String modeName() {
        return "KARAYOLU";
    }
}
```

### Klasik GoF Creator (`LogisticsCenter.java`)

İş akışı burada sabit, üretim kararı alt sınıflarda (`RoadLogistics`, `AirLogistics`, `CourierLogistics`):

```java
package com.jdp.creational.factorymethod;

public abstract class LogisticsCenter {

    protected abstract Shipment createShipment();

    public final DeliveryReceipt dispatch(String packageCode, double weightKg) {
        if (packageCode == null || packageCode.isBlank()) {
            throw new IllegalArgumentException("Paket kodu boş olamaz");
        }
        if (weightKg <= 0) {
            throw new IllegalArgumentException("Ağırlık sıfırdan büyük olmalıdır");
        }

        Shipment shipment = createShipment();
        double cost = shipment.calculateCost(weightKg);
        String summary = shipment.deliver(packageCode);
        return new DeliveryReceipt(packageCode, shipment.modeName(), cost, summary);
    }
}
```

### Modern Java 25 Statik Fabrika & Pattern Matching (`ShipmentFactory.java`)

Her zaman alt sınıf hiyerarşisi kurmanız gerekmez. Eğer türler kapalı bir küme ise, Java 25'in **eksiksiz (exhaustive) `switch` ifadesi** ve **Record Pattern Matching** özelliği harikalar yaratır:

```java
package com.jdp.creational.factorymethod;

public final class ShipmentFactory {

    private ShipmentFactory() {
    }

    public static Shipment create(DeliveryType type) {
        return switch (type) {
            case ROAD -> new RoadShipment("34 JDP 25");
            case AIR -> new AirShipment("TK-2025");
            case EXPRESS_COURIER -> new CourierShipment("Hızlı Kurye #1");
        };
    }

    public static String describe(Shipment shipment) {
        return switch (shipment) {
            case RoadShipment(var plate) -> "Karayolu aracı: " + plate;
            case AirShipment(var flight) -> "Kargo uçağı: " + flight;
            case CourierShipment(var name) -> "Motorlu kurye: " + name;
        };
    }
}
```

Dikkat edin: `DeliveryType` enum'ına yeni bir değer (`SEA`) eklerseniz, `switch` ifadesinde `default` olmadığı için **derleyici anında sizi uyarır!** Unutulmuş `if-else` dalı kaynaklı üretim hataları tarihe karışır.

---

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Boyut | Eskiden (Klasik Java) | Modern Java 25 |
|---|---|---|
| **Ürün Sınıfları** | Her ürün için field + constructor + getter + `equals`/`hashCode`/`toString` (~50 satır). | Tek blokta `record` + compact constructor doğrulaması (~15 satır). |
| **Tür Güvenliği** | Açık arayüzler; `switch` içinde `default: throw new IllegalStateException()` yazmak zorundaydık. | `sealed interface` + `switch` expression: Derleme zamanında %100 eksiksizlik garantisi. |
| **Veri Ayrıştırma** | `if (s instanceof RoadShipment) { RoadShipment r = (RoadShipment) s; ... }` | `case RoadShipment(var plate) -> ...` ile tek satırda güvenli ayrıştırma. |

---

## 6. Gerçek Hayattan & JDK Örnekleri

- **`java.util.List.of(...)`, `Set.of(...)`, `Map.of(...)`**: Eleman sayısına göre arka planda farklı optimize edilmiş değişmez koleksiyon sınıfları döndüren statik fabrika metotları.
- **`java.text.NumberFormat.getCurrencyInstance(Locale)`**: Verilen bölgeye göre doğru para birimi biçimlendiricisini üretir.
- **`java.nio.charset.Charset.forName("UTF-8")`**: İstenen karakter setine uygun `Charset` örneğini döner.
- **`java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor()`**: Java 21–25'te sanal iş parçacığı yürütücüsü üreten fabrika metodu.

---

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

### Ne Zaman Kullanmalı?
- Kodunuzun çalışacağı somut nesne türlerini önceden bilmediğiniz veya gelecekte yeni türler ekleneceği durumlarda.
- Bir kütüphane veya framework geliştiriyorsanız ve kullanıcıların kendi ürün türlerini takabilmesini (extensibility) istiyorsanız.
- Nesne oluşturma mantığı doğrulama, önbellekleme veya varsayılan değer atama içeriyorsa.

### Ne Zaman Uzak Durmalı?
- Yalnızca tek bir somut sınıfınız varsa ve değişme ihtimali yoksa (gereksiz soyutlama / over-engineering).
- Basit bir `new` çağrısının yeterli olduğu küçük veri yapılarında.

---

## 8. Mini Meydan Okuma

Sisteme **Denizyolu Kargo (`SeaShipment`)** ekleyin:
1. `Shipment` arayüzünün `permits` listesine `SeaShipment` ekleyin ve `SeaShipment(String vesselName)` record'unu yazın.
2. `DeliveryType` içine `SEA` ekleyin ve Java 25 derleyicisinin `ShipmentFactory` içinde sizi nasıl uyardığını kendi gözünüzle görün!
3. `SeaLogistics` sınıfını oluşturup `FactoryMethodTest.java` içinde test edin.
