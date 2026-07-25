package org.example.model;

import org.bson.Document;
import java.util.ArrayList;
import java.util.List;

public class Cita {
    private String id;
    private String cedulaCliente;
    private String fecha;
    private String hora;
    private int numPersonas;
    private String estado;

    // Nuevos campos para Abonos
    private String tipoPago;
    private int cantidadAbonos;
    private double costoTotal;
    private List<Document> abonosRealizados;

    public Cita(String cedulaCliente, String fecha, String hora, int numPersonas) {
        this.cedulaCliente = cedulaCliente;
        this.fecha = fecha;
        this.hora = hora;
        this.numPersonas = numPersonas;
        this.estado = "AGENDADA";
        this.tipoPago = "Pago Contado";
        this.cantidadAbonos = 0;
        this.costoTotal = 0.0;
        this.abonosRealizados = new ArrayList<>();
    }

    public Cita(String id, String cedulaCliente, String fecha, String hora, int numPersonas, String estado) {
        this.id = id;
        this.cedulaCliente = cedulaCliente;
        this.fecha = fecha;
        this.hora = hora;
        this.numPersonas = numPersonas;
        this.estado = estado;
        this.tipoPago = "Pago Contado";
        this.cantidadAbonos = 0;
        this.costoTotal = 0.0;
        this.abonosRealizados = new ArrayList<>();
    }

    // Getters y Setters base
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCedulaCliente() { return cedulaCliente; }
    public String getFecha() { return fecha; }
    public String getHora() { return hora; }
    public int getNumPersonas() { return numPersonas; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    // Getters y Setters para Abonos
    public String getTipoPago() { return tipoPago; }
    public void setTipoPago(String tipoPago) { this.tipoPago = tipoPago; }
    public int getCantidadAbonos() { return cantidadAbonos; }
    public void setCantidadAbonos(int cantidadAbonos) { this.cantidadAbonos = cantidadAbonos; }
    public double getCostoTotal() { return costoTotal; }
    public void setCostoTotal(double costoTotal) { this.costoTotal = costoTotal; }
    public List<Document> getAbonosRealizados() { return abonosRealizados != null ? abonosRealizados : new ArrayList<>(); }
    public void setAbonosRealizados(List<Document> abonosRealizados) { this.abonosRealizados = abonosRealizados; }

    // --- NUEVOS MÉTODOS PARA VALIDACIÓN DE DEUDAS ---

    public double getTotalAbonado() {
        if (abonosRealizados == null || abonosRealizados.isEmpty()) {
            return 0.0;
        }
        double total = 0.0;
        for (Document abono : abonosRealizados) {
            // Asumiendo que guardaste el monto con la clave "monto" en el Document de MongoDB
            Object montoObj = abono.get("monto");
            if (montoObj instanceof Number) {
                total += ((Number) montoObj).doubleValue();
            }
        }
        return total;
    }

    public double getSaldoPendiente() {
        return costoTotal - getTotalAbonado();
    }
}