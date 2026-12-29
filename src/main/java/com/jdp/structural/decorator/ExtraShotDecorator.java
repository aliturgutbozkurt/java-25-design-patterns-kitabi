package com.jdp.structural.decorator;

import java.math.BigDecimal;
import java.util.Objects;

public record ExtraShotDecorator(Coffee delegate) implements Coffee {

    public ExtraShotDecorator {
        Objects.requireNonNull(delegate, "delegate boş olamaz");
    }

    @Override
    public String description() {
        return delegate.description() + " + Ekstra Shot";
    }

    @Override
    public BigDecimal price() {
        return delegate.price().add(new BigDecimal("25.00"));
    }
}
