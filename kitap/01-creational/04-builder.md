# Bölüm 04: Builder (İnşaatçı)

> **Kategori:** Yaratımsal (Creational) | **Zorluk:** Kolay–Orta | **Kod:** `src/main/java/com/jdp/creational/builder/`

---

## 1. Günlük Hayattan Hikaye

Üçüncü nesil bir kahvecidesiniz. Baristaya sipariş veriyorsunuz:
*"Büyük boy, yulaf sütlü, 2 ekstra shot, buzlu, karamel ve vanilya şuruplu bir Latte alabilir miyim? Üzerine de 'Az buzlu olsun' notu düşelim."*

Bir sonraki müşteri ise sadece *"Orta boy Americano"* diyor.

Barista size asla şöyle bir form dayatmaz:
`new Kahve("Latte", "LARGE", "OAT", 2, true, false, List.of("Karamel", "Vanilya"), "Az buzlu")`
Hele hele sade Americano isteyen müşteriye `new Kahve("Americano", "MEDIUM", "NONE", 0, false, false, null, null)` dedirtmez!

Barista adım adım sadece **değiştirmek istediğiniz seçenekleri** alır, geri kalanı makul varsayılanlarla tamamlar ve en sonunda bardağı (değişmez, hazır ürünü) elinize verir. İşte **Builder Pattern** budur!

---

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

Çok sayıda opsiyonel alanı olan bir nesneyi klasik yollarla üretmeye kalktığınızda iki klasik kabusla karşılaşırsınız:

1. **Teleskopik Yapıcılar (Telescoping Constructor Anti-Pattern):**
   ```java
   new CoffeeOrder("Latte", CoffeeSize.LARGE, MilkType.OAT, 2, true, false, List.of("Karamel"), "Az buz");
   ```
   `true, false` ne demekti? Hangisi buzlu, hangisi kafeinsizdi? Parametre sırası karıştığında derleyici sizi uyarmaz, müşteriye buzlu yerine kafeinsiz kahve gider!

2. **JavaBeans (`set...`) Tuzağı:**
   Boş constructor ile nesneyi oluşturup sonra `order.setSize(...)`, `order.setMilk(...)` çağırmak:
   - Nesne **yarı-oluşturulmuş (inconsistent)** bir halde dolaşabilir.
   - Nesne **değişmez (immutable)** olamaz; çok iş parçacıklı (multi-threaded) ortamda tehlikelidir.

---

## 3. Çözüm ve Mimari Bakış

Builder, nesnenin karmaşık kurulum aşamalarını okunaklı, zincirlenebilir (fluent) metotlara böler ve `.build()` çağrıldığında **tamamen doğrulanmış ve değişmez (immutable)** bir nesne teslim eder:

```text
  İstemci
     │
     ├─► CoffeeOrder.builder("Latte")     [Zorunlu alanlar burada!]
     ├─►   .size(CoffeeSize.LARGE)        [Opsiyonel]
     ├─►   .milk(MilkType.OAT)            [Opsiyonel]
     ├─►   .extraShots(2)                 [Opsiyonel]
     ├─►   .iced(true)                    [Opsiyonel]
     ├─►   .addSyrup("Karamel")           [Opsiyonel]
     └─►   .build()
              │
              ▼
   ┌──────────────────────────────────────────┐
   │  CoffeeOrder (Immutable Java 25 record)  │
   │  • Compact Constructor doğrulaması       │
   │  • List.copyOf(syrups) savunmacı kopya   │
   │  • Thread-safe & değiştirilemez          │
   └──────────────────────────────────────────┘
```

---

## 4. Java 25 ile Modern Uygulama

Java 25'te Builder pattern'ın en şık hali, **`record` + Compact Constructor + Fluent Builder** birleşimidir (`CoffeeOrder.java`):

