# Bölüm 06: Adapter (Adaptör / Priz Çevirici)

> **Kategori:** Yapısal (Structural) | **Zorluk:** Başlangıç | **Kod:** `src/main/java/com/jdp/structural/adapter/`

## 1. Günlük Hayattan Hikaye

İstanbul'dan Londra'ya ilk kez gittiğini hayal et. Otel odasına giriyorsun, telefonunun şarjı %4'e düşmüş. Çantandan iki yuvarlak uçlu Türk şarj aletini çıkarıyorsun... ama duvarda üç dikdörtgen delikli İngiliz prizi sana bakıyor!

Ne yaparsın?
- Otelin elektrik tesisatını kırıp Türk prizi mi taktırırsın? Hayır.
- Şarj aletinin fişini penseyle büküp zorla prize mi sokarsın? Sakın!
- Araya küçük bir **priz çevirici (adaptör)** takarsın. Bir ucu İngiliz prizine girer, diğer ucu senin Türk fişini kabul eder.

Yazılımda da birebir aynı şey olur: Elinde tertemiz, modern bir arayüz vardır; ama entegre olman gereken eski bir banka kütüphanesi veya 3. parti SDK bambaşka bir imza konuşur. **Adapter Pattern**, mevcut kodları bozmadan iki uyumsuz arayüzü birbirine bağlayan priz çeviricidir.

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

Bir e-ticaret sisteminde modern bir `PaymentGateway` arayüzümüz olsun. Sipariş tutarını `BigDecimal` (TL) olarak alır, temiz bir `PaymentReceipt` döner.

Ama çalıştığımız köklü bir bankanın 2008'den kalma POS kütüphanesi (`LegacyBankPosApi`) şöyle çalışıyor:
- Tutarı `BigDecimal` değil, **kuruş cinsinden `long`** istiyor.
- Para birimini string (`"TRY"`) olarak bekliyor.
- Cevap olarak da `"OK:POS-SIP01-24990"` gibi ham bir metin dönüyor.

Adapter kullanmazsak ne olur?
- İş mantığının (`OrderService`, `SubscriptionService`, `RefundService`) her yerine `if (bankaEskiMi) { kurusaCevir... }` kodları saçılır.
- Banka yarın SDK'sını değiştirdiğinde tüm projede onlarca dosyayı düzeltmek zorunda kalırsın.
- Test yazmak işkenceye dönüşür çünkü tüm sistem eski bankanın garip kuruş/string formatına sıkı sıkıya bağlanır.

## 3. Çözüm ve Mimari Bakış

Çözüm basit: Eski API'yi (`Adaptee`) doğrudan çağırmak yerine, bizim modern arayüzümüzü (`Target`) uygulayan bir çevirici (`Adapter`) yazarız. İstemci sadece `PaymentGateway` bilir; arkada ne döndüğünden haberi bile olmaz.

```text
+---------------+        pay(PaymentRequest)        +--------------------+
|    Client     | --------------------------------> |  <<interface>>     |
| (OrderService)|                                   |   PaymentGateway   |
+---------------+                                   +--------------------+
                                                              ^
                                                              | implements
                                                              |
                                                    +--------------------+
                                                    |LegacyBankPosAdapter|
                                                    | (record wrapper)   |
                                                    +--------------------+
                                                              |
                                                              | sendPosCharge(ref, kurus, "TRY")
                                                              v
                                                    +--------------------+
                                                    |  LegacyBankPosApi  |
                                                    |     (Adaptee)      |
                                                    +--------------------+
```

## 4. Java 25 ile Modern Uygulama

Java 25'te `record` kullanarak hem veri taşıyıcılarımızı (`PaymentRequest`, `PaymentReceipt`) hem de **Adapter'ın kendisini** sıfır kalıp kodla (boilerplate olmadan) yazabiliriz.

Önce modern hedef arayüzümüz ve veri modellerimiz:

```java
package com.jdp.structural.adapter;

import java.math.BigDecimal;
import java.util.Objects;

public record PaymentRequest(
        String orderId,
        BigDecimal amountTry,
        String customerEmail
) {
    public PaymentRequest {
        Objects.requireNonNull(orderId, "orderId boş olamaz");
        Objects.requireNonNull(amountTry, "amountTry boş olamaz");
        Objects.requireNonNull(customerEmail, "customerEmail boş olamaz");
        if (amountTry.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Ödeme tutarı pozitif olmalıdır: " + amountTry);
        }
    }
}
```

```java
package com.jdp.structural.adapter;

import java.math.BigDecimal;

public record PaymentReceipt(
        String transactionId,
        String orderId,
        BigDecimal amountTry,
        String provider,
        boolean success
) {}
```

