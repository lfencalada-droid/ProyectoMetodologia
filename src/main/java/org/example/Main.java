package org.example;

import org.example.controller.ClienteController;
import org.example.view.RegistroClientesView;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}

            RegistroClientesView vista = new RegistroClientesView();
            new ClienteController(vista);

            vista.setVisible(true);
        });
    }
}