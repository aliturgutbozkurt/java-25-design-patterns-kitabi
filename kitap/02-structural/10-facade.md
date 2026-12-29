# Bölüm 10: Facade (Ön Yüz / Tek Gişe)

> **Kategori:** Yapısal (Structural) | **Zorluk:** Başlangıç | **Kod:** `src/main/java/com/jdp/structural/facade/`

## 1. Günlük Hayattan Hikaye

Eski günleri hatırla: Yeni bir işe gireceksin ve senden 4 farklı belge istiyorlar.
1. Önce **Nüfus Müdürlüğü'ne** gidip ikametgah alıyorsun.
2. Sonra **Adliye'ye** koşup adli sicil kaydı çıkarıyorsun.
3. Ardından **SGK'ya** uğrayıp hizmet dökümü alıyorsun.
4. En son **Vergi Dairesi'nden** borcu yoktur yazısı alıyorsun.

Şimdi ise **e-Devlet**'e giriyorsun, tek bir ekrandan "Belge Oluştur" diyorsun; arkadaki tüm kurumlarla o konuşuyor ve sana sonucu saniyeler içinde veriyor.

Otellerdeki **Resepsiyon** da aynı mantıktır: Odaya yemek söylemek, çamaşır yıkatmak veya havaalanı transferi ayarlamak için mutfağı, çamaşırhaneyi ve şoförü ayrı ayrı aramazsın; sadece resepsiyonu ararsın. İşte **Facade Pattern**, karmaşık bir alt sistemler topluluğunun önüne konulan **tek gişedir**.

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

Bir e-ticaret sitesinde kullanıcı "Siparişi Tamamla" butonuna bastığında arka planda en az 4 ayrı servis sırayla çalışmalıdır:
1. `InventoryService` → stok kontrolü ve rezervasyon
2. `PaymentService` → karttan tahsilat
3. `ShippingService` → kargo takip kodu oluşturma
4. `InvoiceService` → e-Fatura kesme

Facade olmasaydı:
- Web Controller, Mobil API Controller, Çağrı Merkezi Ekranı ve Toplu Sipariş Job'ı bu 4 servisin tamamını tek tek enjekte edip aynı 40 satırlık orkestrasyon kodunu kopyalamak zorunda kalırdı!
- Yarın araya 5. adım olarak "Puan Kazandırma Servisi" eklendiğinde, sipariş verilen her yeri tek tek bulup güncellemen gerekirdi.
- İstemci kod alt sistemlerin iç detaylarına boğulur, sıkı bağımlılık (tight coupling) oluşurdu.

## 3. Çözüm ve Mimari Bakış

Tüm alt sistemleri bilen ve doğru sırayla çalıştıran tek bir giriş kapısı (`OrderCheckoutFacade`) tasarlarız. İstemciler sadece `placeOrder(CheckoutRequest)` çağırır ve tertemiz bir `CheckoutResult` alır.

```text
+------------------+     placeOrder(CheckoutRequest)     +-------------------------+
|     İstemci      | ----------------------------------> |   OrderCheckoutFacade   |
| (Web / Mobil UI) | <---------------------------------- |       (Tek Gişe)        |
+------------------+          CheckoutResult             +-------------------------+
                                                            /     |      |      \
                                                           /      |      |       \
                                                          v       v      v        v
                                              +------------+ +--------+ +--------+ +--------+
                                              | Inventory  | |Payment | |Shipping| |Invoice |
                                              |  Service   | |Service | |Service | |Service |
                                              +------------+ +--------+ +--------+ +--------+
```

> **Önemli not:** Facade, alt sistemlere erişimi tamamen yasaklamak zorunda değildir. İleri düzey bir istemci isterse doğrudan `InventoryService`'e erişebilir; Facade sadece en yaygın kullanım senaryosu için sadeleştirilmiş bir ön yüz sunar.

## 4. Java 25 ile Modern Uygulama

Java 25'te istek (`CheckoutRequest`) ve sonuç (`CheckoutResult`) modellerini `record` ile tanımlayıp, Facade içinde temiz constructor enjeksiyonuyla tüm alt sistemleri orkestre ederiz:

```java
package com.jdp.structural.facade;

import java.math.BigDecimal;
import java.util.Objects;

public record CheckoutRequest(
        String orderId,
        String customerId,
        String productId,
        int quantity,
        BigDecimal unitPrice,
        String shippingAddress
) {
    public CheckoutRequest {
        Objects.requireNonNull(orderId, "orderId boş olamaz");
        Objects.requireNonNull(customerId, "customerId boş olamaz");
        Objects.requireNonNull(productId, "productId boş olamaz");
        Objects.requireNonNull(unitPrice, "unitPrice boş olamaz");
        Objects.requireNonNull(shippingAddress, "shippingAddress boş olamaz");
    }

    public BigDecimal totalAmount() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
```

```java
package com.jdp.structural.facade;

public record CheckoutResult(
        boolean success,
        String orderId,
        String paymentRef,
        String trackingCode,
        String invoiceNo,
        String message
) {}
```

