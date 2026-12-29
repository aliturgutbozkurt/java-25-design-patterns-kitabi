package com.jdp.behavioral.visitor;

public record ClassicGrocery(String name, double price, boolean refrigerated) implements ClassicCartElement {
    @Override
    public double accept(ClassicCartVisitor visitor) {
        return visitor.visit(this);
    }
}
