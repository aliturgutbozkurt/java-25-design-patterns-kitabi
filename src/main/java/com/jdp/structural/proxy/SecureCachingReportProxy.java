package com.jdp.structural.proxy;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Supplier;

/**
 * Üç farklı Proxy rolünü birleştiren modern Vekil:
 * 1. Protection Proxy: GUEST kullanıcıları engeller.
 * 2. Virtual (Lazy) Proxy: Gerçek servisi yalnızca ilk yetkili önbellek ıskasında oluşturur.
 * 3. Caching Proxy: Aynı raporu tekrar veritabanına gitmeden önbellekten döner.
 */
public class SecureCachingReportProxy implements ReportService {

    private final Supplier<ReportService> realServiceSupplier;
    private volatile ReportService realService;
    private final ConcurrentMap<String, Report> cache = new ConcurrentHashMap<>();

    public SecureCachingReportProxy(Supplier<ReportService> realServiceSupplier) {
        this.realServiceSupplier = Objects.requireNonNull(realServiceSupplier, "realServiceSupplier boş olamaz");
    }

    @Override
    public Report fetchReport(String reportId, UserContext requester) {
        Objects.requireNonNull(reportId, "reportId boş olamaz");
        Objects.requireNonNull(requester, "requester boş olamaz");

        if (requester.role() == Role.GUEST) {
            throw new SecurityException("Yetkisiz erişim: " + requester.username() + " raporları görüntüleyemez.");
        }

        return cache.computeIfAbsent(reportId, id -> getOrCreateRealService().fetchReport(id, requester));
    }

    private ReportService getOrCreateRealService() {
        ReportService local = realService;
        if (local == null) {
            synchronized (this) {
                local = realService;
                if (local == null) {
                    local = Objects.requireNonNull(realServiceSupplier.get(), "Gerçek servis null döndü");
                    realService = local;
                }
            }
        }
        return local;
    }

    public boolean isRealServiceInitialized() {
        return realService != null;
    }

    public int cachedReportCount() {
        return cache.size();
    }
}
