package com.jdp.structural.decorator;

import java.util.Locale;
import java.util.Objects;
import java.util.function.UnaryOperator;

/**
 * Fonksiyonel Decorator örneği: Lambda kompozisyonu ile sınıf patlaması olmadan katmanlama.
 */
@FunctionalInterface
public interface TextProcessor extends UnaryOperator<String> {

    default TextProcessor with(TextProcessor next) {
        Objects.requireNonNull(next, "next boş olamaz");
        return text -> next.apply(this.apply(text));
    }

    static TextProcessor identity() {
        return text -> text;
    }

    static TextProcessor trim() {
        return String::trim;
    }

    static TextProcessor lowercase() {
        return text -> text.toLowerCase(Locale.ROOT);
    }

    static TextProcessor maskDigits() {
        return text -> text.replaceAll("\\d{4}-\\d{4}-\\d{4}-(\\d{4})", "****-****-****-$1");
    }

    static TextProcessor prefix(String tag) {
        return text -> "[" + tag + "] " + text;
    }
}
