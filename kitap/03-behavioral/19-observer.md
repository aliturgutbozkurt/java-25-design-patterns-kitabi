# Bölüm 19: Observer (Gözlemci)

> **Kategori:** Davranışsal (Behavioral) | **Zorluk:** Orta | **Kod:** `src/main/java/com/jdp/behavioral/observer/`

## 1. Günlük Hayattan Hikaye

Ramazan ayında mahalle fırınının önünde beklediğinizi düşünün. Sıcak pide ne zaman çıkacak belli değil. İki seçeneğiniz var:

1. **Sürekli sormak (Polling):** Her 30 saniyede bir fırıncıya "Abi pide çıktı mı? Abi şimdi çıktı mı?" diye sormak. Hem siz yorulursunuz hem fırıncı sinirlenir.
2. **Haber bekleme (Observer):** Fırıncının kapıdaki ziline abone olmak! Pide fırından çıktığı an fırıncı zile basar ve kapıda bekleyen **herkese** tek seferde haber gider.

Modern dünyada bunun dijital karşılığı e-ticaret uygulamalarındaki **"Fiyatı Düşünce Haber Ver"** veya **"Stoka Gelince Bildir"** butonudur. Siz her 5 dakikada bir sayfayı yenilemezsiniz; sisteme abone olursunuz, olay gerçekleştiğinde sistem sizi dürter.

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

Bir e-ticaret sisteminde ürün fiyatı düştüğünde şu işlemlerin tetiklenmesi gerektiğini düşünün:
- Mobil uygulamaya Push bildirimi at,
- Kullanıcılara e-posta gönder,
- Pazarlama ekibinin analitik servisine kayıt düş,
- SMS alarmı kuranlara mesaj yolla.

Observer olmasaydı, `ProductService.updatePrice(...)` metodu tüm bu servisleri doğrudan bilmek ve çağırmak zorunda kalırdı:

```java
// KÖTÜ ÖRNEK: Sıkı bağımlılık (Tight Coupling)
public void updatePrice(Product product, double newPrice) {
    product.setPrice(newPrice);
    emailService.sendPriceDrop(product);
    smsService.sendAlert(product);
    pushService.notifyUsers(product);
    analyticsService.track(product);
    // Yarın WhatsApp bildirimi eklenirse burayı yine değiştireceğiz!
}
```

Bu yaklaşım **Açık/Kapalı Prensibini (Open/Closed Principle)** yerle bir eder. Her yeni bildirim kanalı eklendiğinde çekirdek fiyat güncelleme kodu değişir, testler kırılır ve `ProductService` bir "tanrı sınıfına" dönüşür.

## 3. Çözüm ve Mimari Bakış

Observer tasarım deseni, **bire-çok (one-to-many)** bir abonelik mekanizması kurar. Yayıncı (`Publisher` / `EventBus`), dinleyicilerin kim olduğunu veya ne yaptığını bilmez; yalnızca "şu olay oldu" diye yayınlar.

```text
                        +-----------------------------+
                        |          EventBus           |
                        |  (Subject / Publisher)      |
                        |-----------------------------|
  MarketEvent --------> | + subscribe(type, listener) |
  (sealed interface)    | + subscribeAll(listener)    |
                        | + publish(event)            |
                        +--------------+--------------+
                                       |
               +-----------------------+-----------------------+
               |                       |                       |
               v                       v                       v
    +---------------------+ +---------------------+ +---------------------+
    |   PriceDropped      | |    BackInStock      | |   Global Audit      |
    |   Consumer<T>       | |    Consumer<T>      | | Consumer<MarketEvent|
    |  (Push / SMS)       | |  (E-posta Bildirim) | |  (Log / Analitik)   |
    +---------------------+ +---------------------+ +---------------------+
```

Java 25 ile bu mimariyi bir adım öteye taşıyoruz: Olayları bir `sealed interface` altında topluyor, abonelikleri `Consumer<T>` ile tip-güvenli (type-safe) hale getiriyor ve her abonelikten hafif bir `Subscription` tutamacı döndürerek bellek sızıntılarını (memory leak) önlüyoruz.

