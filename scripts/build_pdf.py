#!/usr/bin/env python3
"""
Java 25 Design Patterns Kitabı - PDF Derleyici (Pandoc + Typst)

Kullanım:
    python3 scripts/build_pdf.py

Çıktı:
    Java-25-Design-Patterns-Kitabi.pdf
"""

from __future__ import annotations

import pathlib
import re
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
KITAP_DIR = ROOT / "kitap"
BUILD_DIR = ROOT / "kitap-build"
OUTPUT_PDF = ROOT / "Java-25-Design-Patterns-Kitabi.pdf"

SECTIONS: list[tuple[str | None, str | None, str | None, list[str]]] = [
    (
        None,
        None,
        None,
        ["00-giris-ve-solid.md"],
    ),
    (
        "KISIM I",
        "Yaratımsal Kalıplar",
        "Creational Design Patterns — Nesneleri Akıllıca, Temiz ve Esnek Üretme Sanatı",
        [
            "01-creational/01-singleton.md",
            "01-creational/02-factory-method.md",
            "01-creational/03-abstract-factory.md",
            "01-creational/04-builder.md",
            "01-creational/05-prototype.md",
        ],
    ),
    (
        "KISIM II",
        "Yapısal Kalıplar",
        "Structural Design Patterns — Nesneleri ve Sınıfları Zarifçe Birleştirme Sanatı",
        [
            "02-structural/06-adapter.md",
            "02-structural/07-bridge.md",
            "02-structural/08-composite.md",
            "02-structural/09-decorator.md",
            "02-structural/10-facade.md",
            "02-structural/11-flyweight.md",
            "02-structural/12-proxy.md",
        ],
    ),
    (
        "KISIM III",
        "Davranışsal Kalıplar",
        "Behavioral Design Patterns — Nesneler Arası İletişim ve Sorumluluk Dağıtımı",
        [
            "03-behavioral/13-chain-of-responsibility.md",
            "03-behavioral/14-command.md",
            "03-behavioral/15-interpreter.md",
            "03-behavioral/16-iterator.md",
            "03-behavioral/17-mediator.md",
            "03-behavioral/18-memento.md",
            "03-behavioral/19-observer.md",
            "03-behavioral/20-state.md",
            "03-behavioral/21-strategy.md",
            "03-behavioral/22-template-method.md",
            "03-behavioral/23-visitor.md",
        ],
    ),
    (
        "KISIM IV",
        "Java 25 ve Büyük Seçim Rehberi",
        "Modern Dil Özellikleri, Anti-Pattern'lar ve Mimari Karar Matrisi",
        ["24-java25-ve-secim-rehberi.md"],
    ),
]

