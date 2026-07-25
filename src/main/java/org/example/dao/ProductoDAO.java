package org.example.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import static com.mongodb.client.model.Filters.eq;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.example.model.Producto;

import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {
    private final MongoCollection<Document> productosCollection;

    public ProductoDAO(MongoDatabase database) {
        this.productosCollection = database.getCollection("productos");
    }

    public boolean guardarProducto(Producto producto) {
        try {
            Document doc = producto.toDocument();
            productosCollection.insertOne(doc);
            if (doc.get("_id") != null) {
                producto.setId(doc.get("_id").toString());
            }
            return true;
        } catch (Exception e) {
            System.err.println("Error al guardar el producto: " + e.getMessage());
            return false;
        }
    }

    public List<Producto> obtenerTodos() {
        List<Producto> lista = new ArrayList<>();
        try {
            for (Document doc : productosCollection.find()) {
                lista.add(Producto.fromDocument(doc));
            }
        } catch (Exception e) {
            System.err.println("Error al consultar productos: " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizarStock(String id, int nuevoStock) {
        try {
            productosCollection.updateOne(
                    eq("_id", new ObjectId(id)),
                    new Document("$set", new Document("stock", nuevoStock))
            );
            return true;
        } catch (Exception e) {
            System.err.println("Error al actualizar el stock: " + e.getMessage());
            return false;
        }
    }
}