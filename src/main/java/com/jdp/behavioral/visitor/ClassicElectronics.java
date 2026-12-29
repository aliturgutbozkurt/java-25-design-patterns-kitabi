package com.jdp.behavioral.visitor;

public record ClassicElectronics(String name, double price, double weightKg) implements ClassicCartElement {
    @Override
    public double accept(ClassicCartVisitor visitor) {
        return visitor.visit(this);
    }
}
