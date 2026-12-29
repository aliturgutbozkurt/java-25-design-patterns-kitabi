# Bölüm 16: Iterator (Yineleyici)

> **Kategori:** Davranışsal (Behavioral) | **Zorluk:** Kolay | **Kod:** `src/main/java/com/jdp/behavioral/iterator/`

---

## 1. Günlük Hayattan Hikaye

Kulaklığınızı taktınız, kod yazarken dinlediğiniz favori çalma listenizi (Playlist) açtınız ve sadece **"Sonraki Şarkı"** tuşuna basıyorsunuz. Şarkılar arka planda bir dizide mi (`Array`), çift yönlü bağlı listede mi (`LinkedList`), yoksa bir veritabanı imlecinde mi tutuluyor — hiç umurunuzda değil! Hatta bazen *"Sadece Rock şarkıları arasında sırayla gez"* ya da *"Listeyi sondan başa çal"* diyorsunuz; ama elinizdeki kumanda hep aynı: **Sırada şarkı var mı (`hasNext`)? Varsa ver (`next`)!**

İşte **Iterator (Yineleyici)** deseni, bir koleksiyonun içindeki veri yapısını dış dünyaya hiç ifşa etmeden, elemanları üzerinde tek tip ve güvenli bir şekilde gezinmemizi sağlayan "evrensel uzaktan kumanda"dır.

---

## 2. Problem: Bu Pattern Olmasaydı Ne Olurdu?

`Playlist` sınıfının şarkıları içeride `Song[]` dizisiyle tuttuğunu ve bunu dışarıya `getSongs()` diye açtığını düşünün:

```java
// Kötü Tasarım: İç veri yapısı dışarı sızıyor!
Song[] songs = playlist.getSongs();
for (int i = 0; i < songs.length; i++) {
    if (songs[i].genre().equalsIgnoreCase("Rock")) {
        play(songs[i]);
    }
}
```

Yarın performans veya özellik gereği `Song[]` dizisini `ArrayDeque`, `LinkedHashSet` veya veritabanından parça parça (lazy) okuyan bir yapıya çevirmek istediğinizde, `getSongs()` kullanan **tüm istemci kodları kırılır!** Ayrıca aynı liste üzerinde hem normal gezinme hem türe göre filtrelenmiş gezinme hem de tersten gezinme gerektiğinde, gezinme mantığı her istemcide tekrar tekrar kopyalanır.

---

## 3. Çözüm ve Mimari Bakış

Iterator deseni, **veri saklama sorumluluğunu** (`Playlist`) **gezinme sorumluluğundan** (`Iterator<Song>`) ayırır. `Playlist` sınıfı `Iterable<Song>` arayüzünü uygular; böylece Java'nın `for-each` döngüsüyle, özel filtreli yineleyicilerle (`byGenre`), `SequencedCollection` görünümüyle ve `Stream` API ile kusursuz çalışır.

```text
  +--------------------+                     +-------------------------+
  |   İstemci Kodu     | --- for-each -----> |  Playlist               |
  | (for (Song s : p)) | --- byGenre() ----> |  implements Iterable    |
  |                    | --- stream() -----> |  (SequencedCollection)  |
  +---------+----------+                     +------------+------------+
            |                                             |
            | hasNext() / next()                          | üretir
            v                                             v
  +--------------------+                     +-------------------------+
  |  Iterator<Song>    | <------------------ |  GenreIterator          |
  |   <<interface>>    |                     |  (özel filtreli imleç)  |
  +--------------------+                     +-------------------------+
```

---

## 4. Java 25 ile Modern Uygulama

Modern Java'da Iterator deseni sadece klasik `hasNext()` / `next()` yazmaktan ibaret değildir. Java 21 ile standartlaşan **`SequencedCollection`** ve **`StreamSupport`** ile birleştiğinde çok daha güçlü hale gelir:
- `SequencedCollection<Song>` sayesinde `addFirst`, `addLast`, `getFirst`, `getLast` ve `reversed()` ücretsiz gelir.
- `Playlist` `Iterable<Song>` uyguladığı için `for (Song s : playlist)` doğrudan çalışır.
- `byGenre("Rock")` metodu, iç listeyi dışarı açmadan özel bir `GenreIterator` döndürür.
- `stream()` metodu `spliterator()` üzerinden tüm Stream API gücünü (`map`, `filter`, `sum`) kullanıma sunar.

### Veri Modeli (`Song`)

```java
package com.jdp.behavioral.iterator;

import java.util.Objects;

public record Song(
        String title,
        String artist,
        String genre,
        int durationSeconds
) {
    public Song {
        Objects.requireNonNull(title, "Şarkı adı boş olamaz");
        Objects.requireNonNull(artist, "Sanatçı adı boş olamaz");
        Objects.requireNonNull(genre, "Tür boş olamaz");
        if (durationSeconds <= 0) {
            throw new IllegalArgumentException("Şarkı süresi pozitif olmalıdır: " + durationSeconds);
        }
    }
}
```

### Özel `Iterable`, `Iterator`, `SequencedCollection` ve `Stream` (`Playlist`)

