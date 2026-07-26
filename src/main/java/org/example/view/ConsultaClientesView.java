package org.example.view;

import org.example.model.Cliente;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.util.List;

public class ConsultaClientesView extends JPanel {

    private JTable tablaClientes;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar;
    private JButton btnEditar;
    private JButton btnEliminar;
    private JButton btnRegresar;

    private final Color colorFondo = Color.decode("#F8FAFC");
    private final Color colorCard = Color.decode("#FFFFFF");
    private final Color colorTeal = Color.decode("#0D9488");
    private final Color colorRojo = Color.decode("#EF4444");
    private final Color colorAzul = Color.decode("#2563EB");
    private final Color colorTexto = Color.decode("#0F172A");
    private final Color colorTextoGris = Color.decode("#475569");
    private final Color colorBorde = Color.decode("#CBD5E1");
    private final Color colorHeaderTabla = Color.decode("#153462");

    public ConsultaClientesView() {
        setLayout(new BorderLayout(20, 20));
        setBackground(colorFondo);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel panelTop = new JPanel(new BorderLayout(15, 15));
        panelTop.setOpaque(false);

        JLabel lblTitulo = new JLabel("Directorio de Clientes Registrados");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(colorTexto);

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelBusqueda.setOpaque(false);

        JLabel lblBuscar = new JLabel("Buscar:");
        lblBuscar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblBuscar.setForeground(colorTextoGris);

        txtBuscar = new JTextField();
        txtBuscar.setPreferredSize(new Dimension(300, 40));
        txtBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtBuscar.setBackground(colorCard);
        txtBuscar.setForeground(colorTexto);
        txtBuscar.setCaretColor(colorTexto);
        txtBuscar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(colorBorde, 1),
                new EmptyBorder(5, 12, 5, 12)
        ));

        panelBusqueda.add(lblBuscar);
        panelBusqueda.add(txtBuscar);

        panelTop.add(lblTitulo, BorderLayout.WEST);
        panelTop.add(panelBusqueda, BorderLayout.EAST);

        String[] columnas = {"Avatar", "Nombre Completo", "Cédula", "Teléfono Móvil", "Dirección"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaClientes = new JTable(modeloTabla);
        tablaClientes.setRowHeight(52);
        tablaClientes.setBackground(colorCard);
        tablaClientes.setForeground(colorTexto);
        tablaClientes.setSelectionBackground(Color.decode("#E2E8F0"));
        tablaClientes.setSelectionForeground(colorTexto);
        tablaClientes.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        tablaClientes.setGridColor(Color.decode("#E2E8F0"));
        tablaClientes.setShowHorizontalLines(true);
        tablaClientes.setShowVerticalLines(false);

        JTableHeader header = tablaClientes.getTableHeader();
        header.setPreferredSize(new Dimension(0, 48));
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = new JLabel(value != null ? value.toString() : "", SwingConstants.CENTER);
                lbl.setOpaque(true);
                lbl.setBackground(colorHeaderTabla);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, Color.decode("#0F2545")));
                return lbl;
            }
        });

        tablaClientes.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = new JLabel(value != null ? value.toString() : "", SwingConstants.CENTER);
                label.setOpaque(true);
                label.setFont(new Font("Segoe UI", Font.BOLD, 18));
                label.setForeground(Color.WHITE);
                label.setBackground(colorTeal);
                return label;
            }
        });

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(colorCard);
                    c.setForeground(colorTexto);
                } else {
                    c.setBackground(Color.decode("#E2E8F0"));
                    c.setForeground(colorTexto);
                }
                setHorizontalAlignment(JLabel.CENTER);
                return c;
            }
        };

        for (int i = 1; i < tablaClientes.getColumnCount(); i++) {
            tablaClientes.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        tablaClientes.getColumnModel().getColumn(0).setPreferredWidth(70);

        JScrollPane scrollTabla = new JScrollPane(tablaClientes);
        scrollTabla.getViewport().setBackground(colorCard);
        scrollTabla.setBorder(BorderFactory.createLineBorder(colorBorde, 1));

        JPanel panelBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        panelBottom.setOpaque(false);

        btnEditar = crearBoton("Editar Cliente", colorTeal);
        btnEliminar = crearBoton("Eliminar Cliente", colorRojo);
        btnRegresar = crearBoton("Nuevo Cliente", colorAzul);

        panelBottom.add(btnEditar);
        panelBottom.add(btnEliminar);
        panelBottom.add(btnRegresar);

        add(panelTop, BorderLayout.NORTH);
        add(scrollTabla, BorderLayout.CENTER);
        add(panelBottom, BorderLayout.SOUTH);
    }

    private JButton crearBoton(String texto, Color bg) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(bg.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(bg.brighter());
                } else {
                    g2.setColor(bg);
                }
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(180, 42));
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
                modeloTabla.getValueAt(fila, 2),
                modeloTabla.getValueAt(fila, 1),
                modeloTabla.getValueAt(fila, 3),
                modeloTabla.getValueAt(fila, 4)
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