TYPST_PREAMBLE = r"""
#let navy = rgb("#0F172A")
#let slate = rgb("#334155")
#let muted = rgb("#64748B")
#let accent = rgb("#EA580C")
#let accent-soft = rgb("#FFF7ED")
#let accent-border = rgb("#FDBA74")
#let code-bg = rgb("#F8FAFC")
#let code-border = rgb("#E2E8F0")
#let table-header = rgb("#1E293B")
#let table-stripe = rgb("#F8FAFC")

#let horizontalrule = {
  v(4pt)
  line(length: 100%, stroke: 0.5pt + rgb("#E2E8F0"))
  v(4pt)
}

#set document(
  title: "Java 25 ile Design Patterns Kitabı",
  author: "Java 25 Design Patterns Projesi",
)

#set page(
  paper: "a4",
  margin: (top: 2.3cm, bottom: 2.3cm, left: 2.1cm, right: 2.1cm),
  header: context {
    let page-num = counter(page).get().first()
    if page-num > 2 {
      let on-this-page = query(selector(heading.where(level: 1))).filter(h => h.location().page() == page-num)
      if on-this-page.len() == 0 {
        set text(size: 8.5pt, fill: muted, font: "Avenir Next")
        let headings = query(selector(heading.where(level: 1)).before(here()))
        let current = if headings.len() > 0 { headings.last().body } else { "Java 25 ile Design Patterns" }
        grid(
          columns: (1fr, auto),
          align(left)[#current],
          align(right)[Java 25 ile Design Patterns],
        )
        v(-6pt)
        line(length: 100%, stroke: 0.4pt + rgb("#CBD5E1"))
      }
    }
  },
  footer: context {
    if counter(page).get().first() > 1 {
      set text(size: 8.5pt, fill: muted, font: "Avenir Next")
      line(length: 100%, stroke: 0.4pt + rgb("#CBD5E1"))
      v(-4pt)
      align(center)[— #counter(page).display() —]
    }
  },
)

#set text(
  font: ("Avenir Next", "Helvetica Neue", "Georgia"),
  size: 10pt,
  fill: rgb("#1E293B"),
  lang: "tr",
)

#set par(
  leading: 0.68em,
  spacing: 0.9em,
  justify: false,
)

#show heading.where(level: 1): it => {
  pagebreak(weak: true)
  v(0.2cm)
  block(
    width: 100%,
    inset: (bottom: 10pt),
    stroke: (bottom: 2pt + accent),
  )[
    #set text(font: "Avenir Next", size: 20pt, weight: "bold", fill: navy)
    #it.body
  ]
  v(0.35cm)
}

#show heading.where(level: 2): it => {
  v(0.45cm)
  block(sticky: true)[
    #set text(font: "Avenir Next", size: 13pt, weight: "bold", fill: navy)
    #box(width: 4pt, height: 11pt, fill: accent, radius: 1pt)
    #h(6pt)
    #it.body
  ]
  v(0.15cm)
}

#show heading.where(level: 3): it => {
  v(0.3cm)
  block(sticky: true)[
    #set text(font: "Avenir Next", size: 11pt, weight: "semibold", fill: slate)
    #it.body
  ]
  v(0.1cm)
}

#show quote.where(block: true): it => {
  v(4pt)
  block(
    width: 100%,
    fill: accent-soft,
    stroke: (left: 3pt + accent, rest: 0.5pt + accent-border),
    radius: (right: 4pt),
    inset: (x: 12pt, y: 9pt),
  )[
    #set text(size: 9.5pt, fill: slate)
    #it.body
  ]
  v(6pt)
}

#show raw.where(block: false): it => {
  box(
    fill: rgb("#F1F5F9"),
    inset: (x: 3.5pt, y: 1.5pt),
    outset: (y: 1pt),
    radius: 3pt,
  )[
    #set text(font: ("Menlo", "DejaVu Sans Mono"), size: 8.6pt, fill: rgb("#B45309"))
    #it
  ]
}

#show raw.where(block: true): it => {
  let is-diagram = it.lang == "text" or it.lang == none
  v(4pt)
  block(
    width: 100%,
    fill: code-bg,
    stroke: 0.6pt + code-border,
    radius: 5pt,
    inset: (x: 10pt, y: 9pt),
    breakable: not is-diagram,
  )[
    #set text(font: ("DejaVu Sans Mono", "Menlo"), size: 8pt, fill: navy)
    #set par(leading: 0.52em)
    #it
  ]
  v(6pt)
}

#show figure: set block(breakable: true)

#show table: it => {
  v(4pt)
  set text(size: 8.8pt)
  it
  v(6pt)
}

#set table(
  stroke: (x, y) => (
    bottom: 0.5pt + rgb("#CBD5E1"),
    top: if y == 0 { 1pt + table-header } else { none },
  ),
  fill: (x, y) => if y == 0 { table-header } else if calc.odd(y) { white } else { table-stripe },
  inset: (x: 7pt, y: 6pt),
)

#show table.cell.where(y: 0): set text(fill: white, weight: "bold")

#let part_divider(kicker, title, subtitle) = {
  pagebreak(weak: true)
  set page(header: none)
  v(1fr)
  block(
    width: 100%,
    fill: navy,
    radius: 10pt,
    inset: (x: 28pt, y: 34pt),
  )[
    #text(font: "Avenir Next", size: 11pt, weight: "bold", fill: accent, tracking: 2pt)[#kicker]
    #v(8pt)
    #text(font: "Avenir Next", size: 28pt, weight: "bold", fill: white)[#title]
    #v(10pt)
    #line(length: 60pt, stroke: 2.5pt + accent)
    #v(10pt)
    #text(font: "Avenir Next", size: 11.5pt, fill: rgb("#CBD5E1"))[#subtitle]
  ]
  v(1.3fr)
  pagebreak()
}

// ==================== KAPAK SAYFASI ====================
#page(
  margin: 0cm,
  header: none,
  footer: none,
  fill: navy,
)[
  #place(top + right)[
    #rect(width: 100%, height: 10pt, fill: accent)
  ]
  #pad(x: 2.4cm, top: 3.2cm, bottom: 2.4cm)[
    #box(
      fill: rgb("#1E293B"),
      stroke: 1pt + accent,
      radius: 20pt,
      inset: (x: 14pt, y: 6pt),
    )[
      #text(font: "Avenir Next", size: 10pt, weight: "bold", fill: accent, tracking: 1.5pt)[JAVA 25 LTS  •  23 GoF PATTERN  •  25 BÖLÜM]
    ]

    #v(1.4cm)
    #text(font: "Avenir Next", size: 42pt, weight: "bold", fill: white, tracking: -0.5pt)[
      Java 25 ile\
      Design Patterns
    ]
    #v(0.5cm)
    #text(font: "Avenir Next", size: 17pt, weight: "medium", fill: rgb("#FDBA74"))[
      Basit Türkçe, Eğlenceli Anlatım ve Modern Mimari Rehberi
    ]

    #v(1.1cm)
    #line(length: 85pt, stroke: 3pt + accent)
    #v(1.1cm)

    #text(font: "Avenir Next", size: 11.5pt, fill: rgb("#CBD5E1"))[
      Kuru akademik teoriler yerine günlük hayattan unutulmaz hikayeler, \
      "bu kalıp olmasaydı ne olurdu?" senaryoları, Java 25'in *record*, *sealed*, \
      *pattern matching* ve *ScopedValue* gücüyle yazılmış derlenebilir örnekler \
      ve gerçek dünya mimari karar rehberi.
    ]

    #v(1.8cm)
    #grid(
      columns: (1fr, 1fr, 1fr),
      gutter: 12pt,
      block(fill: rgb("#1E293B"), radius: 6pt, inset: 12pt)[
        #text(size: 20pt, weight: "bold", fill: accent)[5]
        #v(2pt)
        #text(size: 9pt, weight: "bold", fill: white)[Yaratımsal]
        #v(1pt)
        #text(size: 8pt, fill: rgb("#94A3B8"))[Singleton, Factory, Builder, Prototype...]
      ],
      block(fill: rgb("#1E293B"), radius: 6pt, inset: 12pt)[
        #text(size: 20pt, weight: "bold", fill: accent)[7]
        #v(2pt)
        #text(size: 9pt, weight: "bold", fill: white)[Yapısal]
        #v(1pt)
        #text(size: 8pt, fill: rgb("#94A3B8"))[Adapter, Bridge, Composite, Proxy...]
      ],
      block(fill: rgb("#1E293B"), radius: 6pt, inset: 12pt)[
        #text(size: 20pt, weight: "bold", fill: accent)[11]
        #v(2pt)
        #text(size: 9pt, weight: "bold", fill: white)[Davranışsal]
        #v(1pt)
        #text(size: 8pt, fill: rgb("#94A3B8"))[Observer, State, Strategy, Visitor...]
      ],
    )

    #v(1fr)
    #line(length: 100%, stroke: 0.6pt + rgb("#334155"))
    #v(10pt)
    #grid(
      columns: (1fr, auto),
      text(size: 9.5pt, fill: rgb("#94A3B8"))[Açık Kaynak Kitap + Çalışabilir Maven & JUnit 5 Kod Deposu],
      text(size: 9.5pt, weight: "bold", fill: white)[Java 25 LTS • 2026],
    )
  ]
]

// ==================== İÇİNDEKİLER ====================
#page(header: none)[
  #v(0.5cm)
  #text(font: "Avenir Next", size: 22pt, weight: "bold", fill: navy)[İçindekiler]
  #v(0.2cm)
  #line(length: 60pt, stroke: 2.5pt + accent)
  #v(0.5cm)
  #outline(
    title: none,
    depth: 1,
    indent: 1.2em,
  )
]
"""


