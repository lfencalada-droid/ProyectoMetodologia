package org.example.view;

import org.example.model.Producto;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

public class InventarioView extends JFrame {

    private JTable tablaProductos;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar;
    private JComboBox<String> cmbCategorias;
    private JLabel lblTotalProdVal;
    private JLabel lblStockNormalVal;
    private JLabel lblStockBajoVal;
    private JButton btnNuevoProducto;

    private final Color colorHeaderBg = Color.decode("#0F172A");
    private final Color colorAzulOscuro = Color.decode("#153462");
    private final Color colorTeal = Color.decode("#0D9488");
    private final Color colorRojoAlerta = Color.decode("#DC2626");
    private final Color colorRojoFondoCell = Color.decode("#FEE2E2");
    private final Color colorRojoTextoCell = Color.decode("#991B1B");

    public InventarioView() {
        setTitle("Consulta e Inventario de Productos - Control de Stock");
        setSize(1100, 680);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(colorHeaderBg);
        panelHeader.setBorder(new EmptyBorder(18, 25, 18, 25));

        JLabel lblTitulo = new JLabel("Consulta General de Inventario");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSubtitulo = new JLabel("Visualización de stock disponible");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitulo.setForeground(Color.decode("#94A3B8"));

        JPanel panelTitulos = new JPanel(new GridLayout(2, 1));
        panelTitulos.setOpaque(false);
        panelTitulos.add(lblTitulo);
        panelTitulos.add(lblSubtitulo);

        btnNuevoProducto = new JButton("Nuevo Producto");
        btnNuevoProducto.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnNuevoProducto.setBackground(colorTeal);
        btnNuevoProducto.setForeground(Color.WHITE);
        btnNuevoProducto.setFocusPainted(false);
        btnNuevoProducto.setOpaque(true);
        btnNuevoProducto.setBorderPainted(false);
        btnNuevoProducto.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnNuevoProducto.setPreferredSize(new Dimension(170, 42));

        panelHeader.add(panelTitulos, BorderLayout.WEST);
        panelHeader.add(btnNuevoProducto, BorderLayout.EAST);

        JPanel panelPrincipal = new JPanel(new BorderLayout(15, 15));
        panelPrincipal.setBorder(new EmptyBorder(18, 20, 18, 20));
        panelPrincipal.setBackground(Color.WHITE);

        JPanel panelKPIs = new JPanel(new GridLayout(1, 3, 15, 0));
        panelKPIs.setBackground(Color.WHITE);

        lblTotalProdVal = new JLabel("0", SwingConstants.CENTER);
        lblStockNormalVal = new JLabel("0", SwingConstants.CENTER);
        lblStockBajoVal = new JLabel("0", SwingConstants.CENTER);

        panelKPIs.add(crearTarjetaKPI("Total Productos", lblTotalProdVal, colorAzulOscuro));
        panelKPIs.add(crearTarjetaKPI("Stock Normal (> 5)", lblStockNormalVal, colorTeal));
        panelKPIs.add(crearTarjetaKPI("Alerta Stock Bajo (≤ 5)", lblStockBajoVal, colorRojoAlerta));

        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panelFiltros.setBackground(Color.decode("#F8FAFC"));
        panelFiltros.setBorder(new LineBorder(Color.decode("#E2E8F0"), 1, true));

        JLabel lblBuscar = new JLabel("Buscar (Nombre / Marca / Código):");
        lblBuscar.setFont(new Font("Segoe UI", Font.BOLD, 13));

        txtBuscar = new JTextField(22);
        txtBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel lblCategoria = new JLabel("Categoría:");
        lblCategoria.setFont(new Font("Segoe UI", Font.BOLD, 13));

        cmbCategorias = new JComboBox<>(new String[]{
                "Todas", "Medicina Natural", "Suplementos", "Catálogo / Revista", "Cuidado Personal", "Otro"
        });
        cmbCategorias.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbCategorias.setPreferredSize(new Dimension(170, 30));

        panelFiltros.add(lblBuscar);
        panelFiltros.add(txtBuscar);
        panelFiltros.add(Box.createHorizontalStrut(15));
        panelFiltros.add(lblCategoria);
        panelFiltros.add(cmbCategorias);

        String[] columnas = {"Código", "Nombre del Producto", "Categoría", "Marca", "Stock Dispon.", "Precio Unit.", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaProductos = new JTable(modeloTabla);
        tablaProductos.setRowHeight(35);
        tablaProductos.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaProductos.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tablaProductos.getTableHeader().setBackground(Color.decode("#F1F5F9"));
        tablaProductos.getTableHeader().setForeground(colorAzulOscuro);
        tablaProductos.setGridColor(Color.decode("#E2E8F0"));

        tablaProductos.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                ((JLabel) c).setHorizontalAlignment(col == 1 || col == 3 ? SwingConstants.LEFT : SwingConstants.CENTER);

                int modelRow = table.convertRowIndexToModel(row);
                Object stockVal = table.getModel().getValueAt(modelRow, 4);

                int stock = 0;
                if (stockVal != null) {
                    try {
                        stock = Integer.parseInt(stockVal.toString());
                    } catch (NumberFormatException ignored) {}
                }

                if (stock <= 5) {
                    if (isSelected) {
                        c.setBackground(colorRojoAlerta);
                        c.setForeground(Color.WHITE);
                    } else {
                        c.setBackground(colorRojoFondoCell);
                        c.setForeground(colorRojoTextoCell);
                    }
                    c.setFont(new Font("Segoe UI", Font.BOLD, 13));
                } else {
                    if (isSelected) {
                        c.setBackground(table.getSelectionBackground());
                        c.setForeground(table.getSelectionForeground());
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(tablaProductos);
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel panelNorte = new JPanel(new BorderLayout(0, 10));
        panelNorte.setBackground(Color.WHITE);
        panelNorte.add(panelKPIs, BorderLayout.NORTH);
        panelNorte.add(panelFiltros, BorderLayout.SOUTH);

        panelPrincipal.add(panelNorte, BorderLayout.NORTH);
        panelPrincipal.add(scroll, BorderLayout.CENTER);

        add(panelHeader, BorderLayout.NORTH);
        add(panelPrincipal, BorderLayout.CENTER);
    }

    private JPanel crearTarjetaKPI(String titulo, JLabel lblValor, Color colorAcento) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.decode("#E2E8F0"), 1, true),
                new EmptyBorder(10, 10, 10, 10)
        ));
        card.setBackground(Color.WHITE);

