# Bölüm 05: Prototype (Prototip)

> **Kategori:** Yaratımsal (Creational) | **Zorluk:** Orta | **Kod:** `src/main/java/com/jdp/creational/prototype/`

---

## 1. Günlük Hayattan Hikaye

Bir hukuk bürosunda çalışıyorsunuz. Her hafta 20 yeni müşteriyle **Gizlilik Sözleşmesi (NDA)** imzalanıyor.
Her yeni müşteri geldiğinde sıfırdan boş bir Word dosyası açıp 40 maddelik hukuki metni tek tek baştan mı yazarsınız? Tabii ki hayır!

Arşivdeki **hazır NDA şablonunu kopyalarsınız**, sadece şirket adını, vergi numarasını ve gerekiyorsa 1–2 özel maddeyi güncellersiniz. Orijinal şablon arşivde tertemiz kalır; yeni müşteriye kendi bağımsız sözleşmesi gider.

Yazılımda da sıfırdan üretmesi maliyetli (veritabanından okunan, karmaşık kurulum gerektiren veya standart şablonlara dayanan) nesneleri **mevcut bir prototipten kopyalayarak (cloning)** çoğaltmaya **Prototype Pattern** denir.

---

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

1. **Tekrar Eden Pahalı Kurulum:** Her yeni sözleşme veya konfigürasyon nesnesi için tüm varsayılan maddeleri, meta verileri ve ayarları baştan inşa etmek hem kod tekrarı hem performans kaybıdır.
2. **Sığ Kopya (Shallow Copy) Felaketi:** Bir nesneyi kopyalarken içindeki `List<Clause>` veya `Map<String, String>` referansını doğrudan paylaşırsanız, **Müşteri A'nın sözleşmesine eklediğiniz özel madde, yanlışlıkla Müşteri B'nin ve ana şablonun içine de sızar!**

---

## 3. Çözüm ve Mimari Bakış

Prototype iki parçadan oluşur: Kendi kopyasını güvenli şekilde üretebilen bir `Prototype<T>` arayüzü ve hazır şablonları saklayan bir **Prototype Registry** (`TemplateRegistry`):

```text
  İstemci
     │
     │  createFromTemplate("NDA")
     ▼
┌──────────────────────────────────────────┐
│            TemplateRegistry              │
├──────────────────────────────────────────┤
│  "NDA"     ──► ContractDocument (şablon) │
│  "SERVICE" ──► ContractDocument (şablon) │
└────────────────────┬─────────────────────┘
                     │  prototype.copy()
                     ▼
┌──────────────────────────────────────────┐
│  ContractDocument (Bağımsız Kopya)       │
│  .withParty(yeniMusteri)                 │
│  .withAddedClause(ozelMadde)             │
│  .withMetadata("signedBy", "Ali Yılmaz") │
└──────────────────────────────────────────┘
  (Orijinal şablon ASLA değişmez!)
```

---

## 4. Java 25 ile Modern Uygulama

### Alt Değer Nesneleri (`Clause.java` & `PartyInfo.java`)

```java
package com.jdp.creational.prototype;

public record Clause(String code, String text, boolean mandatory) {
    public Clause {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Madde kodu boş olamaz");
        }
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Madde metni boş olamaz");
        }
    }
}

public record PartyInfo(String companyName, String taxNumber) {
    public PartyInfo {
        if (companyName == null || companyName.isBlank()) {
            throw new IllegalArgumentException("Şirket adı boş olamaz");
        }
        if (taxNumber == null || taxNumber.isBlank()) {
            throw new IllegalArgumentException("Vergi numarası boş olamaz");
        }
    }
}
```

### Modern Prototype: Record + Derin Kopya + Wither Metotları (`ContractDocument.java`)

Java'nın eski `Cloneable` / `Object.clone()` mekanizması kırılgan ve hatalara açıktır. Java 25'te değişmez `record` + `copy()` + `with...()` metotları hem sığ kopya (shallow copy) hatasını imkânsız kılar hem de işlevsel (functional) bir kullanım sunar:

```java
package com.jdp.creational.prototype;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public record ContractDocument(
        String title,
        PartyInfo party,
        List<Clause> clauses,
        Map<String, String> metadata
) implements Prototype<ContractDocument> {

    public ContractDocument {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Sözleşme başlığı boş olamaz");
        }
        Objects.requireNonNull(party, "Taraf bilgisi null olamaz");
        clauses = clauses == null ? List.of() : List.copyOf(clauses);
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
    }

    @Override
    public ContractDocument copy() {
        return new ContractDocument(
                title,
                new PartyInfo(party.companyName(), party.taxNumber()),
                new ArrayList<>(clauses),
                new HashMap<>(metadata)
        );
    }

    public ContractDocument withTitle(String newTitle) {
        return new ContractDocument(newTitle, party, clauses, metadata);
    }

    public ContractDocument withParty(PartyInfo newParty) {
        return new ContractDocument(title, newParty, clauses, metadata);
    }

    public ContractDocument withAddedClause(Clause newClause) {
        Objects.requireNonNull(newClause, "Madde null olamaz");
        List<Clause> updated = new ArrayList<>(clauses);
        updated.add(newClause);
        return new ContractDocument(title, party, updated, metadata);
    }

    public ContractDocument withMetadata(String key, String value) {
        Objects.requireNonNull(key, "Anahtar null olamaz");
        Objects.requireNonNull(value, "Değer null olamaz");
        Map<String, String> updated = new HashMap<>(metadata);
        updated.put(key, value);
        return new ContractDocument(title, party, clauses, updated);
    }
}
```