def md_to_typst(md_path: pathlib.Path) -> str:
    """Convert a single GFM markdown file to Typst markup via pandoc."""
    cmd = [
        "pandoc",
        str(md_path),
        "-f",
        "gfm",
        "-t",
        "typst",
        "--wrap=none",
    ]
    res = subprocess.run(cmd, capture_output=True, text=True, check=True)
    content = res.stdout

    # Strip any stray pandoc label lines just in case
    content = re.sub(r"(?m)^<[^>\n]+>\s*$", "", content)
    return content


def main() -> int:
    BUILD_DIR.mkdir(parents=True, exist_ok=True)
    typ_file = BUILD_DIR / "book.typ"

    parts: list[str] = [TYPST_PREAMBLE]

    total_chapters = 0
    for kicker, title, subtitle, files in SECTIONS:
        if kicker and title and subtitle:
            parts.append(f'#part_divider("{kicker}", "{title}", "{subtitle}")\n')
        for rel in files:
            md_path = KITAP_DIR / rel
            if not md_path.exists():
                print(f"HATA: Dosya bulunamadı: {md_path}", file=sys.stderr)
                return 1
            parts.append(f"// --- {rel} ---\n")
            parts.append(md_to_typst(md_path))
            parts.append("\n")
            total_chapters += 1

    typ_file.write_text("\n".join(parts), encoding="utf-8")
    print(f"[1/2] {total_chapters} bölüm Typst kaynağına dönüştürüldü: {typ_file}")

    res = subprocess.run(
        ["typst", "compile", str(typ_file), str(OUTPUT_PDF)],
        capture_output=True,
        text=True,
    )
    if res.returncode != 0:
        print("HATA: Typst derlemesi başarısız oldu:", file=sys.stderr)
        print(res.stderr, file=sys.stderr)
        return res.returncode

    size_kb = OUTPUT_PDF.stat().st_size / 1024
    print(f"[2/2] PDF kitap oluşturuldu: {OUTPUT_PDF} ({size_kb:.1f} KB)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
