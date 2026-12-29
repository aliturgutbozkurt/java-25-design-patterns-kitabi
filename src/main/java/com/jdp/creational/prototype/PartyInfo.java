package com.jdp.creational.prototype;

public record PartyInfo(String companyName, String taxNumber) {
    public PartyInfo {
        if (companyName == null || companyName.isBlank()) {
            throw new IllegalArgumentException("Şirket adı boş olamaz");
        }
        if (taxNumber == null || taxNumber.isBlank()) {
            throw new IllegalArgumentException("Vergi numarası boş olamaz");
        }
    }
}
