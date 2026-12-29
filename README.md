# Java 25 ile Design Patterns Kitabı

> **Basit Türkçe, eğlenceli anlatım, günlük hayattan unutulmaz hikayeler ve modern Java 25 LTS kod örnekleriyle tüm 23 GoF Design Pattern'ı tek repoda!**

![Java 25](https://img.shields.io/badge/Java-25%20LTS-EA580C?style=for-the-badge&logo=openjdk&logoColor=white)
![Patterns](https://img.shields.io/badge/GoF%20Patterns-23%2F23-0F172A?style=for-the-badge)
![Tests](https://img.shields.io/badge/JUnit%205-62%20Tests%20Passing-16A34A?style=for-the-badge)
![Book](https://img.shields.io/badge/PDF%20Kitap-125%20Sayfa-2563EB?style=for-the-badge)

---

## PDF Kitabı İndir / Oku

Tüm 25 bölümü tek bir profesyonel baskı kalitesinde PDF kitap olarak okuyabilirsiniz:

**[Java-25-Design-Patterns-Kitabi.pdf](./Java-25-Design-Patterns-Kitabi.pdf)** *(125 sayfa • Kapak, İçindekiler, Bölüm Ayırıcılar, Renkli Java 25 Kodları & Diyagramlar)*

---

## Bu Kitap Neden Farklı?

- **Sıkıcı akademik dil yok:** Her kalıp günlük hayattan eğlenceli bir Türkçe analojiyle (Merkez Bankası, Amerikan prizi, İstanbul Hava Trafik Kulesi, kahve dükkanı, oyun kayıt noktası vb.) başlar.
- **Önce problem, sonra çözüm:** Her bölümde *"Bu pattern olmasaydı ne olurdu?"* senaryosuyla spagetti kodun acısını hissedip çözümün neden gerekli olduğunu görürsünüz.
- **Gerçek Java 25 LTS gücü:** `record`, `sealed interface`, exhaustive `switch` pattern matching, unnamed patterns (`_`), `ScopedValue` (JEP 506), Flexible Constructor Bodies (JEP 513), `SequencedCollection` ve modern fonksiyonel kompozisyon kullanılır — hiçbir `--enable-preview` bayrağı gerekmez!
- **%100 Çalışabilir ve Testli:** Kitaptaki her örneğin karşılığı `src/main/java` altında derlenir ve `src/test/java` altında 62 JUnit 5 testiyle doğrulanır.

---

## Kitap İçindekiler (25 Bölüm + Kodlar)

### Giriş
| Bölüm | Ders (Markdown) | Konu |
|---|---|---|
| 00 | [00-giris-ve-solid.md](./kitap/00-giris-ve-solid.md) | Design Patterns Nedir? SOLID İlkeleri & Java 25 Devrimi |

### Kısım I — Yaratımsal Kalıplar (Creational)
| # | Ders (Markdown) | Java 25 Kaynak Kodu | Test |
|---|---|---|---|
| 01 | [Singleton (Tekil Nesne)](./kitap/01-creational/01-singleton.md) | [`com.jdp.creational.singleton`](./src/main/java/com/jdp/creational/singleton) | [SingletonTest](./src/test/java/com/jdp/creational/SingletonTest.java) |
| 02 | [Factory Method (Fabrika Metodu)](./kitap/01-creational/02-factory-method.md) | [`com.jdp.creational.factorymethod`](./src/main/java/com/jdp/creational/factorymethod) | [FactoryMethodTest](./src/test/java/com/jdp/creational/FactoryMethodTest.java) |
| 03 | [Abstract Factory (Soyut Fabrika)](./kitap/01-creational/03-abstract-factory.md) | [`com.jdp.creational.abstractfactory`](./src/main/java/com/jdp/creational/abstractfactory) | [AbstractFactoryTest](./src/test/java/com/jdp/creational/AbstractFactoryTest.java) |
| 04 | [Builder (İnşaatçı)](./kitap/01-creational/04-builder.md) | [`com.jdp.creational.builder`](./src/main/java/com/jdp/creational/builder) | [BuilderTest](./src/test/java/com/jdp/creational/BuilderTest.java) |
| 05 | [Prototype (Prototip)](./kitap/01-creational/05-prototype.md) | [`com.jdp.creational.prototype`](./src/main/java/com/jdp/creational/prototype) | [PrototypeTest](./src/test/java/com/jdp/creational/PrototypeTest.java) |

### Kısım II — Yapısal Kalıplar (Structural)
| # | Ders (Markdown) | Java 25 Kaynak Kodu | Test |
|---|---|---|---|
| 06 | [Adapter (Adaptör / Priz Çevirici)](./kitap/02-structural/06-adapter.md) | [`com.jdp.structural.adapter`](./src/main/java/com/jdp/structural/adapter) | [AdapterTest](./src/test/java/com/jdp/structural/AdapterTest.java) |
| 07 | [Bridge (Köprü)](./kitap/02-structural/07-bridge.md) | [`com.jdp.structural.bridge`](./src/main/java/com/jdp/structural/bridge) | [BridgeTest](./src/test/java/com/jdp/structural/BridgeTest.java) |
| 08 | [Composite (Bileşik / Ağaç Yapısı)](./kitap/02-structural/08-composite.md) | [`com.jdp.structural.composite`](./src/main/java/com/jdp/structural/composite) | [CompositeTest](./src/test/java/com/jdp/structural/CompositeTest.java) |
| 09 | [Decorator (Süsleyici / Katmanlama)](./kitap/02-structural/09-decorator.md) | [`com.jdp.structural.decorator`](./src/main/java/com/jdp/structural/decorator) | [DecoratorTest](./src/test/java/com/jdp/structural/DecoratorTest.java) |
| 10 | [Facade (Ön Yüz / Tek Gişe)](./kitap/02-structural/10-facade.md) | [`com.jdp.structural.facade`](./src/main/java/com/jdp/structural/facade) | [FacadeTest](./src/test/java/com/jdp/structural/FacadeTest.java) |
| 11 | [Flyweight (Tüy Siklet / Hafif Ağırlık)](./kitap/02-structural/11-flyweight.md) | [`com.jdp.structural.flyweight`](./src/main/java/com/jdp/structural/flyweight) | [FlyweightTest](./src/test/java/com/jdp/structural/FlyweightTest.java) |
| 12 | [Proxy (Vekil / Kapıdaki Güvenlik)](./kitap/02-structural/12-proxy.md) | [`com.jdp.structural.proxy`](./src/main/java/com/jdp/structural/proxy) | [ProxyTest](./src/test/java/com/jdp/structural/ProxyTest.java) |

### Kısım III — Davranışsal Kalıplar (Behavioral)
| # | Ders (Markdown) | Java 25 Kaynak Kodu | Test |
|---|---|---|---|
| 13 | [Chain of Responsibility (Sorumluluk Zinciri)](./kitap/03-behavioral/13-chain-of-responsibility.md) | [`com.jdp.behavioral.chain`](./src/main/java/com/jdp/behavioral/chain) | [ChainOfResponsibilityTest](./src/test/java/com/jdp/behavioral/ChainOfResponsibilityTest.java) |
| 14 | [Command (Komut)](./kitap/03-behavioral/14-command.md) | [`com.jdp.behavioral.command`](./src/main/java/com/jdp/behavioral/command) | [CommandTest](./src/test/java/com/jdp/behavioral/CommandTest.java) |
| 15 | [Interpreter (Yorumlayıcı)](./kitap/03-behavioral/15-interpreter.md) | [`com.jdp.behavioral.interpreter`](./src/main/java/com/jdp/behavioral/interpreter) | [InterpreterTest](./src/test/java/com/jdp/behavioral/InterpreterTest.java) |
| 16 | [Iterator (Yineleyici)](./kitap/03-behavioral/16-iterator.md) | [`com.jdp.behavioral.iterator`](./src/main/java/com/jdp/behavioral/iterator) | [IteratorTest](./src/test/java/com/jdp/behavioral/IteratorTest.java) |
| 17 | [Mediator (Arabulucu)](./kitap/03-behavioral/17-mediator.md) | [`com.jdp.behavioral.mediator`](./src/main/java/com/jdp/behavioral/mediator) | [MediatorTest](./src/test/java/com/jdp/behavioral/MediatorTest.java) |
| 18 | [Memento (Hatıra / Geri Al)](./kitap/03-behavioral/18-memento.md) | [`com.jdp.behavioral.memento`](./src/main/java/com/jdp/behavioral/memento) | [MementoTest](./src/test/java/com/jdp/behavioral/MementoTest.java) |
| 19 | [Observer (Gözlemci)](./kitap/03-behavioral/19-observer.md) | [`com.jdp.behavioral.observer`](./src/main/java/com/jdp/behavioral/observer) | [ObserverTest](./src/test/java/com/jdp/behavioral/ObserverTest.java) |
| 20 | [State (Durum Makinesi)](./kitap/03-behavioral/20-state.md) | [`com.jdp.behavioral.state`](./src/main/java/com/jdp/behavioral/state) | [StateTest](./src/test/java/com/jdp/behavioral/StateTest.java) |
| 21 | [Strategy (Strateji)](./kitap/03-behavioral/21-strategy.md) | [`com.jdp.behavioral.strategy`](./src/main/java/com/jdp/behavioral/strategy) | [StrategyTest](./src/test/java/com/jdp/behavioral/StrategyTest.java) |
| 22 | [Template Method (Şablon Metot)](./kitap/03-behavioral/22-template-method.md) | [`com.jdp.behavioral.templatemethod`](./src/main/java/com/jdp/behavioral/templatemethod) | [TemplateMethodTest](./src/test/java/com/jdp/behavioral/TemplateMethodTest.java) |
| 23 | [Visitor (Ziyaretçi)](./kitap/03-behavioral/23-visitor.md) | [`com.jdp.behavioral.visitor`](./src/main/java/com/jdp/behavioral/visitor) | [VisitorTest](./src/test/java/com/jdp/behavioral/VisitorTest.java) |

### Kısım IV — Kapanış ve Büyük Seçim Rehberi
| Bölüm | Ders (Markdown) | Konu |
|---|---|---|
| 24 | [24-java25-ve-secim-rehberi.md](./kitap/24-java25-ve-secim-rehberi.md) | Java 25 ile Pattern'lar Ne Zaman Gerekmez? 23 Pattern Karar Tablosu & Karşılaştırmalar |

---

## Kurulum ve Çalıştırma

### Gereksinimler
- **JDK 25** (OpenJDK / Temurin 25+)
- **Apache Maven 3.9+**
- *(Opsiyonel — PDF'i yeniden üretmek için)* **Pandoc 3.x**, **Typst 0.12+** ve **Python 3.10+**

### Tüm Testleri Çalıştırma
```bash
mvn test
```

### PDF Kitabı Yeniden Derleme
```bash
python3 scripts/build_pdf.py
```

---

## Proje Yapısı

```text
JDP/
├── Java-25-Design-Patterns-Kitabi.pdf   # 125 sayfalık derlenmiş PDF kitap
├── pom.xml                              # Java 25 + JUnit 5 Maven yapılandırması
├── kitap/                               # 25 adet Markdown ders dosyası
│   ├── 00-giris-ve-solid.md
│   ├── 01-creational/                   # Bölüm 01 - 05
│   ├── 02-structural/                   # Bölüm 06 - 12
│   ├── 03-behavioral/                   # Bölüm 13 - 23
│   └── 24-java25-ve-secim-rehberi.md
├── src/
│   ├── main/java/com/jdp/               # 116 adet Java 25 kaynak dosyası
│   └── test/java/com/jdp/               # 23 adet JUnit 5 test sınıfı (62 test)
└── scripts/
    └── build_pdf.py                     # Pandoc + Typst PDF derleme betiği
```

---

## Lisans

Bu proje eğitim ve açık kaynak topluluğu için hazırlanmıştır. Özgürce okuyabilir, paylaşabilir ve katkıda bulunabilirsiniz.
