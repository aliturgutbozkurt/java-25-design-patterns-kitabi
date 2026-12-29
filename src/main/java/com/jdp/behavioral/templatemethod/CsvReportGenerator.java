package com.jdp.behavioral.templatemethod;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Raporu CSV biçiminde üreten alt sınıf.
 */
public final class CsvReportGenerator extends ReportGenerator {

    @Override
    protected String formatHeader(String title) {
        return "TITLE," + title;
    }

    @Override
    protected String formatBody(List<String> rows) {
        return rows.stream()
                .map(row -> "ROW," + row)
                .collect(Collectors.joining("\n"));
    }

    @Override
    protected String formatFooter(int rowCount) {
        return "TOTAL," + rowCount;
    }
}
