package com.jdp.creational.abstractfactory;

/**
 * Soyut Fabrika (Abstract Factory):
 * Birbiriyle uyumlu UI bileşen ailelerinin üretim sözleşmesini tanımlar.
 */
public interface UiThemeFactory {

    String themeName();

    Button createButton(String label);

    ModalDialog createModal(String title, String body);
}
