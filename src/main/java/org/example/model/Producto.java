package org.example.model;

import org.bson.Document;
import org.bson.types.ObjectId;

public class Producto {
    private String id;
    private String nombre;
    private String marca;
    private String tipo;
    private double precio;
    private int stock;

    public Producto() {}

    public Producto(String nombre, String marca, String tipo, double precio, int stock) {
        this.nombre = nombre;
        this.marca = marca;
        this.tipo = tipo;
        this.precio = precio;
        this.stock = stock;
    }

    public Producto(String id, String nombre, String marca, String tipo, double precio, int stock) {
        this.id = id;
        this.nombre = nombre;
        this.marca = marca;
        this.tipo = tipo;
        this.precio = precio;
        this.stock = stock;
    }

    public Document toDocument() {
        Document doc = new Document("nombre", nombre)
                .append("marca", marca)
                .append("tipo", tipo)
                .append("precio", precio)
                .append("stock", stock);
        if (id != null && !id.isEmpty()) {
            doc.append("_id", new ObjectId(id));
        }
        return doc;
    }

    public static Producto fromDocument(Document doc) {
        if (doc == null) return null;
        Producto p = new Producto();
        if (doc.get("_id") != null) {
            p.setId(doc.get("_id").toString());
        }
        p.setNombre(doc.getString("nombre"));
        p.setMarca(doc.getString("marca"));
        p.setTipo(doc.getString("tipo"));

        Double precioDouble = doc.getDouble("precio");
        p.setPrecio(precioDouble != null ? precioDouble : 0.0);

        Integer stockInt = doc.getInteger("stock");
        p.setStock(stockInt != null ? stockInt : 0);

        return p;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
}