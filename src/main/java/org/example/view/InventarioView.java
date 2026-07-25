package org.example.view;

import org.example.model.Producto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

public class InventarioView extends JFrame {
    private JTable tablaProductos;
    private DefaultTableModel modeloTabla;
    private JButton btnNuevoProducto;

    public InventarioView() {
        setTitle("Gestión de Inventario y Productos");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panelSuperior.setBackground(new Color(30, 41, 59));

        JLabel lblTitulo = new JLabel("CATÁLOGO DE PRODUCTOS E INVENTARIO");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setForeground(Color.WHITE);

        btnNuevoProducto = new JButton("+ Registrar Nuevo Producto");
        btnNuevoProducto.setFont(new Font("Arial", Font.BOLD, 12));
        btnNuevoProducto.setBackground(new Color(34, 197, 94));
        btnNuevoProducto.setForeground(Color.WHITE);

        panelSuperior.add(lblTitulo, BorderLayout.WEST);
        panelSuperior.add(btnNuevoProducto, BorderLayout.EAST);

        String[] columnas = {"Código", "Nombre", "Marca", "Tipo / Categoría", "Precio ($)", "Stock"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaProductos = new JTable(modeloTabla);
        tablaProductos.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(tablaProductos);

        add(panelSuperior, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void actualizarTabla(List<Producto> productos) {
        modeloTabla.setRowCount(0);
        for (Producto p : productos) {
            String codigoElegante = "PROD-000";
            if (p.getId() != null && p.getId().length() >= 5) {
                codigoElegante = "PROD-" + p.getId().substring(p.getId().length() - 5).toUpperCase();
            }

            modeloTabla.addRow(new Object[]{
                    codigoElegante,
                    p.getNombre(),
                    p.getMarca(),
                    p.getTipo(),
                    String.format("$%.2f", p.getPrecio()),
                    p.getStock()
            });
        }
    }

    public void registrarAccionNuevo(ActionListener l) {
        btnNuevoProducto.addActionListener(l);
    }
}