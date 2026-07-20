package org.example.model;

public class Cita {
    private final String cedulaCliente;
    private final String fecha;
    private final String hora;

    public Cita(String cedulaCliente, String fecha, String hora) {
        this.cedulaCliente = cedulaCliente;
        this.fecha = fecha;
        this.hora = hora;
    }

    public String getCedulaCliente() { return cedulaCliente; }
    public String getFecha() { return fecha; }
    public String getHora() { return hora; }
}