package dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.or;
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

    public ResumenDeudaCliente obtenerResumenDeuda(String idCliente) {
        double totalServicios = 0.0;
        double totalAbonado = 0.0;
        String fechaUltimoPago = "Sin pagos registrados";
        List<Document> listaAbonos = new ArrayList<>();

        for (Document cita : citasCollection.find(or(eq("cedulaCliente", idCliente), eq("idCliente", idCliente)))) {
            Double costo = cita.getDouble("costoTotal");
            if (costo != null) {
                totalServicios += costo;
            }

            List<Document> abonosIncrustados = cita.getList("abonos", Document.class);
            if (abonosIncrustados != null) {
                for (Document abono : abonosIncrustados) {
                    listaAbonos.add(abono);
                    Double monto = abono.getDouble("monto");
                    if (monto != null) {
                        totalAbonado += monto;
                    }

                    String fecha = abono.getString("fechaHora");
                    if (fecha == null) {
                        fecha = abono.getString("fecha");
                    }
                    if (fecha != null) {
                        fechaUltimoPago = fecha;
                    }
                }
            }
        }

        for (Document abono : abonosCollection.find(or(eq("cedulaCliente", idCliente), eq("idCliente", idCliente)))) {
            listaAbonos.add(abono);
            Double monto = abono.getDouble("monto");
            if (monto != null) {
                totalAbonado += monto;
            }

            String fecha = abono.getString("fechaHora");
            if (fecha == null) {
                fecha = abono.getString("fecha");
            }
            if (fecha != null) {
                fechaUltimoPago = fecha;
            }
        }

        double saldoPendiente = Math.max(0.0, totalServicios - totalAbonado);

        return new ResumenDeudaCliente(saldoPendiente, totalAbonado, fechaUltimoPago, listaAbonos);
    }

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