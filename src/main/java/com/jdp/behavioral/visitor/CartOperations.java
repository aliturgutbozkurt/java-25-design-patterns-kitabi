package com.jdp.behavioral.visitor;

import java.util.List;

/**
 * MODERN JAVA 25 YAKLAŞIMI:
 * Double-dispatch dansı yerine exhaustive switch + record pattern matching.
 * Yeni bir {@link CartItem} türü eklendiğinde derleyici eksik olan her switch'i
 * otomatik olarak yakalar (compile-time exhaustiveness!).
 */
public final class CartOperations {

    private CartOperations() {
    }

    public static double calculateTax(CartItem item) {
        return switch (item) {
            case CartItem.Book(_, _, _) -> 0.0; // Kitaplarda KDV %0 (istisna)
            case CartItem.Electronics(_, var price, _) -> round(price * 0.20); // %20 KDV
            case CartItem.Grocery(_, var price, _) -> round(price * 0.01); // Temel gıda %1 KDV
        };
    }

    public static double calculateShipping(CartItem item) {
        return switch (item) {
            case CartItem.Book(_, _, _) -> 15.0;
            case CartItem.Electronics(_, _, var weightKg) -> round(25.0 + weightKg * 10.0);
            case CartItem.Grocery(_, _, var refrigerated) -> refrigerated ? 40.0 : 20.0;
        };
    }

    public static String formatReceiptLine(CartItem item) {
        return switch (item) {
            case CartItem.Book(var name, var price, var isbn) ->
                    "Kitap: %s [ISBN:%s] - %.2f TL".formatted(name, isbn, price);
            case CartItem.Electronics(var name, var price, var weight) ->
                    "Elektronik: %s (%.1f kg) - %.2f TL".formatted(name, weight, price);
            case CartItem.Grocery(var name, var price, var cold) ->
                    "Gıda: %s (%s) - %.2f TL".formatted(name, cold ? "Soğuk Zincir" : "Standart", price);
        };
    }

    public static double totalTax(List<CartItem> items) {
        return round(items.stream().mapToDouble(CartOperations::calculateTax).sum());
    }

    public static double totalShipping(List<CartItem> items) {
        return round(items.stream().mapToDouble(CartOperations::calculateShipping).sum());
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
