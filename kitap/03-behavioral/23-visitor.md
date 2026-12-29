# Bölüm 23: Visitor (Ziyaretçi)

> **Kategori:** Davranışsal (Behavioral) | **Zorluk:** Zor (Klasik) / Kolay (Java 25!) | **Kod:** `src/main/java/com/jdp/behavioral/visitor/`

## 1. Günlük Hayattan Hikaye

Bir belediye müfettişinin (Ziyaretçi / `Visitor`) mahalledeki farklı işletmeleri gezdiğini düşünün:
- **Fırına** girdiğinde hijyen ve gramaj kontrolü yapar.
- **Eczaneye** girdiğinde soğuk zincir dolabını ve reçete kayıtlarını denetler.
- **Elektronikçiye** girdiğinde garanti belgelerini ve TSE etiketlerini kontrol eder.

Ertesi hafta mahalleye bu kez bir **sigorta eksperi** (ikinci bir `Visitor`) gelir. İşletmelerin (Fırın, Eczane, Elektronikçi) kendisi hiç değişmez; ama yeni bir ziyaretçi gelip her birine farklı bir işlem (risk analizi) uygular!

Yazılımda **veri yapısını değiştirmeden** onun üzerine yeni operasyonlar eklemek istediğimizde Visitor desenine başvururuz.

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

Bir e-ticaret sepetinde 3 tür ürün var: **Kitap (`Book`)**, **Elektronik (`Electronics`)** ve **Gıda (`Grocery`)**. Bu ürünler üzerinde:
1. KDV hesaplama (Kitap %0, Elektronik %20, Gıda %1),
2. Kargo ücreti hesaplama (Elektronik ağırlığa göre, Gıda soğuk zincire göre),
3. Fiş satırı yazdırma

işlemlerini yapmamız gerekiyor. Eğer tüm bu işlemleri doğrudan `Book`, `Electronics` ve `Grocery` sınıflarının içine gömersek:
- Veri sınıfları vergi, kargo, fiş, muhasebe, XML dışa aktarım gibi alakasız sorumluluklarla şişer (**Tek Sorumluluk Prensibi ihlali**).
- Yeni bir işlem (ör. "Gümrük Vergisi Hesapla") eklemek için tüm ürün sınıflarını açıp değiştirmek gerekir.

## 3. Çözüm ve Mimari Bakış

Klasik GoF Visitor, Java'da tekli dağıtım (single dispatch) kısıtını aşmak için ünlü **Double-Dispatch** dansını (`item.accept(visitor)` -> `visitor.visit(this)`) kullanmak zorundaydı:

```text
  KLASİK GOF (Double-Dispatch Dansı)               MODERN JAVA 25 (Veri Odaklı Programlama)
  ----------------------------------               -----------------------------------------
  ClassicCartElement                               sealed interface CartItem
   └── accept(ClassicCartVisitor)                   ├── record Book(...)
          │                                         ├── record Electronics(...)
          v  (1. dispatch)                          └── record Grocery(...)
  ClassicBook.accept(v)                                       │
          │                                                   v  (Exhaustive Switch!)
          v  (2. dispatch)                         CartOperations
  ClassicTaxVisitor.visit(ClassicBook)              ├── calculateTax(CartItem)
                                                    ├── calculateShipping(CartItem)
  * Her yeni eleman -> TÜM Visitor'lar kırılır!     └── formatReceiptLine(CartItem)
  * Veri sınıfları accept() ile kirlenir!           * Sıfır accept(), sıfır double-dispatch!
                                                    * Yeni eleman eklenince derleyici uyarır!
```

İşte bu bölümün **ufuk açıcı sürprizi**: Java 25'teki `sealed interface` + `record` + **exhaustive `switch` pattern matching**, 30 yıllık klasik Visitor desenini neredeyse tamamen gereksiz kılarak dil seviyesinde çok daha temiz bir çözüme dönüştürdü!

## 4. Java 25 ile Modern Uygulama

### A) Modern Java 25 Yaklaşımı (Önerilen)

Veri modelimiz tertemizdir — içinde hiçbir `accept(Visitor)` kirliliği yoktur:

```java
package com.jdp.behavioral.visitor;

public sealed interface CartItem
        permits CartItem.Book, CartItem.Electronics, CartItem.Grocery {

    String name();
    double price();

    record Book(String name, double price, String isbn) implements CartItem {}
    record Electronics(String name, double price, double weightKg) implements CartItem {}
    record Grocery(String name, double price, boolean refrigerated) implements CartItem {}
}
```

Operasyonların tamamı `CartOperations` içinde **record pattern destructuring** ve isimsiz desenler (`_`) ile yazılır:

