package org.example.view;

import dao.DeudaDAO;
import org.bson.Document;
import org.example.config.MongoDBConfig;
import org.example.controller.CitaController;
import org.example.controller.ClienteController;
import org.example.model.Cita;
import org.example.model.Cliente;
import org.example.model.Servicio;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

public class AgendaView extends JFrame {

    @FunctionalInterface
    public interface CasillaSeleccionadaListener {
        void onSeleccion(String fecha, String hora, Cita citaExistente);
    }

    private JTable tablaCalendario;
    private DefaultTableModel modeloTabla;
    private JButton btnGestionAbonos;
    private JButton btnConsultarDeudas;
    private JButton btnSemanaAnterior;
    private JButton btnSemanaSiguiente;

    private CitaController citaController;
    private ClienteController clienteController;
    private Runnable onDatosActualizados;

    private Set<String> citasPagadas = new HashSet<>();
    private Set<String> citasAbono = new HashSet<>();

    private final Color colorAzulOscuro = Color.decode("#153462");
    private final Color colorMenuLateralBg = Color.decode("#0F172A");
    private final Color colorBotonMenu = Color.decode("#2563EB");
    private final Color colorVerdePagado = Color.decode("#D1FAE5");
    private final Color colorVerdeTexto = Color.decode("#065F46");
    private final Color colorCremaAbono = Color.decode("#FEF3C7");
    private final Color colorCremaTexto = Color.decode("#92400E");
    private final Color colorTeal = Color.decode("#4FA095");

    private LocalDate fechaInicioSemana;
    private String[] fechasSemana = new String[8];

    public AgendaView() {
        setTitle("Dashboard de Citas - Agenda Profesional");
        setSize(1180, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        fechaInicioSemana = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        JPanel panelLateral = new JPanel();
        panelLateral.setBackground(colorMenuLateralBg);
        panelLateral.setPreferredSize(new Dimension(300, 680));
        panelLateral.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 20));
        panelLateral.setBorder(new EmptyBorder(40, 20, 20, 20));

        JLabel lblMenu = new JLabel("Menú Principal");
        lblMenu.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblMenu.setForeground(Color.WHITE);
        panelLateral.add(lblMenu);

        btnGestionAbonos = crearBotonMenu("Gestión de Abonos", colorBotonMenu);
        btnConsultarDeudas = crearBotonMenu("Consultar Deudas", colorBotonMenu);

        panelLateral.add(btnGestionAbonos);
        panelLateral.add(btnConsultarDeudas);

        JPanel panelCentral = new JPanel(new BorderLayout());
        panelCentral.setBackground(Color.WHITE);

        JPanel panelHeader = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        panelHeader.setBackground(Color.WHITE);

        btnSemanaAnterior = crearBotonNavegacion("< Semana Anterior");
        btnSemanaSiguiente = crearBotonNavegacion("Semana Siguiente >");