## 4. Java 25 ile Modern Uygulama

Önce sistemde dolaşabilecek tüm olayları kapalı bir hiyerarşide (`sealed interface`) ve `record` olarak tanımlayalım:

```java
package com.jdp.behavioral.observer;

public sealed interface MarketEvent
        permits MarketEvent.PriceDropped, MarketEvent.BackInStock, MarketEvent.FlashSaleStarted {

    record PriceDropped(String productName, double oldPrice, double newPrice) implements MarketEvent {
        public PriceDropped {
            if (productName == null || productName.isBlank()) {
                throw new IllegalArgumentException("Ürün adı boş olamaz.");
            }
            if (newPrice < 0 || oldPrice <= 0) {
                throw new IllegalArgumentException("Fiyatlar geçerli pozitif değerler olmalıdır.");
            }
        }

        public double discountPercent() {
            return Math.round(((oldPrice - newPrice) / oldPrice) * 1000.0) / 10.0;
        }
    }

    record BackInStock(String productName, int quantity) implements MarketEvent { ... }

    record FlashSaleStarted(String campaignName, int durationMinutes) implements MarketEvent { ... }
}
```

Abonelikten çıkmak için tek metotlu bir `@FunctionalInterface`:

```java
@FunctionalInterface
public interface Subscription {
    void unsubscribe();
}
```

Şimdi de thread-safe, tip-güvenli `EventBus` sınıfımız (Java 22+ ile gelen isimsiz değişken `_` kullanımına dikkat edin!):

```java
public final class EventBus {

    private final Map<Class<? extends MarketEvent>, List<Consumer<? extends MarketEvent>>> listeners =
            new ConcurrentHashMap<>();
    private final List<Consumer<MarketEvent>> globalListeners = new CopyOnWriteArrayList<>();

    public <T extends MarketEvent> Subscription subscribe(Class<T> eventType, Consumer<T> listener) {
        Objects.requireNonNull(eventType, "eventType boş olamaz");
        Objects.requireNonNull(listener, "listener boş olamaz");

        List<Consumer<? extends MarketEvent>> list =
                listeners.computeIfAbsent(eventType, _ -> new CopyOnWriteArrayList<>());
        list.add(listener);

        return () -> list.remove(listener);
    }

    public Subscription subscribeAll(Consumer<MarketEvent> listener) {
        Objects.requireNonNull(listener, "listener boş olamaz");
        globalListeners.add(listener);
        return () -> globalListeners.remove(listener);
    }

    @SuppressWarnings("unchecked")
    public <T extends MarketEvent> void publish(T event) {
        Objects.requireNonNull(event, "event boş olamaz");

        List<Consumer<? extends MarketEvent>> specific = listeners.getOrDefault(event.getClass(), List.of());
        for (Consumer<? extends MarketEvent> rawListener : specific) {
            ((Consumer<T>) rawListener).accept(event);
        }

        for (Consumer<MarketEvent> globalListener : globalListeners) {
            globalListener.accept(event);
        }
    }
}
```

Global bir dinleyici, gelen herhangi bir `MarketEvent`'i `EventFormatter.format(event)` içindeki **exhaustive switch** ile güvenle işleyebilir:

```java
public static String format(MarketEvent event) {
    return switch (event) {
        case MarketEvent.PriceDropped pd ->
                String.format("İNDİRİM: %s %.2f TL -> %.2f TL (%%%.1f indirim)",
                        pd.productName(), pd.oldPrice(), pd.newPrice(), pd.discountPercent());
        case MarketEvent.BackInStock(var product, var quantity) ->
                String.format("STOKTA: %s yeniden stokta (%d adet)", product, quantity);
        case MarketEvent.FlashSaleStarted(var campaign, var duration) ->
                String.format("FLAŞ KAMPANYA: %s başladı (%d dakika sürecek)", campaign, duration);
    };
}
```

