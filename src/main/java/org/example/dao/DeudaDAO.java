package dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import static com.mongodb.client.model.Filters.eq;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class DeudaDAO {
    private final MongoCollection<Document> citasCollection;
    private final MongoCollection<Document> abonosCollection;

    public DeudaDAO(MongoDatabase database) {
        this.citasCollection = database.getCollection("citas");
        this.abonosCollection = database.getCollection("abonos");
    }

    // Método para obtener el resumen completo de deudas de un cliente
    public ResumenDeudaCliente obtenerResumenDeuda(String idCliente) {
        double totalServicios = 0.0;
        double totalAbonado = 0.0;
        String fechaUltimoPago = "Sin pagos registrados";
        List<Document> listaAbonos = new ArrayList<>();

        // 1. Sumar costo total de citas/servicios del cliente
        for (Document cita : citasCollection.find(eq("idCliente", idCliente))) {
            Double costo = cita.getDouble("costoTotal");
            if (costo != null) {
                totalServicios += costo;
            }
        }

        // 2. Traer todos los abonos realizados por el cliente
        for (Document abono : abonosCollection.find(eq("idCliente", idCliente))) {
            listaAbonos.add(abono);
            Double monto = abono.getDouble("monto");
            if (monto != null) {
                totalAbonado += monto;
            }

            // Capturar la fecha del último pago
            String fecha = abono.getString("fecha");
            if (fecha != null) {
                fechaUltimoPago = fecha; // Al venir ordenados o iterar, la última actualización queda asignada
            }
        }

        double saldoPendiente = Math.max(0.0, totalServicios - totalAbonado);

        return new ResumenDeudaCliente(saldoPendiente, totalAbonado, fechaUltimoPago, listaAbonos);
    }

    // Clase DTO simple para transportar la información a la vista
    public static class ResumenDeudaCliente {
        public double saldoPendiente;
        public double totalAbonado;
        public String fechaUltimoPago;
        public List<Document> historialAbonos;

        public ResumenDeudaCliente(double saldoPendiente, double totalAbonado, String fechaUltimoPago, List<Document> historialAbonos) {
            this.saldoPendiente = saldoPendiente;
            this.totalAbonado = totalAbonado;
            this.fechaUltimoPago = fechaUltimoPago;
            this.historialAbonos = historialAbonos;
        }
    }
}