package org.example.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class RegistroClientesView extends JFrame {
    private JLabel lblTitulo;
    private JLabel lblSubtitulo;
    private JTextField txtNombre;
    private JTextField txtCedula;
    private JTextField txtTelefono;
    private JTextField txtDireccion;
    private JButton btnGuardar;
    private JButton btnSecundario;
    private JButton btnAgendarCita; // NUEVO: Botón para la HU-05

    private final Color colorFondo = new Color(33, 37, 43);
    private final Color colorContenedor = new Color(40, 44, 52);
    private final Color colorTextoPrincipal = new Color(245, 246, 248);
    private final Color colorTextoMutado = new Color(171, 178, 191);
    private final Color colorAzulGuardar = new Color(79, 110, 242);
    private final Color colorAzulHover = new Color(100, 130, 255);
    private final Color colorVerdeActualizar = new Color(46, 176, 134);
    private final Color colorVerdeHover = new Color(60, 200, 155);
    private final Color colorBorde = new Color(62, 68, 81);

    private boolean modoEdicion = false;
    private ActionListener accionVerClientesListener;

    public RegistroClientesView() {
        initUI();
    }

    private void initUI() {
        setTitle("Core System - Registro de Clientes");
        setSize(520, 640); // Ajustado levemente el alto para acomodar el nuevo botón de forma limpia
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBackground(colorFondo);
        panelPrincipal.setBorder(new EmptyBorder(35, 40, 35, 40));

        JPanel panelHeader = new JPanel(new GridLayout(2, 1, 0, 5));
        panelHeader.setBackground(colorFondo);
        panelHeader.setBorder(new EmptyBorder(0, 0, 25, 0));

        lblTitulo = new JLabel("Registro de Clientes", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setForeground(colorTextoPrincipal);

        lblSubtitulo = new JLabel("Ingrese las credenciales del nuevo usuario", SwingConstants.CENTER);
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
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
        panelFormulario.add(crearEtiqueta("Cédula de Identidad"));
        panelFormulario.add(txtCedula);
        panelFormulario.add(crearEtiqueta("Teléfono de Contacto"));
        panelFormulario.add(txtTelefono);
        panelFormulario.add(crearEtiqueta("Dirección Domiciliaria"));
        panelFormulario.add(txtDireccion);

        panelPrincipal.add(panelFormulario, BorderLayout.CENTER);

        JPanel panelAcciones = new JPanel(new GridLayout(2, 1, 0, 12));
        panelAcciones.setBackground(colorFondo);
        panelAcciones.setBorder(new EmptyBorder(30, 0, 0, 0));

        JPanel panelFilaSuperior = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        panelFilaSuperior.setBackground(colorFondo);

        btnGuardar = new JButton("Guardar Cliente");
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setBackground(colorAzulGuardar);
        btnGuardar.setFocusPainted(false);
        btnGuardar.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnGuardar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnGuardar.setBackground(modoEdicion ? colorVerdeHover : colorAzulHover);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btnGuardar.setBackground(modoEdicion ? colorVerdeActualizar : colorAzulGuardar);
            }
        });

        btnSecundario = new JButton("Ver Clientes");
        btnSecundario.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSecundario.setForeground(colorTextoPrincipal);
        btnSecundario.setBackground(colorContenedor);
        btnSecundario.setFocusPainted(false);
        btnSecundario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(colorBorde, 1),
                BorderFactory.createEmptyBorder(11, 25, 11, 25)
        ));
        btnSecundario.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnSecundario.addActionListener(e -> {
            if (modoEdicion) {
                limpiarFormulario();
            } else if (accionVerClientesListener != null) {
                accionVerClientesListener.actionPerformed(e);
            }
        });

        panelFilaSuperior.add(btnGuardar);
        panelFilaSuperior.add(btnSecundario);
        panelAcciones.add(panelFilaSuperior);

        JPanel panelFilaInferior = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        panelFilaInferior.setBackground(colorFondo);

        btnAgendarCita = new JButton("Agendar Cita");
        btnAgendarCita.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnAgendarCita.setForeground(colorTextoPrincipal);
        btnAgendarCita.setBackground(colorContenedor);
        btnAgendarCita.setFocusPainted(false);
        btnAgendarCita.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(colorBorde, 1),
                BorderFactory.createEmptyBorder(11, 85, 11, 85)
        ));
        btnAgendarCita.setCursor(new Cursor(Cursor.HAND_CURSOR));

        panelFilaInferior.add(btnAgendarCita);
        panelAcciones.add(panelFilaInferior);

        panelPrincipal.add(panelAcciones, BorderLayout.SOUTH);

        add(panelPrincipal);
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(colorTextoPrincipal);
        label.setBorder(new EmptyBorder(5, 0, 0, 0));
        return label;
    }

    private JTextField crearCampoTexto() {
        JTextField campo = new JTextField();
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 15));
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

    public String getNombre() { return txtNombre.getText().trim(); }
    public String getCedula() { return txtCedula.getText().trim(); }
    public String getTelefono() { return txtTelefono.getText().trim(); }
    public String getDireccion() { return txtDireccion.getText().trim(); }

    public void registrarAccionGuardar(ActionListener listener) { btnGuardar.addActionListener(listener); }
    public void registrarAccionVerClientes(ActionListener listener) { this.accionVerClientesListener = listener; }
    public void registrarAccionAgendarCita(ActionListener listener) { btnAgendarCita.addActionListener(listener); } // NUEVO

    public void cargarDatosEdicion(String cedula, String nombre, String telefono, String direccion) {
        modoEdicion = true;
        btnAgendarCita.setEnabled(false); // Ocultar o deshabilitar funcionalidad en modo edición

        ((AbstractDocument) txtNombre.getDocument()).setDocumentFilter(null);
        ((AbstractDocument) txtCedula.getDocument()).setDocumentFilter(null);
        ((AbstractDocument) txtTelefono.getDocument()).setDocumentFilter(null);

        txtCedula.setText(cedula);
        txtNombre.setText(nombre);
        txtTelefono.setText(telefono);
        txtDireccion.setText(direccion);

        configurarFiltroSoloLetras(txtNombre);
        configurarFiltroSoloNumeros(txtCedula, 10);
        configurarFiltroSoloNumeros(txtTelefono, 10);

        txtCedula.setEditable(false);
        lblTitulo.setText("Actualizar Cliente");
        lblSubtitulo.setText("Modificando los datos del cliente con Cédula: " + cedula);
        btnGuardar.setText("Actualizar Datos");
        btnGuardar.setBackground(colorVerdeActualizar);
        btnSecundario.setText("Cancelar Edición");
    }

    public void mostrarMensajeExito(String mensaje) { JOptionPane.showMessageDialog(this, mensaje, "Éxito", JOptionPane.INFORMATION_MESSAGE); }
    public void mostrarMensajeError(String mensaje) { JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE); }

    public void limpiarFormulario() {
        modoEdicion = false;
        btnAgendarCita.setEnabled(true);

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

        txtCedula.setEditable(true);
        lblTitulo.setText("Registro de Clientes");
        lblSubtitulo.setText("Ingrese las credenciales del nuevo usuario");
        btnGuardar.setText("Guardar Cliente");
        btnGuardar.setBackground(colorAzulGuardar);
        btnSecundario.setText("Ver Clientes");
        txtNombre.requestFocus();
    }
}