package com.jdp.behavioral.interpreter;

import java.util.Map;
import java.util.Objects;

/**
 * Java 25 switch pattern matching ve record deconstruction ile AST yorumlayıcısı.
 */
public final class ExpressionEvaluator {

    public double evaluate(Expression expression, Map<String, Double> context) {
        Objects.requireNonNull(expression, "İfade null olamaz");
        Objects.requireNonNull(context, "Bağlam (context) null olamaz");

        return switch (expression) {
            case Expression.NumberLiteral(var value) -> value;
            case Expression.Variable(var name) -> {
                Double value = context.get(name);
                if (value == null) {
                    throw new IllegalArgumentException("Tanımsız değişken: " + name);
                }
                yield value;
            }
            case Expression.Add(var left, var right) ->
                    evaluate(left, context) + evaluate(right, context);
            case Expression.Subtract(var left, var right) ->
                    evaluate(left, context) - evaluate(right, context);
            case Expression.Multiply(var left, var right) ->
                    evaluate(left, context) * evaluate(right, context);
            case Expression.Divide(var left, var right) -> {
                double divisor = evaluate(right, context);
                if (divisor == 0.0) {
                    throw new ArithmeticException("Sıfıra bölme hatası");
                }
                yield evaluate(left, context) / divisor;
            }
        };
    }

    /**
     * AST ağacını okunabilir metin formatına dönüştürür (ikinci bir yorumlayıcı görünümü).
     */
    public String format(Expression expression) {
        return switch (expression) {
            case Expression.NumberLiteral(var value) ->
                    value == Math.floor(value) ? String.valueOf((long) value) : String.valueOf(value);
            case Expression.Variable(var name) -> name;
            case Expression.Add(var l, var r) -> "(%s + %s)".formatted(format(l), format(r));
            case Expression.Subtract(var l, var r) -> "(%s - %s)".formatted(format(l), format(r));
            case Expression.Multiply(var l, var r) -> "(%s * %s)".formatted(format(l), format(r));
            case Expression.Divide(var l, var r) -> "(%s / %s)".formatted(format(l), format(r));
        };
    }
}
