package com.jdp.behavioral.chain;

/**
 * Masraf onay zincirinden dönen tip-güvenli sonuç modeli.
 */
public sealed interface ApprovalResult {

    String approver();

    record Approved(String approver, String note) implements ApprovalResult {
    }

    record Rejected(String approver, String reason) implements ApprovalResult {
    }
}
