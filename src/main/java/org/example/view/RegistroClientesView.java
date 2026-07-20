package org.example.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.event.ActionListener;

public class RegistroClientesView extends JFrame {
    private JTextField txtNombre;
    private JTextField txtCedula;
    private JTextField txtTelefono;
    private JTextField txtDireccion;
    private JButton btnGuardar;

    private final Color colorFondo = new Color(33, 37, 43);         // Fondo gris azulado suave
    private final Color colorContenedor = new Color(40, 44, 52);    // Campos de texto integrados
    private final Color colorTextoPrincipal = new Color(245, 246, 248);
    private final Color colorTextoMutado = new Color(171, 178, 191);
    private final Color colorAcento = new Color(79, 110, 242);       // Azul eléctrico sofisticado
    private final Color colorBorde = new Color(62, 68, 81);

    public RegistroClientesView() {
        initUI();
    }

    private void initUI() {
        setTitle("Core System - Registro de Clientes");
        setSize(480, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBackground(colorFondo);
        panelPrincipal.setBorder(new EmptyBorder(35, 40, 35, 40));

        JPanel panelHeader = new JPanel(new GridLayout(2, 1, 0, 5));
        panelHeader.setBackground(colorFondo);
        panelHeader.setBorder(new EmptyBorder(0, 0, 25, 0));

        JLabel lblTitulo = new JLabel("Registro de Clientes", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26)); // Letras más grandes
        lblTitulo.setForeground(colorTextoPrincipal);

        JLabel lblSubtitulo = new JLabel("Ingrese las credenciales del nuevo usuario", SwingConstants.CENTER);
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13)); // Letras más grandes
        lblSubtitulo.setForeground(colorTextoMutado);

        panelHeader.add(lblTitulo);
        panelHeader.add(lblSubtitulo);
        panelPrincipal.add(panelHeader, BorderLayout.NORTH);

        JPanel panelFormulario = new JPanel(new GridLayout(8, 1, 0, 4));
        panelFormulario.setBackground(colorFondo);

        txtNombre = crearCampoTexto();
        txtCedula = crearCampoTexto();
        txtTelefono = crearCampoTexto();
        txtDireccion = crearCampoTexto();

        configurarFiltroSoloLetras(txtNombre);
        configurarFiltroSoloNumeros(txtCedula, 10);
        configurarFiltroSoloNumeros(txtTelefono, 10);

        panelFormulario.add(crearEtiqueta("Nombre Completo"));
        panelFormulario.add(txtNombre);
        panelFormulario.add(crearEtiqueta("Cédula de Identidad")); // Limpiado sin el "(10 dígitos)"
        panelFormulario.add(txtCedula);
        panelFormulario.add(crearEtiqueta("Teléfono de Contacto"));
        panelFormulario.add(txtTelefono);
        panelFormulario.add(crearEtiqueta("Dirección Domiciliaria"));
        panelFormulario.add(txtDireccion);

        panelPrincipal.add(panelFormulario, BorderLayout.CENTER);

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelAcciones.setBackground(colorFondo);
        panelAcciones.setBorder(new EmptyBorder(30, 0, 0, 0));

        btnGuardar = new JButton("Guardar Cliente");
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 15)); // Botón más grande
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setBackground(colorAcento);
        btnGuardar.setFocusPainted(false);
        btnGuardar.setBorder(BorderFactory.createEmptyBorder(12, 45, 12, 45));
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        panelAcciones.add(btnGuardar);
        panelPrincipal.add(panelAcciones, BorderLayout.SOUTH);

        add(panelPrincipal);
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13)); // Etiquetas más grandes y legibles
        label.setForeground(colorTextoPrincipal);
        label.setBorder(new EmptyBorder(5, 0, 0, 0));
        return label;
    }

    private JTextField crearCampoTexto() {
        JTextField campo = new JTextField();
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 15)); // Texto de entrada más grande
        campo.setForeground(Color.WHITE);
        campo.setBackground(colorContenedor);
        campo.setCaretColor(Color.WHITE);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(colorBorde, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        return campo;
    }

    private void configurarFiltroSoloLetras(JTextField campo) {
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string != null && string.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$")) {
                    super.insertString(fb, offset, string, attr);
                }
            }
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (text != null && text.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$")) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }
        });
    }

    private void configurarFiltroSoloNumeros(JTextField campo, int maxCaracteres) {
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string != null && string.matches("^\\d+$") && (fb.getDocument().getLength() + string.length() <= maxCaracteres)) {
                    super.insertString(fb, offset, string, attr);
                }
            }
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (text != null && text.matches("^\\d+$") && (fb.getDocument().getLength() - length + text.length() <= maxCaracteres)) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }
        });
    }

    public String getNombre() { return txtNombre.getText(); }
    public String getCedula() { return txtCedula.getText().trim(); }
    public String getTelefono() { return txtTelefono.getText().trim(); }
    public String getDireccion() { return txtDireccion.getText(); }

    public void registrarAccionGuardar(ActionListener listener) { btnGuardar.addActionListener(listener); }
    public void mostrarMensajeExito(String mensaje) { JOptionPane.showMessageDialog(this, mensaje, "Éxito", JOptionPane.INFORMATION_MESSAGE); }
    public void mostrarMensajeError(String mensaje) { JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE); }

    public void limpiarFormulario() {
        ((AbstractDocument) txtNombre.getDocument()).setDocumentFilter(null);
        ((AbstractDocument) txtCedula.getDocument()).setDocumentFilter(null);
        ((AbstractDocument) txtTelefono.getDocument()).setDocumentFilter(null);

        txtNombre.setText("");
        txtCedula.setText("");
        txtTelefono.setText("");
        txtDireccion.setText("");

        configurarFiltroSoloLetras(txtNombre);
        configurarFiltroSoloNumeros(txtCedula, 10);
        configurarFiltroSoloNumeros(txtTelefono, 10);

        txtNombre.requestFocus();
    }
}