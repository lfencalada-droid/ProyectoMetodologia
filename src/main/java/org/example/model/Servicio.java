package org.example.model;

public class Servicio {
    private String id;
    private String cedulaCliente;
    private String tipoServicio;
    private double costo;
    private String fecha;
    private String hora;

    public Servicio(String cedulaCliente, String tipoServicio, double costo, String fecha, String hora) {
        this.cedulaCliente = cedulaCliente;
        this.tipoServicio = tipoServicio;
        this.costo = costo;
        this.fecha = fecha;
        this.hora = hora;
    }

    public Servicio(String id, String cedulaCliente, String tipoServicio, double costo, String fecha, String hora) {
        this.id = id;
        this.cedulaCliente = cedulaCliente;
        this.tipoServicio = tipoServicio;
        this.costo = costo;
        this.fecha = fecha;
        this.hora = hora;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCedulaCliente() { return cedulaCliente; }
    public String getTipoServicio() { return tipoServicio; }
    public double getCosto() { return costo; }
    public String getFecha() { return fecha; }
    public String getHora() { return hora; }
}