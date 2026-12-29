# Bölüm 15: Interpreter (Yorumlayıcı)

> **Kategori:** Davranışsal (Behavioral) | **Zorluk:** Orta-Zor | **Kod:** `src/main/java/com/jdp/behavioral/interpreter/`

---

## 1. Günlük Hayattan Hikaye

Bir orkestra şefinin önündeki müzik notasını düşünün. Sayfada aslında sadece çizgiler, noktalar ve semboller vardır: `Do`, `Re`, `Mi`, susturma işareti, tempo hızlandırma işareti... Bir müzisyen bu sembolleri okuduğunda zihninde anında sese çevirir. Yani elinde bir **dil (gramer)** ve bu dili anlamlandıran bir **yorumlayıcı** vardır.

Yazılımda da sık sık kendi küçük dilimizi (DSL — Domain Specific Language) tanımlamak isteriz. Örneğin bir e-ticaret şirketinde pazarlama ekibi kampanya formüllerini yazılımcıya sormadan panele yazmak ister:
- `(fiyat * adet) - indirim`
- `(taban + bonus) * katsayi / 2`

Her yeni kampanya formülü için Java kodu yazıp canlıya almak (deploy) yerine, bu küçük ifadeleri bir **Soyut Sözdizimi Ağacına (AST)** dönüştürüp anında hesaplayan bir motor yazarız. İşte **Interpreter (Yorumlayıcı)** deseni tam olarak bu küçük dilleri temsil etme ve değerlendirme sanatıdır.

---

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

Eğer ifadeleri yapılandırılmış bir ağaç (AST) olarak modellemezseniz, ham `String` üzerinde `split`, `indexOf` ve iç içe döngülerle hesaplama yapmaya çalışırsınız:

```java
// Kötü Tasarım: String parçalama cehennemi!
// Parantezler, işlem önceliği (* ve / önce), değişkenler gelince kod tamamen çöker.
if (formula.contains("*")) {
    String[] parts = formula.split("\\*");
    // Peki ya "(fiyat + kargo) * adet - indirim" gelirse?!
}
```

String üzerinde doğrudan işlem yapmanın üç büyük felaketi vardır:
1. **İşlem önceliği ve iç içe parantezler** neredeyse imkansız hale gelir.
2. Aynı formülü hem **hesaplamak** hem de **okunabilir yazdırmak** veya **doğrulamak** için metni her seferinde baştan parçalamanız gerekir.
3. Yeni bir operatör (örneğin üs alma veya `max(a, b)`) eklemek tüm string mantığını baştan yazmayı gerektirir.

---

## 3. Çözüm ve Mimari Bakış

Interpreter deseni problemi iki temiz aşamaya böler:
1. **AST (Soyut Sözdizimi Ağacı):** Dilin her kuralı bir düğüm tipidir (`NumberLiteral`, `Variable`, `Add`, `Subtract`, `Multiply`, `Divide`).
2. **Yorumlayıcı (`ExpressionEvaluator`):** Ağacı özyinelemeli (recursive) olarak gezer ve bir `context` (değişken değerleri haritası) kullanarak sonucu üretir.

Örneğin `fiyat * adet - indirim` ifadesinin ağacı şöyledir:

```text
                      +----------------+
                      |    Subtract    |
                      +-------+--------+
                              |
              +---------------+---------------+
              |                               |
              v                               v
      +---------------+              +-----------------+
      |   Multiply    |              | Variable        |
      +-------+-------+              | ("indirim")     |
              |                      +-----------------+
      +-------+-------+
      |               |
      v               v
+-----------+   +-----------+
| Variable  |   | Variable  |
| ("fiyat") |   | ("adet")  |
+-----------+   +-----------+
```

---

## 4. Java 25 ile Modern Uygulama

Klasik GoF kitabında Interpreter deseni biraz ağır ve kalabalıktır; her düğümün kendi `interpret()` metodunu yazması gerekir. Ancak **Java 25'te `sealed interface` + `record` + `switch` Pattern Matching** birleşimi bu deseni inanılmaz derecede zarif ve güvenli hale getirir!

Derleyici, `Expression` arayüzünün yalnızca 6 alt tipi olduğunu bilir. Yarın 7. bir tip (örneğin `Power`) eklerseniz, `ExpressionEvaluator` içindeki `switch` ifadesi derleme hatası vererek sizi uyarır — hiçbir durumu unutmanız mümkün olmaz!

### Kapalı AST Hiyerarşisi (`Expression`)

```java
package com.jdp.behavioral.interpreter;

import java.util.Objects;

public sealed interface Expression {

    record NumberLiteral(double value) implements Expression {
    }

    record Variable(String name) implements Expression {
        public Variable {
            Objects.requireNonNull(name, "Değişken adı boş olamaz");
            if (name.isBlank()) {
                throw new IllegalArgumentException("Değişken adı boşluk olamaz");
            }
        }
    }

    record Add(Expression left, Expression right) implements Expression {
    }

    record Subtract(Expression left, Expression right) implements Expression {
    }

    record Multiply(Expression left, Expression right) implements Expression {
    }

    record Divide(Expression left, Expression right) implements Expression {
    }
}
```

### Pattern Matching ile Yorumlayıcı (`ExpressionEvaluator`)

