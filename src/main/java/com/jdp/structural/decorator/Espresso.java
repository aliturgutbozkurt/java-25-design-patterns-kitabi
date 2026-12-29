package com.jdp.structural.decorator;

import java.math.BigDecimal;

public record Espresso() implements Coffee {

    @Override
    public String description() {
        return "Espresso";
    }

    @Override
    public BigDecimal price() {
        return new BigDecimal("70.00");
    }
}
