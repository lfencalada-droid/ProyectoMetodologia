package org.example.controller;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.example.config.MongoDBConfig;
import org.example.model.Cita;
import org.example.model.Servicio;

import java.util.ArrayList;
import java.util.List;

public class CitaController {
    private final MongoCollection<Document> coleccionCitas;
    private final MongoCollection<Document> coleccionServicios;

    public CitaController() {
        MongoDatabase db = MongoDBConfig.getDatabase();
        this.coleccionCitas = db.getCollection("citas");
        this.coleccionServicios = db.getCollection("servicios");
    }

    public boolean agendarCita(Cita cita) {
        Document doc = new Document("cedulaCliente", cita.getCedulaCliente())
                .append("fecha", cita.getFecha())
                .append("hora", cita.getHora())
                .append("numPersonas", cita.getNumPersonas())
                .append("estado", "AGENDADA");
        coleccionCitas.insertOne(doc);
        return true;
    }

    public boolean cancelarCita(String idCita) {
        try {
            coleccionCitas.updateOne(
                    Filters.eq("_id", new ObjectId(idCita)),
                    Updates.set("estado", "CANCELADA")
            );
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean reordenarCita(String idCita, String nuevaFecha, String nuevaHora) {
        try {
            coleccionCitas.updateOne(
                    Filters.eq("_id", new ObjectId(idCita)),
                    Updates.combine(
                            Updates.set("fecha", nuevaFecha),
                            Updates.set("hora", nuevaHora)
                    )
            );
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<Cita> obtenerCitasPorFecha(String fecha) {
        List<Cita> lista = new ArrayList<>();
        try {
            for (Document doc : coleccionCitas.find(Filters.and(Filters.eq("fecha", fecha), Filters.ne("estado", "CANCELADA")))) {
                String id = doc.getObjectId("_id") != null ? doc.getObjectId("_id").toString() : "";
                String cedula = doc.getString("cedulaCliente");
                String hora = doc.getString("hora");
                int numPersonas = doc.getInteger("numPersonas", 1);
                String estado = doc.getString("estado");

                lista.add(new Cita(id, cedula, fecha, hora, numPersonas, estado));
            }
        } catch (Exception e) {
            System.err.println("Error al obtener citas: " + e.getMessage());
        }
        return lista;
    }

    public Cita obtenerCitaPorFechaYHora(String fecha, String hora) {
        try {
            Document doc = coleccionCitas.find(Filters.and(
                    Filters.eq("fecha", fecha),
                    Filters.eq("hora", hora),
                    Filters.ne("estado", "CANCELADA")
            )).first();

            if (doc != null) {
                String id = doc.getObjectId("_id") != null ? doc.getObjectId("_id").toString() : "";
                String cedula = doc.getString("cedulaCliente");
                int numPersonas = doc.getInteger("numPersonas", 1);
                String estado = doc.getString("estado");
                return new Cita(id, cedula, fecha, hora, numPersonas, estado);
            }
        } catch (Exception e) {
            System.err.println("Error al obtener cita por fecha y hora: " + e.getMessage());
        }
        return null;
    }

    public boolean registrarServicio(Servicio servicio) {
        Document doc = new Document("cedulaCliente", servicio.getCedulaCliente())
                .append("tipoServicio", servicio.getTipoServicio())
                .append("costo", servicio.getCosto())
                .append("fecha", servicio.getFecha())
                .append("hora", servicio.getHora());
        coleccionServicios.insertOne(doc);
        return true;
    }

    public List<Servicio> obtenerTodosLosServicios() {
        List<Servicio> lista = new ArrayList<>();
        try {
            for (Document doc : coleccionServicios.find()) {
                String id = doc.getObjectId("_id") != null ? doc.getObjectId("_id").toString() : "";
                String cedula = doc.getString("cedulaCliente");
                String tipo = doc.getString("tipoServicio");

                Number numCosto = doc.get("costo", Number.class);
                double costo = (numCosto != null) ? numCosto.doubleValue() : 0.0;

                String fecha = doc.getString("fecha");
                String hora = doc.getString("hora");

                lista.add(new Servicio(id, cedula, tipo, costo, fecha, hora));
            }
        } catch (Exception e) {
            System.err.println("Error al obtener servicios: " + e.getMessage());
        }
        return lista;
    }

    public boolean estaDisponible(String fecha, String horaInicio, int numPersonas) {
        try {
            int horaInicial = Integer.parseInt(horaInicio.split(":")[0]);
            List<Cita> citasExistentes = obtenerCitasPorFecha(fecha);

            for (int i = 0; i < numPersonas; i++) {
                int horaEvaluar = horaInicial + i;

                for (Cita c : citasExistentes) {
                    int horaCitaInicio = Integer.parseInt(c.getHora().split(":")[0]);
                    int horaCitaFin = horaCitaInicio + c.getNumPersonas();

                    if (horaEvaluar >= horaCitaInicio && horaEvaluar < horaCitaFin) {
                        return false;
                    }
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}