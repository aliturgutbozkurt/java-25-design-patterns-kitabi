package com.jdp.behavioral.chain;

/**
 * 25.000 TL'ye kadar olan masrafları onaylayabilen Departman Müdürü halkası.
 */
public final class ManagerApprover extends ExpenseHandler {

    private static final double LIMIT = 25_000.0;

    @Override
    public ApprovalResult handle(ExpenseRequest request) {
        if (request.amount() <= LIMIT) {
            return new ApprovalResult.Approved(
                    "Departman Müdürü",
                    "%.2f TL tutarındaki '%s' masrafı departman bütçesinden onaylandı."
                            .formatted(request.amount(), request.description())
            );
        }
        return passToNext(request);
    }
}