```java
package com.jdp.behavioral.interpreter;

import java.util.Map;
import java.util.Objects;

public final class ExpressionEvaluator {

    public double evaluate(Expression expression, Map<String, Double> context) {
        Objects.requireNonNull(expression, "İfade null olamaz");
        Objects.requireNonNull(context, "Bağlam (context) null olamaz");

        return switch (expression) {
            case Expression.NumberLiteral(var value) -> value;
            case Expression.Variable(var name) -> {
                Double value = context.get(name);
                if (value == null) {
                    throw new IllegalArgumentException("Tanımsız değişken: " + name);
                }
                yield value;
            }
            case Expression.Add(var left, var right) ->
                    evaluate(left, context) + evaluate(right, context);
            case Expression.Subtract(var left, var right) ->
                    evaluate(left, context) - evaluate(right, context);
            case Expression.Multiply(var left, var right) ->
                    evaluate(left, context) * evaluate(right, context);
            case Expression.Divide(var left, var right) -> {
                double divisor = evaluate(right, context);
                if (divisor == 0.0) {
                    throw new ArithmeticException("Sıfıra bölme hatası");
                }
                yield evaluate(left, context) / divisor;
            }
        };
    }

    public String format(Expression expression) {
        return switch (expression) {
            case Expression.NumberLiteral(var value) ->
                    value == Math.floor(value) ? String.valueOf((long) value) : String.valueOf(value);
            case Expression.Variable(var name) -> name;
            case Expression.Add(var l, var r) -> "(%s + %s)".formatted(format(l), format(r));
            case Expression.Subtract(var l, var r) -> "(%s - %s)".formatted(format(l), format(r));
            case Expression.Multiply(var l, var r) -> "(%s * %s)".formatted(format(l), format(r));
            case Expression.Divide(var l, var r) -> "(%s / %s)".formatted(format(l), format(r));
        };
    }
}
```

### Kullanım Örneği (`ExpressionParser` ile)

`ExpressionParser.parse(...)` metni işlem önceliğine uygun olarak AST'ye dönüştürür:

```java
Expression expr = ExpressionParser.parse("fiyat * adet - indirim");
ExpressionEvaluator evaluator = new ExpressionEvaluator();

double total = evaluator.evaluate(expr, Map.of(
        "fiyat", 250.0,
        "adet", 4.0,
        "indirim", 150.0
)); // 850.0

String pretty = evaluator.format(expr); // "((fiyat * adet) - indirim)"
```

---

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Özellik | Klasik GoF / Eski Java | Modern Java 25 |
|---|---|---|
| **AST düğümleri** | 6 ayrı dosya, constructor + getter + equals + toString (200+ satır) | Tek bir `sealed interface` içinde 6 `record` (~30 satır) |
| **Yeni işlem eklemek** | Her düğüm sınıfına yeni metot eklemek gerekir (veya ağır Visitor deseni) | `ExpressionEvaluator` içine tek bir yeni `switch` metodu (`format`, `optimize`, `toSql`) |
| **Eksiklik kontrolü** | Çalışma zamanında `UnsupportedOperationException` riski | Derleme zamanında **exhaustive switch** garantisi |
| **Alanlara erişim** | `((Add) expr).getLeft()` cast kalabalığı | `case Expression.Add(var left, var right)` ile doğrudan deconstruction |

---

## 6. Gerçek Hayattan & JDK Örnekleri

- **`java.util.regex.Pattern`:** Düzenli ifadeleri (`^[a-z]+@[a-z]+\.com$`) önce içsel bir düğüm ağacına derler, ardından `Matcher` bu ağacı yorumlar.
- **Spring Expression Language (SpEL):** `@Value("#{user.age > 18 ? 'yetiskin' : 'genc'}")` gibi ifadeler Spring içinde bir Interpreter tarafından AST'ye çevrilip değerlendirilir.
- **`java.text.MessageFormat` ve `DateTimeFormatter`:** `"dd.MM.yyyy HH:mm"` gibi şablonları parçalayıp yorumlayan mini dillerdir.
- **SQL / JPQL / GraphQL motorları:** Sorgu metnini önce AST'ye çevirir, sonra veritabanı planına yorumlar.

---

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

**Ne Zaman Kullanmalı?**
- Tekrar eden, küçük ve sınırları belli bir kural diliniz varsa (kampanya formülleri, filtre sorguları, yetkilendirme kuralları).
- İş kurallarını kodu yeniden derlemeden dışarıdan (veritabanı veya arayüzden) değiştirmek istiyorsanız.

**Ne Zaman Uzak Durmalı?**
- Diliniz çok karmaşıklaşıyorsa (döngüler, fonksiyon tanımları, tip sistemi vb.) el ile Interpreter yazmak yerine **ANTLR** gibi bir parser generator veya gömülü bir betik motoru (GraalJS, Groovy, SpEL) kullanın.
- Performansın nanosaniye düzeyinde kritik olduğu döngülerde her seferinde metni parse etmeyin; AST'yi bir kez parse edip önbelleğe (cache) alın ve sadece `evaluate` çağırın.

---

## 8. Mini Meydan Okuma

1. `Expression` arayüzüne `record Negate(Expression inner)` (tekli eksi işareti, örn. `-fiyat`) düğümünü ekleyin. Derleyicinin `ExpressionEvaluator` içindeki iki `switch` metodunda da sizi nasıl uyardığını gözlemleyin!
2. `ExpressionEvaluator` içine bir `simplify(Expression)` metodu yazın: `x + 0` ifadesini `x`'e, `x * 1` ifadesini `x`'e, `x * 0` ifadesini `NumberLiteral(0)` değerine sadeleştirsin (sabit katlama / constant folding).
3. `ExpressionParser` içine `^` (üs alma) operatörünü ekleyip `2 ^ 3 + 1 = 9` testini geçirin.
