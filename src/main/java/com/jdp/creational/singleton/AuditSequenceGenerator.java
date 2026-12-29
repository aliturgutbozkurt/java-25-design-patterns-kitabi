package com.jdp.creational.singleton;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Initialization-on-Demand Holder (Bill Pugh) Singleton.
 * Tembel (lazy) başlatma sağlar ve synchronized kilidine gerek duymadan
 * JVM sınıf yükleme mekanizması sayesinde tamamen thread-safe çalışır.
 */
public final class AuditSequenceGenerator {

    private final AtomicLong counter = new AtomicLong(0);

    private AuditSequenceGenerator() {
        // Dışarıdan doğrudan örneklenmesini engelle
    }

    private static final class Holder {
        private static final AuditSequenceGenerator INSTANCE = new AuditSequenceGenerator();
    }

    public static AuditSequenceGenerator getInstance() {
        return Holder.INSTANCE;
    }

    public String nextAuditId() {
        long seq = counter.incrementAndGet();
        return "AUD-%06d".formatted(seq);
    }

    public long currentCount() {
        return counter.get();
    }
}
