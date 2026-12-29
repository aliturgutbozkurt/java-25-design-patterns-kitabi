package com.jdp.behavioral.interpreter;

import java.util.Objects;

/**
 * Sealed AST (Soyut Sözdizimi Ağacı) hiyerarşisi.
 * Tüm olası ifade düğümleri derleme zamanında kapalı ve sabittir.
 */
public sealed interface Expression {

    record NumberLiteral(double value) implements Expression {
    }

    record Variable(String name) implements Expression {
        public Variable {
            Objects.requireNonNull(name, "Değişken adı boş olamaz");
            if (name.isBlank()) {
                throw new IllegalArgumentException("Değişken adı boşluk olamaz");
            }
        }
    }

    record Add(Expression left, Expression right) implements Expression {
    }

    record Subtract(Expression left, Expression right) implements Expression {
    }

    record Multiply(Expression left, Expression right) implements Expression {
    }

    record Divide(Expression left, Expression right) implements Expression {
    }
}
