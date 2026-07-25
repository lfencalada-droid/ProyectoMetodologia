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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
                .append("estado", "AGENDADA")
                .append("tipoPago", cita.getTipoPago())
                .append("cantidadAbonos", cita.getCantidadAbonos())
                .append("costoTotal", cita.getCostoTotal())
                .append("abonos", new ArrayList<Document>());
        coleccionCitas.insertOne(doc);
        return true;
    }

    // --- NUEVO MÉTODO PARA ACTUALIZAR DATOS DE LA CITA ---
    public boolean actualizarCita(Cita cita) {
        try {
            if (cita.getId() == null || cita.getId().isEmpty()) {
                return false;
            }

            coleccionCitas.updateOne(
                    Filters.eq("_id", new ObjectId(cita.getId())),
                    Updates.combine(
                            Updates.set("tipoPago", cita.getTipoPago()),
                            Updates.set("cantidadAbonos", cita.getCantidadAbonos()),
                            Updates.set("costoTotal", cita.getCostoTotal())
                    )
            );
            return true;
        } catch (Exception e) {
            System.err.println("Error al actualizar la cita: " + e.getMessage());
            return false;
        }
    }

    // Retorna las citas que son por abonos para llenar la tabla del Directorio
    public List<Cita> obtenerCitasPorAbonos() {
        List<Cita> lista = new ArrayList<>();
        try {
            for (Document doc : coleccionCitas.find(Filters.eq("tipoPago", "Pago por Abonos"))) {
                lista.add(mapearDocumentoACita(doc));
            }
        } catch (Exception e) {
            System.err.println("Error al obtener citas por abonos: " + e.getMessage());
        }
        return lista;
    }

    // Registra una cuota. Si el saldo llega a 0, cambia el estado a COMPLETADA
    public boolean registrarPagoAbono(String idCita, double monto, String metodo) {
        try {
            Document citaDoc = coleccionCitas.find(Filters.eq("_id", new ObjectId(idCita))).first();
            if (citaDoc == null) return false;

            String fechaHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            Document nuevoAbono = new Document("monto", monto)
                    .append("metodo", metodo)
                    .append("fechaHora", fechaHora);

            coleccionCitas.updateOne(
                    Filters.eq("_id", new ObjectId(idCita)),
                    Updates.push("abonos", nuevoAbono)
            );

            // Verificar si con este pago se completa la deuda
            List<Document> abonos = (List<Document>) coleccionCitas.find(Filters.eq("_id", new ObjectId(idCita))).first().get("abonos");
            double totalAbonado = abonos.stream().mapToDouble(a -> a.getDouble("monto")).sum();
            double costoTotal = citaDoc.getDouble("costoTotal");

            if (totalAbonado >= costoTotal) {
                coleccionCitas.updateOne(Filters.eq("_id", new ObjectId(idCita)), Updates.set("estado", "COMPLETADA"));
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private Cita mapearDocumentoACita(Document doc) {
        String id = doc.getObjectId("_id") != null ? doc.getObjectId("_id").toString() : "";
        Cita c = new Cita(id, doc.getString("cedulaCliente"), doc.getString("fecha"), doc.getString("hora"), doc.getInteger("numPersonas", 1), doc.getString("estado"));
        c.setTipoPago(doc.getString("tipoPago") != null ? doc.getString("tipoPago") : "Pago Contado");
        c.setCantidadAbonos(doc.getInteger("cantidadAbonos", 0));

        Object costo = doc.get("costoTotal");
        c.setCostoTotal(costo instanceof Double ? (Double) costo : (costo instanceof Integer ? ((Integer) costo).doubleValue() : 0.0));

        List<Document> abonos = (List<Document>) doc.get("abonos");
        c.setAbonosRealizados(abonos != null ? abonos : new ArrayList<>());
        return c;
    }

    public List<Cita> obtenerCitasPorFecha(String fecha) {
        List<Cita> lista = new ArrayList<>();
        try {
            for (Document doc : coleccionCitas.find(Filters.and(Filters.eq("fecha", fecha), Filters.ne("estado", "CANCELADA")))) {
                lista.add(mapearDocumentoACita(doc));
            }
        } catch (Exception e) {
            System.err.println("Error al obtener citas: " + e.getMessage());
        }
        return lista;
    }

    public Cita obtenerCitaPorFechaYHora(String fecha, String hora) {
        try {
            Document doc = coleccionCitas.find(Filters.and(Filters.eq("fecha", fecha), Filters.eq("hora", hora), Filters.ne("estado", "CANCELADA"))).first();
            if (doc != null) return mapearDocumentoACita(doc);
        } catch (Exception e) {}
        return null;
    }

    public boolean cancelarCita(String idCita) {
        try {
            coleccionCitas.updateOne(Filters.eq("_id", new ObjectId(idCita)), Updates.set("estado", "CANCELADA"));
            return true;
        } catch (Exception e) { return false; }
    }

    public boolean reordenarCita(String idCita, String nuevaFecha, String nuevaHora) {
        try {
            coleccionCitas.updateOne(Filters.eq("_id", new ObjectId(idCita)), Updates.combine(Updates.set("fecha", nuevaFecha), Updates.set("hora", nuevaHora)));
            return true;
        } catch (Exception e) { return false; }
    }

    public boolean registrarServicio(Servicio servicio) {
        Document doc = new Document("cedulaCliente", servicio.getCedulaCliente()).append("tipoServicio", servicio.getTipoServicio()).append("costo", servicio.getCosto()).append("fecha", servicio.getFecha()).append("hora", servicio.getHora());
        coleccionServicios.insertOne(doc);
        return true;
    }

    public List<Servicio> obtenerTodosLosServicios() {
        List<Servicio> lista = new ArrayList<>();
        try {
            for (Document doc : coleccionServicios.find()) {
                String id = doc.getObjectId("_id") != null ? doc.getObjectId("_id").toString() : "";
                Number numCosto = doc.get("costo", Number.class);
                lista.add(new Servicio(id, doc.getString("cedulaCliente"), doc.getString("tipoServicio"), numCosto != null ? numCosto.doubleValue() : 0.0, doc.getString("fecha"), doc.getString("hora")));
            }
        } catch (Exception e) {}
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
                    if (horaEvaluar >= horaCitaInicio && horaEvaluar < horaCitaFin) return false;
                }
            }
            return true;
        } catch (Exception e) { return false; }
    }
}