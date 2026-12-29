# Bölüm 22: Template Method (Şablon Metot)

> **Kategori:** Davranışsal (Behavioral) | **Zorluk:** Kolay | **Kod:** `src/main/java/com/jdp/behavioral/templatemethod/`

## 1. Günlük Hayattan Hikaye

Annenizin veya büyükannenizin **börek tarifini** düşünün. Ispanaklı börek de yapsanız, peynirli börek de yapsanız, kıymalı börek de yapsanız **ana iskelet hep aynıdır**:
1. Yufkayı ser,
2. Sosu sür,
3. **İç harcı koy** *(değişen adım!)*,
4. Rulo yapıp tepsiye diz,
5. *(İsteğe bağlı kanca / hook)* İstersen üzerine çörek otu serp,
6. 180 derecede 35 dakika pişir.

Sıralama asla değişmez; fırına koymadan yufkayı pişiremezsiniz! Değişen tek şey aradaki belirli adımlardır. Yazılımda bu "sabit iskelet + özelleştirilebilir adımlar" yapısına **Template Method (Şablon Metot)** denir.

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

Bir sistemde satış raporlarını **CSV**, **Markdown** ve **Düz Metin** olarak dışa aktarmanız gerekiyor. Her raporun ortak bir akışı var:
1. Null kontrolleri yap,
2. Başlığı biçimlendir,
3. (İsteğe bağlı) Özet satırı ekle,
4. Satırları biçimlendir,
5. Alt bilgi (footer) ekle ve birleştir.

Template Method olmasaydı her format sınıfı bu akışı kopyala-yapıştır yapmak zorunda kalırdı:

```java
// KÖTÜ ÖRNEK: Kopyala-yapıştır (Code Duplication)
public class BadCsvExporter {
    public String export(String title, List<String> rows) {
        Objects.requireNonNull(title);
        Objects.requireNonNull(rows);
        // Başlık + satırlar + alt bilgi birleştirme mantığı tekrar ediyor...
    }
}
public class BadMarkdownExporter {
    public String export(String title, List<String> rows) {
        Objects.requireNonNull(title);
        Objects.requireNonNull(rows);
        // Aynı iskelet burada da tekrar ediyor!
    }
}
```

Yarın tüm raporlara ortak bir doğrulama veya tarih damgası eklemek istediğinizde, tüm sınıfları tek tek dolaşmanız gerekir.

## 3. Çözüm ve Mimari Bakış

Klasik Template Method, algoritmanın iskeletini üst sınıfta **`final`** bir metot olarak kilitler; değişken adımları `protected abstract` metotlara, isteğe bağlı adımları ise **hook (kanca)** metotlara ayırır.

```text
  +---------------------------------------------+
  |       <<abstract>> ReportGenerator          |
  |---------------------------------------------|
  | + final generate(title, rows): String       | <-- İskelet kilitli!
  |   1. formatHeader(title)                    |
  |   2. if (includeSummaryLine()) ...          | <-- Hook (Kanca)
  |   3. formatBody(rows)                       |
  |   4. formatFooter(rows.size())              |
  +----------------------+----------------------+
                         ^
           +-------------+-------------+
           |                           |
  +--------+------------+     +--------+----------------+
  | CsvReportGenerator  |     | MarkdownReportGenerator |
  | (Hook kapalı)       |     | (Hook açık!)            |
  +---------------------+     +-------------------------+
```

Modern Java 25'te ise buna ek olarak **kalıtımsız (inheritance-free)**, yüksek dereceli fonksiyonlarla (higher-order functions) çalışan bir kompozisyon alternatifimiz de var!

## 4. Java 25 ile Modern Uygulama

### A) Klasik Abstract Template (Hook destekli)

```java
package com.jdp.behavioral.templatemethod;

import java.util.List;
import java.util.Objects;

public abstract class ReportGenerator {

    public final String generate(String title, List<String> rows) {
        Objects.requireNonNull(title, "Başlık boş olamaz");
        Objects.requireNonNull(rows, "Satırlar boş olamaz");

        StringBuilder report = new StringBuilder();
        report.append(formatHeader(title)).append("\n");
        if (includeSummaryLine()) {
            report.append(formatSummaryLine(rows.size())).append("\n");
        }
        report.append(formatBody(rows)).append("\n");
        report.append(formatFooter(rows.size()));
        return report.toString();
    }

    protected abstract String formatHeader(String title);
    protected abstract String formatBody(List<String> rows);
    protected abstract String formatFooter(int rowCount);

    protected boolean includeSummaryLine() {
        return false; // Hook: varsayılan olarak kapalı
    }

    protected String formatSummaryLine(int rowCount) {
        return "Toplam kayıt: " + rowCount;
    }
}
```

Alt sınıflar yalnızca kendi formatına odaklanır; örneğin `MarkdownReportGenerator` özet satırı kancasını açar:

