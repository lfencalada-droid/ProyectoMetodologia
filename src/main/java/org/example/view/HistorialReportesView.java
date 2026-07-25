package org.example.view;

import org.example.controller.CitaController;
import org.example.controller.ClienteController;
import org.example.model.Cliente;
import org.example.model.Servicio;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HistorialReportesView extends JFrame {

    private JTable tablaHistorial;
    private DefaultTableModel modeloHistorial;
    private JComboBox<String> comboFiltro;
    private JLabel lblResumenDiario;
    private JLabel lblTotalIngresos;

    private final CitaController citaController;
    private final ClienteController clienteController;

    private final Color colorPrimario = Color.decode("#153462");
    private final Color colorTeal = Color.decode("#4FA095");
    private final Color colorFondo = Color.decode("#F8FAFC");

    public HistorialReportesView(CitaController citaController, ClienteController clienteController) {
        this.citaController = citaController;
        this.clienteController = clienteController;

        setTitle("Historial de Servicios e Ingresos Financiales");
        setSize(950, 620);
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

        comboFiltro = new JComboBox<>(new String[]{"Todos los Registros", "Hoy", "Este Mes"});
        comboFiltro.setFont(new Font("Segoe UI", Font.BOLD, 12));
        comboFiltro.setPreferredSize(new Dimension(180, 32));
        comboFiltro.addActionListener(e -> cargarDatosHistorial());

        panelHeader.add(lblTitulo, BorderLayout.WEST);
        panelHeader.add(comboFiltro, BorderLayout.EAST);

        String[] columnas = {"Cédula / Cliente", "Nombre", "Servicio Brindado", "Costo ($)", "Fecha", "Hora"};
        modeloHistorial = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaHistorial = new JTable(modeloHistorial);
        tablaHistorial.setRowHeight(38);
        tablaHistorial.getTableHeader().setPreferredSize(new Dimension(0, 42));
        tablaHistorial.getTableHeader().setBackground(colorPrimario);
        tablaHistorial.getTableHeader().setForeground(Color.WHITE);
        tablaHistorial.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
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
        String fechaHoyStr = hoy.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String mesHoyStr = hoy.format(DateTimeFormatter.ofPattern("yyyy-MM"));

        double totalAcumulado = 0.0;

        for (Servicio s : servicios) {
            String fechaServicio = s.getFecha() != null ? s.getFecha() : "";

            if ("Hoy".equals(filtro) && !fechaServicio.startsWith(fechaHoyStr)) {
                continue;
            } else if ("Este Mes".equals(filtro) && !fechaServicio.startsWith(mesHoyStr)) {
                continue;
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
}