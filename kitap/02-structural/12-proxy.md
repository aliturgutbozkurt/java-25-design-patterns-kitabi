# Bölüm 12: Proxy (Vekil / Kapıdaki Güvenlik)

> **Kategori:** Yapısal (Structural) | **Zorluk:** Orta | **Kod:** `src/main/java/com/jdp/structural/proxy/`

## 1. Günlük Hayattan Hikaye

Büyük bir holdingin CEO'suyla görüşmek istiyorsun. Doğrudan kapıyı çalıp odasına dalabilir misin? Hayır! Önce kapıda **CEO'nun Asistanı** (veya binanın girişindeki **Güvenlik Görevlisi**) vardır.

Asistan seninle konuştuğunda üç çok akıllı iş yapar:
1. **Yetki Kontrolü (Protection Proxy):** "Randevunuz veya yetkiniz yoksa CEO'yu göremezsiniz!"
2. **Hazır Cevap / Önbellek (Caching Proxy):** "Geçen çeyrek raporu mu lazım? CEO'yu hiç meşgul etmeyeyim, kopyası bende hazır, buyurun!"
3. **Tembel Başlatma (Virtual / Lazy Proxy):** "CEO şu an toplantıda; gerçekten sadece onun çözebileceği yetkili bir talep gelmedikçe onu içeri çağırmıyorum."

İşte **Proxy Pattern**, gerçek bir nesnenin önüne geçen, onunla **birebir aynı arayüzü** konuşan ve ona giden erişimi kontrol eden akıllı bir vekildir.

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

Ağır SQL sorguları çalıştıran bir `DatabaseReportService` sınıfımız olduğunu düşünelim.
- Yetkisiz bir `GUEST` kullanıcı bu servisi çağırırsa gizli finansal raporlar sızar.
- Servis daha uygulama açılırken ağır bağlantı havuzunu kurarsa, hiç rapor istenmeyen günlerde bile kaynak tüketir.
- Aynı `"Q1-2026"` raporu 500 kez istendiğinde veritabanı 500 kez yorulur.

Eğer yetkilendirme, önbellekleme ve lazy başlatma kodlarını doğrudan `DatabaseReportService` içine tıkıştırırsak:
- **Tek Sorumluluk İlkesi (SRP)** parçalanır: Veritabanı sorgusu yazan sınıf aynı zamanda güvenlik duvarı ve önbellek yöneticisi olur.
- Üstelik o sınıf 3. parti bir kütüphaneden geliyorsa içine hiç dokunamazsın!

## 3. Çözüm ve Mimari Bakış

İstemci sadece `ReportService` arayüzünü tanır. Biz gerçek servisin (`DatabaseReportService`) önüne aynı arayüzü uygulayan `SecureCachingReportProxy` koyarız. Vekil önce yetkiyi denetler, sonra önbelleğe bakar, en son gerekirse gerçek servisi **tembel (lazy)** şekilde ayağa kaldırıp çağırır.

```text
+------------+   fetchReport(id, user)    +---------------------------+
|  İstemci   | -------------------------> |       <<interface>>       |
+------------+                            |       ReportService       |
                                          +---------------------------+
                                                 ^              ^
                                                 |              |
                           +---------------------+              +---------------------+
                           |                                                          |
            +----------------------------------+                      +-------------------------------+
            |    SecureCachingReportProxy      |                      |     DatabaseReportService     |
            |----------------------------------|   ilk yetkili        |         (RealSubject)         |
            | 1. Protection (GUEST engelle)    |   cache-miss'te      |-------------------------------|
            | 2. Caching (ConcurrentHashMap)   | -------------------> | + fetchReport(id, user)       |
            | 3. Virtual/Lazy (Supplier<...>)  |   oluştur & çağır    |   (Maliyetli DB sorgusu)      |
            +----------------------------------+                      +-------------------------------+
```

## 4. Java 25 ile Modern Uygulama

Önce modellerimiz ve ortak `ReportService` arayüzü:

```java
package com.jdp.structural.proxy;

public enum Role {
    ADMIN, ANALYST, GUEST
}
```

```java
package com.jdp.structural.proxy;

import java.util.Objects;

public record UserContext(String username, Role role) {
    public UserContext {
        Objects.requireNonNull(username, "username boş olamaz");
        Objects.requireNonNull(role, "role boş olamaz");
    }
}
```

```java
package com.jdp.structural.proxy;

public record Report(String id, String title, String content) {}
```

```java
package com.jdp.structural.proxy;

public interface ReportService {
    Report fetchReport(String reportId, UserContext requester);
}
```

Gerçek servis (`RealSubject`):

```java
package com.jdp.structural.proxy;

import java.util.concurrent.atomic.AtomicInteger;

public class DatabaseReportService implements ReportService {

    private final AtomicInteger queryCount = new AtomicInteger(0);

    @Override
    public Report fetchReport(String reportId, UserContext requester) {
        queryCount.incrementAndGet();
        return new Report(
                reportId,
                "Finansal Rapor #" + reportId,
                "Gelir özeti ve nakit akışı (" + reportId + ")"
        );
    }

    public int queryCount() {
        return queryCount.get();
    }
}
```

