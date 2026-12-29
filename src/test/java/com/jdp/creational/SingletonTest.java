package com.jdp.creational.singleton;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class SingletonTest {

    @AfterEach
    void tearDown() {
        AppConfigManager.INSTANCE.resetDefaults();
    }

    @Test
    void enumSingletonShouldReturnSameInstanceAndShareState() {
        AppConfigManager first = AppConfigManager.INSTANCE;
        AppConfigManager second = AppConfigManager.INSTANCE;

        assertSame(first, second);

        first.set("app.theme", "dark");
        assertEquals("dark", second.get("app.theme"));
        assertEquals("tr-TR", second.get("app.locale"));
    }

    @Test
    void holderSingletonShouldBeThreadSafeUnderVirtualThreads() throws Exception {
        AuditSequenceGenerator first = AuditSequenceGenerator.getInstance();
        AuditSequenceGenerator second = AuditSequenceGenerator.getInstance();
        assertSame(first, second);

        Set<String> generatedIds = ConcurrentHashMap.newKeySet();
        int taskCount = 100;

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < taskCount; i++) {
                executor.submit(() -> generatedIds.add(AuditSequenceGenerator.getInstance().nextAuditId()));
            }
        }

        assertEquals(taskCount, generatedIds.size());
    }

    @Test
    void scopedValueShouldProvideIsolatedTenantContext() throws Exception {
        assertFalse(TenantContext.isBound());
        assertEquals("DEFAULT_TENANT", TenantContext.currentTenant());

        String result = TenantContext.runWithTenant("KLINIK_A", () -> {
            assertTrue(TenantContext.isBound());
            return "İşlem sahibi: " + TenantContext.currentTenant();
        });

        assertEquals("İşlem sahibi: KLINIK_A", result);
        assertFalse(TenantContext.isBound());
        assertEquals("DEFAULT_TENANT", TenantContext.currentTenant());
    }
}
