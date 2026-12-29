# Bölüm 01: Singleton (Tekil Nesne)

> **Kategori:** Yaratımsal (Creational) | **Zorluk:** Kolay (ama doğru uygulaması ince detaylı!) | **Kod:** `src/main/java/com/jdp/creational/singleton/`

---

## 1. Günlük Hayattan Hikaye

Bir ülkede **Merkez Bankası** kaç tane olur? Tabii ki **bir tane**!
Düşünün: İstanbul'da ayrı, Ankara'da ayrı, İzmir'de ayrı üç farklı Merkez Bankası olsaydı ve her biri kendi kafasına göre faiz belirleyip para bassaydı, ekonomi 10 dakikada çökerdi. Herkesin tek bir yetkili kaynağa bakması gerekir.

Aynı şekilde büyük bir yazılımda da bazen **uygulama genelinde yalnızca tek bir örneği (instance)** olması gereken kaynaklar vardır:
- Uygulama yapılandırma yöneticisi (`AppConfigManager`)
- Sıralı denetim numarası üreticisi (`AuditSequenceGenerator`)
- Bağlantı havuzu (Connection Pool) veya donanım sürücü yöneticisi

İşte **Singleton**, bir sınıftan bellekte **sadece tek bir nesne** üretilmesini garanti eden ve bu tek nesneye global bir erişim noktası sunan tasarım kalıbıdır.

---

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

Her servisin kendi kafasına göre `new AppConfigManager()` veya `new AuditSequenceGenerator()` oluşturduğunu düşünün:

1. **Tutarsız Durum (Inconsistent State):** Ödeme servisi `http.timeout.ms` ayarını `10000` yapar, ama sipariş servisinin elindeki ayrı nesne hâlâ `5000` okur.
2. **Çakışan Kimlikler:** İki farklı `AuditSequenceGenerator` örneği aynı anda `AUD-000001` üretir ve veritabanında `UNIQUE CONSTRAINT` hatası patlar.
3. **Gereksiz Kaynak Tüketimi:** Dosyadan veya ortam değişkenlerinden ayar okuyan ağır bir nesne her istekte yeniden oluşturulursa hem bellek hem CPU israfı olur.

---

## 3. Çözüm ve Mimari Bakış

Singleton üç kural üzerine kuruludur:
1. Dışarıdan `new` çağrısını engelle (`private` constructor veya `enum`).
2. Tekil örneği sınıfın içinde güvenli (thread-safe) şekilde sakla.
3. Bu örneğe erişmek için tek bir statik kapı sun (`INSTANCE` veya `getInstance()`).

```text
┌──────────────────────────────────────────────────────────┐
│                 Uygulama Bileşenleri                     │
│  [OrderService]    [PaymentService]    [AuditService]    │
└────────┬──────────────────┬──────────────────┬───────────┘
         │                  │                  │
         └──────────────────┼──────────────────┘
                            ▼
          ┌────────────────────────────────────┐
          │   <<Singleton>>                    │
          │   AppConfigManager / Holder        │
          ├────────────────────────────────────┤
          │ - INSTANCE (tekil & thread-safe)   │
          │ - private constructor              │
          ├────────────────────────────────────┤
          │ + getInstance() / INSTANCE         │
          │ + get(key) / set(key, val)         │
          └────────────────────────────────────┘
```

Java'da Singleton'ı **doğru** uygulamanın iki altın standardı ve Java 25 ile gelen çok kritik bir modern alternatifi vardır:
1. **Enum Singleton:** Reflection ve Serialization saldırılarına karşı JVM garantili en güvenli yöntem.
2. **Initialization-on-Demand Holder (Bill Pugh):** Tembel (lazy) başlatma gerektiğinde, `synchronized` kilidine hiç ihtiyaç duymadan thread-safe çalışan klasik yöntem.
3. **Java 25 `ScopedValue` (JEP 506):** İstek bazlı (per-request) veya kiracı bazlı (multi-tenant) bağlam taşımak için Singleton veya `ThreadLocal` yerine kullanılması gereken modern yaklaşım!

---

## 4. Java 25 ile Modern Uygulama

### A) Enum Singleton (`AppConfigManager.java`)

Joshua Bloch'un *Effective Java* kitabında "tek elemanlı enum, Singleton yazmanın en iyi yoludur" dediği yaklaşım:

```java
package com.jdp.creational.singleton;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public enum AppConfigManager {
    INSTANCE;

    private final Map<String, String> settings = new ConcurrentHashMap<>();

    AppConfigManager() {
        loadDefaults();
    }

    private void loadDefaults() {
        settings.put("app.name", "Java 25 Design Patterns");
        settings.put("app.locale", "tr-TR");
        settings.put("http.timeout.ms", "5000");
    }

    public String get(String key) {
        Objects.requireNonNull(key, "Ayar anahtarı null olamaz");
        return settings.get(key);
    }

    public String getOrDefault(String key, String defaultValue) {
        Objects.requireNonNull(key, "Ayar anahtarı null olamaz");
        return settings.getOrDefault(key, defaultValue);
    }

    public void set(String key, String value) {
        Objects.requireNonNull(key, "Ayar anahtarı null olamaz");
        Objects.requireNonNull(value, "Ayar değeri null olamaz");
        settings.put(key, value);
    }

    public void resetDefaults() {
        settings.clear();
        loadDefaults();
    }
}
```

### B) Lazy & Lock-Free Holder Singleton (`AuditSequenceGenerator.java`)

