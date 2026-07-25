package org.example;

import org.example.controller.AgendaController;
import org.example.controller.CitaController;
import org.example.controller.ClienteController;
import org.example.view.AgendaView;
import org.example.view.ConsultaClientesView;
import org.example.view.HistorialReportesView;
import org.example.view.RegistroCitasView;
import org.example.view.RegistroClientesView;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RegistroClientesView vistaRegistroClientes = new RegistroClientesView();
            ConsultaClientesView vistaConsultaClientes = new ConsultaClientesView();
            RegistroCitasView vistaRegistroCitas = new RegistroCitasView();
            AgendaView vistaAgenda = new AgendaView();

            ClienteController clienteController = new ClienteController(vistaRegistroClientes, vistaConsultaClientes);
            AgendaController agendaController = new AgendaController(vistaAgenda);
            CitaController citaController = new CitaController();

            agendaController.setControladores(citaController, clienteController);
            vistaAgenda.setControladores(citaController, clienteController);

            vistaRegistroClientes.registrarAccionVerClientes(e -> {
                vistaRegistroClientes.setVisible(false);
                vistaConsultaClientes.setVisible(true);
            });

            vistaRegistroClientes.registrarAccionVerCalendario(e -> {
                vistaRegistroClientes.setVisible(false);
                agendaController.cargarTodasLasCitasSemana();
                vistaAgenda.setVisible(true);
            });

            vistaAgenda.registrarAccionRegresar(e -> {
                vistaAgenda.setVisible(false);
                vistaRegistroClientes.setVisible(true);
            });

            vistaAgenda.registrarAccionHistorial(e -> {
                HistorialReportesView vistaHistorial = new HistorialReportesView(citaController, clienteController);
                vistaHistorial.setVisible(true);
            });

            vistaRegistroClientes.setVisible(true);
        });
    }
}