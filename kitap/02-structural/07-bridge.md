# Bölüm 07: Bridge (Köprü)

> **Kategori:** Yapısal (Structural) | **Zorluk:** Orta | **Kod:** `src/main/java/com/jdp/structural/bridge/`

## 1. Günlük Hayattan Hikaye

Salonunda bir TV, bir klima, bir de ses sistemi olduğunu düşün. Bir de elinde **akıllı kumanda** var.
- Kumandanın türü: Basit Kumanda, Sesli Komutlu Kumanda, Mobil Uygulama Kumandası.
- Yönettiği cihaz: TV, Klima, Ses Sistemi.

Eğer her kumanda-cihaz çifti için fabrikada ayrı bir ürün üretilseydi; `BasitTvKumandasi`, `SesliTvKumandasi`, `BasitKlimaKumandasi`, `SesliKlimaKumandasi`... derken sehpanın üstünde 9 tane kumanda birikirdi!

Bunun yerine kumanda ile cihaz arasında standart bir iletişim protokolü (kızılötesi / Bluetooth) vardır. Yeni bir cihaz aldığında kumandaları baştan tasarlamazsın; yeni bir kumanda çıkardığında da cihazları çöpe atmazsın. İşte **Bridge Pattern**, iki bağımsız değişim eksenini birbirinden ayırıp aralarına bir köprü kurar.

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

Bir bildirim (notification) altyapısı yazdığını düşün:
- **Bildirim türleri (Ne gönderiyorum?):** Acil Uyarı (`UrgentAlert`), Kampanya Duyurusu (`Marketing`), Fatura Hatırlatma (`InvoiceReminder`).
- **Gönderim kanalları (Nasıl gönderiyorum?):** SMS, E-posta, Mobil Push, WhatsApp.

Bridge olmadan kalıtımla çözmeye kalkarsan **sınıf patlaması (Cartesian Product Explosion)** yaşarsın:
- `UrgentSmsNotification`
- `UrgentEmailNotification`
- `UrgentPushNotification`
- `MarketingSmsNotification`
- `MarketingEmailNotification`
- `MarketingPushNotification`

3 bildirim türü × 4 kanal = **12 sınıf**! Yarın "Telegram" kanalı geldiğinde 3 yeni sınıf, "OTP Doğrulama" bildirimi geldiğinde 5 yeni sınıf daha yazman gerekir. Kalıtım hiyerarşisi hızla kontrolden çıkar.

## 3. Çözüm ve Mimari Bakış

**Bridge Pattern**, "kalıtım yerine kompozisyon" ilkesinin en parlak örneğidir. İki boyutu iki ayrı hiyerarşiye böler:
1. **Soyutlama (Abstraction):** `Notification` (Acil, Kampanya vb.)
2. **Uygulama (Implementor):** `NotificationChannel` (SMS, E-posta, Push vb.)

`Notification`, içinde bir `NotificationChannel` referansı tutar — işte aradaki **köprü** budur! Artık $N \times M$ sınıf yerine sadece $N + M$ sınıf yeterlidir.

```text
         Soyutlama (Abstraction)                      Uygulama (Implementor)
    +------------------------------+            +-------------------------------+
    |   sealed abstract class      |  channel   |        <<interface>>          |
    |        Notification          | ---------> |      NotificationChannel      |
    |------------------------------|  (Köprü)   |-------------------------------|
    | + dispatch(recipient, msg)   |            | + send(recipient, title, body)|
    +------------------------------+            +-------------------------------+
             ^                 ^                    ^            ^           ^
             |                 |                    |            |           |
  +-------------------+  +------------------+  +----------+ +----------+ +----------+
  | UrgentAlert       |  | Marketing        |  |SmsChannel| |Email     | |Push      |
  | Notification      |  | Notification     |  |          | |Channel   | |Channel   |
  +-------------------+  +------------------+  +----------+ +----------+ +----------+
```

## 4. Java 25 ile Modern Uygulama

Java 25'te soyutlama tarafını `sealed abstract class` ile kontrol altına alabilir, kanal yanıtını ise değişmez bir `record` (`DeliveryResult`) olarak modelleyebiliriz.

Önce kanal arayüzü ve veri kaydı (`Implementor` ekseni):

```java
package com.jdp.structural.bridge;

public record DeliveryResult(
        String channelName,
        String recipient,
        String formattedPayload,
        boolean delivered
) {}
```

```java
package com.jdp.structural.bridge;

public interface NotificationChannel {
    String channelName();
    DeliveryResult send(String recipient, String title, String body);
}
```

Somut kanallar (`SmsChannel`, `EmailChannel`, `PushChannel`):

