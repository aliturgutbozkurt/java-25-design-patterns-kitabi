# Bölüm 03: Abstract Factory (Soyut Fabrika)

> **Kategori:** Yaratımsal (Creational) | **Zorluk:** Orta | **Kod:** `src/main/java/com/jdp/creational/abstractfactory/`

---

## 1. Günlük Hayattan Hikaye

Evinize oturma grubu alıyorsunuz: Koltuk, sehpa ve kitaplık.
İki farklı tarz arasında karar vermeniz gerekiyor: **İskandinav Minimalist** ya da **Klasik Avangard**.

Şimdi hayal edin: Koltuğu İskandinav sade beyaz aldınız, sehpayı altın varaklı klasik aldınız, kitaplığı endüstriyel demir aldınız... Salon bir anda "mobilya müzesi" gibi uyumsuz bir karmaşaya döner!
Doğru yol nedir? **"Bana İskandinav Mobilya Fabrikası'nı ver"** dersiniz. O fabrikadan çıkan koltuk da, sehpa da, kitaplık da **birbiriyle %100 uyumlu bir ürün ailesidir**.

Yazılımda da aynı durum UI temalarında karşımıza çıkar: **Aydınlık Tema (Light)** ile **Karanlık Tema (Dark)**. Bir ekranda buton karanlık temadan, açılan modal pencere aydınlık temadan gelirse kullanıcı deneyimi darmadağın olur. **Abstract Factory**, birbiriyle ilişkili ve uyumlu **ürün aileleri** üretmek için kullanılır.

---

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

Bir ödeme ekranı (`CheckoutScreen`) düşünün: Üzerinde bir "Ödemeyi Tamamla" butonu ve bir "Sipariş Onayı" modal penceresi var.

Abstract Factory olmadan kod şöyle görünürdü:
```java
Button payButton = theme.equals("DARK") ? new DarkButton("Öde") : new LightButton("Öde");
ModalDialog modal = theme.equals("DARK") ? new DarkModalDialog(...) : new LightModalDialog(...);
```
- Bir geliştirici yanlışlıkla `DarkButton` yanına `LightModalDialog` koyabilir — **tema tutarsızlığı!**
- Yarın "Yüksek Kontrast (High Contrast)" teması eklendiğinde, uygulamadaki 40 farklı ekranda tek tek `if-else` arayıp güncellemeniz gerekir.

---

## 3. Çözüm ve Mimari Bakış

Abstract Factory, "tek bir ürün" değil, **"birbiriyle uyumlu ürün ailesi"** üreten bir fabrika arayüzü (`UiThemeFactory`) tanımlar:

```text
                    ┌───────────────────────────┐
                    │   <<interface>>           │
                    │   UiThemeFactory          │
                    ├───────────────────────────┤
                    │ + createButton(label)     │──────► Button (sealed)
                    │ + createModal(title,body) │──────► ModalDialog (sealed)
                    └─────────────┬─────────────┘
                                  │
                 ┌────────────────┴────────────────┐
                 ▼                                 ▼
      ┌─────────────────────┐           ┌─────────────────────┐
      │  LightThemeFactory  │           │  DarkThemeFactory   │
      ├─────────────────────┤           ├─────────────────────┤
      │ -> LightButton      │           │ -> DarkButton       │
      │ -> LightModalDialog │           │ -> DarkModalDialog  │
      └─────────────────────┘           └─────────────────────┘

      ┌───────────────────────────────────────────────────────┐
      │ CheckoutScreen (Client)                               │
      │ Sadece UiThemeFactory arayüzünü tanır!                │
      │ LightButton veya DarkModalDialog'u ASLA import etmez. │
      └───────────────────────────────────────────────────────┘
```

> **Factory Method vs. Abstract Factory Farkı Nedir?**
> - **Factory Method:** Tek bir ürün türü (`Shipment`) üretir (genellikle kalıtım / alt sınıf üzerinden).
> - **Abstract Factory:** Birbiriyle uyumlu **birden fazla ürün türünden oluşan bir aileyi** (`Button` + `ModalDialog`) birlikte üretir (bileşim / composition üzerinden).

---

## 4. Java 25 ile Modern Uygulama

### Ürün Arayüzleri ve Record Uygulamaları

Her ürün ailesi `sealed interface` olarak tanımlanır, somut bileşenler ise tertemiz `record` sınıflarıdır:

```java
package com.jdp.creational.abstractfactory;

public sealed interface Button permits LightButton, DarkButton {
    String label();
    String render();
    String backgroundColor();
}

public record LightButton(String label) implements Button {
    @Override
    public String render() {
        return "[LightButton bg=%s text=#111827] %s".formatted(backgroundColor(), label);
    }

    @Override
    public String backgroundColor() {
        return "#F9FAFB";
    }
}

public record DarkButton(String label) implements Button {
    @Override
    public String render() {
        return "[DarkButton bg=%s text=#F9FAFB] %s".formatted(backgroundColor(), label);
    }

    @Override
    public String backgroundColor() {
        return "#1F2937";
    }
}
```

