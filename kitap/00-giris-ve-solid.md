# Bölüm 00: Design Patterns Nedir? Java 25 ile Modern Mimariye Giriş

> *"Design pattern bilmek, satrançta açılış ve oyun sonu kalıplarını bilmek gibidir: Her hamleyi sıfırdan icat etmezsiniz; oyunun ruhunu okur, doğru zamanda doğru kalıbı uygularsınız."*

---

## 1. Design Patterns Neden Var? (1994'ten 2026'ya Yolculuk)

Bir ev inşa ettiğinizi düşünün. Kapı menteşesi, merdiven korkuluğu, çatı eğimi veya elektrik sigorta kutusu... Hiçbir mimar "Acaba kapıyı duvara nasıl tuttursam?" diye her projede tekerleği yeniden icat etmez. Yüzyılların deneyimiyle süzülmüş, defalarca test edilmiş **mimari kalıplar** vardır.

Yazılım dünyasında da aynı durum geçerlidir. 1994 yılında dört yazılım mühendisi — Erich Gamma, Richard Helm, Ralph Johnson ve John Vlissides (tarihe **Gang of Four / GoF** yani "Dörtlü Çete" olarak geçtiler) — yıllar içinde binlerce projede tekrar tekrar karşılaştıkları problemleri ve bu problemlerin en temiz çözümlerini bir kitapta topladı: *Design Patterns: Elements of Reusable Object-Oriented Software*.

O kitapta **23 tasarım kalıbı** tanımlandı. Aradan 30 yılı aşkın süre geçti. 1994'te Java henüz piyasaya bile çıkmamıştı (Java 1.0, 1996'da doğdu); C++ ve Smalltalk dönemiydi. Bugün ise **2026 yılındayız ve elimizde Java 25 (LTS)** var!

Peki 30 yıllık kalıplar hâlâ geçerli mi?
- **Problemler aynı:** Nesne oluşturma karmaşıklığı, sistemler arası bağımlılık, değişen iş kuralları, gevşek bağlılık (loose coupling) ihtiyacı hiç değişmedi.
- **Çözümlerin şekli evrildi:** Eskiden 80 satır kalıp kodla (boilerplate) kurduğumuz bazı pattern'lar, Java 25'te `record`, `sealed interface`, `switch` pattern matching, lambda ifadeleri ve `ScopedValue` sayesinde **10 satırda, çok daha güvenli ve okunaklı** hale geldi!

Bu kitap size sadece 1994'ün klasik kalıplarını ezberletmeyecek; **her kalıbın arkasındaki düşünce biçimini** ve **Java 25 ile nasıl çağ atladığını** gösterecek.

---

## 2. Üç Ana Kategori: Haritaya Kuşbakışı

GoF'un 23 tasarım kalıbı, çözdükleri probleme göre 3 ana aileye ayrılır:

```text
                        ┌─────────────────────────────────┐
                        │      23 GoF Design Patterns     │
                        └────────────────┬────────────────┘
                                         │
          ┌──────────────────────────────┼──────────────────────────────┐
          ▼                              ▼                              ▼
┌───────────────────┐          ┌───────────────────┐          ┌───────────────────┐
│  1. YARATIMSAL    │          │    2. YAPISAL     │          │  3. DAVRANIŞSAL   │
│   (Creational)    │          │   (Structural)    │          │   (Behavioral)    │
├───────────────────┤          ├───────────────────┤          ├───────────────────┤
│ Nesneleri NASIL   │          │ Nesneleri NASIL   │          │ Nesneler BİRBİRİ  │
│ üreteceğiz?       │          │ birleştireceğiz?  │          │ ile NASIL         │
│ (5 Pattern)       │          │ (7 Pattern)       │          │ iletişim kuracak? │
│                   │          │                   │          │ (11 Pattern)      │
│ • Singleton       │          │ • Adapter         │          │ • Strategy        │
│ • Factory Method  │          │ • Bridge          │          │ • Observer        │
│ • Abstract Factory│          │ • Composite       │          │ • Command         │
│ • Builder         │          │ • Decorator       │          │ • State           │
│ • Prototype       │          │ • Facade          │          │ • Chain of Resp.  │
│                   │          │ • Flyweight       │          │ • Template Method │
│                   │          │ • Proxy           │          │ • Iterator, vb.   │
└───────────────────┘          └───────────────────┘          └───────────────────┘
```

