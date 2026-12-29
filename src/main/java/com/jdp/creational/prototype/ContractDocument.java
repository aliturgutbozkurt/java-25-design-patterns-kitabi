package com.jdp.creational.prototype;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Modern Java 25 Prototype:
 * Object.clone() tuzağından kurtularak değişmez Record + derin kopya (deep copy)
 * ve "with..." metodlarıyla güvenli şablon klonlaması sunar.
 */
public record ContractDocument(
        String title,
        PartyInfo party,
        List<Clause> clauses,
        Map<String, String> metadata
) implements Prototype<ContractDocument> {

    public ContractDocument {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Sözleşme başlığı boş olamaz");
        }
        Objects.requireNonNull(party, "Taraf bilgisi null olamaz");
        clauses = clauses == null ? List.of() : List.copyOf(clauses);
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
    }

    @Override
    public ContractDocument copy() {
        return new ContractDocument(
                title,
                new PartyInfo(party.companyName(), party.taxNumber()),
                new ArrayList<>(clauses),
                new HashMap<>(metadata)
        );
    }

    public ContractDocument withTitle(String newTitle) {
        return new ContractDocument(newTitle, party, clauses, metadata);
    }

    public ContractDocument withParty(PartyInfo newParty) {
        return new ContractDocument(title, newParty, clauses, metadata);
    }

    public ContractDocument withAddedClause(Clause newClause) {
        Objects.requireNonNull(newClause, "Madde null olamaz");
        List<Clause> updated = new ArrayList<>(clauses);
        updated.add(newClause);
        return new ContractDocument(title, party, updated, metadata);
    }

    public ContractDocument withMetadata(String key, String value) {
        Objects.requireNonNull(key, "Anahtar null olamaz");
        Objects.requireNonNull(value, "Değer null olamaz");
        Map<String, String> updated = new HashMap<>(metadata);
        updated.put(key, value);
        return new ContractDocument(title, party, clauses, updated);
    }
}
