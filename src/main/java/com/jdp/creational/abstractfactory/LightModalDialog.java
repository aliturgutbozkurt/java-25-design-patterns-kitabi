package com.jdp.creational.abstractfactory;

public record LightModalDialog(String title, String body) implements ModalDialog {

    @Override
    public String render() {
        return "<LightModal surface=%s title=\"%s\">%s</LightModal>"
                .formatted(surfaceColor(), title, body);
    }

    @Override
    public String surfaceColor() {
        return "#FFFFFF";
    }
}
