package org.example;

import org.example.config.MongoDBConfig;
import org.example.controller.ClienteController;
import org.example.view.ConsultaClientesView;
import org.example.view.RegistroClientesView;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Forzamos el inicio de la conexión a MongoDB Atlas al arrancar
        try {
            MongoDBConfig.getDatabase();
        } catch (Exception e) {
            System.err.println("No se pudo inicializar MongoDB en Main: " + e.getMessage());
        }

        // Ejecución segura de la interfaz UI
        SwingUtilities.invokeLater(() -> {
            RegistroClientesView vistaRegistro = new RegistroClientesView();
            ConsultaClientesView vistaConsulta = new ConsultaClientesView();

            new ClienteController(vistaRegistro, vistaConsulta);

            // Iniciamos mostrando el formulario de registro
            vistaRegistro.setVisible(true);
        });
    }
}