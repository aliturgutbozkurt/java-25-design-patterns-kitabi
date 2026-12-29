package com.jdp.structural.proxy;

public interface ReportService {
    Report fetchReport(String reportId, UserContext requester);
}
