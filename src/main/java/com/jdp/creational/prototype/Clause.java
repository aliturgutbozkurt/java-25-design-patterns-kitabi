package com.jdp.creational.prototype;

public record Clause(String code, String text, boolean mandatory) {
    public Clause {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Madde kodu boş olamaz");
        }
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Madde metni boş olamaz");
        }
    }
}
