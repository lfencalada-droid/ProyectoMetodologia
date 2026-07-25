package org.example.controller;

import org.example.model.Cita;
import org.example.model.Cliente;
import org.example.model.Servicio;
import org.example.view.AgendaView;
import org.example.view.RegistroCitasView;
import org.example.view.RegistroServicioView;

import javax.swing.*;
import java.util.List;
import java.util.stream.Collectors;

public class AgendaController {
    private final AgendaView vistaAgenda;
    private CitaController citaController;
    private ClienteController clienteController;

    public AgendaController(AgendaView vistaAgenda) {
        this.vistaAgenda = vistaAgenda;
        initListeners();
    }

    public AgendaController(AgendaView vistaAgenda, CitaController citaController, ClienteController clienteController) {
        this.vistaAgenda = vistaAgenda;
        this.citaController = citaController;
        this.clienteController = clienteController;
        initListeners();
    }

    public void setControladores(CitaController citaController, ClienteController clienteController) {
        this.citaController = citaController;
        this.clienteController = clienteController;
    }

    public void cargarTodasLasCitasSemana() {
        if (vistaAgenda == null) return;

        vistaAgenda.limpiarCitas();

        if (citaController == null || clienteController == null) {
            vistaAgenda.cargarCitasDelDia();
            return;
        }

        List<Cliente> clientes = clienteController.obtenerTodos();
        List<Servicio> servicios = citaController.obtenerTodosLosServicios();

        for (int col = 1; col <= 7; col++) {
            String fecha = vistaAgenda.obtenerFechaPorColumna(col);
            List<Cita> citasDia = citaController.obtenerCitasPorFecha(fecha);

            for (Cita cita : citasDia) {
                String nombreCliente = clientes.stream()
                        .filter(c -> c.getCedula().equals(cita.getCedulaCliente()))
                        .map(Cliente::getNombre)
                        .findFirst()
                        .orElse(cita.getCedulaCliente());

                try {
                    int horaInicioInt = Integer.parseInt(cita.getHora().split(":")[0]);
                    for (int i = 0; i < cita.getNumPersonas(); i++) {
                        int horaBloque = horaInicioInt + i;
                        String horaStr = String.format("%02d:00", horaBloque);

                        for (int row = 0; row < vistaAgenda.getModeloCalendario().getRowCount(); row++) {
                            String horaFila = (String) vistaAgenda.getModeloCalendario().getValueAt(row, 0);
                            if (horaFila.equals(horaStr)) {
                                vistaAgenda.getModeloCalendario().setValueAt(nombreCliente, row, col);

                                boolean tieneServicio = servicios.stream().anyMatch(s ->
                                        s.getCedulaCliente() != null && s.getCedulaCliente().equals(cita.getCedulaCliente()) &&
                                                s.getFecha() != null && s.getFecha().equals(fecha) &&
                                                s.getHora() != null && s.getHora().equals(cita.getHora())
                                );

                                if (tieneServicio) {
                                    if ("Pago por Abonos".equals(cita.getTipoPago())) {
                                        double totalAbonado = 0.0;
                                        if (cita.getAbonosRealizados() != null) {
                                            totalAbonado = cita.getAbonosRealizados().stream()
                                                    .mapToDouble(a -> a.getDouble("monto"))
                                                    .sum();
                                        }

                                        if (totalAbonado >= cita.getCostoTotal() && cita.getCostoTotal() > 0) {
                                            vistaAgenda.marcarCitaComoPagada(row, col);
                                        } else {
                                            vistaAgenda.marcarCitaComoAbono(row, col);
                                        }
                                    } else {
                                        vistaAgenda.marcarCitaComoPagada(row, col);
                                    }
                                }
                                break;
                            }
                        }
                    }
                } catch (Exception ex) {
                    System.err.println("Error al posicionar cita: " + ex.getMessage());
                }
            }
        }
        vistaAgenda.cargarCitasDelDia();
    }

    private void initListeners() {
        this.vistaAgenda.setOnDatosActualizados(this::cargarTodasLasCitasSemana);

        this.vistaAgenda.registrarAccionSemanaAnterior(e -> {
            vistaAgenda.cambiarSemanaAnterior();
            cargarTodasLasCitasSemana();
        });

        this.vistaAgenda.registrarAccionSemanaSiguiente(e -> {
            vistaAgenda.cambiarSemanaSiguiente();
            cargarTodasLasCitasSemana();
        });

        this.vistaAgenda.escucharSeleccionCasilla((fecha, hora, citaExistente) -> {
            if (citaExistente == null) {
                vistaAgenda.mostrarConfirmacionAgendar(fecha, hora, confirmado -> {
                    if (confirmado) {
                        abrirFormularioAgendar(fecha, hora);
                    }
                });
            } else {
                Cliente cliente = clienteController.obtenerTodos().stream()
                        .filter(c -> c.getCedula().equals(citaExistente.getCedulaCliente()))
                        .findFirst()
                        .orElse(null);

                List<Servicio> servicios = citaController.obtenerTodosLosServicios();

                Servicio servicioAsociado = servicios.stream().filter(s ->
                        s.getCedulaCliente() != null && s.getCedulaCliente().equals(citaExistente.getCedulaCliente()) &&
                                s.getFecha() != null && s.getFecha().equals(fecha) &&
                                s.getHora() != null && s.getHora().equals(citaExistente.getHora())
                ).findFirst().orElse(null);

                vistaAgenda.mostrarPerfilCliente(cliente, citaExistente, servicioAsociado, accion -> {
                    switch (accion) {
                        case "SERVICIO":
                            if (servicioAsociado == null) {
                                registrarServicioCita(citaExistente, fecha, hora);
                            }
                            break;
                        case "REAGENDAR":
                            reagendarCita(citaExistente);
                            break;
                        case "CANCELAR":
                            cancelarCita(citaExistente);
                            break;
                    }
                });
            }
        });
    }

