package org.example.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class RegistroProductoView extends JDialog {
    private JTextField txtNombre;
    private JTextField txtMarca;
    private JComboBox<String> cbTipo;
    private JTextField txtPrecio;
    private JTextField txtStock;
    private JButton btnGuardar;
    private JButton btnCancelar;

    public RegistroProductoView(Frame parent) {
        super(parent, "Registrar Nuevo Producto", true);
        setSize(480, 400);
        setLocationRelativeTo(parent);
        setResizable(false);
        setLayout(new BorderLayout());

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panelFormulario.setBackground(new Color(245, 247, 250));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitulo = new JLabel("REGISTRO DE PRODUCTO", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitulo.setForeground(new Color(30, 41, 59));

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panelFormulario.add(lblTitulo, gbc);

        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 1;
        panelFormulario.add(new JLabel("Nombre:"), gbc);
        txtNombre = new JTextField(15);
        gbc.gridx = 1; gbc.gridy = 1;
        panelFormulario.add(txtNombre, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panelFormulario.add(new JLabel("Marca:"), gbc);
        txtMarca = new JTextField(15);
        gbc.gridx = 1; gbc.gridy = 2;
        panelFormulario.add(txtMarca, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panelFormulario.add(new JLabel("Tipo / Categoría:"), gbc);
        String[] tipos = {
                "Medicina Natural",
                "Suplementos",
                "Catálogo / Revista",
                "Insumos Médicos",
                "Otro"
        };
        cbTipo = new JComboBox<>(tipos);
        gbc.gridx = 1; gbc.gridy = 3;
        panelFormulario.add(cbTipo, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        panelFormulario.add(new JLabel("Precio ($):"), gbc);
        txtPrecio = new JTextField(15);
        gbc.gridx = 1; gbc.gridy = 4;
        panelFormulario.add(txtPrecio, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        panelFormulario.add(new JLabel("Stock Inicial:"), gbc);
        txtStock = new JTextField(15);
        gbc.gridx = 1; gbc.gridy = 5;
        panelFormulario.add(txtStock, gbc);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnGuardar = new JButton("Guardar Producto");
        btnGuardar.setBackground(new Color(37, 99, 235));
        btnGuardar.setForeground(Color.WHITE);

        btnCancelar = new JButton("Cancelar");

        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);

        add(panelFormulario, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);
    }

    public String getNombre() { return txtNombre.getText().trim(); }
    public String getMarca() { return txtMarca.getText().trim(); }
    public String getTipo() { return (String) cbTipo.getSelectedItem(); }
    public String getPrecioTexto() { return txtPrecio.getText().trim(); }
    public String getStockTexto() { return txtStock.getText().trim(); }

    public void registrarAccionGuardar(ActionListener l) { btnGuardar.addActionListener(l); }
    public void registrarAccionCancelar(ActionListener l) { btnCancelar.addActionListener(l); }

    public void mostrarError(String msj) {
        JOptionPane.showMessageDialog(this, msj, "Error de Validación", JOptionPane.ERROR_MESSAGE);
    }

    public void mostrarExito(String msj) {
        JOptionPane.showMessageDialog(this, msj, "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }
}