        JLabel lblTitulo = new JLabel("Calendario de Citas");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setForeground(colorAzulOscuro);
        lblTitulo.setPreferredSize(new Dimension(300, 40));
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);

        panelHeader.add(btnSemanaAnterior);
        panelHeader.add(lblTitulo);
        panelHeader.add(btnSemanaSiguiente);

        String[] columnas = new String[8];
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        String[] horas = {
                "06:00", "07:00", "08:00", "09:00", "10:00", "11:00", "12:00",
                "13:00", "14:00", "15:00", "16:00", "17:00", "18:00", "19:00",
                "20:00", "21:00", "22:00", "23:00", "00:00"
        };
        for (String h : horas) modeloTabla.addRow(new Object[]{h, "", "", "", "", "", "", ""});

        tablaCalendario = new JTable(modeloTabla);
        tablaCalendario.setRowHeight(45);
        tablaCalendario.getTableHeader().setPreferredSize(new Dimension(0, 55));
        tablaCalendario.getTableHeader().setBackground(Color.WHITE);
        tablaCalendario.getTableHeader().setForeground(colorAzulOscuro);
        tablaCalendario.setGridColor(Color.decode("#E2E8F0"));

        tablaCalendario.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                c.setHorizontalAlignment(SwingConstants.CENTER);

                if (col == 0) {
                    c.setFont(new Font("Segoe UI", Font.BOLD, 15));
                    c.setForeground(colorAzulOscuro);
                    c.setBackground(Color.decode("#F8FAFC"));
                } else {
                    if (value != null && !value.toString().trim().isEmpty()) {
                        String key = row + "_" + col;
                        if (citasPagadas.contains(key)) {
                            c.setBackground(colorVerdePagado);
                            c.setForeground(colorVerdeTexto);
                        } else if (citasAbono.contains(key)) {
                            c.setBackground(colorCremaAbono);
                            c.setForeground(colorCremaTexto);
                        } else {
                            c.setBackground(Color.WHITE);
                            c.setForeground(Color.BLACK);
                        }
                        c.setFont(new Font("Segoe UI", Font.BOLD, 14));
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(tablaCalendario);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        scroll.getViewport().setBackground(Color.WHITE);

        panelCentral.add(panelHeader, BorderLayout.NORTH);
        panelCentral.add(scroll, BorderLayout.CENTER);

        add(panelLateral, BorderLayout.WEST);
        add(panelCentral, BorderLayout.CENTER);

        btnGestionAbonos.addActionListener(e -> mostrarDirectorioAbonos());
        btnConsultarDeudas.addActionListener(e -> mostrarConsultaDeudas());
        actualizarNombresColumnas();
    }

    private JButton crearBotonMenu(String texto, Color bg) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (getModel().isPressed()) {
                    g2.setColor(bg.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(bg.brighter());
                } else {
                    g2.setColor(bg);
                }

                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(250, 58));
        btn.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        return btn;
    }

    private JButton crearBotonNavegacion(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(Color.decode("#F1F5F9"));
        btn.setForeground(colorAzulOscuro);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new LineBorder(Color.decode("#CBD5E1"), 1, true));
        btn.setPreferredSize(new Dimension(160, 35));
        return btn;
    }

    public void actualizarNombresColumnas() {
        fechasSemana[0] = "";
        String[] dias = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
        DateTimeFormatter formaterVisual = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter formaterDB = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        JTableHeader header = tablaCalendario.getTableHeader();
        tablaCalendario.getColumnModel().getColumn(0).setHeaderValue("Hora");

        for (int i = 0; i < 7; i++) {
            LocalDate fechaDia = fechaInicioSemana.plusDays(i);
            fechasSemana[i + 1] = fechaDia.format(formaterDB);
            String tituloHtml = "<html><center><font size='4'><b>" + dias[i] + "</b></font><br><font size='3' color='#153462'>" + fechaDia.format(formaterVisual) + "</font></center></html>";
            tablaCalendario.getColumnModel().getColumn(i + 1).setHeaderValue(tituloHtml);
        }
        header.repaint();
        tablaCalendario.revalidate();
        tablaCalendario.repaint();
    }

    public void cambiarSemanaAnterior() {
        fechaInicioSemana = fechaInicioSemana.minusWeeks(1);
        actualizarNombresColumnas();
    }

    public void cambiarSemanaSiguiente() {
        fechaInicioSemana = fechaInicioSemana.plusWeeks(1);
        actualizarNombresColumnas();
    }

    public void setOnDatosActualizados(Runnable onDatosActualizados) {
        this.onDatosActualizados = onDatosActualizados;
    }

    public void mostrarConfirmacionAgendar(String fecha, String hora, Consumer<Boolean> callback) {
        JDialog dialog = new JDialog(this, "Agendar Cita", true);
        dialog.setSize(350, 200);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel panelContenido = new JPanel();
        panelContenido.setLayout(new BoxLayout(panelContenido, BoxLayout.Y_AXIS));
        panelContenido.setBorder(new EmptyBorder(20, 25, 15, 25));
        panelContenido.setBackground(Color.WHITE);

        JLabel lblTituloDiag = new JLabel("¿Desea agendar cita?");
        lblTituloDiag.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTituloDiag.setForeground(colorAzulOscuro);

        panelContenido.add(lblTituloDiag);
        panelContenido.add(Box.createVerticalStrut(10));
        panelContenido.add(new JLabel("Fecha: " + fecha));
        panelContenido.add(new JLabel("Hora: " + hora));

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        panelBotones.setBackground(Color.decode("#F8FAFC"));

        JButton btnConfirmar = new JButton("Agendar");
        btnConfirmar.setBackground(colorTeal);
        btnConfirmar.setForeground(Color.WHITE);
        btnConfirmar.setFocusPainted(false);
        btnConfirmar.setOpaque(true);
        btnConfirmar.setBorderPainted(false);
        btnConfirmar.addActionListener(e -> { dialog.dispose(); callback.accept(true); });

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setFocusPainted(false);
        btnCancelar.addActionListener(e -> { dialog.dispose(); callback.accept(false); });

        panelBotones.add(btnCancelar);
        panelBotones.add(btnConfirmar);

        dialog.add(panelContenido, BorderLayout.CENTER);
        dialog.add(panelBotones, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    public void mostrarDirectorioAbonos() {
        if (citaController == null) return;
        List<Cita> citasConAbonos = citaController.obtenerCitasPorAbonos();
        List<Cliente> clientes = clienteController != null ? clienteController.obtenerTodos() : List.of();

        citasConAbonos.sort((c1, c2) -> {
            String f1 = c1.getFecha() != null ? c1.getFecha() : "";
            String f2 = c2.getFecha() != null ? c2.getFecha() : "";
            return f2.compareTo(f1);
        });

        JDialog dialog = new JDialog(this, "Gestión de Control de Abonos", true);
        dialog.setSize(950, 550);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel panelHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        panelHeader.setBackground(colorAzulOscuro);

        JLabel lblHeader = new JLabel("Gestión de Control de Abonos");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblHeader.setForeground(Color.WHITE);

        JLabel lblBusqueda = new JLabel("Buscar por Cliente o Fecha:");
        lblBusqueda.setForeground(Color.WHITE);
        lblBusqueda.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JTextField txtBuscar = new JTextField(18);
        txtBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        panelHeader.add(lblHeader);
        panelHeader.add(Box.createHorizontalStrut(15));
        panelHeader.add(lblBusqueda);
        panelHeader.add(txtBuscar);

        String[] columnas = {"Cliente", "Fecha Cita", "Costo Total", "Abonado", "Pendiente", "Progreso", "Estado"};
        DefaultTableModel model = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable tabla = new JTable(model);
        tabla.setRowHeight(30);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabla.getTableHeader().setBackground(Color.decode("#F1F5F9"));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(tabla);

        List<Cita> citasFiltradasMostradas = new ArrayList<>();

        Runnable actualizarTabla = () -> {
            String filtro = txtBuscar.getText().trim().toLowerCase();
            model.setRowCount(0);
            citasFiltradasMostradas.clear();

            for (Cita c : citasConAbonos) {
                String nombreCliente = clientes.stream()
                        .filter(cl -> cl.getCedula().equals(c.getCedulaCliente()))
                        .map(Cliente::getNombre)
                        .findFirst()
                        .orElse(c.getCedulaCliente());

                String fechaCita = c.getFecha() != null ? c.getFecha() : "";

                boolean coincide = filtro.isEmpty() ||
                        nombreCliente.toLowerCase().contains(filtro) ||
                        c.getCedulaCliente().toLowerCase().contains(filtro) ||
                        fechaCita.toLowerCase().contains(filtro);

                if (coincide) {
                    double abonado = c.getAbonosRealizados().stream().mapToDouble(a -> a.getDouble("monto")).sum();
                    double pendiente = c.getCostoTotal() - abonado;
                    String progreso = c.getAbonosRealizados().size() + "/" + c.getCantidadAbonos();

                    model.addRow(new Object[]{
                            nombreCliente,
                            fechaCita,
                            "$" + String.format("%.2f", c.getCostoTotal()).replace(".", ","),
                            "$" + String.format("%.2f", abonado).replace(".", ","),
                            "$" + String.format("%.2f", pendiente).replace(".", ","),
                            progreso,
                            c.getEstado()
                    });
                    citasFiltradasMostradas.add(c);
                }
            }
        };

        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { actualizarTabla.run(); }
            @Override public void removeUpdate(DocumentEvent e) { actualizarTabla.run(); }
            @Override public void changedUpdate(DocumentEvent e) { actualizarTabla.run(); }
        });

        actualizarTabla.run();

        JPanel panelFooter = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnVer = new JButton("Registrar / Ver Abonos");
        btnVer.setBackground(colorTeal);
        btnVer.setForeground(Color.WHITE);
        btnVer.setFocusPainted(false);
        btnVer.setOpaque(true);
        btnVer.setBorderPainted(false);
        btnVer.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnVer.addActionListener(e -> {
            int row = tabla.getSelectedRow();
            if (row != -1 && row < citasFiltradasMostradas.size()) {
                mostrarModalRegistroAbonos(citasFiltradasMostradas.get(row), dialog, true);
            } else {
                JOptionPane.showMessageDialog(dialog, "Seleccione un registro.");
            }
        });
        panelFooter.add(btnVer);

        dialog.add(panelHeader, BorderLayout.NORTH);
        dialog.add(scroll, BorderLayout.CENTER);
        dialog.add(panelFooter, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    public void mostrarConsultaDeudas() {
        if (citaController == null) return;
        JDialog dialog = new JDialog(this, "Consulta de Deudas y Saldos Pendientes", true);
        dialog.setSize(1000, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel panelHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        panelHeader.setBackground(colorAzulOscuro);

        JLabel lblBusqueda = new JLabel("Buscar por Nombre del Cliente:");
        lblBusqueda.setForeground(Color.WHITE);
        lblBusqueda.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JTextField txtBuscar = new JTextField(22);
        txtBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        panelHeader.add(lblBusqueda);
        panelHeader.add(txtBuscar);

        JPanel panelCentro = new JPanel(new BorderLayout(10, 10));
        panelCentro.setBorder(new EmptyBorder(15, 15, 15, 15));
        panelCentro.setBackground(Color.WHITE);

        JPanel panelKPI = new JPanel(new GridLayout(1, 3, 15, 0));
        panelKPI.setBackground(Color.WHITE);

        JPanel cardGlobal = new JPanel(new GridLayout(2, 1));
        cardGlobal.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        cardGlobal.setBackground(Color.WHITE);
        JLabel lblGlobalTit = new JLabel("Deuda Total Sistema (Global)", SwingConstants.CENTER);
        lblGlobalTit.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblGlobalTit.setForeground(Color.GRAY);
        JLabel lblGlobalVal = new JLabel("$0,00", SwingConstants.CENTER);
        lblGlobalVal.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblGlobalVal.setForeground(Color.decode("#DC2626"));
        cardGlobal.add(lblGlobalTit);
        cardGlobal.add(lblGlobalVal);

        JPanel cardClienteSaldo = new JPanel(new GridLayout(2, 1));
        cardClienteSaldo.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        cardClienteSaldo.setBackground(Color.WHITE);
        JLabel lblClienteTit = new JLabel("Deuda Cliente Seleccionado", SwingConstants.CENTER);
        lblClienteTit.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblClienteTit.setForeground(Color.GRAY);
        JLabel lblClienteVal = new JLabel("$0,00", SwingConstants.CENTER);
        lblClienteVal.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblClienteVal.setForeground(Color.decode("#EF4444"));
        cardClienteSaldo.add(lblClienteTit);
        cardClienteSaldo.add(lblClienteVal);

        JPanel cardUltimoPago = new JPanel(new GridLayout(2, 1));
        cardUltimoPago.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        cardUltimoPago.setBackground(Color.WHITE);
        JLabel lblPagoTit = new JLabel("Fecha del Último Pago", SwingConstants.CENTER);
        lblPagoTit.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPagoTit.setForeground(Color.GRAY);
        JLabel lblPagoVal = new JLabel("Seleccione cliente", SwingConstants.CENTER);
        lblPagoVal.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblPagoVal.setForeground(colorAzulOscuro);
        cardUltimoPago.add(lblPagoTit);
        cardUltimoPago.add(lblPagoVal);

        panelKPI.add(cardGlobal);
        panelKPI.add(cardClienteSaldo);
        panelKPI.add(cardUltimoPago);

        String[] cols = {"Cliente", "Fecha Cita", "Costo Total", "Total Abonado", "Saldo Pendiente", "Cuotas", "Último Pago"};
        DefaultTableModel tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        JTable tablaDeudas = new JTable(tableModel);
        tablaDeudas.setRowHeight(32);
        tablaDeudas.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaDeudas.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tablaDeudas.getTableHeader().setBackground(Color.decode("#F1F5F9"));
        tablaDeudas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollTabla = new JScrollPane(tablaDeudas);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Lista de Clientes con Deudas Activas (Haga clic para seleccionar, doble clic para abonar)"));

        panelCentro.add(panelKPI, BorderLayout.NORTH);
        panelCentro.add(scrollTabla, BorderLayout.CENTER);

        List<Cita> citasFiltradasMostradas = new ArrayList<>();

        Runnable actualizarDatos = () -> {
            String filtro = txtBuscar.getText().trim().toLowerCase();
            List<Cita> todasLasCitas = citaController.obtenerCitasPorAbonos();
            List<Cliente> clientes = clienteController != null ? clienteController.obtenerTodos() : List.of();

            todasLasCitas.sort((c1, c2) -> {
                String f1 = c1.getFecha() != null ? c1.getFecha() : "";
                String f2 = c2.getFecha() != null ? c2.getFecha() : "";
                return f2.compareTo(f1);
            });

            tableModel.setRowCount(0);
            citasFiltradasMostradas.clear();

            double deudaGlobalSistema = 0.0;

            for (Cita c : todasLasCitas) {
                String nombreCliente = clientes.stream()
                        .filter(cl -> cl.getCedula().equals(c.getCedulaCliente()))
                        .map(Cliente::getNombre)
                        .findFirst()
                        .orElse(c.getCedulaCliente());

                double abonado = 0.0;
                String fechaUltimoPago = "-";
                List<Document> abonos = c.getAbonosRealizados();
                if (abonos != null && !abonos.isEmpty()) {
                    for (Document doc : abonos) {
                        if (doc.containsKey("monto")) abonado += doc.getDouble("monto");
                        if (doc.containsKey("fechaHora") && !doc.getString("fechaHora").isEmpty()) {
                            fechaUltimoPago = doc.getString("fechaHora");
                        } else if (doc.containsKey("fecha") && !doc.getString("fecha").isEmpty()) {
                            fechaUltimoPago = doc.getString("fecha");
                        }
                    }
                }

                double saldoPendiente = c.getCostoTotal() - abonado;
                int cuotasRealizadas = abonos != null ? abonos.size() : 0;

                if (saldoPendiente > 0.01 && cuotasRealizadas < c.getCantidadAbonos()) {
                    deudaGlobalSistema += saldoPendiente;

                    boolean coincide = filtro.isEmpty() ||
                            nombreCliente.toLowerCase().contains(filtro) ||
                            c.getCedulaCliente().toLowerCase().contains(filtro);

                    if (coincide) {
                        String cuotasStr = cuotasRealizadas + "/" + c.getCantidadAbonos();
                        tableModel.addRow(new Object[]{
                                nombreCliente,
                                c.getFecha(),
                                "$" + String.format("%.2f", c.getCostoTotal()).replace(".", ","),
                                "$" + String.format("%.2f", abonado).replace(".", ","),
                                "$" + String.format("%.2f", saldoPendiente).replace(".", ","),
                                cuotasStr,
                                fechaUltimoPago
                        });
                        citasFiltradasMostradas.add(c);
                    }
                }
            }

            lblGlobalVal.setText("$" + String.format("%.2f", deudaGlobalSistema).replace(".", ","));
            lblClienteVal.setText("$0,00");
            lblPagoVal.setText("Seleccione cliente");
        };

        Runnable calcularClienteSeleccionado = () -> {
            int row = tablaDeudas.getSelectedRow();
            if (row != -1 && row < tableModel.getRowCount()) {
                String saldoStr = tableModel.getValueAt(row, 4).toString();
                String ultimoPagoStr = tableModel.getValueAt(row, 6).toString();

                lblClienteVal.setText(saldoStr);
                lblPagoVal.setText(ultimoPagoStr.equals("-") ? "Sin pagos" : ultimoPagoStr);
            } else {
                lblClienteVal.setText("$0,00");
                lblPagoVal.setText("Seleccione cliente");
            }
        };

        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { actualizarDatos.run(); }
            @Override public void removeUpdate(DocumentEvent e) { actualizarDatos.run(); }
            @Override public void changedUpdate(DocumentEvent e) { actualizarDatos.run(); }
        });

        tablaDeudas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                calcularClienteSeleccionado.run();
                int row = tablaDeudas.getSelectedRow();
                if (row != -1 && row < citasFiltradasMostradas.size()) {
                    Cita citaSel = citasFiltradasMostradas.get(row);
                    String nomCliente = tableModel.getValueAt(row, 0).toString();
                    verificarYMostrarAlertaDeuda(citaSel.getCedulaCliente(), nomCliente);
                }
            }
        });

        tablaDeudas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = tablaDeudas.getSelectedRow();
                    if (row != -1 && row < citasFiltradasMostradas.size()) {
                        Cita citaSeleccionada = citasFiltradasMostradas.get(row);
                        mostrarModalRegistroAbonos(citaSeleccionada, dialog, false);
                        actualizarDatos.run();
                    }
                }
            }
        });

        actualizarDatos.run();

        dialog.add(panelHeader, BorderLayout.NORTH);
        dialog.add(panelCentro, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    public void mostrarModalRegistroAbonos(Cita cita, Window parentWindow, boolean recargarDirectorio) {
        JDialog dialog = new JDialog(parentWindow, "Detalle y Registro de Abonos", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(650, 560);
        dialog.setLocationRelativeTo(parentWindow);
        dialog.setLayout(new BorderLayout());

        double totalAbonado = cita.getAbonosRealizados().stream().mapToDouble(a -> a.getDouble("monto")).sum();
        double saldoPendiente = cita.getCostoTotal() - totalAbonado;
        boolean estaCompletada = saldoPendiente <= 0;

        List<Cliente> clientes = clienteController != null ? clienteController.obtenerTodos() : List.of();
        String nombreReal = clientes.stream()
                .filter(cl -> cl.getCedula().equals(cita.getCedulaCliente()))
                .map(Cliente::getNombre)
                .findFirst()
                .orElse(cita.getCedulaCliente());

        JPanel panelHeader = new JPanel();
        panelHeader.setLayout(new BoxLayout(panelHeader, BoxLayout.Y_AXIS));
        panelHeader.setBackground(colorAzulOscuro);
        panelHeader.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel lblTit = new JLabel("Cliente: " + nombreReal);
        lblTit.setForeground(Color.WHITE);
        lblTit.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JLabel lblEcuacion = new JLabel("Cálculo: $" + String.format("%.2f", cita.getCostoTotal()).replace(".", ",") + " - $" + String.format("%.2f", totalAbonado).replace(".", ",") + " = Saldo: $" + String.format("%.2f", saldoPendiente).replace(".", ","));
        lblEcuacion.setForeground(colorVerdePagado);
        lblEcuacion.setFont(new Font("Segoe UI", Font.BOLD, 14));

        panelHeader.add(lblTit);
        panelHeader.add(lblEcuacion);

        JPanel panelTarjetas = new JPanel(new GridLayout(1, cita.getCantidadAbonos(), 15, 0));
        panelTarjetas.setBorder(new EmptyBorder(20, 20, 20, 20));

        List<Document> abonosActuales = cita.getAbonosRealizados();

        for (int i = 0; i < cita.getCantidadAbonos(); i++) {
            boolean yaPagado = i < abonosActuales.size();
            Document datosAbono = yaPagado ? abonosActuales.get(i) : null;

            JPanel tarjeta = crearTarjetaAbono(cita, i + 1, yaPagado, datosAbono, estaCompletada, dialog, parentWindow, recargarDirectorio, saldoPendiente);
            panelTarjetas.add(tarjeta);
        }

        dialog.add(panelHeader, BorderLayout.NORTH);
        dialog.add(panelTarjetas, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private JPanel crearTarjetaAbono(Cita cita, int numAbono, boolean yaPagado, Document datos, boolean completada, JDialog dialogActual, Window parentWindow, boolean recargarDirectorio, double saldoPendiente) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new LineBorder(Color.LIGHT_GRAY, 1, true));
        panel.setBackground(Color.WHITE);

        JLabel lblTit = new JLabel("Abono " + numAbono);
        lblTit.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTit.setForeground(colorAzulOscuro);
        lblTit.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblEstado = new JLabel(yaPagado ? " PAGADO " : " PENDIENTE ");
        lblEstado.setOpaque(true);
        lblEstado.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblEstado.setBackground(yaPagado ? colorVerdePagado : Color.decode("#E2E8F0"));
        lblEstado.setForeground(yaPagado ? colorVerdeTexto : Color.decode("#475569"));
        lblEstado.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField txtMonto = new JTextField(yaPagado ? String.valueOf(datos.getDouble("monto")) : "");
        txtMonto.setMaximumSize(new Dimension(160, 32));
        txtMonto.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtMonto.setForeground(Color.BLACK);
        txtMonto.setDisabledTextColor(Color.BLACK);
        txtMonto.setBackground(Color.WHITE);
        txtMonto.setEditable(!yaPagado && !completada);

        JComboBox<String> cbMetodo = new JComboBox<>(new String[]{"Efectivo", "Transferencia"});
        if (yaPagado) cbMetodo.setSelectedItem(datos.getString("metodo"));
        cbMetodo.setMaximumSize(new Dimension(160, 32));
        cbMetodo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbMetodo.setForeground(Color.BLACK);
        cbMetodo.setBackground(Color.WHITE);
        cbMetodo.setEnabled(!yaPagado && !completada);

        String fechaVisible = yaPagado ? (datos.containsKey("fechaHora") ? datos.getString("fechaHora") : datos.getString("fecha")) : "Pendiente";
        JTextField txtFecha = new JTextField(fechaVisible);
        txtFecha.setMaximumSize(new Dimension(160, 32));
        txtFecha.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtFecha.setForeground(Color.BLACK);
        txtFecha.setDisabledTextColor(Color.BLACK);
        txtFecha.setBackground(Color.WHITE);
        txtFecha.setEditable(false);

        JButton btnGuardar = new JButton("Guardar Abono");
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnGuardar.setBackground(colorTeal);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);
        btnGuardar.setOpaque(true);
        btnGuardar.setBorderPainted(false);
        btnGuardar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnGuardar.addActionListener(e -> {
            if (yaPagado) {
                JOptionPane.showMessageDialog(panel, "Este abono ya se encuentra registrado y pagado.", "Abono Pagado", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            if (completada) {
                JOptionPane.showMessageDialog(panel, "El saldo total ya ha sido cubierto.", "Cliente al Día", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            try {
                double monto = Double.parseDouble(txtMonto.getText().trim().replace(",", "."));
                if (monto <= 0) {
                    JOptionPane.showMessageDialog(panel, "El monto debe ser mayor a 0.", "Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (numAbono == cita.getCantidadAbonos()) {
                    if (Math.abs(monto - saldoPendiente) > 0.01) {
                        JOptionPane.showMessageDialog(panel, "Al ser el último abono, el monto debe saldar la deuda restante exactamente: $" + String.format("%.2f", saldoPendiente).replace(".", ","), "Monto Inválido", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                } else {
                    if (monto >= saldoPendiente) {
                        JOptionPane.showMessageDialog(panel, "El abono no puede cubrir o superar el saldo total antes de la última cuota. Saldo actual: $" + String.format("%.2f", saldoPendiente).replace(".", ","), "Monto Excedido", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }

                if (citaController.registrarPagoAbono(cita.getId(), monto, cbMetodo.getSelectedItem().toString())) {
                    JOptionPane.showMessageDialog(panel, "Abono guardado exitosamente.");
                    dialogActual.dispose();

                    if (recargarDirectorio && parentWindow != null) {
                        parentWindow.dispose();
                        mostrarDirectorioAbonos();
                    }
                    if (onDatosActualizados != null) onDatosActualizados.run();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(panel, "Monto inválido. Ingrese solo números.");
            }
        });

        panel.add(Box.createVerticalStrut(12));
        panel.add(lblTit);
        panel.add(Box.createVerticalStrut(8));
        panel.add(lblEstado);
        panel.add(Box.createVerticalStrut(15));
        panel.add(new JLabel("Monto ($):"));
        panel.add(txtMonto);
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Método:"));
        panel.add(cbMetodo);
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Fecha/Hora:"));
        panel.add(txtFecha);
        panel.add(Box.createVerticalStrut(18));
        panel.add(btnGuardar);
        panel.add(Box.createVerticalStrut(12));

        return panel;
    }

    public DefaultTableModel getModeloCalendario() { return modeloTabla; }
    public void cargarCitasDelDia() { tablaCalendario.repaint(); }
    public String obtenerFechaPorColumna(int col) {
        if (col >= 1 && col < fechasSemana.length) return fechasSemana[col];
        return "";
    }
    public void setControladores(CitaController citaController, ClienteController clienteController) {
        this.citaController = citaController;
        this.clienteController = clienteController;
    }
    public void registrarAccionSemanaAnterior(ActionListener listener) { btnSemanaAnterior.addActionListener(listener); }
    public void registrarAccionSemanaSiguiente(ActionListener listener) { btnSemanaSiguiente.addActionListener(listener); }
    public void registrarAccionConsultarDeudas(ActionListener listener) { btnConsultarDeudas.addActionListener(listener); }

    public void escucharSeleccionCasilla(CasillaSeleccionadaListener listener) {
        tablaCalendario.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tablaCalendario.getSelectedRow();
                int col = tablaCalendario.getSelectedColumn();
                if (row != -1 && col > 0) {
                    String hora = (String) modeloTabla.getValueAt(row, 0);
                    String fecha = obtenerFechaPorColumna(col);
                    Object contenido = modeloTabla.getValueAt(row, col);
                    if (contenido == null || contenido.toString().trim().isEmpty()) {
                        listener.onSeleccion(fecha, hora, null);
                    } else {
                        Cita citaEncontrada = null;
                        if (citaController != null) {
                            for (Cita c : citaController.obtenerCitasPorFecha(fecha)) {
                                if (c.getHora() != null) {
                                    String horaCitaPadded = c.getHora().length() == 4 ? "0" + c.getHora() : c.getHora();
                                    if (horaCitaPadded.startsWith(hora.substring(0, 2))) {
                                        citaEncontrada = c;
                                        break;
                                    }
                                }
                            }
                        }
                        listener.onSeleccion(fecha, hora, citaEncontrada);
                    }
                }
            }
        });
    }

    public void limpiarCitas() {
        citasPagadas.clear();
        citasAbono.clear();
        for (int r = 0; r < modeloTabla.getRowCount(); r++) {
            for (int c = 1; c < modeloTabla.getColumnCount(); c++) {
                modeloTabla.setValueAt("", r, c);
            }
        }
    }

    public void marcarCitaComoPagada(int fila, int columna) {
        citasPagadas.add(fila + "_" + columna);
        tablaCalendario.repaint();
    }

    public void marcarCitaComoAbono(int fila, int columna) {
        citasAbono.add(fila + "_" + columna);
        tablaCalendario.repaint();
    }

    public void verificarYMostrarAlertaDeuda(String cedulaCliente, String nombreCliente) {
        if (cedulaCliente == null || cedulaCliente.trim().isEmpty()) return;
        try {
            DeudaDAO deudaDAO = new DeudaDAO(MongoDBConfig.getDatabase());
            DeudaDAO.ResumenDeudaCliente resumen = deudaDAO.obtenerResumenDeuda(cedulaCliente);
            if (resumen != null && resumen.saldoPendiente > 0.01) {
                mostrarAlertaDeudaPendiente(nombreCliente != null ? nombreCliente : cedulaCliente, resumen.saldoPendiente);
            }
        } catch (Exception ex) {}
    }

    public void mostrarAlertaDeudaPendiente(String nombreCliente, double saldoPendiente) {
        JDialog modalAlerta = new JDialog(this, "Alerta de Saldo Pendiente", true);
        modalAlerta.setSize(420, 220);
        modalAlerta.setLocationRelativeTo(this);
        modalAlerta.setLayout(new BorderLayout());

        JPanel panelCentral = new JPanel();
        panelCentral.setLayout(new BoxLayout(panelCentral, BoxLayout.Y_AXIS));
        panelCentral.setBackground(Color.decode("#FEF3C7"));
        panelCentral.setBorder(new EmptyBorder(20, 25, 15, 25));

        JLabel lblIconoTitulo = new JLabel("VALORES PENDIENTES");
        lblIconoTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblIconoTitulo.setForeground(Color.decode("#92400E"));
        lblIconoTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        String mensajeHtml = "<html><center>El cliente <b>" + nombreCliente + "</b> registra un saldo pendiente acumulado de:<br><br>"
                + "<font size='5' color='#DC2626'><b>$" + String.format("%.2f", saldoPendiente).replace(".", ",") + "</b></font></center></html>";

        JLabel lblMensaje = new JLabel(mensajeHtml);
        lblMensaje.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblMensaje.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelCentral.add(lblIconoTitulo);
        panelCentral.add(Box.createVerticalStrut(15));
        panelCentral.add(lblMensaje);

        JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBoton.setBackground(Color.decode("#FEF3C7"));

        JButton btnEntendido = new JButton("Entendido / Continuar");
        btnEntendido.setBackground(Color.decode("#D97706"));
        btnEntendido.setForeground(Color.WHITE);
        btnEntendido.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnEntendido.setFocusPainted(false);
        btnEntendido.setOpaque(true);
        btnEntendido.setBorderPainted(false);
        btnEntendido.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEntendido.addActionListener(e -> modalAlerta.dispose());

        panelBoton.add(btnEntendido);

        modalAlerta.add(panelCentral, BorderLayout.CENTER);
        modalAlerta.add(panelBoton, BorderLayout.SOUTH);
        modalAlerta.setVisible(true);
    }

    public void mostrarPerfilCliente(Cliente cliente, Cita cita, Servicio servicio, Consumer<String> callback) {
        String cedula = (cliente != null) ? cliente.getCedula() : (cita != null ? cita.getCedulaCliente() : null);
        String nombreCliente = (cliente != null && cliente.getNombre() != null) ? cliente.getNombre() : "Cliente";

        if (cedula != null) {
            verificarYMostrarAlertaDeuda(cedula, nombreCliente);
        }

        JDialog dialog = new JDialog(this, "Información del Cliente", true);
        dialog.setSize(380, 560);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        Color colorRojo = Color.decode("#EF4444");

        JPanel panelHeader = new JPanel();
        panelHeader.setLayout(new BoxLayout(panelHeader, BoxLayout.Y_AXIS));
        panelHeader.setBackground(colorAzulOscuro);
        panelHeader.setBorder(new EmptyBorder(20, 20, 20, 20));

        String inicial = nombreCliente.isEmpty() ? "?" : nombreCliente.substring(0, 1).toUpperCase();

        JLabel lblAvatar = new JLabel(inicial, SwingConstants.CENTER);
        lblAvatar.setOpaque(true);
        lblAvatar.setBackground(Color.WHITE);
        lblAvatar.setForeground(colorAzulOscuro);
        lblAvatar.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblAvatar.setPreferredSize(new Dimension(64, 64));
        lblAvatar.setMaximumSize(new Dimension(64, 64));
        lblAvatar.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblNombre = new JLabel(nombreCliente);
        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblNombre.setForeground(Color.WHITE);
        lblNombre.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelHeader.add(lblAvatar);
        panelHeader.add(Box.createVerticalStrut(10));
        panelHeader.add(lblNombre);

        JPanel panelDetalles = new JPanel();
        panelDetalles.setLayout(new BoxLayout(panelDetalles, BoxLayout.Y_AXIS));
        panelDetalles.setBackground(Color.decode("#F8FAFC"));
        panelDetalles.setBorder(new EmptyBorder(20, 25, 20, 25));

        String cedulaVis = (cliente != null) ? cliente.getCedula() : (cita != null ? cita.getCedulaCliente() : "N/A");
        String telefono = "N/A";
        if (cliente != null) {
            try {
                telefono = (String) cliente.getClass().getMethod("getTelefono").invoke(cliente);
            } catch (Exception ex) {
                telefono = "N/A";
            }
        }

        agregarFilaDetalle(panelDetalles, "Cédula:", cedulaVis);
        agregarFilaDetalle(panelDetalles, "Teléfono:", telefono);
        agregarFilaDetalle(panelDetalles, "Fecha:", cita != null ? cita.getFecha() : "N/A");
        agregarFilaDetalle(panelDetalles, "Hora:", cita != null ? cita.getHora() : "N/A");
        agregarFilaDetalle(panelDetalles, "Personas:", cita != null ? String.valueOf(cita.getNumPersonas()) : "1");

        boolean esPagoPorAbonos = cita != null && "Pago por Abonos".equals(cita.getTipoPago());

        if (esPagoPorAbonos) {
            panelDetalles.add(Box.createVerticalStrut(10));
            agregarFilaDetalle(panelDetalles, "Tipo de Pago:", "Por Abonos (" + cita.getCantidadAbonos() + " cuotas)");
        }

        if (servicio != null) {
            panelDetalles.add(Box.createVerticalStrut(10));
            JSeparator sep = new JSeparator();
            sep.setMaximumSize(new Dimension(320, 2));
            panelDetalles.add(sep);
            panelDetalles.add(Box.createVerticalStrut(10));

            double totalAbonado = 0.0;
            if (esPagoPorAbonos && cita != null && cita.getAbonosRealizados() != null) {
                totalAbonado = cita.getAbonosRealizados().stream().mapToDouble(a -> a.getDouble("monto")).sum();
            } else {
                totalAbonado = servicio.getCosto();
            }

            double saldoRestante = (cita != null) ? (cita.getCostoTotal() - totalAbonado) : 0.0;
            boolean pagadoCompleto = !esPagoPorAbonos || (cita != null && saldoRestante <= 0.0);

            String textoEstado;
            Color bgEstado, fgEstado;

            if (pagadoCompleto) {
                textoEstado = "  ✓ SERVICIO PAGADO  ";
                bgEstado = colorVerdePagado;
                fgEstado = colorVerdeTexto;
            } else {
                int cuotasPagadas = cita.getAbonosRealizados().size();
                textoEstado = "  ⏳ ABONANDO: " + cuotasPagadas + " DE " + cita.getCantidadAbonos() + " CUOTAS  ";
                bgEstado = colorCremaAbono;
                fgEstado = colorCremaTexto;
            }

            JLabel lblEstado = new JLabel(textoEstado);
            lblEstado.setOpaque(true);
            lblEstado.setBackground(bgEstado);
            lblEstado.setForeground(fgEstado);
            lblEstado.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lblEstado.setAlignmentX(Component.CENTER_ALIGNMENT);

            panelDetalles.add(lblEstado);
            panelDetalles.add(Box.createVerticalStrut(10));

            agregarFilaDetalle(panelDetalles, "Servicio:", servicio.getTipoServicio());
            agregarFilaDetalle(panelDetalles, "Monto Pagado:", "$" + String.format("%.2f", totalAbonado).replace(".", ","));
        }

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        panelBotones.setBackground(Color.WHITE);

        if (servicio == null) {
            if (esPagoPorAbonos) {
                JButton btnAbonar = crearBotonModal("Registrar Abono", colorTeal);
                btnAbonar.addActionListener(e -> {
                    dialog.dispose();
                    mostrarModalRegistroAbonos(cita, this, false);
                });
                panelBotones.add(btnAbonar);
            } else {
                JButton btnServicio = crearBotonModal("Servicio", colorTeal);
                btnServicio.addActionListener(e -> {
                    dialog.dispose();
                    callback.accept("SERVICIO");
                });
                panelBotones.add(btnServicio);
            }
        }

        JButton btnReagendar = crearBotonModal("Reagendar", colorAzulOscuro);
        btnReagendar.addActionListener(e -> {
            dialog.dispose();
            callback.accept("REAGENDAR");
        });

        JButton btnCancelar = crearBotonModal("Cancelar Cita", colorRojo);
        btnCancelar.addActionListener(e -> {
            dialog.dispose();
            callback.accept("CANCELAR");
        });

        panelBotones.add(btnReagendar);
        panelBotones.add(btnCancelar);

        dialog.add(panelHeader, BorderLayout.NORTH);
        dialog.add(panelDetalles, BorderLayout.CENTER);
        dialog.add(panelBotones, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private JButton crearBotonModal(String texto, Color bg) {
        JButton btn = new JButton(texto);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void agregarFilaDetalle(JPanel container, String titulo, String valor) {
        JPanel fila = new JPanel(new BorderLayout());
        fila.setOpaque(false);
        fila.setMaximumSize(new Dimension(320, 25));

        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTit.setForeground(colorAzulOscuro);

        JLabel lblVal = new JLabel(valor);
        lblVal.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblVal.setForeground(Color.decode("#334155"));

        fila.add(lblTit, BorderLayout.WEST);
        fila.add(lblVal, BorderLayout.EAST);

        container.add(fila);
        container.add(Box.createVerticalStrut(6));
    }
}