        JLabel lblTit = new JLabel(titulo, SwingConstants.CENTER);
        lblTit.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTit.setForeground(Color.GRAY);

        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblValor.setForeground(colorAcento);

        card.add(lblTit);
        card.add(lblValor);
        return card;
    }

    public void cargarTabla(List<Producto> productos) {
        modeloTabla.setRowCount(0);
        int total = productos.size();
        int normal = 0;
        int bajo = 0;

        for (Producto p : productos) {
            if (p.getStock() <= 5) {
                bajo++;
            } else {
                normal++;
            }

            String cod = (p.getCodigo() != null && !p.getCodigo().trim().isEmpty()) ? p.getCodigo() : "PROD-00001";
            String est = (p.getEstado() != null && !p.getEstado().trim().isEmpty()) ? p.getEstado() : "Activo";
            double precio = Math.max(0.0, p.getPrecioUnitario());

            modeloTabla.addRow(new Object[]{
                    cod,
                    p.getNombre(),
                    p.getTipo(),
                    p.getMarca(),
                    p.getStock(),
                    "$" + String.format("%.2f", precio).replace(".", ","),
                    est
            });
        }

        lblTotalProdVal.setText(String.valueOf(total));
        lblStockNormalVal.setText(String.valueOf(normal));
        lblStockBajoVal.setText(String.valueOf(bajo));
    }

    public String getTextoBusqueda() { return txtBuscar.getText().trim(); }
    public String getCategoriaSeleccionada() { return (String) cmbCategorias.getSelectedItem(); }

    public void escucharBusqueda(DocumentListener listener) { txtBuscar.getDocument().addDocumentListener(listener); }
    public void escucharCategoria(ActionListener listener) { cmbCategorias.addActionListener(listener); }
    public void escucharBotonNuevo(ActionListener listener) { btnNuevoProducto.addActionListener(listener); }
}