```java
public final class CartOperations {

    public static double calculateTax(CartItem item) {
        return switch (item) {
            case CartItem.Book(_, _, _) -> 0.0;                  // Kitapta KDV %0
            case CartItem.Electronics(_, var price, _) -> round(price * 0.20);
            case CartItem.Grocery(_, var price, _) -> round(price * 0.01);
        };
    }

    public static double calculateShipping(CartItem item) {
        return switch (item) {
            case CartItem.Book(_, _, _) -> 15.0;
            case CartItem.Electronics(_, _, var weightKg) -> round(25.0 + weightKg * 10.0);
            case CartItem.Grocery(_, _, var refrigerated) -> refrigerated ? 40.0 : 20.0;
        };
    }

    public static String formatReceiptLine(CartItem item) {
        return switch (item) {
            case CartItem.Book(var name, var price, var isbn) ->
                    "Kitap: %s [ISBN:%s] - %.2f TL".formatted(name, isbn, price);
            case CartItem.Electronics(var name, var price, var weight) ->
                    "Elektronik: %s (%.1f kg) - %.2f TL".formatted(name, weight, price);
            case CartItem.Grocery(var name, var price, var cold) ->
                    "Gıda: %s (%s) - %.2f TL".formatted(name, cold ? "Soğuk Zincir" : "Standart", price);
        };
    }
}
```

### B) Klasik GoF Double-Dispatch Yaklaşımı (Karşılaştırma İçin)

Klasik yöntemde aynı KDV hesabını yapabilmek için `ClassicCartVisitor`, `ClassicCartElement`, 3 ayrı `accept()` implementasyonu ve `ClassicTaxVisitor` yazmak zorundaydık:

```java
public interface ClassicCartVisitor {
    double visit(ClassicBook book);
    double visit(ClassicElectronics electronics);
    double visit(ClassicGrocery grocery);
}

public record ClassicBook(String name, double price, String isbn) implements ClassicCartElement {
    @Override
    public double accept(ClassicCartVisitor visitor) {
        return visitor.visit(this); // Double-dispatch!
    }
}
```

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Özellik | Klasik GoF Visitor | Modern Java 25 Pattern Matching |
|---|---|---|
| **Kalıp Kod (Boilerplate)** | `Visitor` arayüzü, `Element` arayüzü, her sınıfta `accept(v)` | **Sıfır!** Sadece `sealed interface` ve `switch` |
| **Dönüş Tipi Esnekliği** | `visit()` metotlarının dönüş tipi sabit (`double` mı `String` mi? Generic gerekir) | Her metot kendi dönüş tipini serbestçe seçer (`double`, `String`, `void`) |
| **Veri Yapısı Saflığı** | Veri sınıfları ziyaretçi arayüzüne bağımlı hale gelir | Veri sınıfları %100 saf (Data-Oriented Programming) |
| **Yeni Tip Güvenliği** | `Visitor` arayüzüne metot ekleyince tüm alt sınıflar hata verir | `permits` listesine yeni tip ekleyince tüm `switch`'ler **derleme hatası** verir |
| **Okunabilirlik** | `accept` -> `visit` atlamaları yüzünden takip etmesi zordur | Tek blokta, yukarıdan aşağıya kristal netliğinde |

## 6. Gerçek Hayattan & JDK Örnekleri

- **`java.nio.file.FileVisitor<T>` (`Files.walkFileTree`):** Klasör ağaçlarını gezerken her dosya/klasörde `visitFile`, `preVisitDirectory` çağıran klasik JDK Visitor'ı.
- **`javax.lang.model.element.ElementVisitor`:** Java derleyicisi (`javac`) ve annotation processor'ların kaynak kod AST'sini gezmek için kullandığı Visitor.
- **Derleyiciler ve JSON/SQL Ayrıştırıcıları (AST):** Modern Java 25'te derleyici AST düğümleri artık `sealed interface Expr` + `switch` ile yazılıyor.

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

**Ne zaman kullanmalı?**
- Sabit (veya nadir değişen) bir veri hiyerarşiniz var ve üzerine sürekli **yeni operasyonlar** (vergi, kargo, rapor, serileştirme) ekliyorsanız -> **Java 25 `sealed` + `switch`** kullanın!
- Veri hiyerarşisi açık (üçüncü parti eklentiler yeni alt tipler ekleyebiliyor) ve yine de ziyaretçi gerekiyorsa -> Klasik Visitor hâlâ geçerli bir araçtır.

**Ne zaman uzak durmalı?**
- Yeni veri tipleri çok sık ekleniyorsa ama operasyon sayısı az ve sabitse — o zaman klasik OOP polimorfizmi (her sınıfın kendi `calculateTax()` metodunu uygulaması) çok daha uygundur.

## 8. Mini Meydan Okuma

`CartItem` içine dördüncü bir ürün türü ekleyin: `DigitalDownload(String name, double price, double fileSizeMb)`. KDV oranı %20, kargo ücreti ise `0.0 TL` (dijital teslimat!) olsun. `permits` listesine `DigitalDownload`'u eklediğiniz anda derleyicinin `CartOperations` içindeki hangi 3 `switch` ifadesini anında yakaladığını görün ve tamamlayıp test edin!