`Holder` iç sınıfı, yalnızca `getInstance()` ilk kez çağrıldığında JVM tarafından yüklenir. JVM sınıf yükleme süreci doğası gereği thread-safe olduğu için `synchronized` kilidi gerekmez:

```java
package com.jdp.creational.singleton;

import java.util.concurrent.atomic.AtomicLong;

public final class AuditSequenceGenerator {

    private final AtomicLong counter = new AtomicLong(0);

    private AuditSequenceGenerator() {
    }

    private static final class Holder {
        private static final AuditSequenceGenerator INSTANCE = new AuditSequenceGenerator();
    }

    public static AuditSequenceGenerator getInstance() {
        return Holder.INSTANCE;
    }

    public String nextAuditId() {
        long seq = counter.incrementAndGet();
        return "AUD-%06d".formatted(seq);
    }

    public long currentCount() {
        return counter.get();
    }
}
```

### C) Java 25 `ScopedValue` ile Global Durumdan Kurtulmak (`TenantContext.java`)

Pek çok geliştirici "Şu anki kullanıcıyı veya kiracıyı (tenant) her yere parametre geçmeyeyim" diyerek Singleton veya `ThreadLocal` kullanır. Java 25'te kesinleşen **`ScopedValue` (JEP 506)**, özellikle **Virtual Threads** çağında bunun çok daha temiz ve güvenli halidir:

```java
package com.jdp.creational.singleton;

import java.util.Objects;
import java.util.concurrent.Callable;

public final class TenantContext {

    private static final ScopedValue<String> CURRENT_TENANT = ScopedValue.newInstance();

    private TenantContext() {
    }

    public static <T> T runWithTenant(String tenantId, Callable<T> task) throws Exception {
        Objects.requireNonNull(tenantId, "Tenant ID null olamaz");
        Objects.requireNonNull(task, "Görev null olamaz");
        return ScopedValue.where(CURRENT_TENANT, tenantId).call(task::call);
    }

    public static String currentTenant() {
        return CURRENT_TENANT.orElse("DEFAULT_TENANT");
    }

    public static boolean isBound() {
        return CURRENT_TENANT.isBound();
    }
}
```

---

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Boyut | Eskiden (Klasik Java 5–8) | Modern Java 25 |
|---|---|---|
| **Thread Güvenliği** | `volatile` + Double-Checked Locking (`synchronized`) yazılır, en ufak hatada yarış durumu (race condition) çıkardı. | **Enum Singleton** veya **Holder Idiom** ile sıfır `synchronized` maliyeti. |
| **Virtual Threads Uyumu** | `synchronized` blokları eski JDK'larda carrier thread'i kilitleyebiliyordu (pinning). | Lock-free `AtomicLong`, `ConcurrentHashMap` ve `Holder` ile milyonlarca sanal iş parçacığında akıcı çalışır. |
| **Bağlam Paylaşımı** | Global Singleton veya unutulunca bellek sızdıran `ThreadLocal.remove()` tuzakları. | **`ScopedValue` (JEP 506):** Değişmez, kapsam bitince otomatik temizlenir, bellek sızıntısı imkânsızdır. |
| **DI Framework'leri** | Her sınıf kendi `getInstance()` metodunu çağırırdı; test etmek kabustu. | Spring / Quarkus gibi DI konteynerleri sınıfları zaten varsayılan olarak Singleton scope'ta yönetir; manuel Singleton ihtiyacı çok azalmıştır. |

---

## 6. Gerçek Hayattan & JDK Örnekleri

- **`java.lang.Runtime.getRuntime()`**: JVM çalışma zamanı ortamına erişen klasik JDK Singleton'ı.
- **`java.awt.Desktop.getDesktop()`**: Masaüstü ortamıyla etkileşen tekil nesne.
- **Spring `@Service` / `@Component` Bean'leri**: Varsayılan olarak container başına tek bir örnek (Singleton scope) olarak yaşarlar, üstelik testlerde kolayca mock'lanabilirler.
- **Loglama Yöneticileri (`LoggerFactory`)**: Uygulama genelinde merkezi konfigürasyonla logger üretirler.

---

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

### Ne Zaman Kullanmalı?
- Donanım, dosya sistemi, yapılandırma veya sıra numarası gibi gerçekten **tek otorite** olması gereken kaynaklarda.
- Bir DI (Dependency Injection) framework'ü kullanmadığınız yalın Java uygulamalarında.

### Ne Zaman Uzak Durmalı?
- **Gizli Bağımlılık (Hidden Dependency) yaratıyorsa:** Bir sınıfın içinde `AppConfigManager.INSTANCE` çağırdığınızda, o sınıfın dışarıdan neye bağımlı olduğu görünmez; birim test (unit test) yazmak zorlaşır.
- **Değiştirilebilir (mutable) iş verisi tutmak için:** Singleton bir "global değişken çöplüğü" değildir! Testler birbirinin durumunu kirletir.
- **İstek bazlı (request-scoped) veri için:** Asla Singleton kullanmayın; Java 25'te `ScopedValue` kullanın.

---

## 8. Mini Meydan Okuma

`AppConfigManager` içine `getInt(String key, int defaultValue)` metodunu ekleyin:
1. Anahtar yoksa veya sayıya dönüştürülemiyorsa `defaultValue` dönsün.
2. `SingletonTest.java` içine bu metodu doğrulayan bir JUnit 5 testi yazın (`"http.timeout.ms"` için `5000`, bozuk bir değer için varsayılan değer döndüğünü doğrulayın).
