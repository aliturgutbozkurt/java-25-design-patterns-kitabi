package com.jdp.behavioral.visitor;

/**
 * MODERN JAVA 25 YAKLAŞIMI:
 * Kapalı (sealed) veri hiyerarşisi + record'lar.
 * Artık sınıfların içine {@code accept(Visitor)} metodu koymaya gerek yoktur!
 */
public sealed interface CartItem
        permits CartItem.Book, CartItem.Electronics, CartItem.Grocery {

    String name();

    double price();

    record Book(String name, double price, String isbn) implements CartItem {
    }

    record Electronics(String name, double price, double weightKg) implements CartItem {
    }

    record Grocery(String name, double price, boolean refrigerated) implements CartItem {
    }
}
