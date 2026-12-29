package com.jdp.structural.proxy;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Gerçek servis (RealSubject): Maliyetli veritabanı sorgularını temsil eder.
 */
public class DatabaseReportService implements ReportService {

    private final AtomicInteger queryCount = new AtomicInteger(0);

    @Override
    public Report fetchReport(String reportId, UserContext requester) {
        queryCount.incrementAndGet();
        return new Report(
                reportId,
                "Finansal Rapor #" + reportId,
                "Gelir özeti ve nakit akışı (" + reportId + ")"
        );
    }

    public int queryCount() {
        return queryCount.get();
    }
}
