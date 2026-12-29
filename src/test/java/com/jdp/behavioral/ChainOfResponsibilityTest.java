package com.jdp.behavioral.chain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChainOfResponsibilityTest {

    private ExpenseHandler chain;

    @BeforeEach
    void setUp() {
        ExpenseHandler teamLead = new TeamLeadApprover();
        ExpenseHandler manager = new ManagerApprover();
        ExpenseHandler cfo = new CfoApprover();
        teamLead.linkWith(manager).linkWith(cfo);
        chain = teamLead;
    }

    @Test
    void teamLeadApprovesSmallExpenses() {
        ExpenseRequest request = new ExpenseRequest("REQ-1", "Ayşe", "Ekip kahvaltısı", 1_800, "YEMEK");
        ApprovalResult result = chain.handle(request);

        assertInstanceOf(ApprovalResult.Approved.class, result);
        assertEquals("Takım Lideri", result.approver());
    }

    @Test
    void managerApprovesMediumExpenses() {
        ExpenseRequest request = new ExpenseRequest("REQ-2", "Mehmet", "Konferans bileti", 15_000, "EĞİTİM");
        ApprovalResult result = chain.handle(request);

        assertInstanceOf(ApprovalResult.Approved.class, result);
        assertEquals("Departman Müdürü", result.approver());
    }

    @Test
    void cfoApprovesLargeStrategicExpenses() {
        ExpenseRequest request = new ExpenseRequest("REQ-3", "Zeynep", "Sunucu lisansı", 75_000, "ALTYAPI");
        ApprovalResult result = chain.handle(request);

        assertInstanceOf(ApprovalResult.Approved.class, result);
        assertEquals("CFO", result.approver());
    }

    @Test
    void cfoRejectsBlockedCategory() {
        ExpenseRequest request = new ExpenseRequest("REQ-4", "Can", "Özel tatil", 40_000, "kişisel");
        ApprovalResult result = chain.handle(request);

        assertInstanceOf(ApprovalResult.Rejected.class, result);
        assertEquals("CFO", result.approver());
    }

    @Test
    void unhandledAmountFallsOffChainWithRejection() {
        ExpenseRequest request = new ExpenseRequest("REQ-5", "Deniz", "Yeni ofis binası", 250_000, "YATIRIM");
        ApprovalResult result = chain.handle(request);

        assertInstanceOf(ApprovalResult.Rejected.class, result);
        assertEquals("Sistem", result.approver());
    }

    @Test
    void invalidAmountThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new ExpenseRequest("REQ-6", "Ali", "Hatalı", 0, "GENEL"));
    }
}
