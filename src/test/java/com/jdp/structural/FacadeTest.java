package com.jdp.structural;

import com.jdp.structural.facade.CheckoutRequest;
import com.jdp.structural.facade.CheckoutResult;
import com.jdp.structural.facade.InventoryService;
import com.jdp.structural.facade.InvoiceService;
import com.jdp.structural.facade.OrderCheckoutFacade;
import com.jdp.structural.facade.PaymentService;
import com.jdp.structural.facade.ShippingService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FacadeTest {

    @Test
    void placeOrderOrchestratesAllSubsystemsBehindSingleCall() {
        InventoryService inventory = new InventoryService(Map.of("KITAP-JDP", 5));
        OrderCheckoutFacade facade = new OrderCheckoutFacade(
                inventory,
                new PaymentService(),
                new ShippingService(),
                new InvoiceService()
        );

        CheckoutRequest request = new CheckoutRequest(
                "ORD-100",
                "CUST-7",
                "KITAP-JDP",
                2,
                new BigDecimal("350.00"),
                "Kadıköy, İstanbul"
        );

        CheckoutResult result = facade.placeOrder(request);

        assertTrue(result.success());
        assertEquals("ORD-100", result.orderId());
        assertEquals("PAY-CUST-7-700.00", result.paymentRef());
        assertTrue(result.trackingCode().startsWith("TRK-ORD-100-"));
        assertEquals("INV-ORD-100-CUST-7-700.00", result.invoiceNo());
        assertEquals(3, inventory.availableStock("KITAP-JDP"));
    }

    @Test
    void placeOrderFailsGracefullyWhenStockIsInsufficient() {
        InventoryService inventory = new InventoryService(Map.of("KITAP-JDP", 1));
        OrderCheckoutFacade facade = new OrderCheckoutFacade(
                inventory,
                new PaymentService(),
                new ShippingService(),
                new InvoiceService()
        );

        CheckoutRequest request = new CheckoutRequest(
                "ORD-101",
                "CUST-7",
                "KITAP-JDP",
                5,
                new BigDecimal("350.00"),
                "Çankaya, Ankara"
        );

        CheckoutResult result = facade.placeOrder(request);

        assertFalse(result.success());
        assertNull(result.paymentRef());
        assertNull(result.trackingCode());
        assertEquals(1, inventory.availableStock("KITAP-JDP"));
    }
}
