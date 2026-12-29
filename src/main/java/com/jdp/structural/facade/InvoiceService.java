package com.jdp.structural.facade;

import java.math.BigDecimal;

public class InvoiceService {

    public String issueEInvoice(String orderId, String customerId, BigDecimal totalAmount) {
        return "INV-" + orderId + "-" + customerId + "-" + totalAmount.toPlainString();
    }
}
