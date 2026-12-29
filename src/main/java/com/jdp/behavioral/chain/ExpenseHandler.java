package com.jdp.behavioral.chain;

/**
 * Sorumluluk Zinciri (Chain of Responsibility) temel işleyici sınıfı.
 * Her halka talebi ya kendisi sonuçlandırır ya da bir sonraki halkaya devreder.
 */
public abstract class ExpenseHandler {

    private ExpenseHandler next;

    /**
     * Zincire bir sonraki halkayı bağlar ve akıcı (fluent) kurulum için yeni halkayı döner.
     */
    public ExpenseHandler linkWith(ExpenseHandler next) {
        this.next = next;
        return next;
    }

    public abstract ApprovalResult handle(ExpenseRequest request);

    protected ApprovalResult passToNext(ExpenseRequest request) {
        if (next == null) {
            return new ApprovalResult.Rejected(
                    "Sistem",
                    "Talebi onaylayabilecek yetkili bulunamadı (Tutar: %.2f TL)".formatted(request.amount())
            );
        }
        return next.handle(request);
    }
}
