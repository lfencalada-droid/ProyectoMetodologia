package org.example.view;

import org.example.model.DetalleVenta;
import org.example.model.Producto;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class VentaView extends JFrame {

    private final Color colorHeaderBg = Color.decode("#0F172A");
    private final Color colorTeal = Color.decode("#0D9488");
    private final Color colorRojo = Color.decode("#EF4444");
    private final Color colorGrisBoton = Color.decode("#475569");
    private final Color colorFondo = Color.decode("#F1F5F9");
    private final Color colorPanelBg = Color.WHITE;

    private JLabel lblNumeroFactura;
    private JTextField txtBuscarProducto;
    private JTable tablaCatalogo;
    private DefaultTableModel modelCatalogo;
    private JSpinner spnCantidad;
    private JButton btnAgregar;
    private JButton btnVolver;

    private JTextField txtCliente;
    private JComboBox<String> cbxMetodoPago;
    private JTable tablaCarrito;
    private DefaultTableModel modelCarrito;
    private JButton btnQuitar;
    private JButton btnLimpiar;

    private JLabel lblSubtotalVal;
    private JLabel lblIvaVal;
    private JLabel lblTotalVal;
    private JButton btnFacturar;

    private List<Producto> listaProductosActuales;

    public VentaView() {
        this.listaProductosActuales = new ArrayList<>();

        setTitle("Punto de Venta & Facturación - Caja Registradora");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1240, 780);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panelSuperior = crearHeader();
        JPanel panelContenido = new JPanel(new GridLayout(1, 2, 15, 0));
        panelContenido.setBackground(colorFondo);
        panelContenido.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel panelIzquierdo = crearPanelCatalogo();
        JPanel panelDerecho = crearPanelCarrito();

        panelContenido.add(panelIzquierdo);
        panelContenido.add(panelDerecho);

        add(panelSuperior, BorderLayout.NORTH);
        add(panelContenido, BorderLayout.CENTER);
    }

    private JPanel crearHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(colorHeaderBg);
        p.setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel panelIzquierdoHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        panelIzquierdoHeader.setOpaque(false);

        JLabel lblTitulo = new JLabel("PUNTO DE VENTA Y FACTURACIÓN");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(Color.WHITE);

        btnVolver = new JButton("← Volver");
        btnVolver.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnVolver.setBackground(colorGrisBoton);
        btnVolver.setForeground(Color.WHITE);
        btnVolver.setOpaque(true);
        btnVolver.setContentAreaFilled(true);
        btnVolver.setBorderPainted(false);
        btnVolver.setFocusPainted(false);
        btnVolver.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVolver.setPreferredSize(new Dimension(90, 30));
        btnVolver.addActionListener(e -> dispose());

        panelIzquierdoHeader.add(btnVolver);
        panelIzquierdoHeader.add(lblTitulo);

        lblNumeroFactura = new JLabel("FACTURA N°: FAC-00000");
        lblNumeroFactura.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblNumeroFactura.setForeground(colorTeal);

        p.add(panelIzquierdoHeader, BorderLayout.WEST);
        p.add(lblNumeroFactura, BorderLayout.EAST);
        return p;
    }

    private JPanel crearPanelCatalogo() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(colorPanelBg);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.decode("#CBD5E1"), 1),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JPanel panelTop = new JPanel(new BorderLayout(10, 5));
        panelTop.setOpaque(false);

        JLabel lblSearch = new JLabel("Buscar producto por Nombre / Código:");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 12));

        txtBuscarProducto = new JTextField();
        txtBuscarProducto.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtBuscarProducto.setPreferredSize(new Dimension(200, 34));

        panelTop.add(lblSearch, BorderLayout.NORTH);
        panelTop.add(txtBuscarProducto, BorderLayout.CENTER);

        String[] cols = {"Código", "Producto", "Tipo", "Stock", "Precio"};
        modelCatalogo = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        tablaCatalogo = new JTable(modelCatalogo);
        tablaCatalogo.setRowHeight(28);
        tablaCatalogo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaCatalogo.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tablaCatalogo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tablaCatalogo.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tablaCatalogo.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        tablaCatalogo.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);

        JScrollPane scroll = new JScrollPane(tablaCatalogo);

        JPanel panelBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        panelBottom.setOpaque(false);

        JLabel lblCant = new JLabel("Cantidad:");
        lblCant.setFont(new Font("Segoe UI", Font.BOLD, 12));

        spnCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        spnCantidad.setPreferredSize(new Dimension(70, 34));
        spnCantidad.setFont(new Font("Segoe UI", Font.BOLD, 13));

        btnAgregar = new JButton("Agregar al Carrito");
        btnAgregar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAgregar.setBackground(colorTeal);
        btnAgregar.setForeground(Color.WHITE);
        btnAgregar.setOpaque(true);
        btnAgregar.setContentAreaFilled(true);
        btnAgregar.setBorderPainted(false);
        btnAgregar.setFocusPainted(false);
        btnAgregar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAgregar.setPreferredSize(new Dimension(160, 34));

        panelBottom.add(lblCant);
        panelBottom.add(spnCantidad);
        panelBottom.add(btnAgregar);

        p.add(panelTop, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        p.add(panelBottom, BorderLayout.SOUTH);

        return p;
    }

    private JPanel crearPanelCarrito() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(colorPanelBg);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.decode("#CBD5E1"), 1),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JPanel panelClienteInfo = new JPanel(new GridLayout(2, 2, 10, 8));
        panelClienteInfo.setOpaque(false);

        JLabel lblCliente = new JLabel("Cliente:");
        lblCliente.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txtCliente = new JTextField("Consumidor Final");
        txtCliente.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JLabel lblMetodo = new JLabel("Método de Pago:");
        lblMetodo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cbxMetodoPago = new JComboBox<>(new String[]{"Efectivo", "Transferencia", "Tarjeta de Crédito/Débito"});
        cbxMetodoPago.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        panelClienteInfo.add(lblCliente);
        panelClienteInfo.add(txtCliente);
        panelClienteInfo.add(lblMetodo);
        panelClienteInfo.add(cbxMetodoPago);

        String[] cols = {"Cant.", "Descripción", "P. Unit", "Subtotal"};
        modelCarrito = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        tablaCarrito = new JTable(modelCarrito);
        tablaCarrito.setRowHeight(28);
        tablaCarrito.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaCarrito.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tablaCarrito.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tablaCarrito.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tablaCarrito.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        tablaCarrito.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        JScrollPane scroll = new JScrollPane(tablaCarrito);

        JPanel panelControlesCarrito = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelControlesCarrito.setOpaque(false);

        btnQuitar = new JButton("Quitar Seleccionado");
        btnQuitar.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnQuitar.setBackground(colorRojo);
        btnQuitar.setForeground(Color.WHITE);
        btnQuitar.setOpaque(true);
        btnQuitar.setContentAreaFilled(true);
        btnQuitar.setBorderPainted(false);
        btnQuitar.setFocusPainted(false);
        btnQuitar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnQuitar.setPreferredSize(new Dimension(150, 28));

        btnLimpiar = new JButton("Vaciar Carrito");
        btnLimpiar.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnLimpiar.setBackground(colorGrisBoton);
        btnLimpiar.setForeground(Color.WHITE);
        btnLimpiar.setOpaque(true);
        btnLimpiar.setContentAreaFilled(true);
        btnLimpiar.setBorderPainted(false);
        btnLimpiar.setFocusPainted(false);
        btnLimpiar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLimpiar.setPreferredSize(new Dimension(120, 28));

        panelControlesCarrito.add(btnQuitar);
        panelControlesCarrito.add(btnLimpiar);

        JPanel panelInferior = new JPanel(new BorderLayout(0, 10));
        panelInferior.setOpaque(false);

        JPanel panelCardTotales = new JPanel(new BorderLayout(0, 8));
        panelCardTotales.setBackground(Color.decode("#F8FAFC"));
        panelCardTotales.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.decode("#E2E8F0"), 1),
                new EmptyBorder(12, 15, 12, 15)
        ));

        JPanel panelFilasSubtotal = new JPanel(new GridLayout(2, 2, 10, 6));
        panelFilasSubtotal.setOpaque(false);

        JLabel lblSubtotal = new JLabel("Subtotal:", SwingConstants.RIGHT);
        lblSubtotal.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtotal.setForeground(Color.decode("#475569"));
        lblSubtotalVal = new JLabel("$0,00", SwingConstants.RIGHT);
        lblSubtotalVal.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSubtotalVal.setForeground(Color.decode("#1E293B"));

        JLabel lblIva = new JLabel("IVA (15%):", SwingConstants.RIGHT);
        lblIva.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblIva.setForeground(Color.decode("#475569"));
        lblIvaVal = new JLabel("$0,00", SwingConstants.RIGHT);
        lblIvaVal.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblIvaVal.setForeground(Color.decode("#1E293B"));

        panelFilasSubtotal.add(lblSubtotal); panelFilasSubtotal.add(lblSubtotalVal);
        panelFilasSubtotal.add(lblIva); panelFilasSubtotal.add(lblIvaVal);

        JSeparator lineaDivisoria = new JSeparator();
        lineaDivisoria.setForeground(Color.decode("#CBD5E1"));

        JPanel panelFilaTotal = new JPanel(new GridLayout(1, 2, 10, 0));
        panelFilaTotal.setOpaque(false);

        JLabel lblTotal = new JLabel("TOTAL A PAGAR:", SwingConstants.RIGHT);
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTotal.setForeground(Color.decode("#0F172A"));

        lblTotalVal = new JLabel("$0,00", SwingConstants.RIGHT);
        lblTotalVal.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblTotalVal.setForeground(colorTeal);

        panelFilaTotal.add(lblTotal);
        panelFilaTotal.add(lblTotalVal);

        JPanel panelInnerTotales = new JPanel();
        panelInnerTotales.setLayout(new BoxLayout(panelInnerTotales, BoxLayout.Y_AXIS));
        panelInnerTotales.setOpaque(false);

        panelInnerTotales.add(panelFilasSubtotal);
        panelInnerTotales.add(Box.createVerticalStrut(8));
        panelInnerTotales.add(lineaDivisoria);
        panelInnerTotales.add(Box.createVerticalStrut(8));
        panelInnerTotales.add(panelFilaTotal);

        panelCardTotales.add(panelInnerTotales, BorderLayout.CENTER);

        btnFacturar = new JButton("PROCESAR VENTA Y GENERAR COMPROBANTE");
        btnFacturar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnFacturar.setBackground(colorTeal);
        btnFacturar.setForeground(Color.WHITE);
        btnFacturar.setOpaque(true);
        btnFacturar.setContentAreaFilled(true);
        btnFacturar.setBorderPainted(false);
        btnFacturar.setFocusPainted(false);
        btnFacturar.setPreferredSize(new Dimension(0, 45));
        btnFacturar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        panelInferior.add(panelControlesCarrito, BorderLayout.NORTH);
        panelInferior.add(panelCardTotales, BorderLayout.CENTER);
        panelInferior.add(btnFacturar, BorderLayout.SOUTH);

        p.add(panelClienteInfo, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        p.add(panelInferior, BorderLayout.SOUTH);

        return p;
    }

    public void escucharBusquedaProducto(DocumentListener l) {
        txtBuscarProducto.getDocument().addDocumentListener(l);
    }

    public void escucharBotonAgregar(ActionListener l) { btnAgregar.addActionListener(l); }
    public void escucharBotonQuitar(ActionListener l) { btnQuitar.addActionListener(l); }
    public void escucharBotonLimpiar(ActionListener l) { btnLimpiar.addActionListener(l); }
    public void escucharBotonFacturar(ActionListener l) { btnFacturar.addActionListener(l); }

    public void cargarTablaCatalogo(List<Producto> productos) {
        this.listaProductosActuales = productos;
        modelCatalogo.setRowCount(0);
        for (Producto p : productos) {
            modelCatalogo.addRow(new Object[]{
                    p.getCodigo(),
                    p.getNombre(),
                    p.getTipo(),
                    p.getStock(),
                    "$" + String.format("%.2f", p.getPrecioUnitario()).replace(".", ",")
            });
        }
    }

    public void cargarTablaCarrito(List<DetalleVenta> detalles) {
        modelCarrito.setRowCount(0);
        for (DetalleVenta d : detalles) {
            modelCarrito.addRow(new Object[]{
                    d.getCantidad(),
                    d.getNombreProducto(),
                    "$" + String.format("%.2f", d.getPrecioUnitario()).replace(".", ","),
                    "$" + String.format("%.2f", d.getSubtotal()).replace(".", ",")
            });
        }
    }

    public String getTextoBusqueda() { return txtBuscarProducto.getText().trim(); }
    public void setNumeroFactura(String numero) { lblNumeroFactura.setText("FACTURA N°: " + numero); }

    public Producto getProductoSeleccionadoCatalogo() {
        int fila = tablaCatalogo.getSelectedRow();
        if (fila >= 0 && fila < listaProductosActuales.size()) {
            return listaProductosActuales.get(fila);
        }
        return null;
    }

    public int getCantidadIngresada() { return (int) spnCantidad.getValue(); }
    public int getFilaSeleccionadaCarrito() { return tablaCarrito.getSelectedRow(); }

    public void actualizarTotales(double subtotal, double iva, double total) {
        lblSubtotalVal.setText("$" + String.format("%.2f", subtotal).replace(".", ","));
        lblIvaVal.setText("$" + String.format("%.2f", iva).replace(".", ","));
        lblTotalVal.setText("$" + String.format("%.2f", total).replace(".", ","));
    }

    public String getNombreClienteIngresado() { return txtCliente.getText(); }
    public String getMetodoPagoSeleccionado() { return (String) cbxMetodoPago.getSelectedItem(); }

    public void limpiarCamposCliente() {
        txtCliente.setText("Consumidor Final");
        cbxMetodoPago.setSelectedIndex(0);
        spnCantidad.setValue(1);
    }
}