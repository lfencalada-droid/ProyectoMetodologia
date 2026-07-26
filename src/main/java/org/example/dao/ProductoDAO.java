package org.example.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.example.config.MongoDBConfig;
import org.example.model.Producto;

import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

    private final MongoCollection<Document> coleccion;

    public ProductoDAO() {
        this(MongoDBConfig.getDatabase());
    }

    public ProductoDAO(MongoDatabase database) {
        this.coleccion = database.getCollection("productos");
    }

    public boolean guardarProducto(Producto p) {
        try {
            long count = coleccion.countDocuments();
            String codigo = String.format("PROD-%05d", count + 1);
            p.setCodigo(codigo);

            Document doc = new Document()
                    .append("codigo", p.getCodigo())
                    .append("nombre", p.getNombre())
                    .append("tipo", p.getTipo())
                    .append("marca", p.getMarca())
                    .append("stock", p.getStock())
                    .append("precioUnitario", p.getPrecioUnitario())
                    .append("estado", p.getEstado() != null ? p.getEstado() : "Activo");

            coleccion.insertOne(doc);
            return true;
        } catch (Exception e) {
            System.err.println("Error al guardar el producto: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarProducto(Producto p) {
        try {
            Bson filtro = Filters.eq("codigo", p.getCodigo());
            Bson actualizacion = Updates.combine(
                    Updates.set("nombre", p.getNombre()),
                    Updates.set("tipo", p.getTipo()),
                    Updates.set("marca", p.getMarca()),
                    Updates.set("stock", p.getStock()),
                    Updates.set("precioUnitario", p.getPrecioUnitario()),
                    Updates.set("estado", p.getEstado())
            );
            UpdateResult resultado = coleccion.updateOne(filtro, actualizacion);
            return resultado.getModifiedCount() > 0;
        } catch (Exception e) {
            System.err.println("Error al actualizar producto: " + e.getMessage());
            return false;
        }
    }

    public boolean agregarStock(String codigoProducto, int cantidadASumar) {
        if (cantidadASumar <= 0) return false;
        try {
            Bson filtro = Filters.eq("codigo", codigoProducto);
            Bson actualizacion = Updates.inc("stock", cantidadASumar);
            UpdateResult resultado = coleccion.updateOne(filtro, actualizacion);
            return resultado.getModifiedCount() > 0;
        } catch (Exception e) {
            System.err.println("Error al sumar stock: " + e.getMessage());
            return false;
        }
    }

    public boolean descontarStock(String codigoProducto, int cantidad) {
        if (cantidad <= 0) return false;
        try {
            Bson filtro = Filters.and(
                    Filters.eq("codigo", codigoProducto),
                    Filters.gte("stock", cantidad)
            );
            Bson actualizacion = Updates.inc("stock", -cantidad);
            UpdateResult resultado = coleccion.updateOne(filtro, actualizacion);
            return resultado.getModifiedCount() > 0;
        } catch (Exception e) {
            System.err.println("Error al descontar stock: " + e.getMessage());
            return false;
        }
    }

    public List<Producto> obtenerTodos() {
        return buscarPorFiltros("", "Todas");
    }

    public List<Producto> buscarPorFiltros(String texto, String categoria) {
        List<Producto> lista = new ArrayList<>();
        try {
            List<Bson> filtros = new ArrayList<>();

            if (categoria != null && !categoria.trim().isEmpty() && !categoria.equalsIgnoreCase("Todas")) {
                filtros.add(Filters.eq("tipo", categoria));
            }

            if (texto != null && !texto.trim().isEmpty()) {
                String regexPattern = "(?i)" + texto.trim();
                Bson filtroTexto = Filters.or(
                        Filters.regex("nombre", regexPattern),
                        Filters.regex("marca", regexPattern),
                        Filters.regex("codigo", regexPattern)
                );
                filtros.add(filtroTexto);
            }

            Bson query = filtros.isEmpty() ? new Document() : Filters.and(filtros);

            for (Document doc : coleccion.find(query)) {
                String codigoDoc = doc.getString("codigo");
                if (codigoDoc == null || codigoDoc.trim().isEmpty()) {
                    codigoDoc = "PROD-00001";
                }

                String estadoDoc = doc.getString("estado");
                if (estadoDoc == null || estadoDoc.trim().isEmpty()) {
                    estadoDoc = "Activo";
                }

                Double precioDoc = doc.getDouble("precioUnitario");
                if (precioDoc == null || precioDoc < 0) {
                    precioDoc = 0.0;
                }

                Producto p = new Producto(
                        doc.getObjectId("_id") != null ? doc.getObjectId("_id").toString() : null,
                        codigoDoc,
                        doc.getString("nombre"),
                        doc.getString("tipo"),
                        doc.getString("marca"),
                        doc.getInteger("stock", 0),
                        precioDoc,
                        estadoDoc
                );
                lista.add(p);
            }
        } catch (Exception e) {
            System.err.println("Error al buscar productos con filtros: " + e.getMessage());
        }
        return lista;
    }
}