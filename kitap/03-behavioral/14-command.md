# Bölüm 14: Command (Komut)

> **Kategori:** Davranışsal (Behavioral) | **Zorluk:** Orta | **Kod:** `src/main/java/com/jdp/behavioral/command/`

---

## 1. Günlük Hayattan Hikaye

Favori esnaf lokantanıza oturdunuz. Masaya garson geldi ve siparişinizi aldı: *"Bir mercimek çorbası, bir kuru fasulye, az pilav."* Garson mutfağa koşup şefe bağırarak tarif vermez; siparişinizi bir **adisyon fişine** yazar ve mutfak tezgahındaki sıraya asar. Şef sırası gelince fişi okur ve yemeği hazırlar.

Şimdi bu fişin (komut nesnesinin) size kazandırdığı süper güçlere bakın:
- **Garson yemek yapmayı bilmek zorunda değil** — sadece fişi iletir.
- **Siparişler kuyruğa alınabilir** — mutfak yoğunken fişler sırayla işlenir.
- **İptal / Geri Alma (Undo) yapılabilir** — "Pardon pilavı iptal edelim" dediğinizde fişten geri dönülür.
- **Kayıt (Log) tutulur** — gün sonunda hangi yemekten kaç tane söylendiği fişlerden çıkarılır.

Yazılım dünyasında bir işlemi nesneye dönüştüren bu "adisyon fişi" yaklaşımına **Command (Komut)** deseni denir. En meşhur kullanım alanı ise her gün yüzlerce kez bastığımız **`Ctrl+Z` (Geri Al) ve `Ctrl+Y` (Yinele)** mekanizmasıdır!

---

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

Bir metin editörü yazdığınızı düşünün. Kullanıcı metin ekliyor, siliyor, kopyalıyor, kalınlaştırıyor. Eğer her buton veya klavye kısayolu doğrudan `TextDocument` üzerinde işlem yaparsa:

```java
// Kötü Tasarım: İşlemler uçup gidiyor, geri alma imkansız!
document.insert(0, "Merhaba ");
document.delete(0, 4);
// Kullanıcı Ctrl+Z'ye bastı... Az önce ne silinmişti? Hangi konumdan silinmişti? Hiçbir iz yok!
```

Geri alma eklemek için `TextDocument` sınıfının içine her işlemin geçmişini tutan karmaşık listeler, bayraklar ve `switch` blokları tıkıştırmaya başlarsınız. Sonuç: Metin belgesi hem metni yönetmek hem de geçmişi, makroları ve kuyruğu yönetmek zorunda kalan devasa bir sınıfa dönüşür.

---

## 3. Çözüm ve Mimari Bakış

Command deseni, **"ne yapılacağını"** anlatan her isteği `EditorCommand` arayüzünü uygulayan bağımsız bir nesneye sarar. Bu nesne, işlemi yapmak için gereken tüm parametreleri (`position`, `text`, `length`) ve geri almak için gereken bilgiyi (`deletedText`) kendi içinde taşır.

```text
  +----------------+         execute(cmd)         +------------------+
  |   İstemci /    | ---------------------------> |  CommandHistory  |
  |   Kullanıcı    |                              |    (Invoker)     |
  +----------------+                              | - undoStack      |
                                                  | - redoStack      |
                                                  +--------+---------+
                                                           |
                                              execute() /  |  undo()
                                                           v
                                                  +------------------+
                                                  |  EditorCommand   |
                                                  |   <<interface>>  |
                                                  +--------+---------+
                                                           ^
                                          +----------------+----------------+
                                          |                                 |
                              +-----------+-----------+         +-----------+-----------+
                              |   InsertTextCommand   |         |   DeleteTextCommand   |
                              +-----------+-----------+         +-----------+-----------+
                                          |                                 |
                                          +----------------+----------------+
                                                           |
                                                           v
                                                  +------------------+
                                                  |   TextDocument   |
                                                  |    (Receiver)    |
                                                  +------------------+
```

---

## 4. Java 25 ile Modern Uygulama

Metin editörümüzde dört rol tertemiz ayrılmıştır:
- **Receiver (`TextDocument`):** Gerçek işi (`insert`, `delete`) yapan sınıf. Geçmişten haberi yoktur.
- **Command (`EditorCommand`):** `execute()`, `undo()` ve `description()` sözleşmesi.
- **Concrete Commands (`InsertTextCommand`, `DeleteTextCommand`):** Her biri kendi işlemini nasıl yapacağını ve nasıl geri alacağını bilir.
- **Invoker (`CommandHistory`):** İki adet `ArrayDeque` yığını (`undoStack` ve `redoStack`) ile sınırsız geri al / yinele desteği sunar.

### Alıcı (Receiver) ve Komut Arayüzü

```java
package com.jdp.behavioral.command;

public final class TextDocument {

    private final StringBuilder buffer = new StringBuilder();

    public void insert(int position, String text) {
        validatePosition(position);
        buffer.insert(position, text);
    }

    public String delete(int position, int length) {
        validatePosition(position);
        if (length < 0 || position + length > buffer.length()) {
            throw new IndexOutOfBoundsException(
                    "Silme aralığı geçersiz: konum=%d, uzunluk=%d, toplam=%d"
                            .formatted(position, length, buffer.length())
            );
        }
        String deleted = buffer.substring(position, position + length);
        buffer.delete(position, position + length);
        return deleted;
    }

    public String content() {
        return buffer.toString();
    }

    public int length() {
        return buffer.length();
    }

    private void validatePosition(int position) {
        if (position < 0 || position > buffer.length()) {
            throw new IndexOutOfBoundsException(
                    "Geçersiz imleç konumu: %d (belge uzunluğu: %d)".formatted(position, buffer.length())
            );
        }
    }
}
```

