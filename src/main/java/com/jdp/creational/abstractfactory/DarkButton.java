package com.jdp.creational.abstractfactory;

public record DarkButton(String label) implements Button {

    @Override
    public String render() {
        return "[DarkButton bg=%s text=#F9FAFB] %s".formatted(backgroundColor(), label);
    }

    @Override
    public String backgroundColor() {
        return "#1F2937";
    }
}
