package com.jdp.structural.decorator;

import java.math.BigDecimal;
import java.util.Objects;

public record CaramelDecorator(Coffee delegate) implements Coffee {

    public CaramelDecorator {
        Objects.requireNonNull(delegate, "delegate boş olamaz");
    }

    @Override
    public String description() {
        return delegate.description() + " + Karamel Şurubu";
    }

    @Override
    public BigDecimal price() {
        return delegate.price().add(new BigDecimal("15.00"));
    }
}
