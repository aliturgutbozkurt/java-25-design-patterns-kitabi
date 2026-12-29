package com.jdp.creational.abstractfactory;

import java.util.Objects;

/**
 * İstemci (Client): Somut sınıfları (LightButton, DarkModalDialog) hiç tanımaz.
 * Yalnızca UiThemeFactory arayüzüyle çalışarak tema tutarlılığını garanti eder.
 */
public final class CheckoutScreen {

    private final UiThemeFactory themeFactory;
    private final Button payButton;
    private final ModalDialog confirmationModal;

    public CheckoutScreen(UiThemeFactory themeFactory) {
        this.themeFactory = Objects.requireNonNull(themeFactory, "Tema fabrikası null olamaz");
        this.payButton = themeFactory.createButton("Ödemeyi Tamamla");
        this.confirmationModal = themeFactory.createModal(
                "Sipariş Onayı",
                "Ödemeniz güvenle alındı."
        );
    }

    public Button payButton() {
        return payButton;
    }

    public ModalDialog confirmationModal() {
        return confirmationModal;
    }

    public String renderScreen() {
        return "Tema: %s%n%s%n%s".formatted(
                themeFactory.themeName(),
                payButton.render(),
                confirmationModal.render()
        );
    }
}
