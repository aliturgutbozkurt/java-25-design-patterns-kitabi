package com.jdp.structural;

import com.jdp.structural.adapter.LegacyBankPosAdapter;
import com.jdp.structural.adapter.LegacyBankPosApi;
import com.jdp.structural.adapter.PaymentGateway;
import com.jdp.structural.adapter.PaymentReceipt;
import com.jdp.structural.adapter.PaymentRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AdapterTest {

    @Test
    void legacyPosAdapterConvertsTryToKurusAndReturnsModernReceipt() {
        LegacyBankPosApi legacyApi = new LegacyBankPosApi();
        PaymentGateway gateway = new LegacyBankPosAdapter(legacyApi);

        PaymentRequest request = new PaymentRequest(
                "SIP-2026-01",
                new BigDecimal("249.90"),
                "ayse@ornek.com"
        );

        PaymentReceipt receipt = gateway.pay(request);

        assertTrue(receipt.success());
        assertEquals("POS-SIP-2026-01-24990", receipt.transactionId());
        assertEquals("SIP-2026-01", receipt.orderId());
        assertEquals(new BigDecimal("249.90"), receipt.amountTry());
        assertEquals("LegacyBankPOS", receipt.provider());
    }

    @Test
    void paymentRequestRejectsNonPositiveAmount() {
        assertThrows(IllegalArgumentException.class, () ->
                new PaymentRequest("SIP-02", BigDecimal.ZERO, "ali@ornek.com"));
        assertThrows(IllegalArgumentException.class, () ->
                new PaymentRequest("SIP-03", new BigDecimal("-10.00"), "ali@ornek.com"));
    }
}