- **Yaratımsal (Creational):** `new` operatörünü her yere serpiştirmek yerine nesne yaratımını kontrol altına alır. ("Hangi nesne, ne zaman, nasıl doğacak?")
- **Yapısal (Structural):** Küçük parçaları birbirine bağlayarak daha büyük, esnek ve uyumlu yapılar kurar. ("İki farklı prizi nasıl birleştiririz? Bir kahveye süt ve şurubu katman katman nasıl ekleriz?")
- **Davranışsal (Behavioral):** Nesneler arasındaki sorumluluk paylaşımını, algoritmaları ve haberleşmeyi düzenler. ("Bir olay olduğunda ilgili herkese nasıl haber verilir? Geri alma/Undo mekanizması nasıl çalışır?")

---

## 3. SOLID İlkeleri: Tasarım Kalıplarının Temel Taşları

Design pattern'lar gökten zembille inmez; hepsi **SOLID** adı verilen 5 temel prensibin üzerine kuruludur. Her birini günlük hayattan bir Türkçe analoji ve kısa bir Java 25 örneğiyle aklımıza kazıyalım:

### S — Single Responsibility Principle (Tek Sorumluluk İlkesi)
> **Analoji:** Mahalledeki berber hem saç kesip, hem diş çekip, hem de araba tamir etmeye kalkarsa ortalık karışır. Bir sınıfın değişmek için **yalnızca tek bir nedeni** olmalıdır.

```java
// Kötü: Sipariş hem fiyat hesaplıyor hem veritabanına kaydediyor hem e-posta atıyor.
// İyi: Her sorumluluk kendi sınıfında!
public record Order(String id, double amountTry) {}

public class OrderCalculator {
    public double withVat(Order order) { return order.amountTry() * 1.20; }
}

public class OrderRepository {
    public void save(Order order) { /* DB kaydı */ }
}
```

### O — Open/Closed Principle (Açık/Kapalı İlkesi)
> **Analoji:** Evinizdeki elektrik prizine yeni bir cihaz (tost makinesi, kahve makinesi) takmak için duvarı kırıp tesisatı değiştirmezsiniz. Priz **genişlemeye açık, değişikliğe kapalıdır**.

```java
public sealed interface Discount permits NoDiscount, StudentDiscount, BlackFridayDiscount {
    double apply(double price);
}

public record NoDiscount() implements Discount {
    public double apply(double price) { return price; }
}

public record StudentDiscount() implements Discount {
    public double apply(double price) { return price * 0.85; }
}

public record BlackFridayDiscount() implements Discount {
    public double apply(double price) { return price * 0.70; }
}
```
Yeni bir indirim geldiğinde mevcut hesaplama motorunu bozmadan yeni bir `Discount` türü ekleyebilirsiniz.

### L — Liskov Substitution Principle (Liskov Yerine Geçme İlkesi)
> **Analoji:** "Kuş uçabilir" deyip `Penguen extends Kus` yazarsanız ve `penguen.uc()` çağrıldığında `UnsupportedOperationException` fırlatırsanız, sistemi kandırmış olursunuz. Alt sınıf, üst sınıfın yerine geçtiğinde programı şaşırtmamalıdır.

```java
public sealed interface Bird permits Sparrow, Penguin {
    String name();
}

public sealed interface FlyingBird extends Bird permits Sparrow {
    void fly();
}

public record Sparrow(String name) implements FlyingBird {
    public void fly() { /* Uçar */ }
}

public record Penguin(String name) implements Bird {
    // Uçma sözü vermez, sadece yüzer!
}
```

### I — Interface Segregation Principle (Arayüz Ayrımı İlkesi)
> **Analoji:** Lokantada sadece çorba içmek isteyen müşteriye "Çorba + Ana Yemek + Tatlı + Çay hepsini yemek zorundasın" diyen tek bir dev menü dayatılmaz. Küçük, amaca yönelik arayüzler tasarlayın.

```java
public interface Printer { void print(String doc); }
public interface Scanner { String scan(); }

// Basit yazıcı sadece Printer uygular; tarayıcı metodunu boş bırakmak zorunda kalmaz.
public class BasicPrinter implements Printer {
    public void print(String doc) { /* Yazdır */ }
}
```