    private void abrirFormularioAgendar(String fecha, String hora) {
        if (clienteController == null || citaController == null) return;

        RegistroCitasView vistaRegistro = new RegistroCitasView();
        refrescarComboClientes(vistaRegistro);

        if (fecha != null && hora != null) {
            vistaRegistro.setFechaYHoraAutomaticos(fecha, hora);
        }

        vistaRegistro.registrarAccionAgendar(e -> {
            String clienteSel = vistaRegistro.getClienteSeleccionado();
            String f = vistaRegistro.getFechaSeleccionada();
            String h = vistaRegistro.getHoraSeleccionada();
            int numPersonas = vistaRegistro.getNumPersonas();

            if (clienteSel == null || f.isEmpty() || h.isEmpty()) {
                vistaRegistro.mostrarMensajeError("Complete todos los campos obligatorios.");
                return;
            }

            String cedula = clienteSel.split(" - ")[0];

            if (!citaController.estaDisponible(f, h, numPersonas)) {
                vistaRegistro.mostrarMensajeError("El horario seleccionado no está disponible.");
                return;
            }

            Cita nuevaCita = new Cita(cedula, f, h, numPersonas);
            nuevaCita.setTipoPago(vistaRegistro.getTipoPago());
            nuevaCita.setCantidadAbonos(vistaRegistro.getNumeroAbonos());

            if (citaController.agendarCita(nuevaCita)) {
                vistaRegistro.mostrarMensajeExito("Cita agendada correctamente.");
                vistaRegistro.dispose();
                cargarTodasLasCitasSemana();
            } else {
                vistaRegistro.mostrarMensajeError("Error al agendar la cita.");
            }
        });

        vistaRegistro.registrarAccionRegresar(e -> vistaRegistro.dispose());
        vistaRegistro.setVisible(true);
    }

    private void refrescarComboClientes(RegistroCitasView vistaRegistro) {
        List<Cliente> clientes = clienteController.obtenerTodos();
        List<String> nombresClientes = clientes.stream()
                .map(c -> c.getCedula() + " - " + c.getNombre())
                .collect(Collectors.toList());
        vistaRegistro.actualizarClientes(nombresClientes);
    }

    private void registrarServicioCita(Cita cita, String fecha, String hora) {
        RegistroServicioView dlgServicio = new RegistroServicioView(vistaAgenda, cita.getCedulaCliente(), fecha, hora, cita.getNumPersonas());

        dlgServicio.escucharGuardar(e -> {
            try {
                String tipo = dlgServicio.getTipoServicio();
                double costo = dlgServicio.getCosto();
                String tipoPago = dlgServicio.getTipoPago();
                int cantidadAbonos = dlgServicio.getCantidadAbonos();

                if (costo <= 0) {
                    JOptionPane.showMessageDialog(dlgServicio, "Ingrese un costo mayor a 0.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                cita.setTipoPago(tipoPago);
                cita.setCantidadAbonos(cantidadAbonos);
                cita.setCostoTotal(costo);

                citaController.actualizarCita(cita);

                Servicio s = new Servicio(cita.getCedulaCliente(), tipo, costo, fecha, hora);

                if (citaController.registrarServicio(s)) {
                    JOptionPane.showMessageDialog(dlgServicio, "Servicio registrado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    dlgServicio.dispose();
                    cargarTodasLasCitasSemana();
                } else {
                    JOptionPane.showMessageDialog(dlgServicio, "Error al guardar el servicio.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlgServicio, "Ingrese un número válido.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dlgServicio.setVisible(true);
    }

    private void reagendarCita(Cita cita) {
        String nuevaFecha = JOptionPane.showInputDialog(vistaAgenda, "Ingrese la nueva fecha (YYYY-MM-DD):", cita.getFecha());
        if (nuevaFecha == null || nuevaFecha.trim().isEmpty()) return;

        String nuevaHora = JOptionPane.showInputDialog(vistaAgenda, "Ingrese la nueva hora (HH:00):", cita.getHora());
        if (nuevaHora == null || nuevaHora.trim().isEmpty()) return;

        if (!citaController.estaDisponible(nuevaFecha, nuevaHora, cita.getNumPersonas())) {
            JOptionPane.showMessageDialog(vistaAgenda, "El nuevo horario no está disponible.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (citaController.reordenarCita(cita.getId(), nuevaFecha, nuevaHora)) {
            JOptionPane.showMessageDialog(vistaAgenda, "Cita reagendada con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarTodasLasCitasSemana();
        } else {
            JOptionPane.showMessageDialog(vistaAgenda, "No se pudo reagendar.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelarCita(Cita cita) {
        int confirm = JOptionPane.showConfirmDialog(
                vistaAgenda,
                "¿Está seguro de cancelar esta cita?",
                "Confirmar Cancelación",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (citaController.cancelarCita(cita.getId())) {
                JOptionPane.showMessageDialog(vistaAgenda, "Cita cancelada correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarTodasLasCitasSemana();
            } else {
                JOptionPane.showMessageDialog(vistaAgenda, "Error al cancelar la cita.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}