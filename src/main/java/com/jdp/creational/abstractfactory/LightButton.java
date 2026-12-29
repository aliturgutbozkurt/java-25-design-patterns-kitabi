package com.jdp.creational.abstractfactory;

public record LightButton(String label) implements Button {

    @Override
    public String render() {
        return "[LightButton bg=%s text=#111827] %s".formatted(backgroundColor(), label);
    }

    @Override
    public String backgroundColor() {
        return "#F9FAFB";
    }
}
