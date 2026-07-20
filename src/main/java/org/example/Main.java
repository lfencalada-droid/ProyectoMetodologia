package org.example;

import org.example.config.MongoDBConfig;
import org.example.controller.ClienteController;
import org.example.controller.CitaController;
import org.example.view.ConsultaClientesView;
import org.example.view.RegistroClientesView;
import org.example.view.RegistroCitasView;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            MongoDBConfig.getDatabase();
        } catch (Exception e) {
            System.err.println("No se pudo inicializar MongoDB en Main: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            RegistroClientesView vistaRegistro = new RegistroClientesView();
            ConsultaClientesView vistaConsulta = new ConsultaClientesView();
            RegistroCitasView vistaCitas = new RegistroCitasView(); // NUEVA VISTA HU-05

            new ClienteController(vistaRegistro, vistaConsulta);
            CitaController citaController = new CitaController(vistaCitas, vistaRegistro); // NUEVO CONTROLADOR HU-05

            vistaRegistro.registrarAccionAgendarCita(e -> {
                vistaRegistro.setVisible(false);
                citaController.cargarClientesActivos(); // Refresca combobox solo con activos antes de mostrar
                vistaCitas.setVisible(true);
            });

            vistaRegistro.setVisible(true);
        });
    }
}