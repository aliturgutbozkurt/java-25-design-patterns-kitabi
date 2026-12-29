# Bölüm 11: Flyweight (Tüy Siklet / Hafif Ağırlık)

> **Kategori:** Yapısal (Structural) | **Zorluk:** Orta | **Kod:** `src/main/java/com/jdp/structural/flyweight/`

## 1. Günlük Hayattan Hikaye

İstanbul'daki Belgrad Ormanı'nı çizen bir 3D harita veya oyun geliştirdiğini hayal et. Ekranda **100.000 tane ağaç** var: 60.000 çam, 30.000 meşe, 10.000 kayın.

Eğer her bir çam ağacı için 5 MB'lık 3D gövde modeli ve yaprak dokusunu belleğe ayrı ayrı yüklersen:
`100.000 ağaç × 5 MB = 500 GB RAM!` Bilgisayar daha açılmadan alev alır!

Oysa dikkatli bakarsan, 60.000 çam ağacının tamamı **aynı 3D modeli, aynı rengi ve aynı yaprak dokusunu** kullanıyor. Tek farkları haritadaki `(x, y)` koordinatları!

Boks sporunda en hafif siklete **Flyweight (Tüy Siklet)** denir. **Flyweight Pattern** da ağır ve ortak veriyi (**intrinsic state**) bellekte tek bir kez saklayıp binlerce hafif nesne arasında paylaşarak RAM tüketimini dramatik şekilde düşürür.

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

Her `Tree` nesnesinin kendi içinde `name`, `color`, `textureMesh` (ve gerçek dünyada büyük byte dizileri / 3D mesh tamponları) kopyalarını tuttuğunu düşün:
- 2.000 ağaç diktiğinde 2.000 adet gereksiz ağır doku kopyası oluşur.
- 1.000.000 parçacık (mermi, yağmur damlası, harita pini, metin editöründeki karakter glifleri) olduğunda **OutOfMemoryError** kaçınılmaz hale gelir.
- Garbage Collector (GC) milyonlarca ağır nesneyi taramaktan uygulamayı dondurur.

## 3. Çözüm ve Mimari Bakış

Durumu ikiye ayırırız:
1. **İçsel Durum (Intrinsic State — Paylaşılan, Değişmez):** `TreeType(name, color, textureMesh)`. Tüm çam ağaçları için ortaktır ve değişmez (`immutable`).
2. **Dışsal Durum (Extrinsic State — Nesneye Özel):** `Tree(x, y, type)`. Sadece iki `int` koordinat ve paylaşılan `TreeType` referansını tutar — tüy gibi hafiftir!

Arada bir `TreeTypeFactory` bulunur ve `ConcurrentHashMap` ile aynı `TreeType`'ın bellekte sadece **bir kez** üretilmesini garanti eder.

```text
+------------+         plantTree(x, y, ...)         +-------------------+
|   Forest   | -----------------------------------> |  TreeTypeFactory  |
+------------+                                      | (ConcurrentHashMap|
      |                                             |       Cache)      |
      | holds 100.000x                              +-------------------+
      v                                                       |
+----------------------+                                      | aynı referansı döner
| Tree (x=10, y=20)    | ------+                              v
+----------------------+       |                    +-----------------------------+
+----------------------+       +------------------> |   <<record>> TreeType       |
| Tree (x=15, y=42)    | ------+                    | (Intrinsic / Paylaşılan)    |
+----------------------+       |                    | name="Çam", color="Yeşil"   |
+----------------------+       |                    | textureMesh="pine_mesh.obj" |
| Tree (x=99, y=88)    | ------+                    +-----------------------------+
+----------------------+
 (Extrinsic / Hafif)                                 (Bellekte SADECE 1 KOPYA!)
```

## 4. Java 25 ile Modern Uygulama

Java 25'in `record` özelliği Flyweight için biçilmiş kaftandır; çünkü paylaşılan bir Flyweight nesnesi **kesinlikle değişmez (immutable)** olmalıdır! Eğer biri paylaşılan çam ağacının rengini "pembe"ye çevirebilseydi, ormandaki 60.000 çam birden pembe olurdu. `record` bunu en baştan engeller.

Paylaşılan içsel durum (`Flyweight`):

```java
package com.jdp.structural.flyweight;

import java.util.Objects;

public record TreeType(String name, String color, String textureMesh) {
    public TreeType {
        Objects.requireNonNull(name, "name boş olamaz");
        Objects.requireNonNull(color, "color boş olamaz");
        Objects.requireNonNull(textureMesh, "textureMesh boş olamaz");
    }
}
```

Thread-safe Flyweight fabrikası (`ConcurrentHashMap` + Java 22+ adsız lambda parametresi `_`):

