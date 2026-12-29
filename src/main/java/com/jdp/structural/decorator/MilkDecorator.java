package com.jdp.structural.decorator;

import java.math.BigDecimal;
import java.util.Objects;

public record MilkDecorator(Coffee delegate) implements Coffee {

    public MilkDecorator {
        Objects.requireNonNull(delegate, "delegate boş olamaz");
    }

    @Override
    public String description() {
        return delegate.description() + " + Yulaf Sütü";
    }

    @Override
    public BigDecimal price() {
        return delegate.price().add(new BigDecimal("20.00"));
    }
}
