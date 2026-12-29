# Bölüm 13: Chain of Responsibility (Sorumluluk Zinciri)

> **Kategori:** Davranışsal (Behavioral) | **Zorluk:** Orta | **Kod:** `src/main/java/com/jdp/behavioral/chain/`

---

## 1. Günlük Hayattan Hikaye

Bir yazılım şirketinde çalıştığınızı düşünün. Ekip olarak sabah kahvaltısı yaptınız ve 1.800 TL'lik bir fiş kestiniz. Bu fişi onaylatmak için doğrudan CFO'nun (Finans Direktörü) kapısını çalıp "Abi bizim serpme kahvaltıya bir imza atar mısın?" demezsiniz. Fişi önce **Takım Liderinize** gönderirsiniz; o kendi limiti (5.000 TL) dahilindeyse şak diye onaylar ve iş biter.

Peki ertesi hafta ekipçe 15.000 TL'lik bir teknoloji konferansına katılmanız gerekirse? Fiş yine Takım Liderine gider. Takım Lideri bakar: "Bu benim 5.000 TL'lik limitimi aşıyor, **Departman Müdürüne** paslıyorum." Departman Müdürü bakar, 25.000 TL limitinin içinde olduğu için onaylar. Ya 75.000 TL'lik bir bulut sunucu lisansı söz konusuysa? Takım Lideri -> Departman Müdürü -> **CFO** sırasıyla talep elden ele dolaşır. Hatta biri çıkıp "Kişisel tatil" faturasını masraf diye gönderirse CFO bunu politika gereği anında reddeder!

Buradaki büyü şudur: **Masrafı gönderen çalışan, o tutarı kimin onaylayacağını bilmek zorunda değildir.** Talebi zincirin ilk halkasına bırakır; talep kendi muhatabını bulana kadar zincir boyunca akar. İşte **Chain of Responsibility (Sorumluluk Zinciri)** tam olarak budur.

---

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

Sorumluluk Zinciri olmadan bu onay mekanizmasını yazdığınızı hayal edin. Tüm kurallar tek bir devasa `ExpenseService` sınıfının içine yığılırdı:

```java
// Kötü Tasarım: Her yeni yetkili veya kuralda büyüyen if-else canavarı
public String approve(ExpenseRequest req) {
    if (req.amount() <= 5_000) {
        return "Takım Lideri onayladı";
    } else if (req.amount() <= 25_000) {
        return "Departman Müdürü onayladı";
    } else if (req.category().equalsIgnoreCase("KİŞİSEL")) {
        return "CFO reddetti";
    } else if (req.amount() <= 100_000) {
        return "CFO onayladı";
    } else {
        return "Reddedildi";
    }
}
```

Bu kodun acıları hemen başlar:
- **Open/Closed Prensibi ihlali:** Yarın araya bir "Direktör (50.000 TL)" veya "Otomatik Sahtekarlık (Fraud) Kontrolü" eklemek istediğinizde ana metodu açıp ameliyat etmeniz gerekir.
- **Sıkı bağımlılık:** İstemci (çalışan ekranı), şirketin tüm onay hiyerarşisini ve limit kurallarını bilmek zorunda kalır.
- **Sıralama esnekliği yok:** Çalışma zamanında (runtime) farklı departmanlar için farklı onay zincirleri kuramazsınız.

---

## 3. Çözüm ve Mimari Bakış

Çözüm, her onay kuralını kendi başına sorumluluğu olan bağımsız bir **işleyici (Handler)** nesnesine dönüştürmek ve bu nesneleri birbirine zincirlemektir. Her halka şu iki karardan birini verir:
1. Talebi **kendisi sonuçlandırır** (onaylar veya reddeder).
2. Yetkisi yetmiyorsa **bir sonraki halkaya (`passToNext`)** devreder.

```text
  +--------------------+
  |   ExpenseRequest   | (id, employee, amount, category)
  +---------+----------+
            |
            v
  +--------------------+     amount > 5.000     +--------------------+
  |  TeamLeadApprover  | ---------------------> |  ManagerApprover   |
  |   (<= 5.000 TL)    |                        |   (<= 25.000 TL)   |
  +---------+----------+                        +---------+----------+
            |                                             |
            | onay                                        | amount > 25.000
            v                                             v
  +--------------------+                        +--------------------+
  |   ApprovalResult   | <--------------------- |    CfoApprover     |
  | Approved / Rejected|     onay veya red      | (<= 100.000 TL +   |
  +--------------------+                        |  politika kontrol) |
                                                +--------------------+
```

