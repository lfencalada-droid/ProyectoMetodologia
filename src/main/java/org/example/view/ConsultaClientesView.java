package org.example.view;

import org.example.model.Cliente;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.util.List;

public class ConsultaClientesView extends JFrame {

    private JTable tablaClientes;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar;
    private JButton btnEditar;
    private JButton btnEliminar;
    private JButton btnRegresar;

    private final Color colorPrimario = Color.decode("#153462");
    private final Color colorTeal = Color.decode("#4FA095");
    private final Color colorRojo = Color.decode("#EF4444");
    private final Color colorFondo = Color.decode("#F8FAFC");

    public ConsultaClientesView() {
        setTitle("Directorio de Clientes");
        setSize(980, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panelPrincipal = new JPanel(new BorderLayout(15, 15));
        panelPrincipal.setBackground(colorFondo);
        panelPrincipal.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel panelTop = new JPanel(new BorderLayout(10, 10));
        panelTop.setBackground(colorFondo);

        JLabel lblTitulo = new JLabel("Lista de Clientes Registrados");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(colorPrimario);

        txtBuscar = new JTextField();
        txtBuscar.setPreferredSize(new Dimension(280, 35));
        txtBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtBuscar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#CBD5E1")),
                new EmptyBorder(5, 10, 5, 10)
        ));

        panelTop.add(lblTitulo, BorderLayout.WEST);
        panelTop.add(txtBuscar, BorderLayout.EAST);

        String[] columnas = {"Avatar", "Nombre", "Cédula", "Teléfono Móvil", "Dirección"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaClientes = new JTable(modeloTabla);
        tablaClientes.setRowHeight(48);
        tablaClientes.getTableHeader().setPreferredSize(new Dimension(0, 42));
        tablaClientes.getTableHeader().setBackground(colorPrimario);
        tablaClientes.getTableHeader().setForeground(Color.WHITE);
        tablaClientes.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tablaClientes.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaClientes.setGridColor(Color.decode("#F1F5F9"));

        tablaClientes.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = new JLabel(value != null ? value.toString() : "", SwingConstants.CENTER);
                label.setOpaque(true);
                label.setFont(new Font("Segoe UI", Font.BOLD, 16));
                label.setForeground(Color.WHITE);
                label.setBackground(colorTeal);
                return label;
            }
        });

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 1; i < tablaClientes.getColumnCount(); i++) {
            tablaClientes.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        tablaClientes.getColumnModel().getColumn(0).setPreferredWidth(60);

        JScrollPane scrollTabla = new JScrollPane(tablaClientes);
        scrollTabla.getViewport().setBackground(Color.WHITE);
        scrollTabla.setBorder(BorderFactory.createLineBorder(Color.decode("#E2E8F0")));

        JPanel panelBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelBottom.setBackground(colorFondo);

        btnEditar = crearBoton("Editar Cliente", colorTeal);
        btnEliminar = crearBoton("Eliminar Cliente", colorRojo);
        btnRegresar = crearBoton("Regresar al Registro", colorPrimario);

        panelBottom.add(btnEditar);
        panelBottom.add(btnEliminar);
        panelBottom.add(btnRegresar);

        panelPrincipal.add(panelTop, BorderLayout.NORTH);
        panelPrincipal.add(scrollTabla, BorderLayout.CENTER);
        panelPrincipal.add(panelBottom, BorderLayout.SOUTH);

        add(panelPrincipal);
    }

    private JButton crearBoton(String texto, Color bg) {
        JButton btn = new JButton(texto);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(170, 36));
        return btn;
    }

    private String capitalizar(String texto) {
        if (texto == null || texto.trim().isEmpty()) return "";
        texto = texto.trim();
        return texto.substring(0, 1).toUpperCase() + texto.substring(1);
    }

    public void cargarClientes(List<Cliente> clientes) {
        modeloTabla.setRowCount(0);
        for (Cliente c : clientes) {
            String nombre = capitalizar(c.getNombre());
            String direccion = capitalizar(c.getDireccion());
            String inicial = !nombre.isEmpty() ? nombre.substring(0, 1).toUpperCase() : "?";

            modeloTabla.addRow(new Object[]{
                    inicial,
                    nombre,
                    c.getCedula(),
                    c.getTelefono(),
                    direccion
            });
        }
    }

    public void actualizarTabla(Object[][] datos) {
        modeloTabla.setRowCount(0);
        if (datos == null) return;

        for (Object[] fila : datos) {
            if (fila.length == 4) {
                String cedula = fila[0] != null ? fila[0].toString() : "";
                String nombre = capitalizar(fila[1] != null ? fila[1].toString() : "");
                String telefono = fila[2] != null ? fila[2].toString() : "";
                String direccion = capitalizar(fila[3] != null ? fila[3].toString() : "");
                String inicial = !nombre.isEmpty() ? nombre.substring(0, 1).toUpperCase() : "?";

                modeloTabla.addRow(new Object[]{
                        inicial,
                        nombre,
                        cedula,
                        telefono,
                        direccion
                });
            } else if (fila.length >= 5) {
                modeloTabla.addRow(fila);
            }
        }
    }

    public void escucharBusqueda(KeyAdapter listener) {
        txtBuscar.addKeyListener(listener);
    }

    public void escucharBotonRegresar(ActionListener listener) {
        btnRegresar.addActionListener(listener);
    }

    public void escucharBotonEditar(ActionListener listener) {
        btnEditar.addActionListener(listener);
    }

    public void escucharBotonEliminar(ActionListener listener) {
        btnEliminar.addActionListener(listener);
    }

    public Object[] getDatosFilaSeleccionada() {
        int fila = tablaClientes.getSelectedRow();
        if (fila == -1) return null;

        return new Object[]{
                modeloTabla.getValueAt(fila, 2), // Cédula
                modeloTabla.getValueAt(fila, 1), // Nombre
                modeloTabla.getValueAt(fila, 3), // Teléfono
                modeloTabla.getValueAt(fila, 4)  // Dirección
        };
    }

    public void mostrarMensajeExito(String msj) {
        JOptionPane.showMessageDialog(this, msj, "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    public void mostrarMensajeError(String msj) {
        JOptionPane.showMessageDialog(this, msj, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void mostrarMensajeAviso(String msj) {
        JOptionPane.showMessageDialog(this, msj, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    public boolean mostrarConfirmacion(String msj, String titulo) {
        int result = JOptionPane.showConfirmDialog(
                this,
                msj,
                titulo,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        return result == JOptionPane.YES_OPTION;
    }

    public String getTextoBusqueda() {
        return txtBuscar.getText().trim();
    }
}