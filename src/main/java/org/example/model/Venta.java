package org.example.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Venta {

    private String id;
    private String numeroFactura;
    private Date fecha;
    private Cliente cliente;
    private List<DetalleVenta> detalles;
    private double subtotal;
    private double iva;
    private double total;
    private String metodoPago;

    public Venta() {
        this.detalles = new ArrayList<>();
        this.fecha = new Date();
    }

    public Venta(String id, String numeroFactura, Date fecha, Cliente cliente, List<DetalleVenta> detalles, double subtotal, double iva, double total, String metodoPago) {
        this.id = id;
        this.numeroFactura = numeroFactura;
        this.fecha = fecha;
        this.cliente = cliente;
        this.detalles = detalles;
        this.subtotal = subtotal;
        this.iva = iva;
        this.total = total;
        this.metodoPago = metodoPago;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNumeroFactura() { return numeroFactura; }
    public void setNumeroFactura(String numeroFactura) { this.numeroFactura = numeroFactura; }

    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public List<DetalleVenta> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleVenta> detalles) { this.detalles = detalles; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getIva() { return iva; }
    public void setIva(double iva) { this.iva = iva; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
}