```java
package com.jdp.behavioral.iterator;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.SequencedCollection;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public final class Playlist implements Iterable<Song> {

    private final String name;
    private final SequencedCollection<Song> songs = new ArrayList<>();

    public Playlist(String name) {
        this.name = Objects.requireNonNull(name, "Liste adı boş olamaz");
    }

    public String name() {
        return name;
    }

    public void addSong(Song song) {
        songs.addLast(Objects.requireNonNull(song, "Şarkı null olamaz"));
    }

    public void addFirst(Song song) {
        songs.addFirst(Objects.requireNonNull(song, "Şarkı null olamaz"));
    }

    public Song firstSong() {
        return songs.getFirst();
    }

    public Song lastSong() {
        return songs.getLast();
    }

    public int size() {
        return songs.size();
    }

    public SequencedCollection<Song> reversedView() {
        return songs.reversed();
    }

    @Override
    public Iterator<Song> iterator() {
        return List.copyOf(songs).iterator();
    }

    public Iterable<Song> byGenre(String genre) {
        Objects.requireNonNull(genre, "Tür boş olamaz");
        List<Song> snapshot = List.copyOf(songs);
        return () -> new GenreIterator(snapshot, genre);
    }

    public Stream<Song> stream() {
        return StreamSupport.stream(spliterator(), false);
    }

    private static final class GenreIterator implements Iterator<Song> {

        private final List<Song> snapshot;
        private final String targetGenre;
        private int cursor = 0;

        private GenreIterator(List<Song> snapshot, String targetGenre) {
            this.snapshot = snapshot;
            this.targetGenre = targetGenre;
            advanceToNextMatch();
        }

        private void advanceToNextMatch() {
            while (cursor < snapshot.size()
                    && !snapshot.get(cursor).genre().equalsIgnoreCase(targetGenre)) {
                cursor++;
            }
        }

        @Override
        public boolean hasNext() {
            return cursor < snapshot.size();
        }

        @Override
        public Song next() {
            if (!hasNext()) {
                throw new NoSuchElementException("Bu türde başka şarkı kalmadı: " + targetGenre);
            }
            Song current = snapshot.get(cursor++);
            advanceToNextMatch();
            return current;
        }
    }
}
```

### Kullanım Örneği

```java
// 1. Standart for-each (Iterable sayesinde)
for (Song song : playlist) {
    System.out.println(song.title());
}

// 2. Özel tür filtresi (GenreIterator)
for (Song rockSong : playlist.byGenre("Rock")) {
    System.out.println("Rock: " + rockSong.title());
}

// 3. SequencedCollection ile tersten görünüm ve Stream API
Song last = playlist.reversedView().getFirst();
int totalSeconds = playlist.stream().mapToInt(Song::durationSeconds).sum();
```

---

## 5. Eskiden vs. Java 25 (Ufuk Açıcı Karşılaştırma)

| Özellik | Klasik Java | Modern Java 25 |
|---|---|---|
| **İlk / son eleman erişimi** | `list.get(0)` ve `list.get(list.size() - 1)` | `SequencedCollection`: `getFirst()` ve `getLast()` |
| **Tersten gezinme** | `ListIterator` ile geriye dönen karmaşık `while (it.hasPrevious())` | Tek metot: `songs.reversed()` (sıfır kopya görünüm!) |
| **İçsel vs. Dışsal Yineleme** | Sadece dışsal (`while (it.hasNext())`) | `Stream` + `Spliterator` ile içsel ve paralel yineleme |
| **ConcurrentModificationException riski** | Gezinirken listeye ekleme yapılırsa anında patlama | `List.copyOf(songs)` ile anlık görüntü (snapshot) üzerinden güvenli yineleme |

---

## 6. Gerçek Hayattan & JDK Örnekleri

- **`java.util.Iterator` & `java.lang.Iterable`:** Java Collections Framework'ün kalbidir. `ArrayList`, `HashSet`, `TreeSet` ve `ArrayDeque` hepsi aynı `for-each` sözleşmesiyle gezilir.
- **`java.util.Scanner`:** Dosya veya konsol girdisini satır satır ya da kelime kelime okuyan bir `Iterator<String>` uygulamasıdır.
- **`java.sql.ResultSet`:** Milyonlarca satırlık veritabanı sonucunu belleğe bir anda yüklemeden `rs.next()` ile parça parça (lazy) gezer.
- **`java.nio.file.DirectoryStream<Path>`:** Bir klasördeki dosyaları `Iterable` olarak verimli biçimde tarar.

---

## 7. Ne Zaman Kullanmalı, Ne Zaman Uzak Durmalı?

**Ne Zaman Kullanmalı?**
- Kendi özel veri yapınız (ağaç, graf, sayfalı API sonucu, özel çalma listesi) varsa ve iç yapıyı gizlemek istiyorsanız.
- Aynı koleksiyon üzerinde birden fazla farklı gezinme stratejisi (BFS/DFS, türe göre, rastgele/shuffle, tersten) sunmak istiyorsanız.
- Büyük veri setlerini belleğe tek seferde yüklemeden tembel (lazy) şekilde dolaşmak istiyorsanız.

**Ne Zaman Uzak Durmalı?**
- Elindeki veri zaten standart bir `List` veya `Set` ise ve basit bir filtreleme yapıyorsanız, sıfırdan `Iterator` sınıfı yazmak yerine doğrudan `list.stream().filter(...)` kullanın.

---

## 8. Mini Meydan Okuma

1. `Playlist` sınıfına şarkıları karıştırarak gezen ancak orijinal sırayı bozmayan bir `shuffled()` (`Iterable<Song>`) metodu ekleyin.
2. Toplam süresi belirli bir limiti (örneğin 10 dakikayı) geçmeyecek kadar şarkı döndüren `withinDuration(int maxSeconds)` özel bir `Iterator` yazın.
3. Sayfalı (paginated) bir REST API'den 100'er kayıt çeken tembel (lazy) bir `PagedApiIterator<T>` tasarımını kağıt üzerinde çizin: `hasNext()` yeni sayfayı ne zaman istemeli?