### D — Dependency Inversion Principle (Bağımlılığın Tersine Çevrilmesi İlkesi)
> **Analoji:** Lamba doğrudan duvardaki bakır kabloya lehimlenmez; aralarında standart bir **fiş/priz arayüzü** vardır. Yüksek seviye modüller, düşük seviye somut sınıflara değil, **soyutlamalara (interface)** bağımlı olmalıdır.

```java
public interface NotificationChannel {
    void send(String message);
}

public class CheckoutService {
    private final NotificationChannel channel; // Somut SmsSender değil, arayüz!

    public CheckoutService(NotificationChannel channel) {
        this.channel = channel;
    }

    public void completeOrder(String orderId) {
        channel.send("Siparişiniz onaylandı: " + orderId);
    }
}
```

---

## 4. Java 25'in Getirdiği Devrim: Pattern'lar Nasıl Evrildi?

Java 25 (LTS), modern Java'nın olgunluk zirvesidir. Bu kitap boyunca kullanacağımız ve tasarım kalıplarını bambaşka bir seviyeye taşıyan temel Java 25 özellikleri şunlardır:

| Java 25 Özelliği | Ne İşe Yarar? | Hangi Pattern'ları Dönüştürür? |
|---|---|---|
| **Records** | Tek satırda değişmez (immutable) veri taşıyıcı sınıflar (`equals`, `hashCode`, `toString` bedava). | Builder, Prototype, DTO, Command, Memento, Value Object |
| **Sealed Types** | Bir arayüzü veya sınıfı yalnızca izin verilen (`permits`) alt türlerin genişletmesini sağlar. | Factory Method, Abstract Factory, Strategy, State, Visitor |
| **Pattern Matching (`switch` & `instanceof`)** | Tip kontrolü + cast + alan ayrıştırmayı (record deconstruction) tek ifadede ve **derleyici eksiksizlik kontrolü** ile yapar. | Factory, Visitor, Chain of Responsibility, Interpreter |
| **Flexible Constructor Bodies (JEP 513)** | Yapıcı metotlarda `super()` veya `this()` çağrısından *önce* doğrulama ve hazırlık kodu yazabilme. | Builder, Factory, Immutable hiyerarşiler |
| **Virtual Threads** | Milyonlarca hafif iş parçacığı ile yüksek eşzamanlılık. | Singleton'da kilit (lock) maliyetini sorgulatır, Flyweight & Thread-safe tasarımları öne çıkarır |
| **Scoped Values (JEP 506)** | `ThreadLocal` ve global Singleton'ların yerine geçen, değişmez, kapsam bitince otomatik temizlenen güvenli bağlam paylaşımı. | Singleton (Context/Session yönetimi), Proxy |

---

## 5. Bu Kitaptan En Yüksek Verimi Alma Rehberi

Bu kitap sadece okunmak için değil, **yaşanmak ve çalıştırılmak** için yazıldı:

1. **Önce Hikayeyi Oku:** Her bölüm günlük hayattan bir sahneyle başlar. Kodu görmeden önce problemi zihninde canlandır.
2. **Diyagramı Gözünde Canlandır:** Her bölümdeki ASCII mimari diyagrama 30 saniye bak; okların yönü bağımlılıkların yönüdür.
3. **Kodu Çalıştır ve Boz:** Her bölümün gerçek, derlenebilir Java 25 kodu `src/main/java/com/jdp/...` altında, JUnit 5 testleri ise `src/test/java/com/jdp/...` altındadır. `mvn test` komutunu çalıştır, bir satırı değiştir, neyin kırıldığını gör!
4. **"Ne Zaman Uzak Durmalı?" Bölümünü Atlamayın:** Kötü mühendis pattern bilmeyen değil, **her çiviye elindeki tek çekiçle (pattern ile) vuran** mühendistir.
5. **Mini Meydan Okumayı Çöz:** Bölüm sonundaki küçük görevi 10 dakikada kendin kodla; bilgiyi kalıcı kılan tek şey klavyeye dokunmaktır.

Hazırsan, ilk durağımız Yaratımsal (Creational) kalıpların en ünlüsü ve en çok tartışılanı: **Singleton**!
