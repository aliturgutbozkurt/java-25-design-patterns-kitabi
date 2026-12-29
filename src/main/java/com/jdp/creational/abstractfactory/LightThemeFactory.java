package com.jdp.creational.abstractfactory;

public final class LightThemeFactory implements UiThemeFactory {

    @Override
    public String themeName() {
        return "LIGHT";
    }

    @Override
    public Button createButton(String label) {
        return new LightButton(label);
    }

    @Override
    public ModalDialog createModal(String title, String body) {
        return new LightModalDialog(title, body);
    }
}