```java
public final class MarkdownReportGenerator extends ReportGenerator {

    @Override
    protected String formatHeader(String title) {
        return "# " + title;
    }

    @Override
    protected boolean includeSummaryLine() {
        return true;
    }

    @Override
    protected String formatSummaryLine(int rowCount) {
        return "_Toplam " + rowCount + " kayıt listeleniyor._";
    }

    @Override
    protected String formatBody(List<String> rows) {
        return rows.stream().map(row -> "- " + row).collect(Collectors.joining("\n"));
    }

    @Override
    protected String formatFooter(int rowCount) {
        return "---\nKayıt sayısı: " + rowCount;
    }
}
```

### B) Modern Java 25 Fonksiyonel Alternatif (Kalıtım Yok!)

"Kalıtım yerine kompozisyon" ilkesini sevdiğimiz için aynı şablonu `Function` ve `IntFunction` parametreleriyle kalıtımsız da kurabiliriz:

```java
public final class FunctionalReportPipeline {

    private final Function<String, String> headerFormatter;
    private final Function<List<String>, String> bodyFormatter;
    private final IntFunction<String> footerFormatter;

    public FunctionalReportPipeline(
            Function<String, String> headerFormatter,
            Function<List<String>, String> bodyFormatter,
            IntFunction<String> footerFormatter) {
        this.headerFormatter = Objects.requireNonNull(headerFormatter, "headerFormatter boş olamaz");
        this.bodyFormatter = Objects.requireNonNull(bodyFormatter, "bodyFormatter boş olamaz");
        this.footerFormatter = Objects.requireNonNull(footerFormatter, "footerFormatter boş olamaz");
    }

    public String generate(String title, List<String> rows) {
        Objects.requireNonNull(title, "Başlık boş olamaz");
        Objects.requireNonNull(rows, "Satırlar boş olamaz");

        return headerFormatter.apply(title) + "\n"
                + bodyFormatter.apply(rows) + "\n"
                + footerFormatter.apply(rows.size());
    }

    public static FunctionalReportPipeline plainText() {
        return new FunctionalReportPipeline(
                title -> "=== " + title.toUpperCase(Locale.forLanguageTag("tr-TR")) + " ===",
                rows -> rows.stream().map(r -> "* " + r).collect(Collectors.joining("\n")),
                count -> "Toplam: " + count + " öğe"
        );
    }
}
```

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Özellik | Klasik Kalıtım (Abstract Class) | Modern Fonksiyonel (Higher-Order) |
|---|---|---|
| **Esneklik** | Tek kalıtım sınırı (Java'da yalnızca 1 sınıf `extends` edilebilir) | Sınırsız kompozisyon; çalışma zamanında adım değiştirilebilir |
| **Yeni Format Ekleme** | Yeni `.java` alt sınıfı oluştur | 3 lambda verip anında yeni pipeline üret |
| **İskelet Koruma** | `final` metot ile garanti altında | `final` sınıf ve `private final` fonksiyon alanlarıyla garanti altında |
| **Ne Zaman Tercih Etmeli?** | Alt sınıfların kendi zengin iç durumu ve çok sayıda ortak yardımcı metodu varsa | Adımlar saf dönüşümler (pure functions) ise |

> **Hollywood Prensibi:** Template Method, *"Bizi arama, biz seni ararız!" (Don't call us, we'll call you)* ilkesinin ders kitabı örneğidir. Akışı alt sınıf değil, üst sınıf (veya pipeline) yönetir.

## 6. Gerçek Hayattan & JDK Örnekleri

- **`java.io.InputStream` / `java.util.AbstractList`:** `AbstractList` içinde `indexOf`, `iterator` gibi metotlar hazırdır; siz yalnızca `get(int)` ve `size()` metotlarını doldurursunuz.
- **Jakarta Servlet (`HttpServlet.service()`):** Gelen isteğe göre `doGet`, `doPost`, `doPut` adımlarını çağıran klasik şablon metot.
- **Spring `JdbcTemplate` / `TransactionTemplate`:** Bağlantı açma, hata yakalama, kapatma iskeletini kendi yönetir; siz yalnızca SQL/iş mantığı lambda'sını verirsiniz (tam olarak bizim `FunctionalReportPipeline` yaklaşımımız!).

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

**Ne zaman kullanmalı?**
- Birden fazla sınıfta birebir aynı algoritma sırası tekrar ediyor, yalnızca belirli adımlar değişiyorsa.
- İskeletin sırasının alt sınıflar tarafından bozulmasını kesinlikle istemiyorsanız (`final` template method).

**Ne zaman uzak durmalı?**
- Çok fazla adım varsa (10+ abstract metot) alt sınıflar okunmaz ve kırılgan (Fragile Base Class) hale gelir.
- Algoritmanın adımları değil, **tamamı** değişiyorsa — o zaman **Strategy** kullanın.

## 8. Mini Meydan Okuma

`ReportGenerator` sınıfından türeyen `JsonReportGenerator` alt sınıfını yazın (çıktısı geçerli bir JSON metni olsun). Ardından aynı JSON çıktısını hiç sınıf açmadan `FunctionalReportPipeline` ile tek bir static fabrika metodu olarak üretin ve ikisinin aynı çıktıyı verdiğini JUnit 5 ile doğrulayın!
