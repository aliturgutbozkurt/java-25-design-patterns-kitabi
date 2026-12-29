# Bölüm 21: Strategy (Strateji)

> **Kategori:** Davranışsal (Behavioral) | **Zorluk:** Kolay | **Kod:** `src/main/java/com/jdp/behavioral/strategy/`

## 1. Günlük Hayattan Hikaye

İstanbul'da Kadıköy'den Beşiktaş'a gideceksiniz. Hedef aynı, ama ulaşım **stratejiniz** o anki koşullara göre değişir:
- Hava güzelse ve keyif yapmak istiyorsanız: **Vapur**
- Çok aceleniz varsa ve trafik açıksa: **Taksi**
- Bütçe dostu ve trafiksiz olsun diyorsanız: **Metrobüs + Metro**

Sizin "Kadıköy'den Beşiktaş'a gitme" kararınız sabit; sadece kullandığınız **algoritmayı (stratejiyi)** çalışma zamanında değiştiriyorsunuz. İşte Strategy tasarım deseni tam olarak budur!

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

Bir e-ticaret ödeme ekranında farklı kampanya ve indirim kurallarını düşünün: Öğrenci indirimi, Efsane Cuma, Hoş Geldin kuponu, VIP kombine indirim...

Strategy deseni olmasaydı, `CheckoutCalculator` sınıfı her yeni kampanyada şişen bir `switch` veya `if-else` çöplüğüne dönerdi:

```java
// KÖTÜ ÖRNEK: Her yeni kampanyada CheckoutCalculator değişmek zorunda!
public double calculate(double amount, String campaignCode) {
    if ("STUDENT".equals(campaignCode)) {
        return amount * 0.85;
    } else if ("EFSANE_CUMA".equals(campaignCode)) {
        return amount * 0.70;
    } else if ("WELCOME".equals(campaignCode)) {
        return Math.max(0, amount - 100);
    } else if ("VIP_COMBO".equals(campaignCode)) {
        return Math.max(0, (amount * 0.80) - 50);
    }
    return amount;
}
```

Pazarlama ekibi her hafta yeni bir kampanya çıkardığında çekirdek ödeme sınıfını açıp değiştirmek, hem riskli hem de test edilmesi zor bir yapı doğurur.

## 3. Çözüm ve Mimari Bakış

Strategy deseni, birbiriyle değiştirilebilir algoritmaları ortak bir arayüz arkasında toplar. Bağlam (`CheckoutCalculator`) algoritmanın içini bilmez; yalnızca arayüzü çağırır.

```text
  +--------------------------+           +-----------------------------------+
  |    CheckoutCalculator    | --------> | <<FunctionalInterface>>           |
  |        (Context)         |  uses     |       DiscountStrategy            |
  |--------------------------|           |-----------------------------------|
  | - strategy               |           | + apply(amount): double           |
  | + changeStrategy(...)    |           | + andThen(next): DiscountStrategy |
  | + calculate(subtotal)    |           +-----------------+-----------------+
  +--------------------------+                             ^
                                                           | implements
                              +----------------------------+----------------------------+
                              |                            |                            |
                    +---------+----------+      +----------+---------+      +-----------+---------+
                    |  CampaignType Enum |      |  Lambda Expression |      |  Composed Strategy  |
                    |  (STUDENT, VIP...) |      |  (a -> a * 0.90)   |      | (pct(20).andThen()) |
                    +--------------------+      +--------------------+      +---------------------+
```

## 4. Java 25 ile Modern Uygulama

Java'da Strategy deseninin en güzel yanı `@FunctionalInterface` ile birleştiğinde **sıfır kalıp kod (zero boilerplate)** ile çalışmasıdır. Üstelik `andThen` gibi birleştirici (combinator) metotlarla stratejileri Lego parçaları gibi üst üste ekleyebilirsiniz!

```java
package com.jdp.behavioral.strategy;

import java.util.Objects;

@FunctionalInterface
public interface DiscountStrategy {

    double apply(double amount);

    default DiscountStrategy andThen(DiscountStrategy next) {
        Objects.requireNonNull(next, "Sonraki strateji boş olamaz");
        return amount -> next.apply(this.apply(amount));
    }

    static DiscountStrategy none() {
        return amount -> amount;
    }

    static DiscountStrategy percentage(double percent) {
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("İndirim yüzdesi 0-100 arasında olmalıdır: " + percent);
        }
        return amount -> amount * (1.0 - percent / 100.0);
    }

    static DiscountStrategy fixedAmount(double discount) {
        if (discount < 0) {
            throw new IllegalArgumentException("Sabit indirim negatif olamaz: " + discount);
        }
        return amount -> Math.max(0.0, amount - discount);
    }
}
```

