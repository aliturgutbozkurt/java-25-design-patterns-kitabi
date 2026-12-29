package com.jdp.behavioral.templatemethod;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.stream.Collectors;

/**
 * Modern Java 25 Fonksiyonel (Higher-Order) Template Method alternatifi.
 * Kalıtım (inheritance) yerine kompozisyon ve fonksiyon parametreleri kullanarak
 * aynı algoritma iskeletini esnek ve test edilebilir biçimde sunar.
 */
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