```java
package com.jdp.behavioral.command;

public interface EditorCommand {

    void execute();

    void undo();

    String description();
}
```

### Somut Komutlar (`InsertTextCommand` & `DeleteTextCommand`)

```java
package com.jdp.behavioral.command;

import java.util.Objects;

public final class InsertTextCommand implements EditorCommand {

    private final TextDocument document;
    private final int position;
    private final String text;

    public InsertTextCommand(TextDocument document, int position, String text) {
        this.document = Objects.requireNonNull(document);
        this.position = position;
        this.text = Objects.requireNonNull(text);
    }

    @Override
    public void execute() {
        document.insert(position, text);
    }

    @Override
    public void undo() {
        document.delete(position, text.length());
    }

    @Override
    public String description() {
        return "Ekle('%s' @%d)".formatted(text, position);
    }
}
```

```java
package com.jdp.behavioral.command;

import java.util.Objects;

public final class DeleteTextCommand implements EditorCommand {

    private final TextDocument document;
    private final int position;
    private final int length;
    private String deletedText = "";

    public DeleteTextCommand(TextDocument document, int position, int length) {
        this.document = Objects.requireNonNull(document);
        this.position = position;
        this.length = length;
    }

    @Override
    public void execute() {
        deletedText = document.delete(position, length);
    }

    @Override
    public void undo() {
        document.insert(position, deletedText);
    }

    @Override
    public String description() {
        return "Sil(%d karakter @%d)".formatted(length, position);
    }
}
```

### Undo / Redo Yöneticisi (`CommandHistory`)

```java
package com.jdp.behavioral.command;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

public final class CommandHistory {

    private final Deque<EditorCommand> undoStack = new ArrayDeque<>();
    private final Deque<EditorCommand> redoStack = new ArrayDeque<>();

    public void execute(EditorCommand command) {
        Objects.requireNonNull(command, "Komut null olamaz");
        command.execute();
        undoStack.push(command);
        redoStack.clear(); // Yeni bir işlem yapıldığında eski redo dalı geçersiz olur
    }

    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }
        EditorCommand command = undoStack.pop();
        command.undo();
        redoStack.push(command);
        return true;
    }

    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }
        EditorCommand command = redoStack.pop();
        command.execute();
        undoStack.push(command);
        return true;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public List<String> undoDescriptions() {
        return undoStack.stream()
                .map(EditorCommand::description)
                .toList();
    }
}
```

---

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Özellik | Klasik Java | Modern Java 25 |
|---|---|---|
| **Yığın veri yapısı** | Senkronize ve yavaş `java.util.Stack` | Çok daha hızlı ve modern `ArrayDeque` |
| **Geri alma gerektirmeyen komutlar** | Her işlem için ayrı anonim sınıf (`new Runnable() { ... }`) | Tek satırlık lambda veya metot referansı (`doc::clear`) |
| **Geçmiş listeleme** | Manuel döngü ile yeni liste oluşturma | `undoStack.stream().map(...).toList()` (immutable liste) |
| **Komut birleştirme (Macro)** | Özel bir `MacroCommand` sınıfı ile `List<EditorCommand>` çalıştırma | `record MacroCommand(List<EditorCommand> steps) implements EditorCommand` ile 10 satırda temiz çözüm |

---

## 6. Gerçek Hayattan & JDK Örnekleri

- **`java.lang.Runnable` ve `java.util.concurrent.Callable`:** Java'nın en temel Command arayüzleridir. Bir işi nesneleştirip `ExecutorService` veya Java 21+ **Virtual Threads** (`Executors.newVirtualThreadPerTaskExecutor()`) kuyruğuna teslim etmenizi sağlar.
- **Swing `javax.swing.Action` ve `UndoManager`:** Masaüstü uygulamalarında menü, araç çubuğu ve kısayol tuşlarının aynı komutu paylaşmasını sağlar.
- **Veritabanı Göç Araçları (Flyway / Liquibase):** Her migration adımı `up()` (execute) ve `down()` (undo) mantığıyla çalışan bir komuttur.
- **CQRS (Command Query Responsibility Segregation):** Modern mikroservis mimarilerinde yazma işlemlerinin her biri bir `Command` nesnesi olarak modellenir.

---

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

**Ne Zaman Kullanmalı?**
- **Undo / Redo (Geri Al / Yinele)** özelliği gerekiyorsa.
- İşlemleri kuyruğa almak, zamanlamak, yeniden denemek (retry) veya ağ üzerinden serileştirip başka bir sunucuda çalıştırmak istiyorsanız.
- Birden fazla komutu tek bir **Makro (Composite Command)** altında birleştirmek istiyorsanız.

**Ne Zaman Uzak Durmalı?**
- Geri alma, kuyruklama veya loglama gibi hiçbir ihtiyacınız yoksa; basit bir metot çağrısını sırf "desen olsun" diye 3 sınıfa sarmak gereksiz kalabalık yaratır.
- Geri alma gerekmiyorsa, ağır bir Command hiyerarşisi yerine `Runnable` veya `Consumer<T>` kullanmak çoğu zaman yeterlidir.

---

## 8. Mini Meydan Okuma

1. Birden fazla `EditorCommand` nesnesini sırayla çalıştıran ve `undo()` çağrıldığında bunları **ters sırada** geri alan bir `MacroCommand` (`record`) yazın.
2. `CommandHistory` sınıfına bir `maxHistorySize` (örneğin en fazla 50 adım) limiti ekleyin; limit dolduğunda en eski komut yığının dibinden (`removeLast()`) otomatik olarak düşsün.
3. Belgedeki belirli bir kelimeyi başka bir kelimeyle değiştiren `ReplaceTextCommand` sınıfını yazıp `Undo/Redo` testini ekleyin.