```java
package com.jdp.structural.adapter;

public interface PaymentGateway {
    PaymentReceipt pay(PaymentRequest request);
}
```

Değiştiremediğimiz eski banka kütüphanesi (`Adaptee`):

```java
package com.jdp.structural.adapter;

public class LegacyBankPosApi {

    public String sendPosCharge(String refNo, long kurusAmount, String currencyCode) {
        if (kurusAmount <= 0 || !"TRY".equals(currencyCode)) {
            return "ERR:INVALID_PARAMETERS";
        }
        return "OK:POS-" + refNo + "-" + kurusAmount;
    }
}
```

Ve işte Java 25 tarzı tertemiz `record` tabanlı **Adapter**:

```java
package com.jdp.structural.adapter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record LegacyBankPosAdapter(LegacyBankPosApi legacyApi) implements PaymentGateway {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    public LegacyBankPosAdapter {
        Objects.requireNonNull(legacyApi, "legacyApi boş olamaz");
    }

    @Override
    public PaymentReceipt pay(PaymentRequest request) {
        Objects.requireNonNull(request, "request boş olamaz");
        long kurus = request.amountTry()
                .multiply(HUNDRED)
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();

        String rawResponse = legacyApi.sendPosCharge(request.orderId(), kurus, "TRY");
        boolean success = rawResponse.startsWith("OK:");
        String transactionId = success ? rawResponse.substring(3) : "FAILED";

        return new PaymentReceipt(
                transactionId,
                request.orderId(),
                request.amountTry(),
                "LegacyBankPOS",
                success
        );
    }
}
```

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Özellik | Klasik Java (Java 8 ve öncesi) | Modern Java 25 |
|---|---|---|
| Adapter sınıfı | `private final` alan + constructor + `equals/hashCode` kalıbı | `public record LegacyBankPosAdapter(...)` ile tek satırda immutable wrapper |
| DTO sınıfları | 80 satırlık getter/setter POJO'lar | Kompakt doğrulamalı `record` sınıfları |
| Tek metodlu adaptörler | Her uyarlama için ayrı sınıf | Lambda veya metod referansı ile anında adaptasyon (`req -> ...`) |
| Kalıtım vs Kompozisyon | Bazen "Class Adapter" (kalıtım) tartışması yapılırdı | `record` sınıfları `final` olduğu için doğal olarak **Kompozisyon (Object Adapter)** zorlar — daha güvenli! |

## 6. Gerçek Hayattan & JDK Örnekleri

JDK'nın kendisi Adapter deseninin canlı bir müzesidir:
- **`Arrays.asList(array)`**: Bir diziyi (`T[]`), `List<T>` arayüzüne uyarlar.
- **`InputStreamReader(InputStream)`**: Byte tabanlı `InputStream`'i karakter tabanlı `Reader` arayüzüne çevirir.
- **`OutputStreamWriter(OutputStream)`**: Byte akışını karakter yazıcısına uyarlar.
- **Spring MVC `HandlerAdapter`**: Farklı türdeki controller'ları (annotation bazlı, fonksiyonel, eski tip) `DispatcherServlet`'in anlayacağı tek bir arayüze çevirir.
- **Hexagonal Architecture (Ports & Adapters)**: Veritabanı, Kafka, REST istemcisi gibi dış dünya bağımlılıklarının tamamı birer Adapter'dır.

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

**Ne Zaman Kullanmalı?**
- 3. parti bir SDK'yı veya eski (legacy) bir kütüphaneyi kendi temiz domain arayüzüne bağlarken.
- Birden fazla ödeme, kargo veya SMS sağlayıcısını tek bir ortak arayüz arkasında toplarken.
- Dış sistemdeki değişikliklerin kendi iş mantığına sızmasını engellemek istediğinde.

**Ne Zaman Uzak Durmalı?**
- Her iki tarafın da kodu senin elindeyse ve doğrudan arayüzü düzeltmek daha kolaysa (gereksiz yere priz çevirici üstüne priz çevirici takma!).
- Sadece bir metodun adını beğenmediğin için fazladan katman ekliyorsan.

## 8. Mini Meydan Okuma

1. Sisteme ikinci bir ödeme sağlayıcısı ekle: `CryptoWalletSdk` (metodu: `boolean transferUsdt(String walletAddr, double usdtAmount)`).
2. `PaymentGateway` arayüzüne hiç dokunmadan `CryptoWalletAdapter` adında bir `record` yaz ve TL tutarını sabit bir kur (örneğin 35.0 TRY/USDT) üzerinden çevirerek çalıştır.
3. Birim testinde hem `LegacyBankPosAdapter` hem `CryptoWalletAdapter` nesnelerini aynı `List<PaymentGateway>` içine koyup döngüyle ödeme almayı dene!
