package org.example.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class RegistroCitasView extends JDialog {

    private JTextField txtBuscarCliente;
    private JComboBox<String> cbClientes;
    private JComboBox<Integer> cbPersonas;
    private JTextField txtFecha;
    private JTextField txtHora;

    private JComboBox<String> cbTipoPago;
    private JComboBox<Integer> cbNumeroAbonos;
    private JLabel lblNumeroAbonos;

    private JButton btnAgendar;
    private JButton btnCancelar;

    private List<String> listaClientesOriginal = new ArrayList<>();
    private final Color colorAzulOscuro = Color.decode("#153462");
    private final Color colorTeal = Color.decode("#4FA095");
    private final Color colorRojo = Color.decode("#EF4444");

    public RegistroCitasView() {
        setTitle("Agendar Cita");
        setSize(480, 550);
        setLocationRelativeTo(null);
        setModal(true);
        setLayout(new BorderLayout());

        JPanel panelHeader = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 15));
        panelHeader.setBackground(colorAzulOscuro);
        JLabel lblTitulo = new JLabel("Agendar Nueva Cita");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(Color.WHITE);
        panelHeader.add(lblTitulo);

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(Color.decode("#F8FAFC"));
        panelForm.setBorder(new EmptyBorder(15, 25, 15, 25));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font fontLabel = new Font("Segoe UI", Font.BOLD, 13);
        Font fontInput = new Font("Segoe UI", Font.PLAIN, 13);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3; gbc.gridwidth = 1;
        JLabel lblBuscar = new JLabel("Buscar:");
        lblBuscar.setFont(fontLabel);
        lblBuscar.setForeground(colorAzulOscuro);
        panelForm.add(lblBuscar, gbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.7; gbc.gridwidth = 2;
        txtBuscarCliente = new JTextField();
        txtBuscarCliente.setFont(fontInput);
        panelForm.add(txtBuscarCliente, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3; gbc.gridwidth = 1;
        JLabel lblCliente = new JLabel("Cliente:");
        lblCliente.setFont(fontLabel);
        lblCliente.setForeground(colorAzulOscuro);
        panelForm.add(lblCliente, gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.7; gbc.gridwidth = 2;
        cbClientes = new JComboBox<>();
        cbClientes.setFont(fontInput);
        panelForm.add(cbClientes, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3; gbc.gridwidth = 1;
        JLabel lblPersonas = new JLabel("Personas:");
        lblPersonas.setFont(fontLabel);
        lblPersonas.setForeground(colorAzulOscuro);
        panelForm.add(lblPersonas, gbc);

        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.7; gbc.gridwidth = 2;
        cbPersonas = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
        cbPersonas.setFont(fontInput);
        panelForm.add(cbPersonas, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.3; gbc.gridwidth = 1;
        JLabel lblFecha = new JLabel("Fecha:");
        lblFecha.setFont(fontLabel);
        lblFecha.setForeground(colorAzulOscuro);
        panelForm.add(lblFecha, gbc);

        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 0.7; gbc.gridwidth = 2;
        txtFecha = new JTextField();
        txtFecha.setFont(fontInput);
        panelForm.add(txtFecha, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.3; gbc.gridwidth = 1;
        JLabel lblHora = new JLabel("Hora:");
        lblHora.setFont(fontLabel);
        lblHora.setForeground(colorAzulOscuro);
        panelForm.add(lblHora, gbc);

        gbc.gridx = 1; gbc.gridy = 4; gbc.weightx = 0.7; gbc.gridwidth = 2;
        txtHora = new JTextField();
        txtHora.setFont(fontInput);
        panelForm.add(txtHora, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.3; gbc.gridwidth = 1;
        JLabel lblTipoPago = new JLabel("Tipo de Pago:");
        lblTipoPago.setFont(fontLabel);
        lblTipoPago.setForeground(colorAzulOscuro);
        panelForm.add(lblTipoPago, gbc);

        gbc.gridx = 1; gbc.gridy = 5; gbc.weightx = 0.7; gbc.gridwidth = 2;
        cbTipoPago = new JComboBox<>(new String[]{"Pago Contado", "Pago por Abonos"});
        cbTipoPago.setFont(fontInput);
        panelForm.add(cbTipoPago, gbc);

        gbc.gridx = 0; gbc.gridy = 6; gbc.weightx = 0.3; gbc.gridwidth = 1;
        lblNumeroAbonos = new JLabel("N° Abonos:");
        lblNumeroAbonos.setFont(fontLabel);
        lblNumeroAbonos.setForeground(colorAzulOscuro);
        lblNumeroAbonos.setVisible(false);
        panelForm.add(lblNumeroAbonos, gbc);

        gbc.gridx = 1; gbc.gridy = 6; gbc.weightx = 0.7; gbc.gridwidth = 2;
        cbNumeroAbonos = new JComboBox<>(new Integer[]{2, 3});
        cbNumeroAbonos.setFont(fontInput);
        cbNumeroAbonos.setVisible(false);
        panelForm.add(cbNumeroAbonos, gbc);

        cbTipoPago.addActionListener(e -> {
            boolean esAbonos = "Pago por Abonos".equals(cbTipoPago.getSelectedItem());
            lblNumeroAbonos.setVisible(esAbonos);
            cbNumeroAbonos.setVisible(esAbonos);
            panelForm.revalidate();
            panelForm.repaint();
        });

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        panelBotones.setBackground(Color.WHITE);

        btnAgendar = new JButton("Agendar Cita");
        btnAgendar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnAgendar.setBackground(colorTeal);
        btnAgendar.setForeground(Color.WHITE);
        btnAgendar.setOpaque(true);
        btnAgendar.setContentAreaFilled(true);
        btnAgendar.setBorderPainted(false);
        btnAgendar.setFocusPainted(false);
        btnAgendar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAgendar.setPreferredSize(new Dimension(140, 36));

        btnCancelar = new JButton("Cancelar");
        btnCancelar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCancelar.setBackground(colorRojo);
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.setOpaque(true);
        btnCancelar.setContentAreaFilled(true);
        btnCancelar.setBorderPainted(false);
        btnCancelar.setFocusPainted(false);
        btnCancelar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancelar.setPreferredSize(new Dimension(110, 36));

        panelBotones.add(btnAgendar);
        panelBotones.add(btnCancelar);

        add(panelHeader, BorderLayout.NORTH);
        add(panelForm, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        configurarFiltroBusqueda();
    }

    private void configurarFiltroBusqueda() {
        txtBuscarCliente.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filtrar(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filtrar(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filtrar(); }

            private void filtrar() {
                String texto = txtBuscarCliente.getText().trim().toLowerCase();
                cbClientes.removeAllItems();
                for (String cliente : listaClientesOriginal) {
                    if (cliente.toLowerCase().contains(texto)) {
                        cbClientes.addItem(cliente);
                    }
                }
            }
        });
    }

    public void actualizarClientes(List<String> clientes) {
        this.listaClientesOriginal = new ArrayList<>(clientes);
        cbClientes.removeAllItems();
        for (String c : clientes) {
            cbClientes.addItem(c);
        }
    }

    public void setFechaYHoraAutomaticos(String fecha, String hora) {
        txtFecha.setText(fecha);
        txtHora.setText(hora);
    }

    public String getClienteSeleccionado() { return (String) cbClientes.getSelectedItem(); }
    public String getFechaSeleccionada() { return txtFecha.getText().trim(); }
    public String getHoraSeleccionada() { return txtHora.getText().trim(); }
    public int getNumPersonas() { return (Integer) cbPersonas.getSelectedItem(); }

    public String getTipoPago() { return (String) cbTipoPago.getSelectedItem(); }
    public int getNumeroAbonos() {
        if ("Pago por Abonos".equals(cbTipoPago.getSelectedItem())) {
            return (Integer) cbNumeroAbonos.getSelectedItem();
        }
        return 0;
    }

    public void registrarAccionAgendar(ActionListener listener) { btnAgendar.addActionListener(listener); }
    public void registrarAccionRegresar(ActionListener listener) { btnCancelar.addActionListener(listener); }

    public void seleccionarClientePorTexto(String textoCliente) {
        txtBuscarCliente.setText("");
        cbClientes.setSelectedItem(textoCliente);
    }

    public void mostrarMensajeExito(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    public void mostrarMensajeError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}