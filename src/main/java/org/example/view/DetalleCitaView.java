package org.example.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;

public class DetalleCitaView extends JDialog {

    private JLabel lblNombre;
    private JLabel lblCedula;
    private JLabel lblTelefono;
    private JLabel lblDomicilio;
    private JLabel lblFecha;
    private JLabel lblHora;
    private JLabel lblPersonas;

    private JLabel lblServicioTitulo;
    private JLabel lblServicioValor;
    private JLabel lblCostoTitulo;
    private JLabel lblCostoValor;

    private JButton btnRegistrarServicio;
    private JButton btnReagendar;
    private JButton btnCancelarCita;
    private JButton btnCerrar;

    private final Color colorTeal = Color.decode("#4FA095");
    private final Color colorNavy = Color.decode("#153462");
    private final Color colorRojo = Color.decode("#EF4444");
    private final Color colorGris = Color.decode("#64748B");
    private final Color colorGrisDeshabilitado = Color.decode("#94A3B8");

    public DetalleCitaView(Frame parent) {
        super(parent, "Perfil de Cita del Cliente", true);
        setSize(480, 580);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JPanel panelHeader = new JPanel();
        panelHeader.setBackground(colorNavy);
        panelHeader.setPreferredSize(new Dimension(480, 110));
        panelHeader.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 15));

        JLabel lblAvatar = new JLabel("F", SwingConstants.CENTER);
        lblAvatar.setPreferredSize(new Dimension(70, 70));
        lblAvatar.setOpaque(true);
        lblAvatar.setBackground(colorTeal);
        lblAvatar.setForeground(Color.WHITE);
        lblAvatar.setFont(new Font("Segoe UI", Font.BOLD, 32));
        panelHeader.add(lblAvatar);

        JPanel panelInfo = new JPanel(new GridBagLayout());
        panelInfo.setBackground(Color.WHITE);
        panelInfo.setBorder(new EmptyBorder(15, 30, 15, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font fontBold = new Font("Segoe UI", Font.BOLD, 14);
        Font fontPlain = new Font("Segoe UI", Font.PLAIN, 14);

        lblNombre = new JLabel("Cliente", SwingConstants.CENTER);
        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblNombre.setForeground(colorNavy);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panelInfo.add(lblNombre, gbc);

        gbc.gridwidth = 1;
        agregarFila(panelInfo, gbc, 1, "Cédula Identidad:", lblCedula = new JLabel("-"), fontBold, fontPlain);
        agregarFila(panelInfo, gbc, 2, "Teléfono Móvil:", lblTelefono = new JLabel("-"), fontBold, fontPlain);
        agregarFila(panelInfo, gbc, 3, "Domicilio:", lblDomicilio = new JLabel("-"), fontBold, fontPlain);
        agregarFila(panelInfo, gbc, 4, "Fecha Asignada:", lblFecha = new JLabel("-"), fontBold, fontPlain);
        agregarFila(panelInfo, gbc, 5, "Bloque Horario:", lblHora = new JLabel("-"), fontBold, fontPlain);
        agregarFila(panelInfo, gbc, 6, "Personas Reservadas:", lblPersonas = new JLabel("-"), fontBold, fontPlain);

        lblServicioTitulo = new JLabel("Tipo de Servicio:");
        lblServicioValor = new JLabel("-");
        agregarFila(panelInfo, gbc, 7, lblServicioTitulo, lblServicioValor, fontBold, fontPlain);

        lblCostoTitulo = new JLabel("Costo Pagado:");
        lblCostoValor = new JLabel("-");
        agregarFila(panelInfo, gbc, 8, lblCostoTitulo, lblCostoValor, fontBold, fontPlain);

        JPanel panelBotones = new JPanel(new GridLayout(2, 2, 10, 10));
        panelBotones.setBackground(Color.WHITE);
        panelBotones.setBorder(new EmptyBorder(10, 30, 20, 30));

        btnRegistrarServicio = crearBoton("Registrar Servicio", colorTeal);
        btnReagendar = crearBoton("Reagendar", colorNavy);
        btnCancelarCita = crearBoton("Cancelar Cita", colorRojo);
        btnCerrar = crearBoton("Cerrar", colorGris);

        panelBotones.add(btnRegistrarServicio);
        panelBotones.add(btnReagendar);
        panelBotones.add(btnCancelarCita);
        panelBotones.add(btnCerrar);

        add(panelHeader, BorderLayout.NORTH);
        add(panelInfo, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        btnCerrar.addActionListener(e -> dispose());
    }

    private void agregarFila(JPanel panel, GridBagConstraints gbc, int fila, String titulo, JLabel valLabel, Font fBold, Font fPlain) {
        JLabel lblT = new JLabel(titulo);
        agregarFila(panel, gbc, fila, lblT, valLabel, fBold, fPlain);
    }

    private void agregarFila(JPanel panel, GridBagConstraints gbc, int fila, JLabel lblT, JLabel valLabel, Font fBold, Font fPlain) {
        gbc.gridy = fila;
        gbc.gridx = 0; gbc.weightx = 0.4;
        lblT.setFont(fBold);
        lblT.setForeground(colorNavy);
        panel.add(lblT, gbc);

        gbc.gridx = 1; gbc.weightx = 0.6;
        valLabel.setFont(fPlain);
        panel.add(valLabel, gbc);
    }

    private JButton crearBoton(String texto, Color bg) {
        JButton btn = new JButton(texto);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public void configurarServicioYaRegistrado(String tipoServicio, double costo) {
        lblServicioTitulo.setVisible(true);
        lblServicioValor.setVisible(true);
        lblCostoTitulo.setVisible(true);
        lblCostoValor.setVisible(true);

        lblServicioValor.setText(tipoServicio);
        lblCostoValor.setText(String.format("$%.2f", costo));

        btnRegistrarServicio.setEnabled(false);
        btnRegistrarServicio.setText("Servicio Ya Registrado");
        btnRegistrarServicio.setBackground(colorGrisDeshabilitado);
    }

    public void configurarServicioPendiente() {
        lblServicioTitulo.setVisible(false);
        lblServicioValor.setVisible(false);
        lblCostoTitulo.setVisible(false);
        lblCostoValor.setVisible(false);

        btnRegistrarServicio.setEnabled(true);
        btnRegistrarServicio.setText("Registrar Servicio");
        btnRegistrarServicio.setBackground(colorTeal);
    }

    public void cargarDatosCita(String nombre, String cedula, String telefono, String domicilio, String fecha, String hora, int personas) {
        lblNombre.setText(nombre);
        lblCedula.setText(cedula);
        lblTelefono.setText(telefono);
        lblDomicilio.setText(domicilio);
        lblFecha.setText(fecha);
        lblHora.setText(hora);
        lblPersonas.setText(String.valueOf(personas));
    }

    public void escucharRegistrarServicio(ActionListener l) { btnRegistrarServicio.addActionListener(l); }
    public void escucharReagendar(ActionListener l) { btnReagendar.addActionListener(l); }
    public void escucharCancelarCita(ActionListener l) { btnCancelarCita.addActionListener(l); }
}