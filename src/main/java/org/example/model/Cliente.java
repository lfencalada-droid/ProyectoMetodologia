package org.example.model;

public class Cliente {
    private final String nombre;
    private final String cedula;
    private final String telefono;
    private final String direccion;
    private String estado = "Active";

    public Cliente(String nombre, String cedula, String telefono, String direccion) {
        this.nombre = nombre;
        this.cedula = cedula;
        this.telefono = telefono;
        this.direccion = direccion;
    }

    public String getNombre() { return nombre; }
    public String getCedula() { return cedula; }
    public String getTelefono() { return telefono; }
    public String getDireccion() { return direccion; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}