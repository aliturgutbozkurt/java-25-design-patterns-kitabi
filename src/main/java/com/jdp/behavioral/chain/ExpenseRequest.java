package com.jdp.behavioral.chain;

import java.util.Objects;

/**
 * Bir çalışanın onay zincirine gönderdiği masraf talebi.
 */
public record ExpenseRequest(
        String id,
        String employee,
        String description,
        double amount,
        String category
) {
    public ExpenseRequest {
        Objects.requireNonNull(id, "Talep ID boş olamaz");
        Objects.requireNonNull(employee, "Çalışan adı boş olamaz");
        Objects.requireNonNull(description, "Açıklama boş olamaz");
        Objects.requireNonNull(category, "Kategori boş olamaz");
        if (amount <= 0) {
            throw new IllegalArgumentException("Masraf tutarı sıfırdan büyük olmalıdır: " + amount);
        }
    }
}
