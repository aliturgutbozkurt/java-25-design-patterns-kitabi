package com.jdp.creational.abstractfactory;

public final class DarkThemeFactory implements UiThemeFactory {

    @Override
    public String themeName() {
        return "DARK";
    }

    @Override
    public Button createButton(String label) {
        return new DarkButton(label);
    }

    @Override
    public ModalDialog createModal(String title, String body) {
        return new DarkModalDialog(title, body);
    }
}
