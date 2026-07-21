package org.example.model;

public class Cita {
    private String id;
    private String cedulaCliente;
    private String fecha;
    private String hora;
    private int numPersonas;
    private String estado;

    public Cita(String cedulaCliente, String fecha, String hora, int numPersonas) {
        this.cedulaCliente = cedulaCliente;
        this.fecha = fecha;
        this.hora = hora;
        this.numPersonas = numPersonas;
        this.estado = "AGENDADA";
    }

    public Cita(String id, String cedulaCliente, String fecha, String hora, int numPersonas, String estado) {
        this.id = id;
        this.cedulaCliente = cedulaCliente;
        this.fecha = fecha;
        this.hora = hora;
        this.numPersonas = numPersonas;
        this.estado = estado;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCedulaCliente() { return cedulaCliente; }
    public String getFecha() { return fecha; }
    public String getHora() { return hora; }
    public int getNumPersonas() { return numPersonas; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}