### Soyut Fabrika ve Somut Fabrikalar (`UiThemeFactory.java`)

```java
package com.jdp.creational.abstractfactory;

public interface UiThemeFactory {
    String themeName();
    Button createButton(String label);
    ModalDialog createModal(String title, String body);
}

public final class DarkThemeFactory implements UiThemeFactory {
    @Override
    public String themeName() { return "DARK"; }

    @Override
    public Button createButton(String label) { return new DarkButton(label); }

    @Override
    public ModalDialog createModal(String title, String body) {
        return new DarkModalDialog(title, body);
    }
}
```

### İstemci (`CheckoutScreen.java`)

İstemci sınıf somut tema sınıflarını hiç tanımaz; fabrika değiştiğinde tüm ekran tek hamlede yeni temaya bürünür:

```java
package com.jdp.creational.abstractfactory;

import java.util.Objects;

public final class CheckoutScreen {

    private final UiThemeFactory themeFactory;
    private final Button payButton;
    private final ModalDialog confirmationModal;

    public CheckoutScreen(UiThemeFactory themeFactory) {
        this.themeFactory = Objects.requireNonNull(themeFactory, "Tema fabrikası null olamaz");
        this.payButton = themeFactory.createButton("Ödemeyi Tamamla");
        this.confirmationModal = themeFactory.createModal(
                "Sipariş Onayı",
                "Ödemeniz güvenle alındı."
        );
    }

    public String renderScreen() {
        return "Tema: %s%n%s%n%s".formatted(
                themeFactory.themeName(),
                payButton.render(),
                confirmationModal.render()
        );
    }
}
```

---

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Boyut | Eskiden (Klasik Java) | Modern Java 25 |
|---|---|---|
| **Sınıf Patlaması Hissi** | 2 tema × 2 bileşen = 4 uzun sınıf + getter/toString kalabalığı. | Her somut bileşen 10 satırlık değişmez `record`! Kod okunurluğu dramatik şekilde artar. |
| **Aile Kontrolü** | Herhangi biri `implements Button` diyerek tema dışı garip sınıflar sızdırabilirdi. | `sealed interface` ile yalnızca izin verilen tema bileşenleri üretilebilir. |
| **String Biçimlendirme** | `String.format(...)` veya `+` zincirleri. | `"Tema: %s%n%s".formatted(...)` ile modern ve okunaklı şablonlar. |

---

## 6. Gerçek Hayattan & JDK Örnekleri

- **`javax.xml.parsers.DocumentBuilderFactory`**: Çalışma zamanındaki sağlayıcıya göre uyumlu XML ayrıştırıcı ailesi üretir.
- **JDBC (`java.sql.Driver` / `Connection`)**: PostgreSQL sürücüsü PostgreSQL uyumlu `Statement`, `PreparedStatement` ve `ResultSet` ailesini; MySQL sürücüsü ise MySQL ailesini üretir.
- **Çoklu Bulut (Multi-Cloud) SDK'ları**: `AwsCloudFactory` (`S3Storage`, `SqsQueue`) vs. `GcpCloudFactory` (`GcsStorage`, `PubSubQueue`).
- **Ödeme Sağlayıcı Ekosistemleri**: `IyzicoPaymentFactory` (Ödeme + İade + Fatura) vs. `StripePaymentFactory`.

---

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

### Ne Zaman Kullanmalı?
- Sisteminizin **birbiriyle uyumlu çalışması gereken ürün aileleriyle** (ör. Tema bileşenleri, Bulut sağlayıcıları, Veritabanı sürücüleri) çalışması gerektiğinde.
- İstemci kodunu somut sınıflardan tamamen izole etmek istediğinizde.

### Ne Zaman Uzak Durmalı?
- Yalnızca tek bir ürün türünüz varsa (Factory Method yeterlidir).
- Ürün ailesine sık sık *yeni ürün türleri* (ör. `createTooltip()`, `createSidebar()`, `createDatePicker()`) ekliyorsanız: Abstract Factory arayüzüne her yeni metot eklediğinizde **tüm somut fabrikaları** güncellemek zorunda kalırsınız!

---

## 8. Mini Meydan Okuma

Erişilebilirlik için **`HighContrastThemeFactory`** ekleyin:
1. `HighContrastButton` ve `HighContrastModalDialog` record'larını oluşturun (siyah arka plan `#000000`, parlak sarı metin `#FACC15`).
2. `Button` ve `ModalDialog` arayüzlerinin `permits` listesine yeni record'ları ekleyin.
3. `CheckoutScreen` koduna **tek bir satır bile dokunmadan** yüksek kontrastlı ekranı `AbstractFactoryTest.java` içinde doğrulayın!
