package org.example.view;

import org.example.model.Producto;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

public class InventarioView extends JPanel {

    private JTextField txtBuscar;
    private JComboBox<String> cbCategoria;
    private JTable tablaProductos;
    private DefaultTableModel modeloTabla;
    private JButton btnNuevoProducto;

    private JLabel lblTotalProductosVal;
    private JLabel lblStockBajoVal;
    private JLabel lblValorTotalVal;

    private final Color colorHeaderTabla = Color.decode("#0F172A");
    private final Color colorTeal = Color.decode("#0D9488");
    private final Color colorFondo = Color.decode("#F8FAFC");
    private final Color colorCardBg = Color.WHITE;

    public InventarioView() {
        setLayout(new BorderLayout(15, 15));
        setBackground(colorFondo);
        setBorder(new EmptyBorder(20, 25, 20, 25));

        JPanel panelSuperior = new JPanel(new BorderLayout(15, 15));
        panelSuperior.setOpaque(false);

        JPanel panelTarjetas = new JPanel(new GridLayout(1, 3, 15, 0));
        panelTarjetas.setOpaque(false);

        lblTotalProductosVal = new JLabel("0", SwingConstants.CENTER);
        lblStockBajoVal = new JLabel("0", SwingConstants.CENTER);
        lblValorTotalVal = new JLabel("$0.00", SwingConstants.CENTER);

        panelTarjetas.add(crearTarjetaMetrica("Total Productos", lblTotalProductosVal, colorTeal));
        panelTarjetas.add(crearTarjetaMetrica("Stock Bajo / Agotado", lblStockBajoVal, Color.decode("#EF4444")));
        panelTarjetas.add(crearTarjetaMetrica("Valor Inv. Estimado", lblValorTotalVal, Color.decode("#3B82F6")));

        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panelFiltros.setBackground(Color.WHITE);
        panelFiltros.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#E2E8F0"), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        JLabel lblBuscar = new JLabel("Buscar:");
        lblBuscar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtBuscar = new JTextField(18);
        txtBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel lblCategoria = new JLabel("Categoría:");
        lblCategoria.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cbCategoria = new JComboBox<>(new String[]{"Todas", "Catálogo / Revista", "Medicina Natural", "Otro"});
        cbCategoria.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        btnNuevoProducto = new JButton("+ Registrar Producto");
        btnNuevoProducto.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnNuevoProducto.setBackground(colorHeaderTabla);
        btnNuevoProducto.setForeground(Color.WHITE);
        btnNuevoProducto.setOpaque(true);
        btnNuevoProducto.setContentAreaFilled(true);
        btnNuevoProducto.setBorderPainted(false);
        btnNuevoProducto.setFocusPainted(false);
        btnNuevoProducto.setCursor(new Cursor(Cursor.HAND_CURSOR));

        panelFiltros.add(lblBuscar);
        panelFiltros.add(txtBuscar);
        panelFiltros.add(Box.createHorizontalStrut(15));
        panelFiltros.add(lblCategoria);
        panelFiltros.add(cbCategoria);
        panelFiltros.add(Box.createHorizontalStrut(20));
        panelFiltros.add(btnNuevoProducto);

        panelSuperior.add(panelTarjetas, BorderLayout.NORTH);
        panelSuperior.add(panelFiltros, BorderLayout.SOUTH);

        String[] columnas = {"Código", "Nombre del Producto", "Categoría", "Marca", "Stock", "Precio Unit.", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaProductos = new JTable(modeloTabla);
        tablaProductos.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaProductos.setRowHeight(32);
        tablaProductos.setGridColor(Color.decode("#E2E8F0"));
        tablaProductos.setSelectionBackground(Color.decode("#E2E8F0"));
        tablaProductos.setSelectionForeground(Color.BLACK);

        JTableHeader header = tablaProductos.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(colorHeaderTabla);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);

        for (int i = 0; i < tablaProductos.getColumnCount(); i++) {
            if (i != 1) {
                tablaProductos.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }

        JScrollPane scrollTabla = new JScrollPane(tablaProductos);
        scrollTabla.setBorder(BorderFactory.createLineBorder(Color.decode("#CBD5E1"), 1));
        scrollTabla.getViewport().setBackground(Color.WHITE);

        add(panelSuperior, BorderLayout.NORTH);
        add(scrollTabla, BorderLayout.CENTER);
    }

    private JPanel crearTarjetaMetrica(String titulo, JLabel lblValor, Color colorBorde) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(colorCardBg);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, colorBorde),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.decode("#E2E8F0"), 1),
                        BorderFactory.createEmptyBorder(12, 15, 12, 15)
                )
        ));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitulo.setForeground(Color.decode("#64748B"));

        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblValor.setForeground(Color.decode("#0F172A"));

        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        return card;
    }

    public void cargarTabla(List<Producto> productos) {
        modeloTabla.setRowCount(0);
        int totalProductos = 0;
        int stockBajoCount = 0;
        double valorTotalInv = 0.0;

        if (productos != null) {
            for (Producto p : productos) {
                double precio = p.getPrecioUnitario();
                String precioFormateado = String.format("$%.2f", precio);

                Object[] fila = new Object[]{
                        p.getCodigo(),
                        p.getNombre(),
                        p.getTipo(),
                        p.getMarca(),
                        p.getStock(),
                        precioFormateado,
                        p.getEstado()
                };
                modeloTabla.addRow(fila);

                totalProductos++;
                if (p.getStock() <= 2) {
                    stockBajoCount++;
                }
                valorTotalInv += (precio * p.getStock());
            }
        }

        lblTotalProductosVal.setText(String.valueOf(totalProductos));
        lblStockBajoVal.setText(String.valueOf(stockBajoCount));
        lblValorTotalVal.setText(String.format("$%.2f", valorTotalInv));
    }

    public JButton getBtnNuevoProducto() {
        return btnNuevoProducto;
    }

    public String getTextoBusqueda() {
        return txtBuscar.getText().trim();
    }

    public String getCategoriaSeleccionada() {
        return cbCategoria.getSelectedItem().toString();
    }

    public void escucharBusqueda(DocumentListener listener) {
        txtBuscar.getDocument().addDocumentListener(listener);
    }

    public void escucharCategoria(ActionListener listener) {
        cbCategoria.addActionListener(listener);
    }
}