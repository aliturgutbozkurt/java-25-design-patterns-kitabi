package com.jdp.behavioral.interpreter;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class InterpreterTest {

    private final ExpressionEvaluator evaluator = new ExpressionEvaluator();

    @Test
    void evaluatesParsedExpressionWithVariablesAndPrecedence() {
        Expression expr = ExpressionParser.parse("fiyat * adet - indirim");
        double result = evaluator.evaluate(expr, Map.of(
                "fiyat", 250.0,
                "adet", 4.0,
                "indirim", 150.0
        ));

        assertEquals(850.0, result, 0.0001);
        assertEquals("((fiyat * adet) - indirim)", evaluator.format(expr));
    }

    @Test
    void respectsParenthesesAndDivision() {
        Expression expr = ExpressionParser.parse("(taban + bonus) * katsayi / 2");
        double result = evaluator.evaluate(expr, Map.of(
                "taban", 100.0,
                "bonus", 50.0,
                "katsayi", 4.0
        ));

        assertEquals(300.0, result, 0.0001);
    }

    @Test
    void throwsOnDivisionByZero() {
        Expression expr = ExpressionParser.parse("100 / x");
        assertThrows(ArithmeticException.class,
                () -> evaluator.evaluate(expr, Map.of("x", 0.0)));
    }

    @Test
    void throwsOnUndefinedVariable() {
        Expression expr = ExpressionParser.parse("a + b");
        assertThrows(IllegalArgumentException.class,
                () -> evaluator.evaluate(expr, Map.of("a", 10.0)));
    }
}
