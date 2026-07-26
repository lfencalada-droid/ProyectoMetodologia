package org.example.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class RegistroClientesView extends JDialog {

    private JTextField txtNombre;
    private JTextField txtCedula;
    private JTextField txtTelefono;
    private JTextField txtDireccion;

    private JButton btnGuardar;
    private JButton btnCancelar;

    private final Color colorFondo = Color.decode("#1E293B");
    private final Color colorCard = Color.decode("#0F172A");
    private final Color colorTeal = Color.decode("#0D9488");
    private final Color colorRojo = Color.decode("#EF4444");
    private final Color colorTexto = Color.decode("#F8FAFC");
    private final Color colorBorde = Color.decode("#334155");

    public RegistroClientesView(Frame parent) {
        super(parent, "Gestión de Cliente", true);
        setSize(480, 520);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JPanel panelHeader = new JPanel(new GridBagLayout());
        panelHeader.setBackground(colorCard);
        panelHeader.setPreferredSize(new Dimension(480, 70));
        panelHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, colorBorde));

        JLabel lblTitulo = new JLabel("Formulario de Cliente");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(colorTexto);
        panelHeader.add(lblTitulo);

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(colorFondo);
        panelForm.setBorder(new EmptyBorder(20, 30, 20, 30));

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
        agregarCampoFormulario(panelForm, gbc, 0, "Nombre Completo:", txtNombre);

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

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        panelBotones.setBackground(colorCard);
        panelBotones.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, colorBorde));

        btnGuardar = crearBoton("Guardar", colorTeal);
        btnCancelar = crearBoton("Cancelar", colorRojo);

        btnCancelar.addActionListener(e -> setVisible(false));

        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);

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
        label.setForeground(colorTexto);
        panel.add(label, gbc);

        gbc.gridy = (fila * 2) + 1;
        panel.add(textField, gbc);
    }

    private JTextField crearTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBackground(colorCard);
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        tf.setPreferredSize(new Dimension(380, 38));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(colorBorde, 1),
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
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 38));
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

    public void mostrarMensajeExito(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    public void mostrarMensajeError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void limpiarFormulario() {
        txtNombre.setText("");
        txtCedula.setText("");
        txtCedula.setEditable(true);
        txtTelefono.setText("");
        txtDireccion.setText("");
    }

    public void limpiarCampos() {
        limpiarFormulario();
    }

    public void cargarDatosEdicion(String cedula, String nombre, String telefono, String direccion) {
        txtCedula.setText(cedula);
        txtCedula.setEditable(false);
        txtNombre.setText(nombre);
        txtTelefono.setText(telefono);
        txtDireccion.setText(direccion);
    }

    public void registrarAccionGuardar(ActionListener listener) { btnGuardar.addActionListener(listener); }
    public void registrarAccionVerClientes(ActionListener listener) {}
    public void registrarAccionVerCalendario(ActionListener listener) {}
    public void registrarAccionVerLista(ActionListener listener) {}
    public void registrarAccionCalendario(ActionListener listener) {}
}