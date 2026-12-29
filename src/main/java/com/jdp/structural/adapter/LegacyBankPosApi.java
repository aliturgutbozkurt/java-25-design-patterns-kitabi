package com.jdp.structural.adapter;

/**
 * Değiştiremediğimiz eski banka POS kütüphanesi (Adaptee).
 * Tutarı kuruş cinsinden long olarak alır ve düz metin döner.
 */
public class LegacyBankPosApi {

    public String sendPosCharge(String refNo, long kurusAmount, String currencyCode) {
        if (kurusAmount <= 0 || !"TRY".equals(currencyCode)) {
            return "ERR:INVALID_PARAMETERS";
        }
        return "OK:POS-" + refNo + "-" + kurusAmount;
    }
}
