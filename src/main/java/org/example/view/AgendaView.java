package org.example.view;

import org.bson.Document;
import org.example.controller.CitaController;
import org.example.controller.ClienteController;
import org.example.model.Cita;
import org.example.model.Cliente;
import org.example.model.Servicio;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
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
    private JButton btnRegresar;
    private JButton btnHistorial;
    private JButton btnGestionAbonos;
    private JButton btnSemanaAnterior;
    private JButton btnSemanaSiguiente;

    private CitaController citaController;
    private ClienteController clienteController;
    private Runnable onDatosActualizados;

    private Set<String> citasPagadas = new HashSet<>();
    private Set<String> citasAbono = new HashSet<>();

    private final Color colorAzulOscuro = Color.decode("#153462");
    private final Color colorVerdePagado = Color.decode("#D1FAE5");
    private final Color colorVerdeTexto = Color.decode("#065F46");
    private final Color colorCremaAbono = Color.decode("#FEF3C7");
    private final Color colorCremaTexto = Color.decode("#92400E");
    private final Color colorTeal = Color.decode("#4FA095");

    private LocalDate fechaInicioSemana;
    private String[] fechasSemana = new String[8];

    public AgendaView() {
        setTitle("Dashboard de Citas - Agenda Profesional");
        setSize(1150, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        fechaInicioSemana = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        JPanel panelLateral = new JPanel();
        panelLateral.setBackground(colorAzulOscuro);
        panelLateral.setPreferredSize(new Dimension(220, 680));
        panelLateral.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 20));
        panelLateral.setBorder(new EmptyBorder(25, 10, 20, 10));

        JLabel lblMenu = new JLabel("Menú Principal");
        lblMenu.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblMenu.setForeground(Color.WHITE);
        panelLateral.add(lblMenu);

        btnHistorial = crearBotonMenu("Historial Reportes", colorTeal);
        btnGestionAbonos = crearBotonMenu("Gestión de Abonos", colorTeal);
        btnRegresar = crearBotonMenu("Regresar al Inicio", Color.WHITE);
        btnRegresar.setForeground(colorAzulOscuro);

        panelLateral.add(btnHistorial);
        panelLateral.add(btnGestionAbonos);
        panelLateral.add(btnRegresar);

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

        String[] horas = {"06:00", "07:00", "08:00", "09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00", "17:00", "18:00"};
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
        actualizarNombresColumnas();
    }

    private JButton crearBotonMenu(String texto, Color bg) {
        JButton btn = new JButton(texto);
        btn.setBackground(bg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(180, 42));
        return btn;
    }

    private JButton crearBotonNavegacion(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(Color.decode("#F1F5F9"));
        btn.setForeground(colorAzulOscuro);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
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
        btnConfirmar.addActionListener(e -> { dialog.dispose(); callback.accept(true); });

        JButton btnCancelar = new JButton("Cancelar");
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

        JDialog dialog = new JDialog(this, "Control de Abonos", true);
        dialog.setSize(900, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel panelHeader = new JPanel();
        panelHeader.setBackground(colorAzulOscuro);
        panelHeader.setBorder(new EmptyBorder(15, 20, 15, 20));
        JLabel lblHeader = new JLabel("Directorio de Control de Abonos");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblHeader.setForeground(Color.WHITE);
        panelHeader.add(lblHeader);

        String[] columnas = {"Cliente", "Fecha Cita", "Costo Total", "Abonado", "Pendiente", "Progreso", "Estado"};
        DefaultTableModel model = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        for (Cita c : citasConAbonos) {
            String nombreCliente = clientes.stream()
                    .filter(cl -> cl.getCedula().equals(c.getCedulaCliente()))
                    .map(Cliente::getNombre)
                    .findFirst()
                    .orElse(c.getCedulaCliente());

            double abonado = c.getAbonosRealizados().stream().mapToDouble(a -> a.getDouble("monto")).sum();
            double pendiente = c.getCostoTotal() - abonado;
            String progreso = c.getAbonosRealizados().size() + "/" + c.getCantidadAbonos();
            model.addRow(new Object[]{nombreCliente, c.getFecha(), "$" + c.getCostoTotal(), "$" + abonado, "$" + pendiente, progreso, c.getEstado()});
        }

        JTable tabla = new JTable(model);
        tabla.setRowHeight(30);
        JScrollPane scroll = new JScrollPane(tabla);

        JPanel panelFooter = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnVer = new JButton("Registrar / Ver Abonos");
        btnVer.setBackground(colorTeal);
        btnVer.setForeground(Color.WHITE);
        btnVer.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnVer.addActionListener(e -> {
            int row = tabla.getSelectedRow();
            if (row != -1) {
                mostrarModalRegistroAbonos(citasConAbonos.get(row), dialog, true);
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

        JLabel lblEcuacion = new JLabel("Cálculo: $" + cita.getCostoTotal() + " - $" + totalAbonado + " = Saldo: $" + saldoPendiente);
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

        // MONTO: Letras negras e intensas
        JTextField txtMonto = new JTextField(yaPagado ? String.valueOf(datos.getDouble("monto")) : "");
        txtMonto.setMaximumSize(new Dimension(160, 32));
        txtMonto.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtMonto.setForeground(Color.BLACK);
        txtMonto.setDisabledTextColor(Color.BLACK);
        txtMonto.setBackground(Color.WHITE);
        txtMonto.setEditable(!yaPagado && !completada); // Bloquea edición si ya pagó, pero mantiene visualización nítida

        // MÉTODO: Totalmente visible y nítido
        JComboBox<String> cbMetodo = new JComboBox<>(new String[]{"Efectivo", "Transferencia"});
        if (yaPagado) cbMetodo.setSelectedItem(datos.getString("metodo"));
        cbMetodo.setMaximumSize(new Dimension(160, 32));
        cbMetodo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbMetodo.setForeground(Color.BLACK);
        cbMetodo.setBackground(Color.WHITE);

        // FECHA/HORA: Letras negras y legibles
        String fechaVisible = yaPagado ? datos.getString("fechaHora") : "Pendiente";
        JTextField txtFecha = new JTextField(fechaVisible);
        txtFecha.setMaximumSize(new Dimension(160, 32));
        txtFecha.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtFecha.setForeground(Color.BLACK);
        txtFecha.setDisabledTextColor(Color.BLACK);
        txtFecha.setBackground(Color.WHITE);
        txtFecha.setEditable(false); // Solo lectura pero con contraste 100%

        // BOTÓN: Color turquesa con texto blanco brillante siempre visible
        JButton btnGuardar = new JButton("Guardar Abono");
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnGuardar.setBackground(colorTeal);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);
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
                double monto = Double.parseDouble(txtMonto.getText().trim());
                if (monto <= 0) {
                    JOptionPane.showMessageDialog(panel, "El monto debe ser mayor a 0.", "Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (numAbono == cita.getCantidadAbonos()) {
                    if (monto != saldoPendiente) {
                        JOptionPane.showMessageDialog(panel, "Al ser el último abono, el monto debe saldar la deuda restante exactamente: $" + saldoPendiente, "Monto Inválido", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                } else {
                    if (monto >= saldoPendiente) {
                        JOptionPane.showMessageDialog(panel, "El abono no puede cubrir o superar el saldo total antes de la última cuota. Saldo actual: $" + saldoPendiente, "Monto Excedido", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }

                if (citaController.registrarPagoAbono(cita.getId(), monto, cbMetodo.getSelectedItem().toString())) {
                    JOptionPane.showMessageDialog(panel, "Abono guardado exitosamente.");
                    dialogActual.dispose();

                    if (recargarDirectorio && parentWindow != null) {
                        parentWindow.dispose();
                        mostrarDirectorioAbonos();
                        if (onDatosActualizados != null) onDatosActualizados.run();
                    } else {
                        if (onDatosActualizados != null) onDatosActualizados.run();
                    }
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
    public void registrarAccionRegresar(ActionListener listener) { btnRegresar.addActionListener(listener); }
    public void registrarAccionHistorial(ActionListener listener) { btnHistorial.addActionListener(listener); }
    public void registrarAccionSemanaAnterior(ActionListener listener) { btnSemanaAnterior.addActionListener(listener); }
    public void registrarAccionSemanaSiguiente(ActionListener listener) { btnSemanaSiguiente.addActionListener(listener); }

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
                                if (c.getHora() != null && c.getHora().startsWith(hora.substring(0, 2))) { citaEncontrada = c; break; }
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

    public void mostrarPerfilCliente(Cliente cliente, Cita cita, Servicio servicio, Consumer<String> callback) {
        JDialog dialog = new JDialog(this, "Información del Cliente", true);
        dialog.setSize(380, 560);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        Color colorRojo = Color.decode("#EF4444");

        JPanel panelHeader = new JPanel();
        panelHeader.setLayout(new BoxLayout(panelHeader, BoxLayout.Y_AXIS));
        panelHeader.setBackground(colorAzulOscuro);
        panelHeader.setBorder(new EmptyBorder(20, 20, 20, 20));

        String nombreCliente = (cliente != null && cliente.getNombre() != null) ? cliente.getNombre() : "Cliente";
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

        String cedula = (cliente != null) ? cliente.getCedula() : (cita != null ? cita.getCedulaCliente() : "N/A");
        String telefono = "N/A";
        if (cliente != null) {
            try {
                telefono = (String) cliente.getClass().getMethod("getTelefono").invoke(cliente);
            } catch (Exception ex) {
                telefono = "N/A";
            }
        }

        agregarFilaDetalle(panelDetalles, "Cédula:", cedula);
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
            agregarFilaDetalle(panelDetalles, "Monto Pagado:", "$" + String.format("%.2f", totalAbonado).replace(",", "."));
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

    private void agregarFilaDetalle(JPanel container, String titulo, String valor) {
        JPanel fila = new JPanel(new BorderLayout());
        fila.setOpaque(false);
        fila.setMaximumSize(new Dimension(320, 24));

        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTit.setForeground(Color.decode("#475569"));

        JLabel lblVal = new JLabel(valor != null ? valor : "N/A");
        lblVal.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblVal.setForeground(Color.decode("#0F172A"));

        fila.add(lblTit, BorderLayout.WEST);
        fila.add(lblVal, BorderLayout.EAST);

        container.add(fila);
        container.add(Box.createVerticalStrut(6));
    }

    private JButton crearBotonModal(String texto, Color bg) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}