Standart kampanyaları bir `enum` kayıt defterinde (`CampaignType`) toplamak hem okunabilirliği hem de tip güvenliğini zirveye taşır:

```java
public enum CampaignType implements DiscountStrategy {

    STANDARD("Standart Fiyat", DiscountStrategy.none()),
    STUDENT("Öğrenci İndirimi (%15)", DiscountStrategy.percentage(15)),
    EFSANE_CUMA("Efsane Cuma (%30)", DiscountStrategy.percentage(30)),
    WELCOME_COUPON("Hoş Geldin Kuponu (100 TL)", DiscountStrategy.fixedAmount(100)),
    VIP_COMBO("VIP Kombine (%20 + 50 TL)",
            DiscountStrategy.percentage(20).andThen(DiscountStrategy.fixedAmount(50)));

    private final String label;
    private final DiscountStrategy strategy;

    CampaignType(String label, DiscountStrategy strategy) {
        this.label = label;
        this.strategy = strategy;
    }

    public String label() {
        return label;
    }

    @Override
    public double apply(double amount) {
        return strategy.apply(amount);
    }
}
```

`CheckoutCalculator` (Context) ise sonucu bir `record` (`PriceBreakdown`) olarak döner:

```java
CheckoutCalculator calculator = new CheckoutCalculator(CampaignType.VIP_COMBO);
var vipResult = calculator.calculate(1000.0); // finalPrice: 750.0, savings: 250.0

// Çalışma zamanında tek satırlık özel bir lambda stratejisine geçiş!
DiscountStrategy threshold = amount -> amount >= 500.0 ? amount * 0.90 : amount;
calculator.changeStrategy(threshold.andThen(DiscountStrategy.fixedAmount(25.0)));
var customResult = calculator.calculate(600.0); // finalPrice: 515.0, savings: 85.0
```

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Özellik | Klasik GoF / Java 7 | Modern Java 25 |
|---|---|---|
| **Her Strateji İçin** | Ayrı dosya: `StudentDiscountStrategy.java`, `VipDiscountStrategy.java`... | `@FunctionalInterface` + lambda / static factory + `enum` registry |
| **Strateji Birleştirme** | Yeni bir `CompositeDiscountStrategy` sınıfı yazmak gerekir | `default` metot ile `s1.andThen(s2)` |
| **Kod Miktarı** | 5 strateji = 6+ dosya, ~250 satır | Tek `enum` + fabrika metotları, ~60 satır |
| **Anlık Özel Strateji** | Anonim iç sınıf (anonymous inner class) gürültüsü | Tek satır lambda: `amount -> amount * 0.95` |

## 6. Gerçek Hayattan & JDK Örnekleri

- **`java.util.Comparator<T>`:** JDK'daki en ünlü Strategy! `list.sort(Comparator.comparing(User::name))` dediğinizde sıralama stratejisini dışarıdan enjekte edersiniz.
- **`java.util.function.Predicate<T>` / `Function<T, R>`:** Stream API'deki `filter`, `map` metotlarının tamamı Strategy deseninin fonksiyonel uygulamasıdır.
- **Spring Security (`PasswordEncoder`):** `BCryptPasswordEncoder`, `Argon2PasswordEncoder` gibi şifreleme stratejileri birbirinin yerine takılabilir.
- **Ödeme Sistemleri:** Iyzico, Stripe veya Havale/EFT ödeme yöntemlerinin aynı `PaymentStrategy` arayüzüyle yönetilmesi.

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

**Ne zaman kullanmalı?**
- Aynı işi yapan birden fazla algoritmanız varsa ve hangisinin çalışacağı çalışma zamanında (kullanıcı seçimi, konfigürasyon, veri özelliği) belirleniyorsa.
- Dev `if-else` / `switch` bloklarıyla dallanan iş kurallarını izole edip ayrı ayrı test etmek istiyorsanız.

**Ne zaman uzak durmalı?**
- Algoritmanın değişme ihtimali hiç yoksa ve yalnızca tek bir yol varsa — boşuna arayüz icat etmeyin (YAGNI).
- Stratejiler kendi aralarında birbirine geçiş yapmak istiyorsa — aradığınız desen **Strategy** değil, **State** desenidir!

## 8. Mini Meydan Okuma

`DiscountStrategy` arayüzüne `static DiscountStrategy maxOf(DiscountStrategy first, DiscountStrategy second)` fabrika metodu ekleyin. Bu strateji, verilen iki indirimden **müşteri lehine en düşük fiyatı veren** stratejiyi otomatik seçsin (ör. "%15 indirim mi daha avantajlı, 100 TL kupon mu?"). Ardından hem 500 TL hem de 1000 TL sepet tutarları için JUnit 5 testi yazın!
