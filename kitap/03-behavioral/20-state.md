# Bölüm 20: State (Durum Makinesi)

> **Kategori:** Davranışsal (Behavioral) | **Zorluk:** Orta | **Kod:** `src/main/java/com/jdp/behavioral/state/`

## 1. Günlük Hayattan Hikaye

Akşam yemeği için uygulamadan kebap söylediniz. Siparişiniz şu aşamalardan geçer:
1. **Onay Bekliyor (`Pending`):** Restoran henüz görmedi. Bu aşamada iptal edebilirsiniz.
2. **Hazırlanıyor (`Preparing`):** Usta şişi ateşe koydu. Henüz yola çıkmadığı için (belki restoran onayıyla) iptal edilebilir ama "teslim edildi" denemez.
3. **Yolda (`OnTheWay`):** Kurye motorla kapınıza geliyor. Artık siparişi iptal edemezsiniz; tek geçerli geçiş "Teslim Edildi"dir.
4. **Teslim Edildi (`Delivered`):** Afiyet olsun! Artık ne kurye atanabilir ne de iptal edilebilir.

Bir siparişin **hangi işlemlere izin verdiği**, tamamen o an **hangi durumda olduğuna** bağlıdır. İşte State (Durum) tasarım deseni tam olarak bu hayat döngüsünü kurallara bağlar.

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

Durumları basit bir `String status` veya `enum` ile tutup her metotta dev `if-else` blokları yazmak en yaygın başlangıç hatasıdır:

```java
// KÖTÜ ÖRNEK: Spagetti if-else ve tutarsız alanlar (Null Cehennemi)
public class BadOrder {
    private String status; // "PENDING", "PREPARING", "ON_THE_WAY", "DELIVERED"
    private String courierName;   // Pending iken null!
    private String cancelReason;  // Delivered iken null!
    private String receivedBy;    // Yoldayken null!

    public void cancel(String reason) {
        if ("PENDING".equals(status) || "PREPARING".equals(status)) {
            this.status = "CANCELLED";
            this.cancelReason = reason;
        } else if ("ON_THE_WAY".equals(status)) {
            throw new IllegalStateException("Yoldaki sipariş iptal edilemez!");
        } else if ("DELIVERED".equals(status)) {
            throw new IllegalStateException("Teslim edilmiş sipariş iptal edilemez!");
        }
        // Yeni bir durum (ör. REFUNDED) eklenince tüm metotlardaki if'leri tek tek bul!
    }
}
```

Burada iki büyük facia var:
1. **Geçersiz veri durumları mümkün:** `status = "PENDING"` iken `courierName` alanının dolu olması teorik olarak mümkün!
2. **Yeni durum eklemek korkutucu:** Sisteme `REFUNDED` (İade Edildi) durumu eklendiğinde, kod tabanındaki 15 farklı `if-else` bloğundan birini unutmanız işten bile değil.

## 3. Çözüm ve Mimari Bakış

State deseni her durumu kendi tipine ayırır. Java 25'te ise bunu **cebirsel veri tipleri (ADT)** ile şahane bir seviyeye çıkarıyoruz:
- Her durum bir `record` olarak yalnızca **kendi geçerli verisini** taşır (`OnTheWay` kurye adını taşır, `Pending` taşımaz!).
- Durum geçişleri tek bir saf (pure) `transition(OrderState, OrderEvent)` fonksiyonunda **exhaustive switch** ile tanımlanır.

```text
  +----------+  Confirm   +-----------+  Dispatch  +----------+  CompleteDelivery  +-----------+
  | Pending  | ---------> | Preparing | ---------> | OnTheWay | -----------------> | Delivered |
  +----+-----+            +-----+-----+            +----------+                    +-----------+
       |                        |
       | Cancel                 | Cancel
       v                        v
  +-----------------------------------+
  |             Cancelled             |
  +-----------------------------------+
```

## 4. Java 25 ile Modern Uygulama

Önce durumları (`OrderState`) ve olayları (`OrderEvent`) `sealed interface` + `record` ikilisiyle tanımlayalım. "Geçersiz durumları temsil edilemez kılmak" (Make Illegal States Unrepresentable) ilkesi burada hayat buluyor:

```java
package com.jdp.behavioral.state;

public sealed interface OrderState
        permits OrderState.Pending,
                OrderState.Preparing,
                OrderState.OnTheWay,
                OrderState.Delivered,
                OrderState.Cancelled {

    String orderId();

    record Pending(String orderId, double amount) implements OrderState {}
    record Preparing(String orderId, String kitchenNote) implements OrderState {}
    record OnTheWay(String orderId, String courierName) implements OrderState {}
    record Delivered(String orderId, String receivedBy) implements OrderState {}
    record Cancelled(String orderId, String reason) implements OrderState {}
}
```

Olaylar (`OrderEvent`) da aynı şekilde kapalı bir kümedir:

```java
public sealed interface OrderEvent
        permits OrderEvent.Confirm,
                OrderEvent.Dispatch,
                OrderEvent.CompleteDelivery,
                OrderEvent.Cancel {

    record Confirm(String kitchenNote) implements OrderEvent {}
    record Dispatch(String courierName) implements OrderEvent {}
    record CompleteDelivery(String receivedBy) implements OrderEvent {}
    record Cancel(String reason) implements OrderEvent {}
}
```

Şimdi tüm geçiş matrisini tek bakışta okuyabildiğimiz `OrderStateMachine`:

