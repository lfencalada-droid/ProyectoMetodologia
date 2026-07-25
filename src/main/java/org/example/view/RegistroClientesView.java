package org.example.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class RegistroClientesView extends JFrame {

    private JTextField txtNombre;
    private JTextField txtCedula;
    private JTextField txtTelefono;
    private JTextField txtDireccion;

    private JButton btnGuardar;
    private JButton btnVerLista;
    private JButton btnCalendario;

    private final Color colorAzulOscuro = Color.decode("#153462");
    private final Color colorTeal = Color.decode("#4FA095");
    private final Color colorFondo = Color.decode("#F8FAFC");

    public RegistroClientesView() {
        setTitle("Registro de Clientes");
        setSize(500, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panelHeader = new JPanel();
        panelHeader.setBackground(colorAzulOscuro);
        panelHeader.setPreferredSize(new Dimension(500, 70));
        panelHeader.setLayout(new GridBagLayout());

        JLabel lblTitulo = new JLabel("Registro de Cliente");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(Color.WHITE);
        panelHeader.add(lblTitulo);

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(colorFondo);
        panelForm.setBorder(new EmptyBorder(25, 35, 25, 35));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);

        txtNombre = crearTextField();
        txtNombre.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isLetter(c) && !Character.isWhitespace(c) && c != KeyEvent.VK_BACK_SPACE) {
                    e.consume();
                }
            }
        });
        agregarCampoFormulario(panelForm, gbc, 0, "Nombre:", txtNombre);

        txtCedula = crearTextField();
        txtCedula.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) || txtCedula.getText().length() >= 10) {
                    e.consume();
                }
            }
        });
        agregarCampoFormulario(panelForm, gbc, 1, "Cédula:", txtCedula);

        txtTelefono = crearTextField();
        txtTelefono.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) || txtTelefono.getText().length() >= 10) {
                    e.consume();
                }
            }
        });
        agregarCampoFormulario(panelForm, gbc, 2, "Teléfono:", txtTelefono);

        txtDireccion = crearTextField();
        agregarCampoFormulario(panelForm, gbc, 3, "Dirección:", txtDireccion);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 15));
        panelBotones.setBackground(colorFondo);

        btnGuardar = crearBoton("Guardar Cliente", colorTeal);
        btnVerLista = crearBoton("Ver Lista", colorAzulOscuro);
        btnCalendario = crearBoton("Calendario", colorAzulOscuro);

        panelBotones.add(btnGuardar);
        panelBotones.add(btnVerLista);
        panelBotones.add(btnCalendario);

        add(panelHeader, BorderLayout.NORTH);
        add(panelForm, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private void agregarCampoFormulario(JPanel panel, GridBagConstraints gbc, int fila, String labelText, JTextField textField) {
        gbc.gridx = 0;
        gbc.gridy = fila * 2;
        gbc.weightx = 1.0;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(colorAzulOscuro);
        panel.add(label, gbc);

        gbc.gridy = (fila * 2) + 1;
        panel.add(textField, gbc);
    }

    private JTextField crearTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setPreferredSize(new Dimension(380, 38));
        tf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.decode("#CBD5E1"), 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return tf;
    }

    private JButton crearBoton(String texto, Color bg) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 40));
        return btn;
    }

    public String getNombre() { return txtNombre.getText().trim(); }
    public String getCedula() { return txtCedula.getText().trim(); }
    public String getTelefono() { return txtTelefono.getText().trim(); }
    public String getDireccion() { return txtDireccion.getText().trim(); }

    public JTextField getTxtNombre() { return txtNombre; }
    public JTextField getTxtCedula() { return txtCedula; }
    public JTextField getTxtTelefono() { return txtTelefono; }
    public JTextField getTxtDireccion() { return txtDireccion; }

    public JButton getBtnGuardar() { return btnGuardar; }
    public JButton getBtnVerLista() { return btnVerLista; }
    public JButton getBtnCalendario() { return btnCalendario; }

    public void mostrarMensajeExito(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    public void mostrarMensajeError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void limpiarFormulario() {
        txtNombre.setText("");
        txtCedula.setText("");
        txtTelefono.setText("");
        txtDireccion.setText("");
    }

    public void limpiarCampos() {
        limpiarFormulario();
    }

    public void cargarDatosEdicion(String cedula, String nombre, String telefono, String direccion) {
        txtCedula.setText(cedula);
        txtNombre.setText(nombre);
        txtTelefono.setText(telefono);
        txtDireccion.setText(direccion);
    }

    public void registrarAccionGuardar(ActionListener listener) { btnGuardar.addActionListener(listener); }
    public void registrarAccionVerClientes(ActionListener listener) { btnVerLista.addActionListener(listener); }
    public void registrarAccionVerCalendario(ActionListener listener) { btnCalendario.addActionListener(listener); }
    public void registrarAccionVerLista(ActionListener listener) { btnVerLista.addActionListener(listener); }
    public void registrarAccionCalendario(ActionListener listener) { btnCalendario.addActionListener(listener); }
}