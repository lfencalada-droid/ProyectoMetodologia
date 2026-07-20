package org.example.controller;

import org.example.model.Cliente;
import org.example.view.RegistroClientesView;

import java.util.HashMap;
import java.util.Map;

public class ClienteController {
    private final RegistroClientesView vista;
    private final Map<String, Cliente> repositorioClientes;

    public ClienteController(RegistroClientesView vista) {
        this.vista = vista;
        this.repositorioClientes = new HashMap<>();
        this.vista.registrarAccionGuardar(e -> procesarRegistro());
    }

    private void procesarRegistro() {
        String nombre = vista.getNombre().trim();
        String cedula = vista.getCedula().trim();
        String telefono = vista.getTelefono().trim();
        String direccion = vista.getDireccion().trim();

        if (nombre.isEmpty() || !nombre.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$")) {
            vista.mostrarMensajeError("El nombre no es válido. Use solo letras.");
            return;
        }
        if (!cedula.matches("^\\d{10}$")) {
            vista.mostrarMensajeError("La cédula debe contener exactamente 10 números.");
            return;
        }
        if (!telefono.matches("^\\d{9,10}$")) {
            vista.mostrarMensajeError("El teléfono debe contener entre 9 y 10 dígitos numéricos.");
            return;
        }
        if (direccion.isEmpty()) {
            vista.mostrarMensajeError("La dirección no puede quedar vacía.");
            return;
        }

        if (repositorioClientes.containsKey(cedula)) {
            vista.mostrarMensajeError("Error: La cédula '" + cedula + "' ya se encuentra registrada.");
            return;
        }

        Cliente nuevoCliente = new Cliente(nombre, cedula, telefono, direccion);
        repositorioClientes.put(cedula, nuevoCliente);

        vista.mostrarMensajeExito("Cliente registrado exitosamente.");
        vista.limpiarFormulario();
    }
}