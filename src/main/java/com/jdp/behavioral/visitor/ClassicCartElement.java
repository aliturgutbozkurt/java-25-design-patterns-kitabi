package com.jdp.behavioral.visitor;

/**
 * Klasik GoF Visitor'da her eleman (Element) sınıfının {@code accept} metodunu
 * uygulaması ve kendi somut tipini {@code visitor.visit(this)} ile aktarması gerekir.
 */
public interface ClassicCartElement {
    double accept(ClassicCartVisitor visitor);
}
