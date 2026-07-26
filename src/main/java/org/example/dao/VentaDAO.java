package org.example.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.example.config.MongoDBConfig;
import org.example.model.Cliente;
import org.example.model.DetalleVenta;
import org.example.model.Venta;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class VentaDAO {

    private final MongoCollection<Document> coleccionVentas;

    public VentaDAO() {
        this(MongoDBConfig.getDatabase());
    }

    public VentaDAO(MongoDatabase database) {
        this.coleccionVentas = database.getCollection("ventas");
    }

    public String generarSiguienteNumeroFactura() {
        long count = coleccionVentas.countDocuments();
        return String.format("FAC-%05d", count + 1);
    }

    public boolean guardarVenta(Venta venta) {
        try {
            if (venta.getNumeroFactura() == null || venta.getNumeroFactura().trim().isEmpty()) {
                venta.setNumeroFactura(generarSiguienteNumeroFactura());
            }

            Document docCliente = new Document();
            if (venta.getCliente() != null) {
                docCliente.append("nombre", venta.getCliente().getNombre());
            }

            List<Document> docDetalles = new ArrayList<>();
            for (DetalleVenta dv : venta.getDetalles()) {
                docDetalles.add(new Document()
                        .append("codigoProducto", dv.getCodigoProducto())
                        .append("nombreProducto", dv.getNombreProducto())
                        .append("cantidad", dv.getCantidad())
                        .append("precioUnitario", dv.getPrecioUnitario())
                        .append("subtotal", dv.getSubtotal()));
            }

            Document docVenta = new Document()
                    .append("numeroFactura", venta.getNumeroFactura())
                    .append("fecha", venta.getFecha() != null ? venta.getFecha() : new Date())
                    .append("cliente", docCliente)
                    .append("detalles", docDetalles)
                    .append("subtotal", venta.getSubtotal())
                    .append("iva", venta.getIva())
                    .append("total", venta.getTotal())
                    .append("metodoPago", venta.getMetodoPago());

            coleccionVentas.insertOne(docVenta);
            return true;
        } catch (Exception e) {
            System.err.println("Error al guardar la venta: " + e.getMessage());
            return false;
        }
    }
}