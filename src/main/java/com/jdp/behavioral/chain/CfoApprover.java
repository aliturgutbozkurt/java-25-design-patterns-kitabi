package com.jdp.behavioral.chain;

import java.util.Locale;
import java.util.Set;

/**
 * 100.000 TL'ye kadar olan masrafları değerlendiren ve yasaklı kategorileri reddeden CFO halkası.
 */
public final class CfoApprover extends ExpenseHandler {

    private static final double LIMIT = 100_000.0;
    private static final Locale TR = Locale.of("tr", "TR");
    private static final Set<String> BLOCKED_CATEGORIES = Set.of("KİŞİSEL", "LÜKS");

    @Override
    public ApprovalResult handle(ExpenseRequest request) {
        if (BLOCKED_CATEGORIES.contains(request.category().toUpperCase(TR))) {
            return new ApprovalResult.Rejected(
                    "CFO",
                    "'%s' kategorisindeki harcamalar şirket politikası gereği reddedildi."
                            .formatted(request.category())
            );
        }
        if (request.amount() <= LIMIT) {
            return new ApprovalResult.Approved(
                    "CFO",
                    "%.2f TL tutarındaki stratejik masraf CFO tarafından onaylandı.".formatted(request.amount())
            );
        }
        return passToNext(request);
    }
}