```java
package com.jdp.creational.builder;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public record CoffeeOrder(
        String drinkName,
        CoffeeSize size,
        MilkType milk,
        int extraShots,
        boolean iced,
        boolean decaf,
        List<String> syrups,
        String customerNote
) {
    public CoffeeOrder {
        if (drinkName == null || drinkName.isBlank()) {
            throw new IllegalArgumentException("İçecek adı boş olamaz");
        }
        Objects.requireNonNull(size, "Boyut seçilmelidir");
        Objects.requireNonNull(milk, "Süt tipi null olamaz");
        if (extraShots < 0 || extraShots > 4) {
            throw new IllegalArgumentException("Ekstra shot 0 ile 4 arasında olmalıdır");
        }
        syrups = syrups == null ? List.of() : List.copyOf(syrups);
        customerNote = customerNote == null ? "" : customerNote.trim();
    }

    public static Builder builder(String drinkName) {
        return new Builder(drinkName);
    }

    public double calculatePriceTry() {
        double base = switch (size) {
            case SMALL -> 95.0;
            case MEDIUM -> 115.0;
            case LARGE -> 135.0;
        };
        double milkExtra = (milk == MilkType.OAT || milk == MilkType.ALMOND) ? 20.0 : 0.0;
        double shotExtra = extraShots * 25.0;
        double syrupExtra = syrups.size() * 15.0;
        return base + milkExtra + shotExtra + syrupExtra;
    }

    public static final class Builder {
        private final String drinkName;
        private CoffeeSize size = CoffeeSize.MEDIUM;
        private MilkType milk = MilkType.WHOLE;
        private int extraShots = 0;
        private boolean iced = false;
        private boolean decaf = false;
        private final List<String> syrups = new ArrayList<>();
        private String customerNote = "";

        private Builder(String drinkName) {
            if (drinkName == null || drinkName.isBlank()) {
                throw new IllegalArgumentException("İçecek adı boş olamaz");
            }
            this.drinkName = drinkName;
        }

        public Builder size(CoffeeSize size) {
            this.size = Objects.requireNonNull(size, "Boyut null olamaz");
            return this;
        }

        public Builder milk(MilkType milk) {
            this.milk = Objects.requireNonNull(milk, "Süt tipi null olamaz");
            return this;
        }

        public Builder extraShots(int extraShots) {
            this.extraShots = extraShots;
            return this;
        }

        public Builder iced(boolean iced) {
            this.iced = iced;
            return this;
        }

        public Builder decaf(boolean decaf) {
            this.decaf = decaf;
            return this;
        }

        public Builder addSyrup(String syrup) {
            if (syrup != null && !syrup.isBlank()) {
                this.syrups.add(syrup.trim());
            }
            return this;
        }

        public Builder customerNote(String customerNote) {
            this.customerNote = customerNote;
            return this;
        }

        public CoffeeOrder build() {
            return new CoffeeOrder(
                    drinkName, size, milk, extraShots, iced, decaf, syrups, customerNote
            );
        }
    }
}
```

Kullanımı şiir gibi okunur:
```java
CoffeeOrder order = CoffeeOrder.builder("Latte")
        .size(CoffeeSize.LARGE)
        .milk(MilkType.OAT)
        .extraShots(2)
        .iced(true)
        .addSyrup("Karamel")
        .addSyrup("Vanilya")
        .customerNote("Az buzlu olsun")
        .build();
```

---

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Boyut | Eskiden (Klasik Java) | Modern Java 25 |
|---|---|---|
| **Ürün Sınıfı** | 8 `private final` alan + 8 getter + `equals` + `hashCode` + `toString` (~140 satır). | `record CoffeeOrder(...)` ile ürünün kendisi **değişmez**, tüm standart metotlar otomatik! |
| **Doğrulama Yeri** | Hem `Builder.build()` hem constructor içinde tekrarlanırdı. | `record` **compact constructor** tek doğrulama merkezi olur; nesne nasıl yaratılırsa yaratılsın kurallar asla delinemez. |
| **Savunmacı Kopya** | `Collections.unmodifiableList(new ArrayList<>(list))` | `List.copyOf(syrups)` — zaten değişmezse kopya bile yapmadan sıfır maliyetle döner. |
| **Esnek Yapıcılar (JEP 513)** | Kalıtım kullanan klasik sınıflarda `super(...)` öncesi doğrulama yapılamazdı. | Java 25 **Flexible Constructor Bodies** ile artık `super(...)` çağrısından *önce* alan doğrulama ve ön hazırlık yapılabilir! |

---

## 6. Gerçek Hayattan & JDK Örnekleri

- **`java.net.http.HttpRequest.newBuilder()`**: Modern Java HTTP istemcisinde URL, header, timeout ve metod tanımlamak için akıcı Builder.
- **`java.lang.StringBuilder`**: Karakter dizilerini adım adım inşa eder.
- **`java.util.stream.Stream.builder()`**: Elemanları tek tek ekleyip sonunda `Stream` üretir.
- **`java.util.Locale.Builder`**: Dil, bölge ve alfabe bileşenlerinden `Locale` inşa eder.
- **Lombok `@Builder` / Spring `ResponseEntity.ok().header(...).body(...)`**: Kurumsal Java projelerinin vazgeçilmezleri.

---

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

### Ne Zaman Kullanmalı?
- Bir sınıfın **4 veya daha fazla** parametresi varsa ve bunların çoğu opsiyonelse.
- Aynı türde birden fazla parametre (`boolean, boolean` veya `String, String, String`) birbirine karışma riski taşıyorsa.
- Değişmez (immutable) ve her zaman geçerli (valid) nesneler üretmek istiyorsanız.

### Ne Zaman Uzak Durmalı?
- Yalnızca 2–3 zorunlu alanı olan basit bir `record` için (örneğin `record Point(int x, int y)`). Doğrudan `new Point(3, 5)` çok daha sadedir.

---

## 8. Mini Meydan Okuma

`CoffeeOrder` içinde bir **iş kuralı** ekleyin:
1. Kafeinsiz (`decaf == true`) bir içeceğe `extraShots > 0` eklenemez! Bu çelişkili kombinasyonda `IllegalArgumentException("Kafeinsiz içeceğe ekstra espresso shot eklenemez")` fırlatın.
2. Kuralı `Builder.build()` yerine **compact constructor** içine koyun ki doğrudan `new CoffeeOrder(...)` çağrılsa bile kural çalışsın.
3. `BuilderTest.java` içine bu kuralı doğrulayan bir test ekleyin.
