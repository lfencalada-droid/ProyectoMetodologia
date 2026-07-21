package org.example.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class RegistroServicioView extends JDialog {

    private JComboBox<String> comboServicio;
    private JTextField txtMonto;
    private JButton btnGuardar;
    private JButton btnCancelar;

    private final Color colorAzulOscuro = Color.decode("#153462");
    private final Color colorTeal = Color.decode("#4FA095");
    private final Color colorRojo = Color.decode("#EF4444");

    public RegistroServicioView(Frame parent, String cedulaCliente, String fecha, String hora) {
        super(parent, "Registrar Servicio", true);
        setSize(400, 360);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JPanel panelHeader = new JPanel();
        panelHeader.setBackground(colorAzulOscuro);
        panelHeader.setBorder(new EmptyBorder(18, 20, 18, 20));
        panelHeader.setLayout(new BoxLayout(panelHeader, BoxLayout.Y_AXIS));

        JLabel lblTitulo = new JLabel("Registrar Servicio");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("Cliente: " + cedulaCliente);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(Color.decode("#94A3B8"));
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelHeader.add(lblTitulo);
        panelHeader.add(Box.createVerticalStrut(4));
        panelHeader.add(lblSub);

        JPanel panelForm = new JPanel();
        panelForm.setLayout(new BoxLayout(panelForm, BoxLayout.Y_AXIS));
        panelForm.setBackground(Color.WHITE);
        panelForm.setBorder(new EmptyBorder(20, 30, 15, 30));

        JLabel lblTipo = new JLabel("Tipo de Servicio:");
        lblTipo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTipo.setForeground(colorAzulOscuro);

        String[] servicios = {"Consulta", "Lectura", "Trabajo Especializado"};
        comboServicio = new JComboBox<>(servicios);
        comboServicio.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comboServicio.setMaximumSize(new Dimension(340, 38));
        comboServicio.setBackground(Color.WHITE);

        JLabel lblMonto = new JLabel("Monto:");
        lblMonto.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMonto.setForeground(colorAzulOscuro);

        txtMonto = new JTextField();
        txtMonto.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtMonto.setMaximumSize(new Dimension(340, 38));
        txtMonto.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.decode("#CBD5E1"), 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        txtMonto.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != '.' && c != KeyEvent.VK_BACK_SPACE) {
                    e.consume(); // Bloquea letras y símbolos
                }
                if (c == '.' && txtMonto.getText().contains(".")) {
                    e.consume(); // Bloquea un segundo punto decimal
                }
            }
        });

        panelForm.add(lblTipo);
        panelForm.add(Box.createVerticalStrut(6));
        panelForm.add(comboServicio);
        panelForm.add(Box.createVerticalStrut(15));
        panelForm.add(lblMonto);
        panelForm.add(Box.createVerticalStrut(6));
        panelForm.add(txtMonto);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 15));
        panelBotones.setBackground(Color.decode("#F8FAFC"));

        btnGuardar = new JButton("Guardar Servicio");
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnGuardar.setBackground(colorTeal);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnCancelar = new JButton("Cancelar");
        btnCancelar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCancelar.setBackground(colorRojo);
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.setFocusPainted(false);
        btnCancelar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancelar.addActionListener(e -> dispose());

        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);

        add(panelHeader, BorderLayout.NORTH);
        add(panelForm, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);
    }

    public String getTipoServicio() {
        return (String) comboServicio.getSelectedItem();
    }

    public double getCosto() {
        try {
            return Double.parseDouble(txtMonto.getText().trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    public void escucharGuardar(ActionListener listener) {
        btnGuardar.addActionListener(listener);
    }
}