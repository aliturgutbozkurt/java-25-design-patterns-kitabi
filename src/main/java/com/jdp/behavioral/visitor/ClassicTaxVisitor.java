package com.jdp.behavioral.visitor;

/**
 * Klasik GoF Visitor örneği: Vergi (KDV) hesaplayıcı ziyaretçi.
 */
public final class ClassicTaxVisitor implements ClassicCartVisitor {

    @Override
    public double visit(ClassicBook book) {
        return 0.0;
    }

    @Override
    public double visit(ClassicElectronics electronics) {
        return Math.round(electronics.price() * 0.20 * 100.0) / 100.0;
    }

    @Override
    public double visit(ClassicGrocery grocery) {
        return Math.round(grocery.price() * 0.01 * 100.0) / 100.0;
    }
}
