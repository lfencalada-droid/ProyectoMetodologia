package org.example.controller;

import org.example.dao.ProductoDAO;
import org.example.model.Producto;
import org.example.view.InventarioView;
import org.example.view.RegistroProductoView;

import java.util.List;

public class ProductoController {
    private final ProductoDAO productoDAO;
    private InventarioView vistaInventario;

    public ProductoController(ProductoDAO productoDAO) {
        this.productoDAO = productoDAO;
    }

    public void setVistaInventario(InventarioView vistaInventario) {
        this.vistaInventario = vistaInventario;
        initListeners();
    }

    private void initListeners() {
        if (vistaInventario == null) return;
        vistaInventario.registrarAccionNuevo(e -> abrirFormularioRegistro());
        cargarProductosEnTabla();
    }

    public void cargarProductosEnTabla() {
        if (vistaInventario == null) return;
        List<Producto> productos = productoDAO.obtenerTodos();
        vistaInventario.actualizarTabla(productos);
    }

    public void abrirFormularioRegistro() {
        RegistroProductoView vistaRegistro = new RegistroProductoView(vistaInventario);

        vistaRegistro.registrarAccionGuardar(e -> {
            String nombre = vistaRegistro.getNombre();
            String marca = vistaRegistro.getMarca();
            String tipo = vistaRegistro.getTipo();
            String precioStr = vistaRegistro.getPrecioTexto();
            String stockStr = vistaRegistro.getStockTexto();

            if (nombre.isEmpty() || marca.isEmpty() || precioStr.isEmpty() || stockStr.isEmpty()) {
                vistaRegistro.mostrarError("Todos los campos son obligatorios.");
                return;
            }

            double precio;
            try {
                precio = Double.parseDouble(precioStr);
                if (precio <= 0) {
                    vistaRegistro.mostrarError("El precio debe ser mayor a 0.");
                    return;
                }
            } catch (NumberFormatException ex) {
                vistaRegistro.mostrarError("El precio debe ser un número válido.");
                return;
            }

            int stock;
            try {
                stock = Integer.parseInt(stockStr);
                if (stock < 0) {
                    vistaRegistro.mostrarError("El stock no puede ser un número negativo.");
                    return;
                }
            } catch (NumberFormatException ex) {
                vistaRegistro.mostrarError("El stock debe ser un número entero válido.");
                return;
            }

            Producto nuevo = new Producto(nombre, marca, tipo, precio, stock);
            if (productoDAO.guardarProducto(nuevo)) {
                vistaRegistro.mostrarExito("Producto registrado exitosamente.");
                vistaRegistro.dispose();
                cargarProductosEnTabla();
            } else {
                vistaRegistro.mostrarError("Ocurrió un error al guardar en la base de datos.");
            }
        });

        vistaRegistro.registrarAccionCancelar(e -> vistaRegistro.dispose());
        vistaRegistro.setVisible(true);
    }
}