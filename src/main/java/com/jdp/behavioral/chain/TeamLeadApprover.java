package com.jdp.behavioral.chain;

/**
 * 5.000 TL'ye kadar olan masrafları onaylayabilen Takım Lideri halkası.
 */
public final class TeamLeadApprover extends ExpenseHandler {

    private static final double LIMIT = 5_000.0;

    @Override
    public ApprovalResult handle(ExpenseRequest request) {
        if (request.amount() <= LIMIT) {
            return new ApprovalResult.Approved(
                    "Takım Lideri",
                    "%.2f TL tutarındaki '%s' masrafı onaylandı.".formatted(request.amount(), request.description())
            );
        }
        return passToNext(request);
    }
}
