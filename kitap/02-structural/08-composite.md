# Bölüm 08: Composite (Bileşik / Ağaç Yapısı)

> **Kategori:** Yapısal (Structural) | **Zorluk:** Orta | **Kod:** `src/main/java/com/jdp/structural/composite/`

## 1. Günlük Hayattan Hikaye

Online alışverişten büyük bir kargo kolisi geldiğini düşün. Koliyi açıyorsun: içinde bir kitap, bir kulaklık ve iki tane daha küçük kutu var. Küçük kutuların birinde şarj kablosu ve adaptör, diğerinde ise kahve fincanı var.

Kargo görevlisine "Bu kolinin toplam ağırlığı kaç gram?" diye sorduğunda görevli şöyle düşünür:
- Tekil bir ürünse (ör. kitap): kendi ağırlığını söyler.
- Bir kutuysa: içindeki her parçanın ağırlığını toplar (içinde başka kutu varsa onun da içindekileri toplar!).

Bilgisayarındaki **Dosya ve Klasörler** de tam olarak böyledir. Bir dosyanın boyutunu sormakla, içinde 50 alt klasör barındıran bir proje klasörünün boyutunu sormak dışarıdan bakıldığında **aynı işlemdir**: `totalSize()`. **Composite Pattern**, tekil nesnelerle (yaprak) bileşik nesneleri (dal/klasör) aynı çatı altında tek tipmiş gibi kullanmanı sağlar.

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

Bir dosya sisteminde toplam boyut hesaplamak istediğini düşünelim. Eğer `File` ve `Directory` ortak bir arayüzü paylaşmazsa istemci kod şöyle bir kabusa dönüşür:

```java
// Composite olmasaydı:
long total = 0;
for (Object item : root.getItems()) {
    if (item instanceof File f) {
        total += f.getSize();
    } else if (item instanceof Directory d) {
        // İç içe klasörler için burada tekrar döngü,
        // onun içinde bir daha instanceof...
    }
}
```

- İstemci, karşısındakinin tekil dosya mı yoksa klasör mü olduğunu sürekli kontrol etmek zorunda kalır.
- Yeni bir işlem (ör. toplam dosya sayısı veya ağaç çizimi) eklediğinde tüm o kırılgan `if/else` bloklarını tekrar yazarsın.

## 3. Çözüm ve Mimari Bakış

Hem tekil öğe (`FileLeaf`) hem de kapsayıcı (`DirectoryNode`) aynı `FileSystemNode` arayüzünü uygular. Üstelik Java 25'in **`sealed interface` + `record` + özyinelemeli `switch` desen eşleme** üçlüsüyle Composite deseni adeta fonksiyonel programlama zarafetine kavuşur!

```text
                      +------------------------------+
                      |     <<sealed interface>>     |
                      |        FileSystemNode        |
                      |------------------------------|
                      | + name(): String             |
                      | + totalSize(): long          |
                      | + fileCount(): int           |
                      | + renderTree(): String       |
                      +------------------------------+
                                ^            ^
                                |            |
                +---------------+            +--------------------+
                |                                                 |
    +-----------------------+                       +---------------------------+
    |    <<record>>         |                       |         <<record>>        |
    |       FileLeaf        |                       |       DirectoryNode       |
    |-----------------------|                       |---------------------------|
    | - name: String        |                       | - name: String            |
    | - sizeInBytes: long   |                       | - children: List<Node> ---+--> (0..* FileSystemNode)
    +-----------------------+                       +---------------------------+
```

## 4. Java 25 ile Modern Uygulama

İşte Java 25'in gücünü en iyi sergileyen pattern uygulamalarından biri! `FileLeaf` ve `DirectoryNode` birer `record`; tüm ağaç operasyonları ise `sealed interface` içinde özyinelemeli `switch` ve **adsız değişken (`_`)** kullanılarak yazılıyor:

```java
package com.jdp.structural.composite;

public sealed interface FileSystemNode permits FileLeaf, DirectoryNode {

    String name();

    default long totalSize() {
        return switch (this) {
            case FileLeaf(_, long sizeInBytes) -> sizeInBytes;
            case DirectoryNode(_, var children) -> children.stream()
                    .mapToLong(FileSystemNode::totalSize)
                    .sum();
        };
    }

    default int fileCount() {
        return switch (this) {
            case FileLeaf _ -> 1;
            case DirectoryNode(_, var children) -> children.stream()
                    .mapToInt(FileSystemNode::fileCount)
                    .sum();
        };
    }

    default String renderTree() {
        return renderTree(0);
    }

    private String renderTree(int depth) {
        String indent = "  ".repeat(depth);
        return switch (this) {
            case FileLeaf(String name, long size) ->
                    indent + "- " + name + " (" + size + " B)";
            case DirectoryNode(String name, var children) -> {
                StringBuilder sb = new StringBuilder();
                sb.append(indent).append("+ ").append(name).append("/");
                for (FileSystemNode child : children) {
                    sb.append("\n").append(child.renderTree(depth + 1));
                }
                yield sb.toString();
            }
        };
    }
}
```

