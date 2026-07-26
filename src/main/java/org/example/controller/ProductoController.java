package org.example.controller;

import org.example.dao.ProductoDAO;
import org.example.model.Producto;
import org.example.view.InventarioView;
import org.example.view.RegistroProductoView;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.Window;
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
        cargarProductos();
    }

    private void initListeners() {
        if (vistaInventario == null) return;

        vistaInventario.escucharBusqueda(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { aplicarFiltros(); }
            @Override public void removeUpdate(DocumentEvent e) { aplicarFiltros(); }
            @Override public void changedUpdate(DocumentEvent e) { aplicarFiltros(); }
        });

        vistaInventario.escucharCategoria(e -> aplicarFiltros());

        vistaInventario.getBtnNuevoProducto().addActionListener(e -> abrirFormularioRegistro());
    }

    private void abrirFormularioRegistro() {
        Window ventanaPadre = SwingUtilities.getWindowAncestor(vistaInventario);
        RegistroProductoView vistaRegistro = new RegistroProductoView(
                ventanaPadre,
                productoDAO,
                this::cargarProductos
        );
        vistaRegistro.setVisible(true);
    }

    public void cargarProductos() {
        if (vistaInventario == null) return;
        List<Producto> productos = productoDAO.obtenerTodos();
        vistaInventario.cargarTabla(productos);
    }

    public void aplicarFiltros() {
        if (vistaInventario == null) return;
        String busqueda = vistaInventario.getTextoBusqueda();
        String categoria = vistaInventario.getCategoriaSeleccionada();

        List<Producto> productosFiltrados = productoDAO.buscarPorFiltros(busqueda, categoria);
        vistaInventario.cargarTabla(productosFiltrados);
    }

    public boolean descontarStockAutomatico(String codigoProducto, int cantidad) {
        if (cantidad <= 0) return false;
        boolean exito = productoDAO.descontarStock(codigoProducto, cantidad);
        if (exito) {
            cargarProductos();
        }
        return exito;
    }
}