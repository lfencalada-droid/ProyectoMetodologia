package org.example.view;

import org.example.dao.ProductoDAO;
import org.example.model.Producto;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RegistroProductoView extends JDialog {

    private JTextField txtNombre;
    private JComboBox<String> cmbTipo;
    private JTextField txtMarca;
    private JSpinner spnStock;
    private JTextField txtPrecio;
    private JButton btnGuardar;
    private JButton btnCancelar;

    private final Color colorHeaderBg = Color.decode("#0F172A");
    private final Color colorTeal = Color.decode("#0D9488");
    private final Color colorGrisBoton = Color.decode("#E2E8F0");

    public RegistroProductoView(Frame padre, ProductoDAO productoDAO, Runnable callbackActualizar) {
        super(padre, "Registro de Nuevo Producto", true);
        setSize(500, 530);
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout());

        // Header
        JPanel panelHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        panelHeader.setBackground(colorHeaderBg);

        JLabel lblTitulo = new JLabel("Registrar Nuevo Producto");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitulo.setForeground(Color.WHITE);
        panelHeader.add(lblTitulo);

        // Formulario
        JPanel panelForm = new JPanel(new GridLayout(5, 2, 12, 18));
        panelForm.setBorder(new EmptyBorder(25, 30, 25, 30));
        panelForm.setBackground(Color.WHITE);

        JLabel lblNombre = new JLabel("Nombre del Producto:");
        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txtNombre = new JTextField();
        txtNombre.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JLabel lblTipo = new JLabel("Categoría / Tipo:");
        lblTipo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cmbTipo = new JComboBox<>(new String[]{
                "Medicina Natural", "Suplementos", "Catálogo / Revista", "Cuidado Personal", "Otro"
        });
        cmbTipo.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JLabel lblMarca = new JLabel("Marca / Proveedor:");
        lblMarca.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txtMarca = new JTextField();
        txtMarca.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JLabel lblStock = new JLabel("Stock Inicial:");
        lblStock.setFont(new Font("Segoe UI", Font.BOLD, 12));
        spnStock = new JSpinner(new SpinnerNumberModel(1, 0, 99999, 1));
        spnStock.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JLabel lblPrecio = new JLabel("Precio Unitario ($):");
        lblPrecio.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txtPrecio = new JTextField();
        txtPrecio.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        panelForm.add(lblNombre);
        panelForm.add(txtNombre);
        panelForm.add(lblTipo);
        panelForm.add(cmbTipo);
        panelForm.add(lblMarca);
        panelForm.add(txtMarca);
        panelForm.add(lblStock);
        panelForm.add(spnStock);
        panelForm.add(lblPrecio);
        panelForm.add(txtPrecio);

        // Botones inferiores
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        panelBotones.setBackground(Color.decode("#F8FAFC"));

        btnCancelar = new JButton("Cancelar");
        btnCancelar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCancelar.setBackground(colorGrisBoton);
        btnCancelar.setForeground(Color.decode("#334155"));
        btnCancelar.setFocusPainted(false);
        btnCancelar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancelar.addActionListener(e -> dispose());

        btnGuardar = new JButton("Guardar Producto");
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnGuardar.setBackground(colorTeal);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);
        btnGuardar.setOpaque(true);
        btnGuardar.setBorderPainted(false);
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnGuardar.addActionListener(e -> ejecutarValidacionesYGuardar(productoDAO, callbackActualizar));

        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);

        add(panelHeader, BorderLayout.NORTH);
        add(panelForm, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private void ejecutarValidacionesYGuardar(ProductoDAO productoDAO, Runnable callbackActualizar) {
        String nombre = txtNombre.getText().trim();
        String tipo = (String) cmbTipo.getSelectedItem();
        String marca = txtMarca.getText().trim();
        int stock = (int) spnStock.getValue();
        String precioText = txtPrecio.getText().trim().replace(",", ".");

        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor ingrese el nombre del producto.", "Campo Requerido", JOptionPane.WARNING_MESSAGE);
            txtNombre.requestFocus();
            return;
        }
        if (!nombre.matches("^[a-zA-Z0-9áéíóúÁÉÍÓÚñÑ\\s\\-\\.\\,\\/]+$")) {
            JOptionPane.showMessageDialog(this, "El nombre solo debe contener letras, números y espacios.", "Formato Inválido", JOptionPane.WARNING_MESSAGE);
            txtNombre.requestFocus();
            return;
        }

        if (marca.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor ingrese la marca o proveedor.", "Campo Requerido", JOptionPane.WARNING_MESSAGE);
            txtMarca.requestFocus();
            return;
        }
        if (!marca.matches("^[a-zA-Z0-9áéíóúÁÉÍÓÚñÑ\\s\\-\\.]+$")) {
            JOptionPane.showMessageDialog(this, "La marca solo debe contener letras, números y espacios.", "Formato Inválido", JOptionPane.WARNING_MESSAGE);
            txtMarca.requestFocus();
            return;
        }

        if (stock < 0) {
            JOptionPane.showMessageDialog(this, "El stock inicial no puede ser menor a cero.", "Stock Inválido", JOptionPane.WARNING_MESSAGE);
            spnStock.requestFocus();
            return;
        }

        if (precioText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor ingrese el precio unitario del producto.", "Campo Requerido", JOptionPane.WARNING_MESSAGE);
            txtPrecio.requestFocus();
            return;
        }

        double precio;
        try {
            precio = Double.parseDouble(precioText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El precio debe ser un número válido (ejemplo: 12.50).", "Precio Inválido", JOptionPane.ERROR_MESSAGE);
            txtPrecio.requestFocus();
            return;
        }

        if (precio <= 0) {
            JOptionPane.showMessageDialog(this, "El precio unitario debe ser mayor a cero ($0.00).", "Precio Inválido", JOptionPane.WARNING_MESSAGE);
            txtPrecio.requestFocus();
            return;
        }

        Producto nuevoProd = new Producto(null, null, nombre, tipo, marca, stock, precio, "Activo");

        if (productoDAO.guardarProducto(nuevoProd)) {
            JOptionPane.showMessageDialog(this, "¡Producto registrado con éxito!\nCódigo asignado: " + nuevoProd.getCodigo(), "Éxito", JOptionPane.INFORMATION_MESSAGE);
            if (callbackActualizar != null) callbackActualizar.run();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Ocurrió un error al guardar en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}