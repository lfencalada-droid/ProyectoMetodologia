package org.example.controller;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.example.config.MongoDBConfig;
import org.example.view.AgendaView;
import org.example.view.RegistroCitasView;

import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AgendaController {
    private AgendaView vistaAgenda;
    private RegistroCitasView vistaRegistroCitas;
    private MongoCollection<Document> coleccionCitas;
    private MongoCollection<Document> coleccionClientes;
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private Map<String, Document> mapaDetallesCitas = new HashMap<>();

    public AgendaController(AgendaView vistaAgenda, RegistroCitasView vistaRegistroCitas) {
        this.vistaAgenda = vistaAgenda;
        this.vistaRegistroCitas = vistaRegistroCitas;

        try {
            this.coleccionCitas = MongoDBConfig.getDatabase().getCollection("citas");
            this.coleccionClientes = MongoDBConfig.getDatabase().getCollection("clientes");
        } catch (Exception e) {
            System.err.println("Error de conexión MongoDB en AgendaController: " + e.getMessage());
        }

        this.vistaAgenda.registrarClicTabla(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                manejarClicCelda();
            }
        });

        this.vistaAgenda.registrarAccionDiaria(e -> filtrarVistaDiaria());
        this.vistaAgenda.registrarAccionSemanal(e -> {
            vistaAgenda.actualizarFechasHeader();
            cargarTodasLasCitasSemana();
        });

        this.vistaRegistroCitas.registrarAccionRegresar(e -> {
            vistaRegistroCitas.setVisible(false);
            cargarTodasLasCitasSemana();
        });
    }

    public void cargarTodasLasCitasSemana() {
        vistaAgenda.limpiarCitas();
        mapaDetallesCitas.clear();

        try {
            for (Document cita : coleccionCitas.find()) {
                String fechaStr = cita.getString("fecha");
                String horaStr = cita.getString("hora");
                String cedula = cita.getString("cedulaCliente");

                Document cliente = coleccionClientes.find(Filters.eq("cedula", cedula)).first();
                String nombreCliente = (cliente != null) ? cliente.getString("nombre") : "Desconocido";
                String telefono = (cliente != null) ? cliente.getString("telefono") : "N/A";
                String direccion = (cliente != null) ? cliente.getString("direccion") : "N/A";

                String descripcion = "";
                if (cliente != null && cliente.containsKey("descripcion")) {
                    descripcion = cliente.getString("descripcion");
                } else if (cliente != null && cliente.containsKey("notas")) {
                    descripcion = cliente.getString("notas");
                }

                int colIndex = obtenerColumnaPorFecha(fechaStr);
                int rowIndex = obtenerFilaPorHora(horaStr);

                if (colIndex != -1 && rowIndex != -1) {
                    vistaAgenda.getModeloCalendario().setValueAt(nombreCliente, rowIndex, colIndex);

                    Document itemPerfil = new Document()
                            .append("nombre", nombreCliente)
                            .append("cedula", cedula)
                            .append("telefono", telefono)
                            .append("direccion", direccion)
                            .append("fecha", fechaStr)
                            .append("hora", horaStr)
                            .append("servicio", "General (Pendiente HU-08)")
                            .append("descripcion", descripcion);

                    mapaDetallesCitas.put(rowIndex + "," + colIndex, itemPerfil);
                }
            }
        } catch (Exception e) {
            System.err.println("Error cargando la agenda: " + e.getMessage());
        }
    }

    private void filtrarVistaDiaria() {
        String hoyStr = LocalDate.now().format(formatter);
        cargarTodasLasCitasSemana();

        int columnaHoy = obtenerColumnaPorFecha(hoyStr);
        for (int r = 0; r < vistaAgenda.getModeloCalendario().getRowCount(); r++) {
            for (int c = 1; c <= 7; c++) {
                if (c != columnaHoy) {
                    vistaAgenda.getModeloCalendario().setValueAt("", r, c);
                    mapaDetallesCitas.remove(r + "," + c);
                }
            }
        }
    }

    private void manejarClicCelda() {
        int fila = vistaAgenda.getTablaCalendario().getSelectedRow();
        int columna = vistaAgenda.getTablaCalendario().getSelectedColumn();

        if (columna == 0 || fila == -1) return;

        String clave = fila + "," + columna;

        if (mapaDetallesCitas.containsKey(clave)) {
            Document d = mapaDetallesCitas.get(clave);

            vistaAgenda.mostrarPerfilCliente(
                    d.getString("nombre"),
                    d.getString("cedula"),
                    d.getString("telefono"),
                    d.getString("direccion"),
                    d.getString("fecha"),
                    d.getString("hora"),
                    d.getString("servicio"),
                    d.getString("descripcion"),
                    this::actualizarNotasClienteEnBaseDatos,
                    this::abrirFormularioConDatos
            );
        } else {
            String horaSeleccionada = vistaAgenda.getTablaCalendario().getValueAt(fila, 0).toString();
            String fechaSeleccionada = vistaAgenda.obtenerFechaPorColumna(columna);

            int respuesta = JOptionPane.showConfirmDialog(
                    vistaAgenda,
                    "¿Desea registrar una nueva cita para el " + fechaSeleccionada + " a las " + horaSeleccionada + "?",
                    "Confirmar Agendamiento",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (respuesta == JOptionPane.YES_OPTION) {
                abrirFormularioConDatos();
            }
        }
    }

    private void abrirFormularioConDatos() {
        int fila = vistaAgenda.getTablaCalendario().getSelectedRow();
        int columna = vistaAgenda.getTablaCalendario().getSelectedColumn();

        if (columna > 0 && fila != -1) {
            String horaSeleccionada = vistaAgenda.getTablaCalendario().getValueAt(fila, 0).toString();
            String fechaSeleccionada = vistaAgenda.obtenerFechaPorColumna(columna);

            actualizarListaClientesEnCombo();

            vistaRegistroCitas.setFechaYHoraAutomaticos(fechaSeleccionada, horaSeleccionada);
            vistaRegistroCitas.setVisible(true);
        }
    }

    private void actualizarListaClientesEnCombo() {
        try {
            List<String> listaFormateada = new ArrayList<>();
            Bson query = Filters.or(
                    Filters.eq("estado", "Active"),
                    Filters.exists("estado", false)
            );

            for (Document cliente : coleccionClientes.find(query)) {
                String cedula = cliente.getString("cedula");
                String nombre = cliente.getString("nombre");
                listaFormateada.add(cedula + " - " + nombre);
            }
            vistaRegistroCitas.actualizarClientes(listaFormateada);
        } catch (Exception e) {
            System.err.println("Error al cargar clientes en combo: " + e.getMessage());
        }
    }

    private void actualizarNotasClienteEnBaseDatos(String cedula, String nuevasNotas) {
        try {
            coleccionClientes.updateOne(Filters.eq("cedula", cedula), Updates.set("descripcion", nuevasNotas));
            coleccionClientes.updateOne(Filters.eq("cedula", cedula), Updates.set("notas", nuevasNotas));
            JOptionPane.showMessageDialog(vistaAgenda, "Notas internas del cliente actualizadas correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarTodasLasCitasSemana();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vistaAgenda, "Error al guardar notas: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int obtenerColumnaPorFecha(String fechaStr) {
        try {
            LocalDate date = LocalDate.parse(fechaStr, formatter);
            return date.getDayOfWeek().getValue();
        } catch (Exception e) {
            try {
                LocalDate date = LocalDate.parse(fechaStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                return date.getDayOfWeek().getValue();
            } catch (Exception ex) {
                return -1;
            }
        }
    }

    private int obtenerFilaPorHora(String horaStr) {
        try {
            String limpio = horaStr.split(":")[0];
            int hora = Integer.parseInt(limpio);
            if (hora >= 6 && hora <= 23) {
                return hora - 6;
            }
        } catch (Exception e) {
            return -1;
        }
        return -1;
    }
}