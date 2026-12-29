package com.jdp.behavioral.templatemethod;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Raporu Markdown biçiminde üreten ve özet satırı kancasını (hook) aktifleştiren alt sınıf.
 */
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
        return rows.stream()
                .map(row -> "- " + row)
                .collect(Collectors.joining("\n"));
    }

    @Override
    protected String formatFooter(int rowCount) {
        return "---\nKayıt sayısı: " + rowCount;
    }
}
