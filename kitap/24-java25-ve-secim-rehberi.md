# Bölüm 24: Java 25 ile Pattern'lar Ne Zaman Gerekmez? (Büyük Seçim Rehberi)

> **Özet:** 23 GoF tasarım desenini öğrendiniz. Şimdi en önemli ustalık adımına geldik: **Hangi deseni ne zaman kullanmalı ve Java 25 sayesinde hangilerine artık hiç ihtiyaç duymuyoruz?**

---

## 1. Java 25 Hangi Klasik Pattern'ları Basitleştirdi veya Ortadan Kaldırdı?

1994 yılında *Gang of Four (GoF)* kitabı yazıldığında C++ ve Smalltalk dünyası vardı; ne lambda vardı, ne `record`, ne `sealed interface`, ne de pattern matching! O gün dilin eksiklerini kapatmak için icat edilen bazı tasarım desenleri, bugün **Java 25'in standart dil özellikleriyle** ya 3 satıra indi ya da tamamen buharlaştı.

| Java 25 Özelliği | Etkilediği GoF Pattern'ları | Ne Değişti? |
|---|---|---|
| **Records** | Value Object, DTO, Prototype, Memento | Değişmez (immutable) veri taşıyıcıları, `equals/hashCode/toString` ve `Memento` anlık görüntüleri tek satırda yazılıyor. |
| **Sealed Interfaces + Exhaustive Switch** | **Visitor**, **State**, Interpreter | Klasik Visitor'ın `accept/visit` double-dispatch dansı neredeyse tamamen bitti! State makineleri tek bir derleyici-denetimli `transition()` fonksiyonuna dönüştü. |
| **Lambdas & `@FunctionalInterface`** | **Strategy**, **Command**, **Template Method**, **Observer**, **Chain of Responsibility** | Her strateji veya komut için ayrı `.java` dosyası açma devri kapandı. `Function`, `Consumer`, `Predicate` ve `andThen` kompozisyonu kalıp kodu %80 azalttı. |
| **Virtual Threads (Java 21+)** | Thread Pool / Active Object / Reactor karmaşıklığı | Milyonlarca hafif iş parçacığı sayesinde karmaşık asenkron callback zincirlerine girmeden sade, okunabilir senkron kod yazabiliyoruz. |
| **Scoped Values (Java 25 - JEP 506)** | Singleton / Context taşıma (`ThreadLocal` tuzakları) | `ThreadLocal` tabanlı gizli bağlam (context) taşıma ve bellek sızıntıları yerine, değişmez ve yapısal (structured) bağlam paylaşımı geldi. |
| **Flexible Constructor Bodies (Java 25 - JEP 513)** | Builder / Factory doğrulama hileleri | `super(...)` veya `this(...)` çağrısından *önce* parametre doğrulaması ve hazırlık mantığı yazabildiğimiz için, sırf ön-doğrulama yapmak adına açılan yardımcı fabrika metotlarına ihtiyaç azaldı. |

> **Altın Kural:** Bir tasarım deseni, programlama dilinin eksikliğini kapatmak için doğmuş olabilir. Dil o özelliği yerleşik (built-in) olarak kazandıysa, eski karmaşık deseni zorla yaşatmaya çalışmayın!

---

## 2. "Pattern Zehirlenmesi" (Over-Engineering) Nedir?

Yazılım geliştiricilerin tasarım desenlerini yeni öğrendiklerinde yaşadığı klasik bir dönem vardır: **Elinde çekiç olan her şeyi çivi görür.**

Basit bir "Merhaba Dünya" yazdıracak kodun bile `AbstractGreetingStrategyFactoryBuilderSingleton` haline getirilmesine **Pattern Zehirlenmesi (Patternitis / Over-Engineering)** denir.

