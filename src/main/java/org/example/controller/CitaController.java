package org.example.controller;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.example.config.MongoDBConfig;
import org.example.view.RegistroCitasView;
import org.example.view.RegistroClientesView;

import java.util.ArrayList;
import java.util.List;

public class CitaController {
    private RegistroCitasView vistaCitas;
    private RegistroClientesView vistaRegistroClientes;
    private AgendaController agendaController; // Enlace directo para refrescar
    private MongoCollection<Document> coleccionClientes;
    private MongoCollection<Document> coleccionCitas;

    public CitaController(RegistroCitasView vistaCitas, RegistroClientesView vistaRegistroClientes, AgendaController agendaController) {
        this.vistaCitas = vistaCitas;
        this.vistaRegistroClientes = vistaRegistroClientes;
        this.agendaController = agendaController;

        try {
            this.coleccionClientes = MongoDBConfig.getDatabase().getCollection("clientes");
            this.coleccionCitas = MongoDBConfig.getDatabase().getCollection("citas");
        } catch (Exception e) {
            System.err.println("Error al conectar colecciones en CitaController: " + e.getMessage());
        }

        this.vistaCitas.registrarAccionAgendar(e -> guardarCita());
        this.vistaCitas.registrarAccionRegresar(e -> {
            vistaCitas.setVisible(false);
        });

        cargarClientesActivos();
    }

    public void cargarClientesActivos() {
        List<String> listaFormat = new ArrayList<>();
        try {
            Bson query = Filters.or(
                    Filters.eq("estado", "Active"),
                    Filters.exists("estado", false)
            );

            for (Document doc : coleccionClientes.find(query)) {
                String item = doc.getString("cedula") + " - " + doc.getString("nombre");
                listaFormat.add(item);
            }
            vistaCitas.actualizarClientes(listaFormat);
        } catch (Exception e) {
            System.err.println("Error al cargar clientes en citas: " + e.getMessage());
        }
    }

    private void guardarCita() {
        String clienteSel = vistaCitas.getClienteSeleccionado();
        String fecha = vistaCitas.getFechaSeleccionada();
        String hora = vistaCitas.getHoraSeleccionada();

        if (clienteSel == null || clienteSel.isEmpty()) {
            vistaCitas.mostrarMensajeError("Por favor, seleccione un cliente válido de la lista.");
            return;
        }
        if (fecha.equals("Seleccionar fecha...") || hora.equals("Seleccionar hora...") || fecha.isEmpty() || hora.isEmpty()) {
            vistaCitas.mostrarMensajeError("Debe definir la fecha y la hora usando las ventanas flotantes.");
            return;
        }

        try {
            Bson conflictoHorario = Filters.and(
                    Filters.eq("fecha", fecha),
                    Filters.eq("hora", hora)
            );

            if (coleccionCitas.find(conflictoHorario).first() != null) {
                vistaCitas.mostrarMensajeError("El horario seleccionado ya está ocupado. Elija otra hora.");
                return;
            }

            String cedula = clienteSel.split(" - ")[0];

            Document documentoCita = new Document("cedulaCliente", cedula)
                    .append("fecha", fecha)
                    .append("hora", hora);

            coleccionCitas.insertOne(documentoCita);
            vistaCitas.mostrarMensajeExito("Cita agendada y asociada correctamente al cliente.");

            vistaCitas.setVisible(false);

            // Forzamos al AgendaController a leer MongoDB de nuevo y repintar la tabla
            if (agendaController != null) {
                agendaController.cargarTodasLasCitasSemana();
            }
        } catch (Exception e) {
            vistaCitas.mostrarMensajeError("Error de base de datos al guardar: " + e.getMessage());
        }
    }
}