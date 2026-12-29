package com.jdp.behavioral.visitor;

public record ClassicBook(String name, double price, String isbn) implements ClassicCartElement {
    @Override
    public double accept(ClassicCartVisitor visitor) {
        return visitor.visit(this);
    }
}
