package com.jdp.creational.abstractfactory;

public sealed interface Button permits LightButton, DarkButton {

    String label();

    String render();

    String backgroundColor();
}
