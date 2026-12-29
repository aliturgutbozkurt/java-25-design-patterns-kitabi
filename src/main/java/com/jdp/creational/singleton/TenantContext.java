package com.jdp.creational.singleton;

import java.util.Objects;
import java.util.concurrent.Callable;

/**
 * Java 25 ScopedValue (JEP 506) ile Modern Bağlam Paylaşımı.
 * Global değiştirilebilir Singleton yerine, Virtual Threads ile tam uyumlu,
 * değişmez (immutable) ve kapsam (scope) bitince otomatik temizlenen bir alternatif sunar.
 */
public final class TenantContext {

    private static final ScopedValue<String> CURRENT_TENANT = ScopedValue.newInstance();

    private TenantContext() {
    }

    public static <T> T runWithTenant(String tenantId, Callable<T> task) throws Exception {
        Objects.requireNonNull(tenantId, "Tenant ID null olamaz");
        Objects.requireNonNull(task, "Görev null olamaz");
        return ScopedValue.where(CURRENT_TENANT, tenantId).call(task::call);
    }

    public static String currentTenant() {
        return CURRENT_TENANT.orElse("DEFAULT_TENANT");
    }

    public static boolean isBound() {
        return CURRENT_TENANT.isBound();
    }
}
