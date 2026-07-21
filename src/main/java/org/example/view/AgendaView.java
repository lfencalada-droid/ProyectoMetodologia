package org.example.view;

import org.example.controller.CitaController;
import org.example.controller.ClienteController;
import org.example.model.Cita;
import org.example.model.Cliente;
import org.example.model.Servicio;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
    private JLabel lblTitulo;
    private JButton btnRegresar;
    private JButton btnHistorial;

    private CitaController citaController;
    private ClienteController clienteController;

    private Set<String> citasPagadas = new HashSet<>();

    private final Color colorAzulOscuro = Color.decode("#153462");
    private final Color colorVerdePagado = Color.decode("#D1FAE5");
    private final Color colorVerdeTexto = Color.decode("#065F46");
    private final Color colorTeal = Color.decode("#4FA095");

    private final String[] fechasSemana = {
            "", "2026-07-20", "2026-07-21", "2026-07-22", "2026-07-23", "2026-07-24", "2026-07-25", "2026-07-26"
    };

    public AgendaView() {
        setTitle("Dashboard de Citas - Agenda Profesional");
        setSize(1100, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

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
        btnRegresar = crearBotonMenu("Regresar al Inicio", Color.WHITE);
        btnRegresar.setForeground(colorAzulOscuro);

        panelLateral.add(btnHistorial);
        panelLateral.add(btnRegresar);

        // Panel Central
        JPanel panelCentral = new JPanel(new BorderLayout());
        panelCentral.setBackground(Color.WHITE);

        JPanel panelHeader = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 15));
        panelHeader.setBackground(Color.WHITE);

        lblTitulo = new JLabel("Calendario de Citas");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setForeground(colorAzulOscuro);
        panelHeader.add(lblTitulo);

        String[] columnas = {
                "Hora",
                "<html><center><font size='4'><b>Lunes</b></font><br><font size='3' color='#153462'>20/07/2026</font></center></html>",
                "<html><center><font size='4'><b>Martes</b></font><br><font size='3' color='#153462'>21/07/2026</font></center></html>",
                "<html><center><font size='4'><b>Miércoles</b></font><br><font size='3' color='#153462'>22/07/2026</font></center></html>",
                "<html><center><font size='4'><b>Jueves</b></font><br><font size='3' color='#153462'>23/07/2026</font></center></html>",
                "<html><center><font size='4'><b>Viernes</b></font><br><font size='3' color='#153462'>24/07/2026</font></center></html>",
                "<html><center><font size='4'><b>Sábado</b></font><br><font size='3' color='#153462'>25/07/2026</font></center></html>",
                "<html><center><font size='4'><b>Domingo</b></font><br><font size='3' color='#153462'>26/07/2026</font></center></html>"
        };

        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        String[] horas = {"06:00", "07:00", "08:00", "09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00", "17:00", "18:00"};
        for (String h : horas) {
            modeloTabla.addRow(new Object[]{h, "", "", "", "", "", "", ""});
        }

        tablaCalendario = new JTable(modeloTabla);
        tablaCalendario.setRowHeight(45);
        tablaCalendario.getTableHeader().setPreferredSize(new Dimension(0, 50));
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
                        String claveCita = row + "_" + col;
                        if (citasPagadas.contains(claveCita)) {
                            c.setBackground(colorVerdePagado);
                            c.setForeground(colorVerdeTexto);
                            c.setFont(new Font("Segoe UI", Font.BOLD, 15));
                        } else {
                            c.setBackground(Color.WHITE);
                            c.setForeground(Color.BLACK);
                            c.setFont(new Font("Segoe UI", Font.BOLD, 14));
                        }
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

    public void mostrarConfirmacionAgendar(String fecha, String hora, Consumer<Boolean> callback) {
        JDialog dialog = new JDialog(this, "Agendar Cita", true);
        dialog.setSize(380, 220);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel panelContenido = new JPanel();
        panelContenido.setLayout(new BoxLayout(panelContenido, BoxLayout.Y_AXIS));
        panelContenido.setBorder(new EmptyBorder(20, 25, 15, 25));
        panelContenido.setBackground(Color.WHITE);

        JLabel lblTituloDiag = new JLabel("¿Desea agendar cita?");
        lblTituloDiag.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTituloDiag.setForeground(colorAzulOscuro);
        lblTituloDiag.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblFecha = new JLabel("Fecha: " + fecha);
        lblFecha.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblFecha.setForeground(Color.decode("#475569"));
        lblFecha.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblHora = new JLabel("Hora: " + hora);
        lblHora.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblHora.setForeground(Color.decode("#475569"));
        lblHora.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelContenido.add(lblTituloDiag);
        panelContenido.add(Box.createRigidArea(new Dimension(0, 10)));
        panelContenido.add(lblFecha);
        panelContenido.add(Box.createRigidArea(new Dimension(0, 4)));
        panelContenido.add(lblHora);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        panelBotones.setBackground(Color.decode("#F8FAFC"));

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setBackground(Color.decode("#EF4444"));
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCancelar.setFocusPainted(false);

        JButton btnConfirmar = new JButton("Agendar");
        btnConfirmar.setBackground(colorTeal);
        btnConfirmar.setForeground(Color.WHITE);
        btnConfirmar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnConfirmar.setFocusPainted(false);

        btnConfirmar.addActionListener(e -> { dialog.dispose(); callback.accept(true); });
        btnCancelar.addActionListener(e -> { dialog.dispose(); callback.accept(false); });

        panelBotones.add(btnCancelar);
        panelBotones.add(btnConfirmar);

        dialog.add(panelContenido, BorderLayout.CENTER);
        dialog.add(panelBotones, BorderLayout.SOUTH);
        dialog.setVisible(true);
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

        if (servicio != null) {
            panelDetalles.add(Box.createVerticalStrut(10));
            JSeparator sep = new JSeparator();
            sep.setMaximumSize(new Dimension(320, 2));
            panelDetalles.add(sep);
            panelDetalles.add(Box.createVerticalStrut(10));

            JLabel lblEstado = new JLabel("  ✓ SERVICIO PAGADO  ");
            lblEstado.setOpaque(true);
            lblEstado.setBackground(colorVerdePagado);
            lblEstado.setForeground(colorVerdeTexto);
            lblEstado.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lblEstado.setAlignmentX(Component.CENTER_ALIGNMENT);

            panelDetalles.add(lblEstado);
            panelDetalles.add(Box.createVerticalStrut(10));

            agregarFilaDetalle(panelDetalles, "Servicio:", servicio.getTipoServicio());
            agregarFilaDetalle(panelDetalles, "Monto Pagado:", "$" + String.format("%.2f", servicio.getCosto()));
        }

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        panelBotones.setBackground(Color.WHITE);

        if (servicio == null) {
            JButton btnServicio = crearBotonModal("Servicio", colorTeal);
            btnServicio.addActionListener(e -> {
                dialog.dispose();
                callback.accept("SERVICIO");
            });
            panelBotones.add(btnServicio);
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

    public DefaultTableModel getModeloCalendario() { return modeloTabla; }

    public void actualizarFechasHeader() { tablaCalendario.getTableHeader().repaint(); }

    public void limpiarCitas() {
        citasPagadas.clear();
        for (int r = 0; r < modeloTabla.getRowCount(); r++) {
            for (int c = 1; c < modeloTabla.getColumnCount(); c++) {
                modeloTabla.setValueAt("", r, c);
            }
        }
    }

    public void cargarCitasDelDia() { tablaCalendario.repaint(); }

    public String obtenerFechaPorColumna(int col) {
        if (col >= 1 && col < fechasSemana.length) {
            return fechasSemana[col];
        }
        return "";
    }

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
                            List<Cita> citas = citaController.obtenerCitasPorFecha(fecha);
                            for (Cita c : citas) {
                                if (c.getHora() != null && c.getHora().startsWith(hora.substring(0, 2))) {
                                    citaEncontrada = c;
                                    break;
                                }
                            }
                        }
                        listener.onSeleccion(fecha, hora, citaEncontrada);
                    }
                }
            }
        });
    }

    public void setControladores(CitaController citaController, ClienteController clienteController) {
        this.citaController = citaController;
        this.clienteController = clienteController;
    }

    public void registrarAccionRegresar(ActionListener listener) { btnRegresar.addActionListener(listener); }
    public void registrarAccionHistorial(ActionListener listener) { btnHistorial.addActionListener(listener); }

    public void marcarCitaComoPagada(int fila, int columna) {
        citasPagadas.add(fila + "_" + columna);
        tablaCalendario.repaint();
    }
}