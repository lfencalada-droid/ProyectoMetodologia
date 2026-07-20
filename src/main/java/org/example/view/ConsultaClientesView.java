package org.example.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.KeyListener;

public class ConsultaClientesView extends JFrame {
    private JTextField txtBuscar;
    private JTable tablaClientes;
    private DefaultTableModel modeloTabla;
    private JButton btnRegresar;
    private JButton btnEditar;
    private JButton btnEliminar; // NUEVO: Botón para la HU-04

    private final Color colorFondo = new Color(33, 37, 43);
    private final Color colorContenedor = new Color(40, 44, 52);
    private final Color colorTextoPrincipal = new Color(245, 246, 248);
    private final Color colorTextoMutado = new Color(171, 178, 191);
    private final Color colorAcento = new Color(79, 110, 242);
    private final Color colorBorde = new Color(62, 68, 81);
    private final Color colorEliminar = new Color(185, 43, 39); // NUEVO: Color rojo para eliminación

    public ConsultaClientesView() {
        initUI();
    }

    private void initUI() {
        setTitle("Core System - Consulta de Clientes");
        setSize(750, 550); // Se amplió ligeramente el ancho para dar espacio al nuevo botón
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBackground(colorFondo);
        panelPrincipal.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel panelHeader = new JPanel(new GridLayout(2, 1, 0, 5));
        panelHeader.setBackground(colorFondo);
        panelHeader.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel lblTitulo = new JLabel("Búsqueda de Clientes", SwingConstants.LEFT);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(colorTextoPrincipal);

        JLabel lblSubtitulo = new JLabel("Filtre en tiempo real por nombre o cédula de identidad.", SwingConstants.LEFT);
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitulo.setForeground(colorTextoMutado);

        panelHeader.add(lblTitulo);
        panelHeader.add(lblSubtitulo);
        panelPrincipal.add(panelHeader, BorderLayout.NORTH);

        JPanel panelCentral = new JPanel(new BorderLayout(0, 15));
        panelCentral.setBackground(colorFondo);

        txtBuscar = new JTextField();
        txtBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtBuscar.setForeground(Color.WHITE);
        txtBuscar.setBackground(colorContenedor);
        txtBuscar.setCaretColor(Color.WHITE);
        txtBuscar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(colorBorde, 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JPanel panelBusqueda = new JPanel(new BorderLayout(10, 0));
        panelBusqueda.setBackground(colorFondo);
        JLabel lblBuscar = new JLabel("Buscar: ");
        lblBuscar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblBuscar.setForeground(colorTextoPrincipal);
        panelBusqueda.add(lblBuscar, BorderLayout.WEST);
        panelBusqueda.add(txtBuscar, BorderLayout.CENTER);

        panelCentral.add(panelBusqueda, BorderLayout.NORTH);

        String[] columnas = {"Cédula", "Nombre Completo", "Teléfono", "Dirección"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaClientes = new JTable(modeloTabla);
        tablaClientes.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tablaClientes.setRowHeight(30);
        tablaClientes.setBackground(colorContenedor);
        tablaClientes.setForeground(colorTextoPrincipal);
        tablaClientes.setGridColor(colorBorde);
        tablaClientes.setSelectionBackground(colorAcento);
        tablaClientes.setSelectionForeground(Color.WHITE);

        JTableHeader header = tablaClientes.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(colorBorde);
        header.setForeground(colorTextoPrincipal);
        header.setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(tablaClientes);
        scrollPane.setBorder(BorderFactory.createLineBorder(colorBorde));
        scrollPane.getViewport().setBackground(colorFondo);

        panelCentral.add(scrollPane, BorderLayout.CENTER);
        panelPrincipal.add(panelCentral, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        panelInferior.setBackground(colorFondo);
        panelInferior.setBorder(new EmptyBorder(15, 0, 0, 0));

        btnEditar = new JButton("Editar Cliente");
        btnEditar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnEditar.setForeground(Color.WHITE);
        btnEditar.setBackground(colorAcento);
        btnEditar.setFocusPainted(false);
        btnEditar.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        btnEditar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // NUEVO: Botón Eliminar Cliente de la HU-04
        btnEliminar = new JButton("Eliminar Cliente");
        btnEliminar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnEliminar.setForeground(Color.WHITE);
        btnEliminar.setBackground(colorEliminar);
        btnEliminar.setFocusPainted(false);
        btnEliminar.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        btnEliminar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnRegresar = new JButton("Regresar al Registro");
        btnRegresar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnRegresar.setForeground(colorTextoPrincipal);
        btnRegresar.setBackground(colorContenedor);
        btnRegresar.setFocusPainted(false);
        btnRegresar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(colorBorde, 1),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        btnRegresar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        panelInferior.add(btnEditar);
        panelInferior.add(btnEliminar); // Agregado al flujo visual
        panelInferior.add(btnRegresar);
        panelPrincipal.add(panelInferior, BorderLayout.SOUTH);

        add(panelPrincipal);
    }

    public String getTextoBusqueda() { return txtBuscar.getText().trim(); }

    public void actualizarTabla(Object[][] datos) {
        modeloTabla.setRowCount(0);
        for (Object[] fila : datos) {
            modeloTabla.addRow(fila);
        }
    }

    public void escucharBusqueda(KeyListener listener) { txtBuscar.addKeyListener(listener); }
    public void escucharBotonRegresar(ActionListener listener) { btnRegresar.addActionListener(listener); }
    public void escucharBotonEditar(ActionListener listener) { btnEditar.addActionListener(listener); }
    public void escucharBotonEliminar(ActionListener listener) { btnEliminar.addActionListener(listener); } // NUEVO

    // NUEVO: Ventana de confirmación (Pop-up) exigida por el criterio de aceptación 1
    public boolean mostrarConfirmacion(String mensaje, String titulo) {
        int respuesta = JOptionPane.showConfirmDialog(
                this,
                mensaje,
                titulo,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        return respuesta == JOptionPane.YES_OPTION;
    }

    public void mostrarMensajeAviso(String mensaje) { JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE); }
    public void mostrarMensajeExito(String mensaje) { JOptionPane.showMessageDialog(this, mensaje, "Éxito", JOptionPane.INFORMATION_MESSAGE); } // NUEVO
    public void mostrarMensajeError(String mensaje) { JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE); } // NUEVO

    public JTable getTablaClientes() { return tablaClientes; }

    public Object[] getDatosFilaSeleccionada() {
        int fila = tablaClientes.getSelectedRow();
        if (fila != -1) {
            return new Object[] {
                    modeloTabla.getValueAt(fila, 0),
                    modeloTabla.getValueAt(fila, 1),
                    modeloTabla.getValueAt(fila, 2),
                    modeloTabla.getValueAt(fila, 3)
            };
        }
        return null;
    }
}