---

## 4. Java 25 ile Modern Uygulama

Java 25 ile bu deseni kurarken üç modern süper güçten yararlanıyoruz:
1. **`record` (`ExpenseRequest`):** Masraf talebi değişmez (immutable) bir değer nesnesi olarak tanımlanır, compact constructor içinde tutar doğrulaması yapılır.
2. **`sealed interface` (`ApprovalResult`):** Onay veya red sonucu kapalı bir tip hiyerarşisiyle modellenir; istemci tarafında `switch` ile eksiksiz (exhaustive) işlenebilir.
3. **Akıcı zincirleme (`linkWith`):** Halkalar tek satırda okunaklı biçimde birbirine bağlanır.

### Talep ve Sonuç Modelleri

```java
package com.jdp.behavioral.chain;

import java.util.Objects;

public record ExpenseRequest(
        String id,
        String employee,
        String description,
        double amount,
        String category
) {
    public ExpenseRequest {
        Objects.requireNonNull(id, "Talep ID boş olamaz");
        Objects.requireNonNull(employee, "Çalışan adı boş olamaz");
        Objects.requireNonNull(description, "Açıklama boş olamaz");
        Objects.requireNonNull(category, "Kategori boş olamaz");
        if (amount <= 0) {
            throw new IllegalArgumentException("Masraf tutarı sıfırdan büyük olmalıdır: " + amount);
        }
    }
}
```

```java
package com.jdp.behavioral.chain;

public sealed interface ApprovalResult {

    String approver();

    record Approved(String approver, String note) implements ApprovalResult {
    }

    record Rejected(String approver, String reason) implements ApprovalResult {
    }
}
```

### Temel İşleyici ve Somut Halkalar

```java
package com.jdp.behavioral.chain;

public abstract class ExpenseHandler {

    private ExpenseHandler next;

    public ExpenseHandler linkWith(ExpenseHandler next) {
        this.next = next;
        return next;
    }

    public abstract ApprovalResult handle(ExpenseRequest request);

    protected ApprovalResult passToNext(ExpenseRequest request) {
        if (next == null) {
            return new ApprovalResult.Rejected(
                    "Sistem",
                    "Talebi onaylayabilecek yetkili bulunamadı (Tutar: %.2f TL)".formatted(request.amount())
            );
        }
        return next.handle(request);
    }
}
```

```java
package com.jdp.behavioral.chain;

public final class TeamLeadApprover extends ExpenseHandler {

    private static final double LIMIT = 5_000.0;

    @Override
    public ApprovalResult handle(ExpenseRequest request) {
        if (request.amount() <= LIMIT) {
            return new ApprovalResult.Approved(
                    "Takım Lideri",
                    "%.2f TL tutarındaki '%s' masrafı onaylandı.".formatted(request.amount(), request.description())
            );
        }
        return passToNext(request);
    }
}
```

```java
package com.jdp.behavioral.chain;

import java.util.Locale;
import java.util.Set;

public final class CfoApprover extends ExpenseHandler {

    private static final double LIMIT = 100_000.0;
    private static final Locale TR = Locale.of("tr", "TR");
    private static final Set<String> BLOCKED_CATEGORIES = Set.of("KİŞİSEL", "LÜKS");

    @Override
    public ApprovalResult handle(ExpenseRequest request) {
        if (BLOCKED_CATEGORIES.contains(request.category().toUpperCase(TR))) {
            return new ApprovalResult.Rejected(
                    "CFO",
                    "'%s' kategorisindeki harcamalar şirket politikası gereği reddedildi."
                            .formatted(request.category())
            );
        }
        if (request.amount() <= LIMIT) {
            return new ApprovalResult.Approved(
                    "CFO",
                    "%.2f TL tutarındaki stratejik masraf CFO tarafından onaylandı.".formatted(request.amount())
            );
        }
        return passToNext(request);
    }
}
```