```java
public static OrderState transition(OrderState current, OrderEvent event) {
    Objects.requireNonNull(current, "Mevcut durum boş olamaz");
    Objects.requireNonNull(event, "Olay boş olamaz");

    return switch (current) {
        case OrderState.Pending(var id, _) -> switch (event) {
            case OrderEvent.Confirm(var note) -> new OrderState.Preparing(id, note);
            case OrderEvent.Cancel(var reason) -> new OrderState.Cancelled(id, reason);
            case OrderEvent.Dispatch _, OrderEvent.CompleteDelivery _ ->
                    throw new IllegalStateException("Onaylanmamış sipariş yola çıkarılamaz veya teslim edilemez.");
        };
        case OrderState.Preparing(var id, _) -> switch (event) {
            case OrderEvent.Dispatch(var courier) -> new OrderState.OnTheWay(id, courier);
            case OrderEvent.Cancel(var reason) -> new OrderState.Cancelled(id, reason);
            case OrderEvent.Confirm _ ->
                    throw new IllegalStateException("Sipariş zaten hazırlanıyor.");
            case OrderEvent.CompleteDelivery _ ->
                    throw new IllegalStateException("Yola çıkmamış sipariş teslim edilemez.");
        };
        case OrderState.OnTheWay(var id, _) -> switch (event) {
            case OrderEvent.CompleteDelivery(var receiver) -> new OrderState.Delivered(id, receiver);
            case OrderEvent.Cancel _, OrderEvent.Confirm _, OrderEvent.Dispatch _ ->
                    throw new IllegalStateException("Yoldaki sipariş yalnızca teslim edilebilir; iptal edilemez.");
        };
        case OrderState.Delivered(var id, _) ->
                throw new IllegalStateException("Teslim edilmiş sipariş (%s) üzerinde işlem yapılamaz.".formatted(id));
        case OrderState.Cancelled(var id, _) ->
                throw new IllegalStateException("İptal edilmiş sipariş (%s) üzerinde işlem yapılamaz.".formatted(id));
    };
}
```

Bağlam (`Order`) sınıfı ise mevcut durumu ve denetim izi (history) listesini tutar:

```java
Order order = new Order("SIP-101", 245.50);
order.apply(new OrderEvent.Confirm("Acısız olsun"));
order.apply(new OrderEvent.Dispatch("Mehmet Kurye"));
order.apply(new OrderEvent.CompleteDelivery("Ayşe Yılmaz"));
System.out.println(order.statusSummary());
// Çıktı: Sipariş #SIP-101 teslim edildi - Teslim alan: Ayşe Yılmaz
```

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Özellik | Klasik GoF State | Modern Java 25 Sealed State Machine |
|---|---|---|
| **Geçiş Kuralları Nerede?** | 5 ayrı `State` sınıfının içine dağılmış durumda; büyük resmi görmek zor | Tek bir `transition()` metodunda, tablo gibi okunur |
| **Derleyici Kontrolü** | Yeni durum eklenince unutulan geçişler runtime'da patlar | Yeni durum/olay eklenince derleyici eksik `case`'leri **derleme hatası** olarak verir |
| **Veri Bütünlüğü** | Context sınıfında bir sürü nullable alan | Her `record` yalnızca kendi durumuna ait alanları taşır |
| **Değişmezlik (Immutability)** | Mutable context nesnesi üzerinde mutasyon | Her geçiş yeni, değişmez bir `OrderState` üretir (Event Sourcing'e hazır!) |

## 6. Gerçek Hayattan & JDK Örnekleri

- **`Thread.State` (JDK):** Java'da her iş parçacığı `NEW`, `RUNNABLE`, `BLOCKED`, `WAITING`, `TIMED_WAITING`, `TERMINATED` durumları arasında geçiş yapar.
- **TCP Bağlantı Yaşam Döngüsü:** `LISTEN` -> `SYN_RECEIVED` -> `ESTABLISHED` -> `FIN_WAIT` -> `CLOSED`.
- **Spring Statemachine:** Ödeme, kredi onayı ve e-ticaret sipariş akışlarını yönetmek için kullanılan kurumsal kütüphane.
- **Oyun Geliştirme:** Bir karakterin `Idle`, `Running`, `Jumping`, `Attacking` durumlarının yönetilmesi.

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

**Ne zaman kullanmalı?**
- Bir nesnenin davranışı iç durumuna göre kökten değişiyorsa (sipariş, abonelik, belge onay akışı, ödeme).
- Geçersiz durum geçişlerini kesin olarak engellemek ve denetim geçmişi tutmak istiyorsanız.
- 3 veya daha fazla durum ve aralarında karmaşık geçiş kuralları varsa.

**Ne zaman uzak durmalı?**
- Yalnızca 2 basit durum varsa (ör. `aktif` / `pasif` bir `boolean` bayrak) — tam bir durum makinesi kurmak gereksiz karmaşıklıktır.
- Durumlar arasında kural kısıtlaması yoksa (her durumdan her duruma serbestçe geçilebiliyorsa).

## 8. Mini Meydan Okuma

`OrderState` içine yeni bir durum ekleyin: `Refunded(String orderId, double refundedAmount)` ve `OrderEvent` içine `Refund(double amount)` ekleyin. Kural şu olsun: Yalnızca `Delivered` durumundaki bir sipariş iade (`Refunded`) edilebilir. Kodu eklediğinizde derleyicinin `OrderStateMachine` içinde sizi tam olarak hangi satırlarda uyardığını gözlemleyin!
