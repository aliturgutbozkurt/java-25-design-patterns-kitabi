package com.jdp.structural.adapter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Eski POS API'sini modern PaymentGateway arayüzüne uyarlayan Adapter.
 * Java 25'te record olarak tanımlandığı için tek satırda immutable wrapper olur.
 */
public record LegacyBankPosAdapter(LegacyBankPosApi legacyApi) implements PaymentGateway {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    public LegacyBankPosAdapter {
        Objects.requireNonNull(legacyApi, "legacyApi boş olamaz");
    }

    @Override
    public PaymentReceipt pay(PaymentRequest request) {
        Objects.requireNonNull(request, "request boş olamaz");
        long kurus = request.amountTry()
                .multiply(HUNDRED)
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();

        String rawResponse = legacyApi.sendPosCharge(request.orderId(), kurus, "TRY");
        boolean success = rawResponse.startsWith("OK:");
        String transactionId = success ? rawResponse.substring(3) : "FAILED";

        return new PaymentReceipt(
                transactionId,
                request.orderId(),
                request.amountTry(),
                "LegacyBankPOS",
                success
        );
    }
}
