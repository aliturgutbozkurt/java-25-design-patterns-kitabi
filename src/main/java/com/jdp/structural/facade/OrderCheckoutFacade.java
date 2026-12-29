package com.jdp.structural.facade;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Karmaşık 4 alt sistemi (Stok, Ödeme, Kargo, E-Fatura) tek bir basit metodun arkasına gizleyen Facade.
 */
public class OrderCheckoutFacade {

    private final InventoryService inventoryService;
    private final PaymentService paymentService;
    private final ShippingService shippingService;
    private final InvoiceService invoiceService;

    public OrderCheckoutFacade(
            InventoryService inventoryService,
            PaymentService paymentService,
            ShippingService shippingService,
            InvoiceService invoiceService
    ) {
        this.inventoryService = Objects.requireNonNull(inventoryService);
        this.paymentService = Objects.requireNonNull(paymentService);
        this.shippingService = Objects.requireNonNull(shippingService);
        this.invoiceService = Objects.requireNonNull(invoiceService);
    }

    public CheckoutResult placeOrder(CheckoutRequest request) {
        Objects.requireNonNull(request, "request boş olamaz");

        if (!inventoryService.reserveStock(request.productId(), request.quantity())) {
            return new CheckoutResult(
                    false,
                    request.orderId(),
                    null,
                    null,
                    null,
                    "Yetersiz stok: " + request.productId()
            );
        }

        BigDecimal total = request.totalAmount();
        String paymentRef = paymentService.charge(request.customerId(), total);
        String trackingCode = shippingService.scheduleDelivery(request.orderId(), request.shippingAddress());
        String invoiceNo = invoiceService.issueEInvoice(request.orderId(), request.customerId(), total);

        return new CheckoutResult(
                true,
                request.orderId(),
                paymentRef,
                trackingCode,
                invoiceNo,
                "Sipariş başarıyla tamamlandı"
        );
    }
}
