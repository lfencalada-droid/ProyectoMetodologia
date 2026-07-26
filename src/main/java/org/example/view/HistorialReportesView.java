package org.example.view;

import org.example.controller.CitaController;
import org.example.controller.ClienteController;
import org.example.model.Cliente;
import org.example.model.Servicio;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;

public class HistorialReportesView extends JFrame {

    private JTable tablaHistorial;
    private DefaultTableModel modeloHistorial;
    private JComboBox<String> comboFiltro;
    private JButton btnExportarExcel;
    private JLabel lblResumenDiario;
    private JLabel lblTotalIngresos;

    private final CitaController citaController;
    private final ClienteController clienteController;

    private final Color colorPrimario = Color.decode("#153462");
    private final Color colorTeal = Color.decode("#4FA095");
    private final Color colorVerdeExcel = Color.decode("#16A34A");
    private final Color colorFondo = Color.decode("#F8FAFC");

    public HistorialReportesView(CitaController citaController, ClienteController clienteController) {
        this.citaController = citaController;
        this.clienteController = clienteController;

        setTitle("Historial de Servicios e Ingresos Financieros");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panelPrincipal = new JPanel(new BorderLayout(15, 15));
        panelPrincipal.setBackground(colorFondo);
        panelPrincipal.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(colorFondo);

        JLabel lblTitulo = new JLabel("Historial de Servicios e Ingresos");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(colorPrimario);

        JPanel panelControlesHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelControlesHeader.setOpaque(false);

        comboFiltro = new JComboBox<>(new String[]{
                "Todos los Registros", "Hoy", "Esta Semana", "Este Mes", "Este Año"
        });
        comboFiltro.setFont(new Font("Segoe UI", Font.BOLD, 12));
        comboFiltro.setPreferredSize(new Dimension(170, 34));
        comboFiltro.addActionListener(e -> cargarDatosHistorial());

        btnExportarExcel = new JButton("Exportar a Excel");
        btnExportarExcel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnExportarExcel.setBackground(colorVerdeExcel);
        btnExportarExcel.setForeground(Color.WHITE);
        btnExportarExcel.setOpaque(true);
        btnExportarExcel.setContentAreaFilled(true);
        btnExportarExcel.setBorderPainted(false);
        btnExportarExcel.setFocusPainted(false);
        btnExportarExcel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExportarExcel.setPreferredSize(new Dimension(160, 34));
        btnExportarExcel.addActionListener(e -> exportarAExcel());

        panelControlesHeader.add(comboFiltro);
        panelControlesHeader.add(btnExportarExcel);

        panelHeader.add(lblTitulo, BorderLayout.WEST);
        panelHeader.add(panelControlesHeader, BorderLayout.EAST);

        String[] columnas = {"Cédula / Cliente", "Nombre", "Servicio Brindado", "Costo ($)", "Fecha", "Hora"};
        modeloHistorial = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaHistorial = new JTable(modeloHistorial);
        tablaHistorial.setRowHeight(38);

        JTableHeader header = tablaHistorial.getTableHeader();
        header.setPreferredSize(new Dimension(0, 42));
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = new JLabel(value != null ? value.toString() : "", SwingConstants.CENTER);
                lbl.setOpaque(true);
                lbl.setBackground(colorPrimario);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, Color.decode("#0F2545")));
                return lbl;
            }
        });

        tablaHistorial.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaHistorial.setGridColor(Color.decode("#E2E8F0"));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < tablaHistorial.getColumnCount(); i++) {
            tablaHistorial.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane scrollTabla = new JScrollPane(tablaHistorial);
        scrollTabla.getViewport().setBackground(Color.WHITE);
        scrollTabla.setBorder(BorderFactory.createLineBorder(Color.decode("#E2E8F0")));

        JPanel panelInferior = new JPanel(new GridLayout(2, 1, 5, 5));
        panelInferior.setBackground(Color.WHITE);
        panelInferior.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#CBD5E1")),
                new EmptyBorder(12, 15, 12, 15)
        ));

        lblResumenDiario = new JLabel("Resumen del Periodo");
        lblResumenDiario.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblResumenDiario.setForeground(colorPrimario);

        lblTotalIngresos = new JLabel("Ingreso Total Acumulado: $0.00 USD");
        lblTotalIngresos.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalIngresos.setForeground(colorTeal);

        panelInferior.add(lblResumenDiario);
        panelInferior.add(lblTotalIngresos);

        panelPrincipal.add(panelHeader, BorderLayout.NORTH);
        panelPrincipal.add(scrollTabla, BorderLayout.CENTER);
        panelPrincipal.add(panelInferior, BorderLayout.SOUTH);

        add(panelPrincipal);

        cargarDatosHistorial();
    }

    private void cargarDatosHistorial() {
        modeloHistorial.setRowCount(0);
        if (citaController == null || clienteController == null) return;

        List<Servicio> servicios = citaController.obtenerTodosLosServicios();
        List<Cliente> clientes = clienteController.obtenerTodos();

        String filtro = (String) comboFiltro.getSelectedItem();
        LocalDate hoy = LocalDate.now();

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String fechaHoyStr = hoy.format(fmt);
        String mesHoyStr = hoy.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        String anioHoyStr = String.valueOf(hoy.getYear());

        int semanaHoy = hoy.get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear());

        double totalAcumulado = 0.0;

        for (Servicio s : servicios) {
            String fechaServicioStr = s.getFecha() != null ? s.getFecha() : "";

            if (!fechaServicioStr.isEmpty()) {
                try {
                    LocalDate fechaServ = LocalDate.parse(fechaServicioStr, fmt);

                    if ("Hoy".equals(filtro) && !fechaServicioStr.startsWith(fechaHoyStr)) {
                        continue;
                    } else if ("Este Mes".equals(filtro) && !fechaServicioStr.startsWith(mesHoyStr)) {
                        continue;
                    } else if ("Este Año".equals(filtro) && !fechaServicioStr.startsWith(anioHoyStr)) {
                        continue;
                    } else if ("Esta Semana".equals(filtro)) {
                        int semServ = fechaServ.get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear());
                        if (fechaServ.getYear() != hoy.getYear() || semServ != semanaHoy) {
                            continue;
                        }
                    }
                } catch (Exception ignored) {}
            }

            String nombreCliente = clientes.stream()
                    .filter(c -> c.getCedula().equals(s.getCedulaCliente()))
                    .map(Cliente::getNombre)
                    .findFirst()
                    .orElse("Desconocido");

            totalAcumulado += s.getCosto();

            modeloHistorial.addRow(new Object[]{
                    s.getCedulaCliente(),
                    nombreCliente,
                    s.getTipoServicio(),
                    String.format("$%.2f", s.getCosto()),
                    s.getFecha(),
                    s.getHora()
            });
        }

        lblResumenDiario.setText("Servicios visualizados (" + filtro + "): " + modeloHistorial.getRowCount());
        lblTotalIngresos.setText(String.format("Ingreso Total Acumulado: $%.2f USD", totalAcumulado));
    }

    private void exportarAExcel() {
        if (modeloHistorial.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay datos en la tabla para exportar.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Guardar Reporte como Excel");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Archivo de Excel (*.csv)", "csv"));
        fileChooser.setSelectedFile(new File("Reporte_Servicios_" + LocalDate.now() + ".csv"));

        int seleccion = fileChooser.showSaveDialog(this);

        if (seleccion == JFileChooser.APPROVE_OPTION) {
            File archivo = fileChooser.getSelectedFile();
            if (!archivo.getName().toLowerCase().endsWith(".csv")) {
                archivo = new File(archivo.getAbsolutePath() + ".csv");
            }

            try (PrintWriter pw = new PrintWriter(archivo, StandardCharsets.UTF_8)) {
                pw.println("\uFEFF");

                for (int i = 0; i < modeloHistorial.getColumnCount(); i++) {
                    pw.print(modeloHistorial.getColumnName(i));
                    if (i < modeloHistorial.getColumnCount() - 1) pw.print(";");
                }
                pw.println();

                for (int i = 0; i < modeloHistorial.getRowCount(); i++) {
                    for (int j = 0; j < modeloHistorial.getColumnCount(); j++) {
                        Object val = modeloHistorial.getValueAt(i, j);
                        String celda = val != null ? val.toString().replace(";", ",") : "";
                        pw.print(celda);
                        if (j < modeloHistorial.getColumnCount() - 1) pw.print(";");
                    }
                    pw.println();
                }

                JOptionPane.showMessageDialog(this, "¡Reporte exportado con éxito a Excel!\n" + archivo.getAbsolutePath(), "Éxito", JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al exportar el archivo: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}