Kullanım son derece akıcıdır:

```java
EventBus bus = new EventBus();

Subscription sub = bus.subscribe(MarketEvent.PriceDropped.class,
        e -> System.out.println("Push: " + e.productName() + " %" + e.discountPercent() + " düştü!"));

bus.publish(new MarketEvent.PriceDropped("Türk Kahvesi Makinesi", 2000.0, 1500.0));
sub.unsubscribe(); // Artık bildirim gitmez
```

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Özellik | Klasik GoF / Eski Java | Modern Java 25 |
|---|---|---|
| **Dinleyici Tanımı** | Her dinleyici için ayrı `class EmailObserver implements Observer` sınıfı | Tek satır lambda veya metot referansı (`Consumer<T>`) |
| **Olay Modelleme** | `Object arg` (Java'nın eski `java.util.Observer` sınıfı, cast zorunlu!) | `sealed interface` + `record` ile %100 tip-güvenli olaylar |
| **Abonelik İptali** | `subject.removeObserver(this)` referansı saklama zorunluluğu | `Subscription` tutamacı ile `sub.unsubscribe()` |
| **Exhaustive İşleme** | `instanceof` zincirleri ve unutulan tipler | Derleyici garantili `switch` pattern matching |

> **Önemli Tarih Notu:** `java.util.Observable` ve `java.util.Observer` Java 9'da **deprecated** (kullanımdan kaldırılmış) ilan edildi. Sebebi tip-güvensiz olması, `Observable`'ın sınıf (class) olması yüzünden çoklu kalıtımı engellemesi ve olay detaylarını taşıyamamasıydı.

## 6. Gerçek Hayattan & JDK Örnekleri

- **`java.util.concurrent.Flow` (Reactive Streams):** Java 9+ ile gelen asenkron, backpressure destekli modern Pub/Sub API'si.
- **`java.beans.PropertyChangeListener`:** Swing ve JavaBeans dünyasında özellik değişikliklerini dinleyen klasik Observer.
- **Spring Framework (`ApplicationEventPublisher` & `@EventListener`):** Kurumsal Java uygulamalarında modüller arası gevşek bağlı (loosely coupled) iletişimin belkemiği.
- **Apache Kafka / RabbitMQ:** Observer deseninin dağıtık sistemlere (mikroservislere) ölçeklenmiş hali.

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

**Ne zaman kullanmalı?**
- Bir nesnedeki durum değişikliğinin kaç farklı bileşeni etkileyeceğini önceden bilmiyorsanız.
- Bileşenler çalışma zamanında dinamik olarak dinlemeye başlayıp bırakabiliyorsa.
- Çekirdek iş mantığını (ör. sipariş oluşturma) yan etkilerden (e-posta, log, metrik) ayırmak istiyorsanız.

**Ne zaman uzak durmalı?**
- **Sıralama kritikse:** Observer'ların hangi sırayla çalışacağına bağımlı kod yazmayın.
- **Zincirleme reaksiyon (Event Storm) riski varsa:** A olayı B'yi, B olayı C'yi, C olayı tekrar A'yı tetikliyorsa hata ayıklamak kabusa döner.
- **Bellek sızıntısı (Lapsed Listener Problem):** Kısa ömürlü nesneler uzun ömürlü bir `EventBus`'a abone olup `unsubscribe()` çağırmazsa Garbage Collector onları temizleyemez!

## 8. Mini Meydan Okuma

`EventBus` sınıfına **asenkron yayın** yeteneği kazandırın: `publishAsync(T event)` metodu yazın ve her dinleyiciyi Java 25'in **Virtual Threads** (`Executors.newVirtualThreadPerTaskExecutor()`) altyapısıyla paralel çalıştırın. Bir dinleyici exception fırlatsa bile diğer dinleyicilerin çalışmaya devam ettiğini bir JUnit 5 testiyle kanıtlayın!
