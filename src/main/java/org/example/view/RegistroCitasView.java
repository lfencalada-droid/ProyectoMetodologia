package org.example.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class RegistroCitasView extends JFrame {
    private JComboBox<String> comboClientes;
    private JTextField txtFecha;
    private JTextField txtHora;
    private JButton btnAgendar;
    private JButton btnRegresar;

    // Paleta de Colores Dinámica e Interesante (Gris Espacial + Neón Turquesa/Cian)
    private final Color colorFondo = new Color(43, 47, 54);         // Gris espacial moderno
    private final Color colorContenedor = new Color(53, 58, 66);    // Gris claro interactivo
    private final Color colorTextoPrincipal = new Color(245, 246, 248);
    private final Color colorNeonCian = new Color(0, 229, 255);     // Color de enfoque vibrante
    private final Color colorNeonHover = new Color(0, 200, 220);
    private final Color colorBordeNormal = new Color(79, 86, 99);

    public RegistroCitasView() {
        setTitle("Core System - Agendar Cita");
        setSize(600, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBackground(colorFondo);
        panelPrincipal.setBorder(new EmptyBorder(40, 45, 40, 45));

        // Título Estilizado con más presencia
        JLabel lblTitulo = new JLabel("Agendar Nueva Cita", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblTitulo.setForeground(colorNeonCian);
        lblTitulo.setBorder(new EmptyBorder(0, 0, 35, 0));
        panelPrincipal.add(lblTitulo, BorderLayout.NORTH);

        // Formulario central espaciado
        JPanel panelFormulario = new JPanel(new GridLayout(3, 1, 0, 25));
        panelFormulario.setBackground(colorFondo);

        Font fontEtiquetas = new Font("Segoe UI", Font.BOLD, 18);
        Font fontCampos = new Font("Segoe UI", Font.PLAIN, 16);

        // Input Cliente
        JPanel panelCliente = new JPanel(new BorderLayout(20, 0));
        panelCliente.setBackground(colorFondo);
        JLabel lblCliente = new JLabel("Cliente:");
        lblCliente.setFont(fontEtiquetas);
        lblCliente.setForeground(colorTextoPrincipal);
        lblCliente.setPreferredSize(new Dimension(100, 45));

        comboClientes = new JComboBox<>();
        comboClientes.setFont(fontCampos);
        comboClientes.setBackground(colorContenedor);
        comboClientes.setForeground(Color.WHITE);
        comboClientes.setBorder(BorderFactory.createLineBorder(colorBordeNormal, 1));
        panelCliente.add(lblCliente, BorderLayout.WEST);
        panelCliente.add(comboClientes, BorderLayout.CENTER);
        panelFormulario.add(panelCliente);

        // Input Fecha Interactiva
        JPanel panelFecha = new JPanel(new BorderLayout(20, 0));
        panelFecha.setBackground(colorFondo);
        JLabel lblFecha = new JLabel("Fecha:");
        lblFecha.setFont(fontEtiquetas);
        lblFecha.setForeground(colorTextoPrincipal);
        lblFecha.setPreferredSize(new Dimension(100, 45));

        txtFecha = crearCampoInteractivo("Seleccionar fecha...", fontCampos);
        txtFecha.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                abrirCalendarioFlotante();
            }
        });
        panelFecha.add(lblFecha, BorderLayout.WEST);
        panelFecha.add(txtFecha, BorderLayout.CENTER);
        panelFormulario.add(panelFecha);

        // Input Hora Interactiva
        JPanel panelHora = new JPanel(new BorderLayout(20, 0));
        panelHora.setBackground(colorFondo);
        JLabel lblHora = new JLabel("Hora:");
        lblHora.setFont(fontEtiquetas);
        lblHora.setForeground(colorTextoPrincipal);
        lblHora.setPreferredSize(new Dimension(100, 45));

        txtHora = crearCampoInteractivo("Seleccionar hora...", fontCampos);
        txtHora.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                abrirSelectorHoraFlotante();
            }
        });
        panelHora.add(lblHora, BorderLayout.WEST);
        panelHora.add(txtHora, BorderLayout.CENTER);
        panelFormulario.add(panelHora);

        panelPrincipal.add(panelFormulario, BorderLayout.CENTER);

        // Botones CENTRADOS y con efectos dinámicos avanzados
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 0));
        panelBotones.setBackground(colorFondo);
        panelBotones.setBorder(new EmptyBorder(40, 0, 0, 0));

        btnAgendar = new JButton("Agendar Cita");
        btnAgendar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnAgendar.setForeground(Color.BLACK); // Texto oscuro sobre fondo cian brillante
        btnAgendar.setBackground(colorNeonCian);
        btnAgendar.setFocusPainted(false);
        btnAgendar.setBorder(BorderFactory.createEmptyBorder(12, 35, 12, 35));
        btnAgendar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAgendar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { btnAgendar.setBackground(colorNeonHover); }
            @Override
            public void mouseExited(MouseEvent e) { btnAgendar.setBackground(colorNeonCian); }
        });

        btnRegresar = new JButton("Regresar");
        btnRegresar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnRegresar.setForeground(colorTextoPrincipal);
        btnRegresar.setBackground(colorContenedor);
        btnRegresar.setFocusPainted(false);
        btnRegresar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(colorBordeNormal, 1),
                BorderFactory.createEmptyBorder(11, 35, 11, 35)
        ));
        btnRegresar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRegresar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnRegresar.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(colorNeonCian, 1),
                        BorderFactory.createEmptyBorder(11, 35, 11, 35)
                ));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btnRegresar.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(colorBordeNormal, 1),
                        BorderFactory.createEmptyBorder(11, 35, 11, 35)
                ));
            }
        });

        panelBotones.add(btnAgendar);
        panelBotones.add(btnRegresar);
        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);

        add(panelPrincipal);
    }

    private JTextField crearCampoInteractivo(String textoFijo, Font fuente) {
        JTextField campo = new JTextField(textoFijo);
        campo.setFont(fuente);
        campo.setForeground(colorTextoPrincipal);
        campo.setBackground(colorContenedor);
        campo.setEditable(false);
        campo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(colorBordeNormal, 1),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));

        // Animación de cambio de borde al pasar por encima
        campo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                campo.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(colorNeonCian, 1),
                        BorderFactory.createEmptyBorder(8, 15, 8, 15)
                ));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                campo.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(colorBordeNormal, 1),
                        BorderFactory.createEmptyBorder(8, 15, 8, 15)
                ));
            }
        });
        return campo;
    }

    private void abrirCalendarioFlotante() {
        JDialog dialogo = new JDialog(this, "Seleccionar Fecha", true);
        dialogo.setSize(420, 320);
        dialogo.setLocationRelativeTo(this);
        dialogo.setLayout(new BorderLayout());

        JPanel panelContenido = new JPanel(new GridLayout(4, 1, 10, 15));
        panelContenido.setBackground(colorFondo);
        panelContenido.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel lblInfo = new JLabel("Elija el año, mes y día de la cita:", SwingConstants.CENTER);
        lblInfo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblInfo.setForeground(colorTextoPrincipal);
        panelContenido.add(lblInfo);

        SpinnerModel modeloFecha = new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH);
        JSpinner spinner = new JSpinner(modeloFecha);
        spinner.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "dd 'de' MMMM 'de' yyyy");
        spinner.setEditor(editor);

        // Estilo interno del spinner flotante
        JComponent compEditor = spinner.getEditor();
        if(compEditor instanceof JSpinner.DefaultEditor) {
            JTextField txt = ((JSpinner.DefaultEditor) compEditor).getTextField();
            txt.setBackground(colorContenedor);
            txt.setForeground(Color.WHITE);
            txt.setHorizontalAlignment(JTextField.CENTER);
        }
        spinner.setBorder(BorderFactory.createLineBorder(colorNeonCian, 1));
        panelContenido.add(spinner);

        panelContenido.add(new JLabel("")); // Espaciador estético

        JButton btnSeleccionar = new JButton("Confirmar Fecha");
        btnSeleccionar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnSeleccionar.setBackground(colorNeonCian);
        btnSeleccionar.setForeground(Color.BLACK);
        btnSeleccionar.setFocusPainted(false);
        btnSeleccionar.addActionListener(e -> {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            txtFecha.setText(sdf.format(spinner.getValue()));
            dialogo.dispose();
        });
        panelContenido.add(btnSeleccionar);

        dialogo.add(panelContenido, BorderLayout.CENTER);
        dialogo.setVisible(true);
    }

    private void abrirSelectorHoraFlotante() {
        JDialog dialogo = new JDialog(this, "Seleccionar Hora", true);
        dialogo.setSize(380, 280);
        dialogo.setLocationRelativeTo(this);
        dialogo.setLayout(new BorderLayout());

        JPanel panelContenido = new JPanel(new GridLayout(4, 1, 10, 15));
        panelContenido.setBackground(colorFondo);
        panelContenido.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel lblInfo = new JLabel("Defina la hora de atención:", SwingConstants.CENTER);
        lblInfo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblInfo.setForeground(colorTextoPrincipal);
        panelContenido.add(lblInfo);

        JSpinner spinner = new JSpinner(new SpinnerDateModel());
        spinner.setFont(new Font("Segoe UI", Font.BOLD, 22)); // Hora extra grande
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "HH:mm");
        spinner.setEditor(editor);

        JComponent compEditor = spinner.getEditor();
        if(compEditor instanceof JSpinner.DefaultEditor) {
            JTextField txt = ((JSpinner.DefaultEditor) compEditor).getTextField();
            txt.setBackground(colorContenedor);
            txt.setForeground(Color.WHITE);
            txt.setHorizontalAlignment(JTextField.CENTER);
        }
        spinner.setBorder(BorderFactory.createLineBorder(colorNeonCian, 1));
        panelContenido.add(spinner);

        panelContenido.add(new JLabel("")); // Espaciador estético

        JButton btnSeleccionar = new JButton("Confirmar Hora");
        btnSeleccionar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnSeleccionar.setBackground(colorNeonCian);
        btnSeleccionar.setForeground(Color.BLACK);
        btnSeleccionar.setFocusPainted(false);
        btnSeleccionar.addActionListener(e -> {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
            txtHora.setText(sdf.format(spinner.getValue()));
            dialogo.dispose();
        });
        panelContenido.add(btnSeleccionar);

        dialogo.add(panelContenido, BorderLayout.CENTER);
        dialogo.setVisible(true);
    }

    public void actualizarClientes(List<String> clientes) {
        comboClientes.removeAllItems();
        for (String c : clientes) {
            comboClientes.addItem(c);
        }
    }

    public String getClienteSeleccionado() { return (String) comboClientes.getSelectedItem(); }
    public String getFechaSeleccionada() { return txtFecha.getText().trim(); }
    public String getHoraSeleccionada() { return txtHora.getText().trim(); }

    public void registrarAccionAgendar(ActionListener listener) { btnAgendar.addActionListener(listener); }
    public void registrarAccionRegresar(ActionListener listener) { btnRegresar.addActionListener(listener); }

    public void mostrarMensajeExito(String msg) { JOptionPane.showMessageDialog(this, msg, "Éxito", JOptionPane.INFORMATION_MESSAGE); }
    public void mostrarMensajeError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
}