```java
package com.jdp.structural.flyweight;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class TreeTypeFactory {

    private final ConcurrentMap<String, TreeType> cache = new ConcurrentHashMap<>();

    public TreeType getTreeType(String name, String color, String textureMesh) {
        String key = name + "|" + color + "|" + textureMesh;
        return cache.computeIfAbsent(key, _ -> new TreeType(name, color, textureMesh));
    }

    public int cachedTypeCount() {
        return cache.size();
    }
}
```

Hafif dışsal bağlam (`Tree`) ve `Forest`:

```java
package com.jdp.structural.flyweight;

import java.util.Objects;

public record Tree(int x, int y, TreeType type) {
    public Tree {
        Objects.requireNonNull(type, "type boş olamaz");
    }

    public String render() {
        return type.name() + "[" + type.color() + "] @(" + x + "," + y + ")";
    }
}
```

```java
package com.jdp.structural.flyweight;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Forest {

    private final TreeTypeFactory factory;
    private final List<Tree> trees = new ArrayList<>();

    public Forest(TreeTypeFactory factory) {
        this.factory = Objects.requireNonNull(factory, "factory boş olamaz");
    }

    public Tree plantTree(int x, int y, String name, String color, String textureMesh) {
        TreeType sharedType = factory.getTreeType(name, color, textureMesh);
        Tree tree = new Tree(x, y, sharedType);
        trees.add(tree);
        return tree;
    }

    public int treeCount() { return trees.size(); }
    public int uniqueTypeCount() { return factory.cachedTypeCount(); }
    public List<Tree> trees() { return Collections.unmodifiableList(trees); }
}
```

Sonuç: **2.000 ağaç** diktiğimizde bellekte yalnızca **2 adet `TreeType`** nesnesi bulunur ve tüm çam ağaçları `assertSame(tree1.type(), tree2.type())` testinden geçer!

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Özellik | Klasik Java | Modern Java 25 |
|---|---|---|
| Değişmezlik garantisi | Tüm alanları `private final` yap, setter koyma, `equals/hashCode` elle yaz | `record TreeType(...)` ile doğal ve garantili immutability |
| Önbellek eşzamanlılığı | `synchronized` blokları içinde `containsKey` + `put` (yavaş ve hataya açık) | `ConcurrentHashMap.computeIfAbsent(key, _ -> ...)` ile atomik, lock-striping performanslı önbellekleme |
| Kullanılmayan lambda parametresi | `k -> new TreeType(...)` (kullanılmayan `k` uyarısı) | Java 22+ / Java 25 adsız değişken: `_ -> new TreeType(...)` |

## 6. Gerçek Hayattan & JDK Örnekleri

Java'yı her gün kullanırken aslında farkında olmadan Flyweight kullanıyorsun!
- **`Integer.valueOf(int)`:** `-128` ile `127` arasındaki tamsayılar `IntegerCache` içinde önbelleklenir! Bu yüzden `Integer.valueOf(42) == Integer.valueOf(42)` her zaman `true` dönerken, `Integer.valueOf(500) == Integer.valueOf(500)` `false` döner!
- **Java String Pool (`"merhaba"` / `String.intern()`):** Aynı metin sabitleri JVM içinde tek bir kopya olarak paylaşılır.
- **`Boolean.TRUE` / `Boolean.FALSE` ve `Enum` sabitleri:** Bellekte tek kopya olarak yaşarlar.
- **Metin Editörleri (IDE, Word):** 500 sayfalık bir belgede 1.000.000 karakter olabilir ama her `'A'` harfinin font glifi bellekte tek bir kez tutulur.

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

**Ne Zaman Kullanmalı?**
- Uygulamanda **on binlerce / milyonlarca benzer nesne** oluşuyor ve profillemede (profiler / heap dump) bellek darboğazı görüyorsan.
- Nesnelerin durumunun büyük kısmı tekrar eden ve değişmez (paylaşılabilir) veriden oluşuyorsa.

**Ne Zaman Uzak Durmalı?**
- Erken optimizasyon (premature optimization) olarak! Sadece 50 tane nesnen varsa Flyweight önbelleği kod karmaşıklığına değmez.
- Önbellek sınırsız büyüyorsa dikkat: Sürekli farklı anahtarlar geliyorsa `ConcurrentHashMap` bellek sızıntısına (memory leak) dönüşebilir; bu durumda bounded cache (ör. Caffeine / `WeakReference`) gerekir.

## 8. Mini Meydan Okuma

1. `TreeTypeFactory` içindeki önbelleğe bir üst sınır (örneğin maksimum 100 farklı `TreeType`) veya `record TreeTypeKey(String name, String color, String textureMesh)` anahtarı ekle — string birleştirme (`name + "|" + color`) yerine `record` anahtarının neden daha güvenli olduğunu düşün!
2. `Forest` içine `renderAll()` metodu ekleyip 10.000 ağaçlık ormanda `uniqueTypeCount()` değerinin hâlâ sabit kaldığını testle doğrula.