### Prototip Kayıt Defteri (`TemplateRegistry.java`)

```java
package com.jdp.creational.prototype;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class TemplateRegistry {

    private final Map<String, ContractDocument> templates = new ConcurrentHashMap<>();

    public TemplateRegistry() {
        register("NDA", new ContractDocument(
                "Gizlilik Sözleşmesi (NDA)",
                new PartyInfo("Şablon Şirket A.Ş.", "0000000000"),
                List.of(
                        new Clause("M1", "Taraflar gizli bilgileri üçüncü kişilerle paylaşamaz.", true),
                        new Clause("M2", "Gizlilik yükümlülüğü sözleşme bitiminden sonra 5 yıl sürer.", true)
                ),
                Map.of("version", "2.0", "jurisdiction", "İstanbul")
        ));
    }

    public void register(String key, ContractDocument prototype) {
        templates.put(key, prototype.copy());
    }

    public ContractDocument createFromTemplate(String key) {
        ContractDocument prototype = templates.get(key);
        if (prototype == null) {
            throw new IllegalArgumentException("Bilinmeyen şablon anahtarı: " + key);
        }
        return prototype.copy();
    }
}
```

---

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Boyut | Eskiden (Klasik Java) | Modern Java 25 |
|---|---|---|
| **Kopyalama Mekanizması** | `implements Cloneable`, `super.clone()`, zorunlu `CloneNotSupportedException` yakalama ve cast etme. | Tip güvenli `Prototype<T>` arayüzü veya **Copy Constructor** + `record` wither metotları (`withParty`, `withTitle`). |
| **Derin Kopya Riski** | `Object.clone()` varsayılan olarak *sığ kopya* yapar; iç listeler paylaşılır ve sessiz bug'lar üretir. | `List.copyOf` / `Map.copyOf` ile tüm alt koleksiyonlar değişmezdir; kopyalanan belgenin orijinali bozması **fiziksel olarak imkânsızdır**. |
| **Eşitlik Testi** | Klonlanan nesnenin içeriğini doğrulamak için uzun `equals` metodu yazmak gerekirdi. | `record` sayesinde `assertEquals(original, clone)` ve `assertNotSame(original, clone)` anında çalışır! |

---

## 6. Gerçek Hayattan & JDK Örnekleri

- **`java.time.LocalDate.withYear(2026)` / `withMonth(5)`**: Java Tarih/Saat API'si, değişmez nesneleri klonlayıp tek bir alanı değiştiren "wither" tabanlı Prototype yaklaşımının en güzel örneğidir.
- **Spring `@Scope("prototype")`**: Konteynerden her istendiğinde yeni bir bean örneği üretir.
- **Oyun Geliştirme**: Aynı düşman türünden (ör. 100 tane "Okçu") sıfırdan doku/istatistik yüklemek yerine tek bir prototipten kopyalayarak konumlarını farklılaştırmak.
- **Doküman & E-Posta Şablon Motorları**: Hazır HTML/PDF şablonlarını klonlayıp müşteri bilgileriyle özelleştirmek.

---

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

### Ne Zaman Kullanmalı?
- Nesneyi sıfırdan oluşturmak maliyetliyse (DB sorgusu, ağ çağrısı, yoğun hesaplama).
- Birbiriyle neredeyse aynı, yalnızca birkaç alanı farklılaşan nesneler (şablonlar, taslaklar, oyun varlıkları) üretiyorsanız.
- Alt sınıfların sayısını azaltmak ve önceden yapılandırılmış şablonları bir kayıt defterinde (`TemplateRegistry`) tutmak istiyorsanız.

### Ne Zaman Uzak Durmalı?
- Döngüsel referanslar (A -> B -> A) içeren karmaşık nesne graflarında derin kopya yazmak çok zahmetli ve hataya açıktır.
- Basit, ucuz nesneler için doğrudan constructor veya Builder kullanmak daha anlaşılırdır.

---

## 8. Mini Meydan Okuma

`ContractDocument` içine `withRemovedClause(String clauseCode)` metodunu ekleyin:
1. Eğer silinmek istenen madde `mandatory == true` ise `IllegalStateException("Zorunlu madde sözleşmeden çıkarılamaz: " + clauseCode)` fırlatsın.
2. Opsiyonel bir madde ise o madde hariç yeni bir `ContractDocument` dönsün (orijinal belge değişmeden kalsın).
3. `PrototypeTest.java` içine hem zorunlu hem opsiyonel madde için JUnit 5 testleri yazın.
