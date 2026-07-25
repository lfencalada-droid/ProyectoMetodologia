package org.example.controller;

import org.example.dao.ProductoDAO;
import org.example.dao.VentaDAO;
import org.example.model.Cliente;
import org.example.model.DetalleVenta;
import org.example.model.Producto;
import org.example.model.Venta;
import org.example.view.PrevisualizacionComprobanteDialog;
import org.example.view.VentaView;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class VentaController {

    private final VentaDAO ventaDAO;
    private final ProductoDAO productoDAO;
    private VentaView vistaVenta;
    private final List<DetalleVenta> carrito;

    public VentaController(VentaDAO ventaDAO, ProductoDAO productoDAO) {
        this.ventaDAO = ventaDAO;
        this.productoDAO = productoDAO;
        this.carrito = new ArrayList<>();
    }

    public void setVistaVenta(VentaView vistaVenta) {
        this.vistaVenta = vistaVenta;
        initListeners();
        cargarCatalogoProductos();
        actualizarNumeroFactura();
    }

    private void initListeners() {
        if (vistaVenta == null) return;

        vistaVenta.escucharBusquedaProducto(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { filtrarCatalogo(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { filtrarCatalogo(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrarCatalogo(); }
        });

        vistaVenta.escucharBotonAgregar(e -> agregarProductoSeleccionado());
        vistaVenta.escucharBotonQuitar(e -> quitarProductoSeleccionado());
        vistaVenta.escucharBotonLimpiar(e -> limpiarCarrito());
        vistaVenta.escucharBotonFacturar(e -> procesarVenta());
    }

    public void cargarCatalogoProductos() {
        if (vistaVenta == null) return;
        List<Producto> lista = productoDAO.obtenerTodos();
        vistaVenta.cargarTablaCatalogo(lista);
    }

    private void filtrarCatalogo() {
        if (vistaVenta == null) return;
        String texto = vistaVenta.getTextoBusqueda();
        List<Producto> lista = productoDAO.buscarPorFiltros(texto, "Todas");
        vistaVenta.cargarTablaCatalogo(lista);
    }

    private void actualizarNumeroFactura() {
        if (vistaVenta == null) return;
        String num = ventaDAO.generarSiguienteNumeroFactura();
        vistaVenta.setNumeroFactura(num);
    }

    private void agregarProductoSeleccionado() {
        Producto p = vistaVenta.getProductoSeleccionadoCatalogo();
        if (p == null) {
            JOptionPane.showMessageDialog(vistaVenta, "Por favor seleccione un producto del catálogo.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int cantidad = vistaVenta.getCantidadIngresada();
        if (cantidad <= 0) {
            JOptionPane.showMessageDialog(vistaVenta, "La cantidad debe ser mayor a 0.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int cantidadYaEnCarrito = 0;
        for (DetalleVenta d : carrito) {
            if (d.getCodigoProducto().equalsIgnoreCase(p.getCodigo())) {
                cantidadYaEnCarrito += d.getCantidad();
            }
        }

        if ((cantidad + cantidadYaEnCarrito) > p.getStock()) {
            JOptionPane.showMessageDialog(
                    vistaVenta,
                    "Stock insuficiente. Disponible: " + p.getStock() + " (En carrito: " + cantidadYaEnCarrito + ")",
                    "Stock Insuficiente",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        boolean existe = false;
        for (DetalleVenta d : carrito) {
            if (d.getCodigoProducto().equalsIgnoreCase(p.getCodigo())) {
                d.setCantidad(d.getCantidad() + cantidad);
                existe = true;
                break;
            }
        }

        if (!existe) {
            carrito.add(new DetalleVenta(p.getCodigo(), p.getNombre(), cantidad, p.getPrecioUnitario()));
        }

        actualizarTablaCarritoYTotales();
    }

    private void quitarProductoSeleccionado() {
        int fila = vistaVenta.getFilaSeleccionadaCarrito();
        if (fila < 0 || fila >= carrito.size()) {
            JOptionPane.showMessageDialog(vistaVenta, "Seleccione un elemento del carrito para quitar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        carrito.remove(fila);
        actualizarTablaCarritoYTotales();
    }

    private void limpiarCarrito() {
        carrito.clear();
        actualizarTablaCarritoYTotales();
    }

    private void actualizarTablaCarritoYTotales() {
        if (vistaVenta == null) return;

        vistaVenta.cargarTablaCarrito(carrito);

        double subtotal = 0.0;
        for (DetalleVenta d : carrito) {
            subtotal += d.getSubtotal();
        }

        double iva = subtotal * 0.15;
        double total = subtotal + iva;

        vistaVenta.actualizarTotales(subtotal, iva, total);
    }

    private void procesarVenta() {
        if (carrito.isEmpty()) {
            JOptionPane.showMessageDialog(vistaVenta, "El carrito de compra está vacío.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String nombreCliente = vistaVenta.getNombreClienteIngresado().trim();
        if (nombreCliente.isEmpty()) {
            nombreCliente = "Consumidor Final";
        }

        Cliente cliente = new Cliente();
        cliente.setNombre(nombreCliente);

        double subtotal = 0.0;
        for (DetalleVenta d : carrito) {
            subtotal += d.getSubtotal();
        }
        double iva = subtotal * 0.15;
        double total = subtotal + iva;

        Venta venta = new Venta();
        venta.setNumeroFactura(ventaDAO.generarSiguienteNumeroFactura());
        venta.setFecha(new Date());
        venta.setCliente(cliente);
        venta.setDetalles(new ArrayList<>(carrito));
        venta.setSubtotal(subtotal);
        venta.setIva(iva);
        venta.setTotal(total);
        venta.setMetodoPago(vistaVenta.getMetodoPagoSeleccionado());

        for (DetalleVenta d : carrito) {
            boolean descontado = productoDAO.descontarStock(d.getCodigoProducto(), d.getCantidad());
            if (!descontado) {
                JOptionPane.showMessageDialog(
                        vistaVenta,
                        "Error al descontar stock para el producto: " + d.getNombreProducto() + "\nNo se procesó la venta.",
                        "Error de Stock",
                        JOptionPane.ERROR_MESSAGE
                );
                cargarCatalogoProductos();
                return;
            }
        }

        if (ventaDAO.guardarVenta(venta)) {
            PrevisualizacionComprobanteDialog modalComprobante = new PrevisualizacionComprobanteDialog(
                    Window.getWindows()[0],
                    venta
            );
            modalComprobante.setVisible(true);

            limpiarCarrito();
            cargarCatalogoProductos();
            actualizarNumeroFactura();
            vistaVenta.limpiarCamposCliente();
        } else {
            JOptionPane.showMessageDialog(vistaVenta, "Error al guardar la venta en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}