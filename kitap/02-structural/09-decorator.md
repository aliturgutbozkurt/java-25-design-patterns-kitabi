# Bölüm 09: Decorator (Süsleyici / Katmanlama)

> **Kategori:** Yapısal (Structural) | **Zorluk:** Başlangıç–Orta | **Kod:** `src/main/java/com/jdp/structural/decorator/`

## 1. Günlük Hayattan Hikaye

Sabah işe gitmeden favori kahvecine uğruyorsun. Baristaya:
- "Bir **Espresso** alabilir miyim?" (70 TL)
- "İçine **yulaf sütü** ekleyelim." (+20 TL)
- "Bir de **karamel şurubu** olsun." (+15 TL)
- "Bugün çok uykuluyum, **ekstra shot** da atalım!" (+25 TL)

Barista senin için menüde `YulafSutluKaramelliEkstraShotliEspresso` diye özel bir ürün aramaz. Sade bir Espresso'yu alır, üzerine katman katman malzemeleri ekler. Her katman hem içeceğin açıklamasını hem de fiyatını günceller.

Kışın giyinmek de aynıdır: tişörtün üstüne kazak, onun üstüne mont, onun üstüne yağmurluk giyersin. Hava ısınınca istediğin katmanı çıkarırsın. İşte **Decorator Pattern**, bir nesneye çalışma zamanında (runtime) katman katman yeni davranışlar eklemeni sağlar.

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

Kahve çeşitlerini kalıtımla modellemeye kalksaydık:
- `EspressoWithMilk`
- `EspressoWithCaramel`
- `EspressoWithMilkAndCaramel`
- `EspressoWithMilkAndCaramelAndExtraShot`
- `EspressoWithDoubleExtraShotAndMilk`...

Sadece 4 farklı malzeme ile olası kombinasyon sayısı katlanarak büyür! Üstelik müşteri **iki kez ekstra shot** isterse bunu kalıtımla ifade etmek bile neredeyse imkansızdır.

Aynı sorun metin işleme boru hatlarında (pipeline) da vardır: Bir log mesajını bazen sadece `trim` etmek, bazen `trim + kart numarası maskeleme + küçük harf + önek ekleme` yapmak istersin. Her kombinasyon için ayrı sınıf yazmak akıl işi değildir.

## 3. Çözüm ve Mimari Bakış

Decorator, saracağı nesneyle **aynı arayüzü** uygular ve içinde o arayüz tipinde bir referans (`delegate`) tutar. Böylece bir dekoratörü başka bir dekoratörün içine — matruşka bebekleri gibi — istediğin kadar sarabilirsin!

```text
                       +--------------------------+
                       |      <<interface>>       |
                       |          Coffee          |
                       |--------------------------|
                       | + description(): String  |
                       | + price(): BigDecimal    |
                       +--------------------------+
                              ^            ^
                              |            |
            +-----------------+            +----------------------+
            |                                                     |
   +-----------------+                               +-------------------------+
   |    <<record>>   |                               |      Dekoratörler       |
   |    Espresso     |                               |  (Milk / Caramel /      |
   |  (Temel Nesne)  |                               |   ExtraShotDecorator)   |
   +-----------------+                               |-------------------------|
                                                     | - delegate: Coffee -----+--> (Bir iç Coffee)
                                                     +-------------------------+

   Çalışma Zamanı Sarmalaması (Matruşka):
   ExtraShotDecorator( CaramelDecorator( MilkDecorator( Espresso ) ) )
```

## 4. Java 25 ile Modern Uygulama

Bu bölümde Decorator'ın **iki yüzünü** birden görüyoruz:
1. **Klasik (Record tabanlı) Nesne Decorator'ı** — Kahve siparişi
2. **Fonksiyonel (Lambda Kompozisyonlu) Decorator** — Metin işleme boru hattı

### A) Record ile Tertemiz Klasik Decorator

```java
package com.jdp.structural.decorator;

import java.math.BigDecimal;

public interface Coffee {
    String description();
    BigDecimal price();
}
```

```java
package com.jdp.structural.decorator;

import java.math.BigDecimal;

public record Espresso() implements Coffee {
    @Override
    public String description() { return "Espresso"; }

    @Override
    public BigDecimal price() { return new BigDecimal("70.00"); }
}
```

Her bir dekoratör bir `record` — ne fazladan abstract decorator sınıfına gerek var, ne de constructor kalıbına:

```java
package com.jdp.structural.decorator;

import java.math.BigDecimal;
import java.util.Objects;

public record MilkDecorator(Coffee delegate) implements Coffee {
    public MilkDecorator {
        Objects.requireNonNull(delegate, "delegate boş olamaz");
    }

    @Override
    public String description() { return delegate.description() + " + Yulaf Sütü"; }

    @Override
    public BigDecimal price() { return delegate.price().add(new BigDecimal("20.00")); }
}
```

