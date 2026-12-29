package com.jdp.creational.abstractfactory;

public sealed interface ModalDialog permits LightModalDialog, DarkModalDialog {

    String title();

    String body();

    String render();

    String surfaceColor();
}
