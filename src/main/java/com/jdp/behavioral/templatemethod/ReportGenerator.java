package com.jdp.behavioral.templatemethod;

import java.util.List;
import java.util.Objects;

/**
 * Klasik Template Method yaklaşımı:
 * Algoritmanın iskeleti {@code final} olan {@link #generate} metodunda sabitlenir;
 * değişken adımlar alt sınıflara bırakılır.
 */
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

    /**
     * Hook (kanca) metodu: Alt sınıflar isterse override edebilir, zorunlu değildir.
     */
    protected boolean includeSummaryLine() {
        return false;
    }

    protected String formatSummaryLine(int rowCount) {
        return "Toplam kayıt: " + rowCount;
    }
}