> **Türkçe Locale İpucu:** `Locale.of("tr", "TR")` kullanımı Java 19+ ile gelen modern fabrikadır. `"kişisel".toUpperCase(TR)` yazmadığınızda İngilizce sistemlerde `"i"` harfi `"I"` olur ve `"KİŞİSEL"` eşleşmesi sessizce bozulur!

### Zincirin Kurulması ve Kullanımı

```java
ExpenseHandler chain = new TeamLeadApprover();
chain.linkWith(new ManagerApprover())
     .linkWith(new CfoApprover());

ApprovalResult result = chain.handle(
        new ExpenseRequest("REQ-3", "Zeynep", "Sunucu lisansı", 75_000, "ALTYAPI")
);

String summary = switch (result) {
    case ApprovalResult.Approved(var who, var note) -> "ONAY (%s): %s".formatted(who, note);
    case ApprovalResult.Rejected(var who, var reason) -> "RED (%s): %s".formatted(who, reason);
};
```

---

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Özellik | Klasik Java (Java 8 Öncesi) | Modern Java 25 |
|---|---|---|
| **Talep nesnesi** | Getter/setter/equals/hashCode dolu 80 satırlık POJO | 10 satırlık immutable `record` + compact constructor doğrulaması |
| **Sonuç tipi** | `boolean` veya `null` dönen belirsiz dönüşler | `sealed interface ApprovalResult` ile tip-güvenli `Approved` / `Rejected` |
| **Sonuç işleme** | `if (res.isApproved()) ... else ...` | Exhaustive `switch` + record deconstruction |
| **Kısa zincirler** | Her kural için yeni alt sınıf zorunluluğu | Basit durumlarda `UnaryOperator` veya `Function.andThen` ile fonksiyonel boru hattı kurulabilir |

---

## 6. Gerçek Hayattan & JDK Örnekleri

- **Jakarta Servlet `FilterChain`:** Gelen bir HTTP isteği sırasıyla `LoggingFilter` -> `AuthFilter` -> `CompressionFilter` -> `Servlet` zincirinden geçer. Her filtre `chain.doFilter(req, res)` diyerek topu sıradakine atar.
- **Spring Security `SecurityFilterChain`:** Kimlik doğrulama, CORS, CSRF ve yetkilendirme kontrollerinin tamamı bu desen üzerine kuruludur.
- **`java.util.logging.Logger`:** Bir log kaydı önce kendi `Handler`'ına, ardından `useParentHandlers` açıksa üst (parent) `Logger`'a iletilir.
- **Netty `ChannelPipeline`:** Ağ paketleri zincir halindeki `ChannelHandler` halkalarından geçerek çözülür ve işlenir.

---

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

**Ne Zaman Kullanmalı?**
- Bir isteği işleyebilecek birden fazla aday varsa ve hangisinin işleyeceği çalışma zamanında belli oluyorsa.
- Doğrulama, yetkilendirme, loglama veya onay gibi aşamaları sıralı ve tak-çıkar (pluggable) hale getirmek istiyorsanız.
- Göndericiyi alıcı sınıflardan tamamen soyutlamak istiyorsanız.

**Ne Zaman Uzak Durmalı?**
- İsteğin hangi sınıfa gideceği zaten baştan belliyse (doğrudan metot çağırın, zincir kurup hata ayıklamayı zorlaştırmayın).
- Zincir çok uzayıp 20-30 halkaya çıkarsa stack trace okumak ve performans takibi zorlaşır.
- İsteğin mutlaka işlenmesi gerekiyorsa, zincirin sonuna mutlaka bir varsayılan (fallback) halka eklediğinizden emin olun.

---

## 8. Mini Meydan Okuma

1. Mevcut onay zincirine 100.000 TL üzerindeki ve 500.000 TL'ye kadar olan yatırımları onaylayan bir `BoardApprover` (Yönetim Kurulu) halkası ekleyin.
2. Zincirin **en başına** bir `FraudCheckHandler` yerleştirin: Aynı tutar 50.000 TL'den büyük ve açıklama boşluk/anlamsızsa talebi Takım Liderine bile gitmeden reddetsin.
3. Bonus: `ExpenseHandler` soyut sınıfını hiç kullanmadan, sadece `List<Function<ExpenseRequest, Optional<ApprovalResult>>>` ile aynı zinciri fonksiyonel olarak nasıl yazardınız? İki yaklaşımın okunabilirliğini karşılaştırın!