Ve 4 alt sistemi tek bir temiz akışın arkasında toplayan **Facade**:

```java
package com.jdp.structural.facade;

import java.math.BigDecimal;
import java.util.Objects;

public class OrderCheckoutFacade {

    private final InventoryService inventoryService;
    private final PaymentService paymentService;
    private final ShippingService shippingService;
    private final InvoiceService invoiceService;

    public OrderCheckoutFacade(
            InventoryService inventoryService,
            PaymentService paymentService,
            ShippingService shippingService,
            InvoiceService invoiceService
    ) {
        this.inventoryService = Objects.requireNonNull(inventoryService);
        this.paymentService = Objects.requireNonNull(paymentService);
        this.shippingService = Objects.requireNonNull(shippingService);
        this.invoiceService = Objects.requireNonNull(invoiceService);
    }

    public CheckoutResult placeOrder(CheckoutRequest request) {
        Objects.requireNonNull(request, "request boş olamaz");

        if (!inventoryService.reserveStock(request.productId(), request.quantity())) {
            return new CheckoutResult(
                    false,
                    request.orderId(),
                    null,
                    null,
                    null,
                    "Yetersiz stok: " + request.productId()
            );
        }

        BigDecimal total = request.totalAmount();
        String paymentRef = paymentService.charge(request.customerId(), total);
        String trackingCode = shippingService.scheduleDelivery(request.orderId(), request.shippingAddress());
        String invoiceNo = invoiceService.issueEInvoice(request.orderId(), request.customerId(), total);

        return new CheckoutResult(
                true,
                request.orderId(),
                paymentRef,
                trackingCode,
                invoiceNo,
                "Sipariş başarıyla tamamlandı"
        );
    }
}
```

İstemcinin gözünden tüm sipariş süreci artık **tek satır**:

```java
CheckoutResult result = facade.placeOrder(request);
```

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Özellik | Klasik Java | Modern Java 25 |
|---|---|---|
| Çoklu dönüş değeri | `CheckoutResult` için onlarca satırlık DTO + getter/setter | 6 satırlık immutable `record CheckoutResult(...)` |
| Metot parametre kalabalığı | `placeOrder(orderId, customerId, productId, qty, price, address)` | `CheckoutRequest` record'u ile okunaklı, doğrulanmış ve genişletilebilir parametre nesnesi |
| Hata/Başarı durumu | Bazen `null` dönme veya boolean flag | `CheckoutResult` record'u (daha ileri seviyede `sealed interface CheckoutOutcome permits Success, OutOfStock, PaymentFailed`!) |
| Bağımlılık yönetimi | Facade içinde `new InventoryService()` çağırmak (test edilemez!) | Constructor Injection ile birim testlerde sahte/gerçek alt sistem kolayca verilir |

## 6. Gerçek Hayattan & JDK Örnekleri

- **`java.nio.file.Files`:** `Files.readString(path)` tek satırda dosya açma, karakter seti çözme, tampon okuma ve kapatma alt sistemlerini gizler — mükemmel bir statik Facade!
- **`java.net.http.HttpClient`:** Soket açma, TLS el sıkışması, HTTP/2 frame yönetimi ve yönlendirmeleri tek bir `send()` çağrısının arkasına gizler.
- **Spring `JdbcTemplate` / `RestClient`:** JDBC bağlantı havuzu, `PreparedStatement`, `ResultSet` kapatma ve exception çevirme karmaşasını tek bir sade ön yüzde toplar.
- **Mikroservislerde API Gateway / BFF (Backend for Frontend):** Mobil uygulamanın 6 farklı mikroservise tek tek istek atması yerine tek bir gateway ile konuşması mimari ölçekte Facade'dır.

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

**Ne Zaman Kullanmalı?**
- Karmaşık bir kütüphaneye veya birden çok servisin sırayla çağrıldığı bir iş akışına sade bir giriş noktası sunmak istediğinde.
- Katmanlı mimaride (ör. Controller → Application Service/Facade → Domain Services) katmanlar arası bağımlılığı azaltmak istediğinde.

**Ne Zaman Uzak Durmalı?**
- Facade zamanla her şeyi yapan dev bir **God Object**'e (15 bağımlılıklı, 2000 satırlık sınıfa) dönüşüyorsa! Bu durumda sorumlulukları daha küçük, odaklanmış Facade'lara böl.
- Arkada zaten tek bir basit servis varsa, sırf pattern kullanmak için araya boş bir aktarıcı sınıf koyma.

## 8. Mini Meydan Okuma

1. `CheckoutResult` yerine bir `sealed interface CheckoutOutcome permits CheckoutSuccess, OutOfStockFailure` tasarla.
2. `OrderCheckoutFacade` içine ödeme başarısız olursa rezerve edilen stoğu geri iade eden (`releaseStock`) bir telafi (compensation / rollback) adımı ekle ve bunu JUnit 5 ile test et!
