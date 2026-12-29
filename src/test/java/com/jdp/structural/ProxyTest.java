package com.jdp.structural;

import com.jdp.structural.proxy.DatabaseReportService;
import com.jdp.structural.proxy.Report;
import com.jdp.structural.proxy.Role;
import com.jdp.structural.proxy.SecureCachingReportProxy;
import com.jdp.structural.proxy.UserContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProxyTest {

    @Test
    void blocksGuestWithoutInitializingRealService() {
        DatabaseReportService realService = new DatabaseReportService();
        SecureCachingReportProxy proxy = new SecureCachingReportProxy(() -> realService);
        UserContext guest = new UserContext("ziyaretci", Role.GUEST);

        assertThrows(SecurityException.class, () -> proxy.fetchReport("Q1-2026", guest));
        assertFalse(proxy.isRealServiceInitialized());
        assertEquals(0, realService.queryCount());
    }

    @Test
    void lazilyInitializesAndCachesReportsForAuthorizedUsers() {
        DatabaseReportService realService = new DatabaseReportService();
        SecureCachingReportProxy proxy = new SecureCachingReportProxy(() -> realService);

        UserContext analyst = new UserContext("zeynep", Role.ANALYST);
        UserContext admin = new UserContext("kerem", Role.ADMIN);

        assertFalse(proxy.isRealServiceInitialized());

        Report firstCall = proxy.fetchReport("Q1-2026", analyst);
        Report secondCall = proxy.fetchReport("Q1-2026", admin);

        assertTrue(proxy.isRealServiceInitialized());
        assertEquals(1, realService.queryCount());
        assertEquals(1, proxy.cachedReportCount());
        assertSame(firstCall, secondCall);
        assertEquals("Finansal Rapor #Q1-2026", firstCall.title());
    }
}