Ve üç Proxy rolünü (Protection + Virtual/Lazy + Caching) tek bir temiz sınıfta birleştiren `SecureCachingReportProxy`:

```java
package com.jdp.structural.proxy;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Supplier;

public class SecureCachingReportProxy implements ReportService {

    private final Supplier<ReportService> realServiceSupplier;
    private volatile ReportService realService;
    private final ConcurrentMap<String, Report> cache = new ConcurrentHashMap<>();

    public SecureCachingReportProxy(Supplier<ReportService> realServiceSupplier) {
        this.realServiceSupplier = Objects.requireNonNull(realServiceSupplier, "realServiceSupplier boş olamaz");
    }

    @Override
    public Report fetchReport(String reportId, UserContext requester) {
        Objects.requireNonNull(reportId, "reportId boş olamaz");
        Objects.requireNonNull(requester, "requester boş olamaz");

        if (requester.role() == Role.GUEST) {
            throw new SecurityException("Yetkisiz erişim: " + requester.username() + " raporları görüntüleyemez.");
        }

        return cache.computeIfAbsent(reportId, id -> getOrCreateRealService().fetchReport(id, requester));
    }

    private ReportService getOrCreateRealService() {
        ReportService local = realService;
        if (local == null) {
            synchronized (this) {
                local = realService;
                if (local == null) {
                    local = Objects.requireNonNull(realServiceSupplier.get(), "Gerçek servis null döndü");
                    realService = local;
                }
            }
        }
        return local;
    }

    public boolean isRealServiceInitialized() { return realService != null; }
    public int cachedReportCount() { return cache.size(); }
}
```

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Özellik | Klasik Java | Modern Java 25 |
|---|---|---|
| Lazy başlatma | Proxy içinde `new DatabaseReportService()` sabit kodlanırdı | `Supplier<ReportService>` enjeksiyonu ile hem tembel başlatma hem %100 test edilebilirlik |
| Önbellek kilitleme | Tüm metodu `synchronized` yapıp diğer thread'leri bekletmek | `ConcurrentHashMap.computeIfAbsent` ile anahtar bazlı yüksek eşzamanlılık |
| Veri taşıyıcılar | `UserContext` ve `Report` için ağır sınıflar | Immutable `record` sınıfları |
| Proxy vs Decorator farkı | İkisi de aynı arayüzü sarar — fark niyettedir! | **Decorator** dışarıdan verilen nesneye *yeni davranış* ekler; **Proxy** gerçek nesneye *erişimi ve yaşam döngüsünü* yönetir |

## 6. Gerçek Hayattan & JDK Örnekleri

- **Spring Framework (`@Transactional`, `@Cacheable`, `@PreAuthorize`):** Spring'in neredeyse tüm sihri Proxy Pattern'dır! Bir metoda `@Transactional` yazdığında Spring o bean'in önüne bir Proxy koyar; metot başlamadan transaction açar, bitince commit eder.
- **Hibernate / JPA Lazy Loading:** `order.getCustomer()` dediğinde ilk anda elindeki nesne gerçek `Customer` değil, bir Hibernate Proxy'sidir; ancak bir alanına dokunduğunda veritabanına `SELECT` atar.
- **`java.lang.reflect.Proxy`:** JDK'nın kendi dinamik proxy mekanizması, çalışma zamanında herhangi bir arayüz için anında vekil üretebilir.
- **Reverse Proxy (Nginx / Envoy):** Ağ düzeyinde istemci ile backend sunucular arasında durup önbellekleme, TLS sonlandırma ve güvenlik sağlar.

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

**Ne Zaman Kullanmalı?**
- Pahalı bir kaynağı yalnızca gerçekten gerektiğinde oluşturmak istediğinde (**Virtual Proxy**).
- Mevcut bir servisin önüne yetkilendirme (**Protection Proxy**), önbellekleme (**Caching Proxy**), hız sınırlama (rate limiting) veya denetim kaydı (audit logging) eklemek istediğinde.
- Uzaktaki bir servise ağ çağrısını yerel metot gibi göstermek istediğinde (**Remote Proxy**).

**Ne Zaman Uzak Durmalı?**
- Proxy katmanı iş mantığına dönüşmeye başladıysa (Proxy sadece erişim kontrolü / altyapısal kesişen ilgileri yönetmelidir).
- Çok fazla şeffaf proxy zinciri hatayı gizliyorsa (ör. Spring'de aynı sınıf içinden `this.metot()` çağrısının Proxy'yi atlaması gibi tuzaklara dikkat!).

## 8. Mini Meydan Okuma

1. `SecureCachingReportProxy` sınıfına basit bir **TTL (Time-To-Live)** önbellek süresi ekle: Örneğin bir rapor önbellekte 5 saniyeden fazla kaldıysa tekrar gerçek servisten çekilsin (`Instant.now()` + `Clock` enjeksiyonu ile test edilebilir yap!).
2. Ayrıca bir `invalidate(String reportId)` metodu ekleyip sadece `Role.ADMIN` kullanıcılarının önbelleği temizleyebilmesini sağla.
