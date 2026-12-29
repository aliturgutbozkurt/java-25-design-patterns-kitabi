package com.jdp.behavioral.visitor;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VisitorTest {

    @Test
    void modernJava25PatternMatchingCalculatesTaxAndShipping() {
        List<CartItem> cart = List.of(
                new CartItem.Book("Java 25 Design Patterns", 350.0, "978-605-0001"),
                new CartItem.Electronics("Bluetooth Kulaklık", 2000.0, 0.5),
                new CartItem.Grocery("Ezine Peyniri", 300.0, true)
        );

        // Vergi: Kitap 0 + Elektronik 400 + Gıda 3 = 403
        assertEquals(403.0, CartOperations.totalTax(cart));
        // Kargo: Kitap 15 + Elektronik (25 + 5) 30 + Soğuk zincir 40 = 85
        assertEquals(85.0, CartOperations.totalShipping(cart));

        String line = CartOperations.formatReceiptLine(cart.get(0));
        assertTrue(line.contains("Kitap: Java 25 Design Patterns"));
        assertTrue(line.contains("978-605-0001"));
    }

    @Test
    void classicDoubleDispatchProducesSameTaxResultsAsModernApproach() {
        List<ClassicCartElement> classicCart = List.of(
                new ClassicBook("Java 25 Design Patterns", 350.0, "978-605-0001"),
                new ClassicElectronics("Bluetooth Kulaklık", 2000.0, 0.5),
                new ClassicGrocery("Ezine Peyniri", 300.0, true)
        );

        ClassicTaxVisitor taxVisitor = new ClassicTaxVisitor();
        double classicTotalTax = classicCart.stream()
                .mapToDouble(item -> item.accept(taxVisitor))
                .sum();

        List<CartItem> modernCart = List.of(
                new CartItem.Book("Java 25 Design Patterns", 350.0, "978-605-0001"),
                new CartItem.Electronics("Bluetooth Kulaklık", 2000.0, 0.5),
                new CartItem.Grocery("Ezine Peyniri", 300.0, true)
        );

        assertEquals(classicTotalTax, CartOperations.totalTax(modernCart));
    }
}