`CaramelDecorator` (+15.00 TL) ve `ExtraShotDecorator` (+25.00 TL) de aynı yalınlıkta. Kullanımı:

```java
Coffee order = new ExtraShotDecorator(
        new CaramelDecorator(
                new MilkDecorator(new Espresso())
        )
);
// Açıklama: "Espresso + Yulaf Sütü + Karamel Şurubu + Ekstra Shot"
// Fiyat:    130.00
```

### B) Fonksiyonel Arayüz ve Lambda ile Decorator

Eğer süslenecek davranış tek metodlu bir dönüşümse, ayrı dekoratör sınıfları yazmaya bile gerek kalmaz!

```java
package com.jdp.structural.decorator;

import java.util.Locale;
import java.util.Objects;
import java.util.function.UnaryOperator;

@FunctionalInterface
public interface TextProcessor extends UnaryOperator<String> {

    default TextProcessor with(TextProcessor next) {
        Objects.requireNonNull(next, "next boş olamaz");
        return text -> next.apply(this.apply(text));
    }

    static TextProcessor identity() { return text -> text; }
    static TextProcessor trim() { return String::trim; }
    static TextProcessor lowercase() { return text -> text.toLowerCase(Locale.ROOT); }
    static TextProcessor maskDigits() {
        return text -> text.replaceAll("\\d{4}-\\d{4}-\\d{4}-(\\d{4})", "****-****-****-$1");
    }
    static TextProcessor prefix(String tag) { return text -> "[" + tag + "] " + text; }
}
```

Ve okunması şiir gibi olan akıcı kullanım:

```java
TextProcessor pipeline = TextProcessor.trim()
        .with(TextProcessor.maskDigits())
        .with(TextProcessor.lowercase())
        .with(TextProcessor.prefix("AUDIT"));

String clean = pipeline.apply("   Kart: 4543-1234-5678-9012 Odeme OK   ");
// "[AUDIT] kart: ****-****-****-9012 odeme ok"
```

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Özellik | Klasik Java | Modern Java 25 |
|---|---|---|
| Soyut üst dekoratör | `abstract class CoffeeDecorator implements Coffee` zorunlu görülürdü | `record MilkDecorator(Coffee delegate)` ile ara soyut sınıfa gerek kalmadan sıfır kalıp kod |
| Tek metodlu süsleme | 5 farklı işlem için 5 ayrı dosya | `@FunctionalInterface` + `UnaryOperator` + `with(...)` ile tek dosyada sınırsız kombinasyon |
| Okunabilirlik | `new A(new B(new C(new D())))` iç içe parantez yığını | Fonksiyonel zincirde soldan sağa doğal okuma: `trim().with(maskDigits()).with(prefix("AUDIT"))` |

## 6. Gerçek Hayattan & JDK Örnekleri

- **`java.io` Akışları (En Meşhur Örnek!):**
  ```java
  new BufferedReader(new InputStreamReader(new FileInputStream("veri.txt")));
  ```
  Her katman bir öncekinin üzerine yeni bir yetenek (tamponlama, karakter kodlama, sıkıştırma `GZIPInputStream`) ekler.
- **`Collections.unmodifiableList(list)` / `Collections.synchronizedList(list)`:** Mevcut listeyi sarıp salt okunur veya thread-safe hale getirir.
- **HTTP Middleware / Servlet Filter Zincirleri:** Gelen isteği önce loglar, sonra JWT doğrular, sonra rate-limit uygular, en son controller'a ulaştırır.

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

**Ne Zaman Kullanmalı?**
- Bir nesneye dinamik olarak, farklı sıralarda veya tekrar tekrar yeni sorumluluklar eklemek istediğinde.
- Alt sınıf oluşturarak kombinasyon patlaması yaşamak istemediğinde (Open/Closed Principle).

**Ne Zaman Uzak Durmalı?**
- Katman sayısı çok artıp hata ayıklamayı (debugging) zorlaştırıyorsa (10 katlı matruşka stack trace'i okumak zordur).
- Katmanların çalışma sırası gizli ve kırılgan bağımlılıklar doğuruyorsa (ör. sıkıştırma ile şifrelemenin sırası kritiktir; bu durumda açık bir pipeline veya Facade tercih edilmelidir).

## 8. Mini Meydan Okuma

1. `Coffee` için yeni bir `DiscountDecorator(Coffee delegate, BigDecimal discountPercent)` record'u yaz.
2. `TextProcessor` içine Türkçe karakterleri ASCII'ye çeviren (ör. `ş -> s`, `ğ -> g`, `ı -> i`) `static TextProcessor slugify()` dekoratörü ekle ve mevcut zincire dahil edip test et!