Yaprak (`FileLeaf`) ve bileşik düğüm (`DirectoryNode`) sadece birkaç satır:

```java
package com.jdp.structural.composite;

import java.util.Objects;

public record FileLeaf(String name, long sizeInBytes) implements FileSystemNode {
    public FileLeaf {
        Objects.requireNonNull(name, "name boş olamaz");
        if (sizeInBytes < 0) {
            throw new IllegalArgumentException("Dosya boyutu negatif olamaz: " + sizeInBytes);
        }
    }
}
```

```java
package com.jdp.structural.composite;

import java.util.List;
import java.util.Objects;

public record DirectoryNode(String name, List<FileSystemNode> children) implements FileSystemNode {
    public DirectoryNode {
        Objects.requireNonNull(name, "name boş olamaz");
        Objects.requireNonNull(children, "children boş olamaz");
        children = List.copyOf(children);
    }

    public DirectoryNode(String name, FileSystemNode... children) {
        this(name, List.of(children));
    }
}
```

İstemci kodu ağacı tek bir ifadeyle kurar ve tek bir metodla sorgular:

```java
FileSystemNode project = new DirectoryNode(
        "jdp-projesi",
        new FileLeaf("pom.xml", 1_500),
        new DirectoryNode(
                "src",
                new FileLeaf("Main.java", 2_400),
                new FileLeaf("AppConfig.java", 1_100)
        )
);

long bytes = project.totalSize(); // 5000
int count = project.fileCount();  // 3
```

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Özellik | Klasik Java | Modern Java 25 |
|---|---|---|
| Düğüm türleri | Değiştirilebilir (`add/remove` metodlu) ağır sınıflar; `FileLeaf.add()` çağrılırsa `UnsupportedOperationException` fırlatırdı! | Değişmez (`immutable`) `record` sınıfları ve `List.copyOf` — yaprakta anlamsız `add()` metodu hiç yok! |
| Ağaç gezinimi | Her düğüme dağınık override metodlar veya karmaşık Visitor | `sealed interface` + `switch` record pattern ile tek yerde, derleyici güvenceli (exhaustive) özyineleme |
| Kullanılmayan alanlar | `case FileLeaf(String ignoredName, long size)` | Java 22+ / Java 25 adsız desen: `case FileLeaf(_, long sizeInBytes)` |
| Yeni düğüm eklendiğinde | Bir yerlerde unutulup runtime hatası çıkabilirdi | `sealed` sayesinde derleyici tüm `switch` bloklarında seni anında uyarır |

## 6. Gerçek Hayattan & JDK Örnekleri

- **Java Swing / AWT (`java.awt.Container` & `Component`):** `JPanel` içine hem `JButton` (yaprak) hem başka bir `JPanel` (bileşik) koyabilirsin; `repaint()` tüm ağacı özyinelemeli olarak çizer.
- **XML / HTML / JSON DOM Ağaçları (`org.w3c.dom.Node`):** Bir element hem metin düğümü hem de alt elementler barındırabilir.
- **Şirket Organizasyon Şeması / Menü Sistemleri:** Bir departman içinde çalışanlar ve alt departmanlar bulunur; toplam maaş bütçesi tek metodla hesaplanır.
- **Matematiksel İfade Ağaçları (AST):** Derleyicilerde `(3 + 5) * 2` ifadesi bir Composite ağacıdır.

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

**Ne Zaman Kullanmalı?**
- Verin doğal olarak **parça-bütün (ağaç)** hiyerarşisindeyse (klasörler, menüler, kategoriler, kargo kolileri, UI bileşenleri).
- İstemcinin tekil nesne ile nesne grubu arasında ayrım yapmadan aynı işlemi çağırmasını istediğinde.

**Ne Zaman Uzak Durmalı?**
- Düğüm türlerinin davranışları birbirinden çok farklıysa ve ortak arayüzü zorlama hale getiriyorsa.
- Yapın ağaç değil de döngülü bir graf (graph) ise — döngüler sonsuz özyinelemeye (StackOverflowError) yol açabilir!

## 8. Mini Meydan Okuma

1. `FileSystemNode` hiyerarşisine üçüncü bir tür ekle: `SymlinkLeaf(String name, FileSystemNode target)`.
2. `permits` listesine `SymlinkLeaf`'i eklediğin anda derleyicinin seni hangi `switch` ifadelerinde uyardığını gör!
3. `SymlinkLeaf` için `totalSize()` 0 bayt (sadece kısayol), `fileCount()` 0 ve `renderTree()` ise `"- kısayol -> hedef"` şeklinde göstersin.
