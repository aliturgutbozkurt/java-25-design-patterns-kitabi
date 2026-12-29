package com.jdp.behavioral.interpreter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Basit aritmetik ve değişken içeren ifadeleri (örn: "(fiyat * adet) - indirim")
 * Expression AST yapısına dönüştüren recursive-descent ayrıştırıcı.
 */
public final class ExpressionParser {

    private final List<String> tokens;
    private int index;

    private ExpressionParser(List<String> tokens) {
        this.tokens = tokens;
    }

    public static Expression parse(String input) {
        Objects.requireNonNull(input, "İfade metni null olamaz");
        List<String> tokens = tokenize(input);
        if (tokens.isEmpty()) {
            throw new IllegalArgumentException("İfade boş olamaz");
        }
        ExpressionParser parser = new ExpressionParser(tokens);
        Expression expr = parser.parseAddSub();
        if (parser.index < parser.tokens.size()) {
            throw new IllegalArgumentException("Beklenmeyen token: " + parser.tokens.get(parser.index));
        }
        return expr;
    }

    private Expression parseAddSub() {
        Expression left = parseMulDiv();
        while (index < tokens.size() && (peek().equals("+") || peek().equals("-"))) {
            String op = next();
            Expression right = parseMulDiv();
            left = op.equals("+") ? new Expression.Add(left, right) : new Expression.Subtract(left, right);
        }
        return left;
    }

    private Expression parseMulDiv() {
        Expression left = parsePrimary();
        while (index < tokens.size() && (peek().equals("*") || peek().equals("/"))) {
            String op = next();
            Expression right = parsePrimary();
            left = op.equals("*") ? new Expression.Multiply(left, right) : new Expression.Divide(left, right);
        }
        return left;
    }

    private Expression parsePrimary() {
        if (index >= tokens.size()) {
            throw new IllegalArgumentException("İfade beklenmedik şekilde sona erdi");
        }
        String token = next();
        if (token.equals("(")) {
            Expression inner = parseAddSub();
            if (index >= tokens.size() || !next().equals(")")) {
                throw new IllegalArgumentException("Kapanmayan parantez");
            }
            return inner;
        }
        if (Character.isDigit(token.charAt(0))) {
            return new Expression.NumberLiteral(Double.parseDouble(token));
        }
        if (Character.isLetter(token.charAt(0)) || token.charAt(0) == '_') {
            return new Expression.Variable(token);
        }
        throw new IllegalArgumentException("Geçersiz token: " + token);
    }

    private String peek() {
        return tokens.get(index);
    }

    private String next() {
        return tokens.get(index++);
    }

    private static List<String> tokenize(String input) {
        List<String> result = new ArrayList<>();
        int i = 0;
        while (i < input.length()) {
            char c = input.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
            } else if ("+-*/()".indexOf(c) >= 0) {
                result.add(String.valueOf(c));
                i++;
            } else if (Character.isDigit(c) || c == '.') {
                int start = i;
                while (i < input.length() && (Character.isDigit(input.charAt(i)) || input.charAt(i) == '.')) {
                    i++;
                }
                result.add(input.substring(start, i));
            } else if (Character.isLetter(c) || c == '_') {
                int start = i;
                while (i < input.length() && (Character.isLetterOrDigit(input.charAt(i)) || input.charAt(i) == '_')) {
                    i++;
                }
                result.add(input.substring(start, i));
            } else {
                throw new IllegalArgumentException("Desteklenmeyen karakter: " + c);
            }
        }
        return result;
    }
}
