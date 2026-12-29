package com.jdp.creational.abstractfactory;

public record DarkModalDialog(String title, String body) implements ModalDialog {

    @Override
    public String render() {
        return "<DarkModal surface=%s title=\"%s\">%s</DarkModal>"
                .formatted(surfaceColor(), title, body);
    }

    @Override
    public String surfaceColor() {
        return "#111827";
    }
}