### Kendinize Sormanız Gereken 3 Güvenlik Sorusu:
1. **"Bu soyutlamayı kaldırırsam bugün hangi gerçek problem bozulur?"** — Cevap "hiçbiri, belki 3 yıl sonra lazım olur" ise **YAGNI** *(You Aren't Gonna Need It)* kuralını uygulayın ve basit tutun.
2. **"Kodu ilk kez okuyan bir ekip arkadaşım 30 saniyede ne yaptığını anlayabiliyor mu?"** — Desenler iletişimi *kolaylaştırmak* içindir, gizemli labirentler kurmak için değil.
3. **"Bunu Java 25'in kendi bir özelliği (lambda, record, sealed switch, enum) daha temiz çözmüyor mu?"** — Eğer çözüyorsa, dilin özelliğini seçin.

---

## 3. Hızlı Karar Tablosu (23 Pattern Tek Bakışta)

### Yaratımsal (Creational) — *Nesne nasıl yaratılır?*

| # | Pattern | Tek Cümlelik İhtiyaç ("... istiyorsam") | Java 25 İpucu |
|---|---|---|---|
| 1 | **Singleton** | Uygulama genelinde kesinlikle tek örnek | `enum` Singleton veya DI container (Spring) |
| 2 | **Factory Method** | Alt sınıfların hangi somut nesneyi üreteceğine karar vermesi | Static factory metotları (`List.of`, `Optional.of`) |
| 3 | **Abstract Factory** | Birbiriyle uyumlu nesne ailelerini (ör. Dark/Light UI) birlikte üretmek | `record` + `sealed interface` aileleri |
| 4 | **Builder** | Çok parametreli / opsiyonel alanlı nesneyi okunur kurmak | Record + Fluent Builder (veya compact constructor doğrulaması) |
| 5 | **Prototype** | Pahalı bir nesneyi sıfırdan kurmak yerine kopyalamak | Record copy-wither metotları (`withName(...)`) |

### Yapısal (Structural) — *Nesneler nasıl birleştirilir?*

| # | Pattern | Tek Cümlelik İhtiyaç ("... istiyorsam") | Java 25 İpucu |
|---|---|---|---|
| 6 | **Adapter** | Uyumsuz iki arayüzü birbirine bağlamak (eski API -> yeni arayüz) | Tek metotlu arayüzse lambda adaptörü |
| 7 | **Bridge** | Soyutlama ile implementasyonu birbirinden bağımsız büyütmek | Kompozisyon + `sealed` eksenler |
| 8 | **Composite** | Ağaç yapısında (klasör/dosya, menü) tekil ve grup nesneyi aynı işlemek | `sealed interface Node permits Leaf, Branch` |
| 9 | **Decorator** | Nesneye çalışma zamanında katman katman yeni davranış sarmalamak | `Function.andThen` ile fonksiyonel dekorasyon |
| 10 | **Facade** | Karmaşık bir alt sistemin önüne tek ve sade bir kapı koymak | Temiz servis API'si / modül sınırı |
| 11 | **Flyweight** | Milyonlarca benzer nesnede ortak veriyi paylaşıp RAM tasarrufu yapmak | `record` + `ConcurrentHashMap.computeIfAbsent` |
| 12 | **Proxy** | Asıl nesneye erişimi kontrol etmek (yetki, cache, lazy load, log) | `java.lang.reflect.Proxy` veya arayüz sarmalayıcı |

### Davranışsal (Behavioral) — *Nesneler nasıl iletişim kurar?*

| # | Pattern | Tek Cümlelik İhtiyaç ("... istiyorsam") | Java 25 İpucu |
|---|---|---|---|
| 13 | **Chain of Responsibility** | İsteği sırayla işleyicilerden (filtrelerden) geçirmek | `UnaryOperator` / `Predicate` zinciri |
| 14 | **Command** | İsteği nesneye çevirip kuyruklamak, loglamak veya geri almak (Undo) | `record` komutlar + `sealed interface` |
| 15 | **Interpreter** | Küçük bir kural/ifade dilini (DSL) yorumlamak | `sealed interface Expr` + recursive `switch` |
| 16 | **Iterator** | Koleksiyonun iç yapısını açmadan elemanları tek tek gezmek | `Iterable`, `Stream`, `SequencedCollection` |
| 17 | **Mediator** | Çok sayıda bileşenin birbirini doğrudan tanımasını engelleyip merkezde toplamak | Merkezi koordinatör / `EventBus` |
| 18 | **Memento** | Nesnenin iç durumunu kapsüllemeyi bozmadan kaydedip geri yüklemek | `record` snapshot (doğal olarak immutable!) |
| 19 | **Observer** | Bir olay olduğunda abone olan herkese otomatik haber vermek | `sealed` event + `Consumer<T>` + `Subscription` |
| 20 | **State** | Nesnenin izin verilen işlemlerini iç durumuna göre değiştirmek | `sealed` State/Event + exhaustive `switch` |
| 21 | **Strategy** | Aynı işi yapan algoritmaları çalışma zamanında değiştirmek | `@FunctionalInterface` + lambda + `enum` registry |
| 22 | **Template Method** | Algoritmanın iskeletini sabitleyip ara adımları özelleştirmek | `final` metot veya Higher-Order `Function` pipeline |
| 23 | **Visitor** | Veri yapısını değiştirmeden üzerine yeni işlemler eklemek | `sealed interface` + exhaustive `switch` pattern matching! |

---

## 4. En Çok Karıştırılan Benzer Pattern'ların Karşılaştırması

Mülakatlarda ve gerçek mimari kararlarda en sık karıştırılan 5 çifti netleştirelim:

### 1. Strategy vs. State
- **Strategy:** Algoritmayı *dışarıdan kullanıcı/istemci* seçer. Stratejiler birbirinden habersizdir (Öğrenci indirimi, VIP indirimini bilmez).
- **State:** Durumlar *birbirine geçiş yapar* (Pending -> Preparing -> OnTheWay -> Delivered). Nesnenin davranışı yaşam döngüsüne göre içeriden evrilir.

### 2. Decorator vs. Proxy vs. Adapter
- **Adapter:** Arayüzü **değiştirir** (Amerikan prizini Türk prizine çevirir).
- **Decorator:** Aynı arayüzü korur ama nesneye **yeni yetenekler/katmanlar ekler** (Kahveye süt ve şurup eklemek; birden fazla kez sarılabilir).
- **Proxy:** Aynı arayüzü korur ama asıl nesneye **erişimi kontrol eder** (Yetki kontrolü, cache, lazy initialization; genelde tek katmandır).

### 3. Factory Method vs. Abstract Factory vs. Builder
- **Factory Method:** Tek bir ürün tipini oluşturmayı alt sınıfa veya fabrika metoduna bırakır.
- **Abstract Factory:** Birbiriyle uyumlu **ürün ailelerini** (ör. WindowsButton + WindowsCheckbox vs. MacButton + MacCheckbox) birlikte üretir.
- **Builder:** Tek bir **karmaşık nesneyi** adım adım, okunur ve güvenli biçimde inşa eder.

### 4. Command vs. Strategy
- **Strategy:** "*Nasıl* yapılacağını" tanımlar (ör. hangi indirim formülü veya sıralama algoritması).
- **Command:** "*Ne* yapılacağını" bir eylem nesnesi olarak paketler; sıraya koyabilir, loglayabilir, sonradan çalıştırabilir veya **geri alabilirsiniz (Undo/Redo)**.

### 5. Observer vs. Mediator
- **Observer:** Tek yönlü yayın (1 -> N). Yayıncı olayı fırlatır, dinleyiciler tepki verir.
- **Mediator:** Çok yönlü koordinasyon (N <-> N). Hava trafik kontrol kulesi gibi tüm bileşenler arasındaki karmaşık iş kurallarını tek merkezde orkestre eder.

---

## 5. Kapanış ve İleri Okuma Önerileri

Tasarım desenleri ezberlenecek şablonlar değil, **ekip arkadaşlarınızla ortak bir mimari dil konuşmanızı sağlayan kelime hazinesidir**. Bir kod incelemesinde *"Burayı sealed interface ile bir State Machine yapalım"* veya *"Bunu Strategy olarak ayırıp lambda alalım"* dediğinizde, 10 dakikalık açıklamayı tek cümlede yapabiliyorsunuz.

Unutmayın: **En iyi kod, en çok tasarım deseni içeren kod değil; değişime en zarif şekilde direnen en sade koddur.**

### İleri Okuma Önerileri
- **Design Patterns: Elements of Reusable Object-Oriented Software** — Erich Gamma, Richard Helm, Ralph Johnson, John Vlissides *(Klasik GoF kaynağı)*
- **Effective Java (3. Baskı)** — Joshua Bloch *(Java'da temiz API ve desen kullanımı için başucu kitabı)*
- **Data-Oriented Programming in Java** — Brian Goetz *(Java'nın baş mimarından `record`, `sealed` ve pattern matching felsefesi)*
- **Refactoring: Improving the Design of Existing Code** — Martin Fowler *(Desenleri baştan zorlamak yerine, koda ihtiyaç doğdukça nasıl evrilteceğinizi anlatır)*

Yolunuz açık, kodunuz sade, testleriniz hep yeşil olsun!