```java
package com.jdp.structural.bridge;

public final class SmsChannel implements NotificationChannel {
    @Override
    public String channelName() { return "SMS"; }

    @Override
    public DeliveryResult send(String recipient, String title, String body) {
        String payload = "[SMS -> " + recipient + "] " + title + ": " + body;
        return new DeliveryResult(channelName(), recipient, payload, true);
    }
}
```

Şimdi soyutlama tarafı (`Abstraction` ekseni) ve köprünün kendisi:

```java
package com.jdp.structural.bridge;

import java.util.Objects;

public sealed abstract class Notification permits UrgentAlertNotification, MarketingNotification {

    protected final NotificationChannel channel;

    protected Notification(NotificationChannel channel) {
        this.channel = Objects.requireNonNull(channel, "channel boş olamaz");
    }

    public abstract DeliveryResult dispatch(String recipient, String message);
}
```

```java
package com.jdp.structural.bridge;

import java.util.Locale;

public final class UrgentAlertNotification extends Notification {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");

    public UrgentAlertNotification(NotificationChannel channel) {
        super(channel);
    }

    @Override
    public DeliveryResult dispatch(String recipient, String message) {
        return channel.send(recipient, "[ACİL UYARI]", message.toUpperCase(TR));
    }
}
```

```java
package com.jdp.structural.bridge;

public final class MarketingNotification extends Notification {

    private final String campaignTag;

    public MarketingNotification(NotificationChannel channel, String campaignTag) {
        super(channel);
        this.campaignTag = campaignTag;
    }

    @Override
    public DeliveryResult dispatch(String recipient, String message) {
        String body = message + " (Kampanya: #" + campaignTag + ")";
        return channel.send(recipient, "Fırsat Duyurusu", body);
    }
}
```

Kullanımı ne kadar sade:

```java
Notification smsAlert = new UrgentAlertNotification(new SmsChannel());
Notification emailCampaign = new MarketingNotification(new EmailChannel(), "YAZ2026");
```

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Özellik | Klasik Java | Modern Java 25 |
|---|---|---|
| Soyutlama hiyerarşisi | Açık `abstract class`; herkes rastgele alt sınıf türetebilirdi | `sealed abstract class ... permits` ile izinli alt türler derleme zamanında sabitlenir |
| Yanıt / Sonuç nesnesi | Mutable POJO sınıfları | Değişmez `record DeliveryResult(...)` |
| Kanal bağımlılığı | Bazen setter ile çalışma zamanında değiştirilip race condition yaratılırdı | `final` alan + `Objects.requireNonNull` ile güvenli constructor enjeksiyonu |
| Desen eşleme | `instanceof` zincirleri | `sealed` sayesinde `switch` ifadelerinde `default` olmadan kapsamlı (exhaustive) kontrol |

## 6. Gerçek Hayattan & JDK Örnekleri

- **JDBC Mimarisi (`java.sql.Connection` & Sürücüler):** Uygulaman soyut `Connection`, `PreparedStatement` arayüzleriyle konuşur; altta PostgreSQL, MySQL veya Oracle sürücüsü (Implementor) çalışır. İki taraf birbirinden tamamen bağımsız evrilir.
- **SLF4J (Simple Logging Facade for Java):** Loglama soyutlaması ile Logback / Log4j2 uygulamaları arasında köprü kurar.
- **Java AWT / Swing Peer Mimarisi:** `Button`, `Window` gibi soyut bileşenler ile Windows/macOS/Linux işletim sistemi çizim motorları arasındaki köprü.

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

**Ne Zaman Kullanmalı?**
- Bir sınıfın birbirinden bağımsız **iki (veya daha fazla) eksende** genişlediğini gördüğünde (ör. Şekil × Renk, Rapor Türü × Çıktı Formatı, Bildirim × Kanal).
- Uygulama katmanını çalışma zamanında (runtime) değiştirebilmek veya testlerde sahte (mock) kanal enjekte edebilmek istediğinde.

**Ne Zaman Uzak Durmalı?**
- Sistemde yalnızca tek bir uygulama varsa ve gelecekte ikinci bir boyutun çıkma ihtimali çok düşükse. Gereksiz soyutlama kodu karmaşıklaştırır.
- Adapter ile karıştırma: **Adapter** uyumsuz iki mevcut sistemi sonradan birbirine bağlar; **Bridge** ise en baştan iki boyutun bağımsız büyümesi için tasarlanır.

## 8. Mini Meydan Okuma

1. Sisteme yeni bir kanal ekle: `WhatsAppChannel implements NotificationChannel`. Mevcut `UrgentAlertNotification` veya `MarketingNotification` sınıflarına tek bir satır bile dokunmadan çalışabildiğini gözlemle!
2. Şimdi de `Notification` hiyerarşisine yeni bir tür ekle: `OtpVerificationNotification` (permits listesine eklemeyi unutma!). Hem `SmsChannel` hem `WhatsAppChannel` ile test et.
