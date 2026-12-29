package com.jdp.behavioral.visitor;

/**
 * KLASİK GOF VISITOR (Double-Dispatch) YAKLAŞIMI:
 * Karşılaştırma amacıyla klasik Visitor arayüzü ve accept/visit mekanizması.
 */
public interface ClassicCartVisitor {
    double visit(ClassicBook book);

    double visit(ClassicElectronics electronics);

    double visit(ClassicGrocery grocery);
}
