package com.jdp.creational.prototype;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrototypeTest {

    @Test
    void registryShouldCloneTemplatesWithoutMutatingOriginal() {
        TemplateRegistry registry = new TemplateRegistry();

        ContractDocument clientNda = registry.createFromTemplate("NDA")
                .withParty(new PartyInfo("Anadolu Teknoloji A.Ş.", "1234567890"))
                .withAddedClause(new Clause("M3", "Anlaşmazlıklarda Ankara mahkemeleri yetkilidir.", false))
                .withMetadata("signedBy", "Ali Yılmaz");

        ContractDocument freshNda = registry.createFromTemplate("NDA");

        assertEquals("Anadolu Teknoloji A.Ş.", clientNda.party().companyName());
        assertEquals(3, clientNda.clauses().size());
        assertEquals("Ali Yılmaz", clientNda.metadata().get("signedBy"));

        // Orijinal şablon hiç etkilenmemiş olmalı
        assertEquals("Şablon Şirket A.Ş.", freshNda.party().companyName());
        assertEquals(2, freshNda.clauses().size());
        assertFalse(freshNda.metadata().containsKey("signedBy"));
    }

    @Test
    void copyShouldProduceEqualButIndependentDocument() {
        TemplateRegistry registry = new TemplateRegistry();
        ContractDocument original = registry.createFromTemplate("SERVICE");
        ContractDocument clone = original.copy();

        assertEquals(original, clone);
        assertNotSame(original, clone);

        ContractDocument customized = clone.withTitle("2025 Yıllık Bakım Sözleşmesi");
        assertNotEquals(original.title(), customized.title());
    }

    @Test
    void unknownTemplateKeyShouldThrowException() {
        TemplateRegistry registry = new TemplateRegistry();
        assertThrows(IllegalArgumentException.class, () -> registry.createFromTemplate("UNKNOWN"));
    }
}
