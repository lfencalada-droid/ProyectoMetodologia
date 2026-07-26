package view;

import dao.DeudaDAO;
import dao.DeudaDAO.ResumenDeudaCliente;
import org.bson.Document;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ConsultaDeudasView extends JFrame {

    private JTextField txtBuscarCliente;
    private JButton btnBuscar;
    private JLabel lblSaldoTotal;
    private JLabel lblUltimoPago;
    private JTable tablaAbonos;
    private DefaultTableModel tableModel;

    private DeudaDAO deudaDAO;

    public ConsultaDeudasView(DeudaDAO deudaDAO) {
        this.deudaDAO = deudaDAO;
        initUI();
    }

    private void initUI() {
        setTitle("Consulta de Deudas y Saldos Pendientes");
        setSize(750, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelBusqueda.setBorder(BorderFactory.createTitledBorder("Buscar Cliente"));

        panelBusqueda.add(new JLabel("ID / Cédula / Nombre del Cliente:"));
        txtBuscarCliente = new JTextField(20);

        btnBuscar = crearBotonEstilizado("Consultar Deuda", new Color(37, 99, 235));

        panelBusqueda.add(txtBuscarCliente);
        panelBusqueda.add(btnBuscar);

        add(panelBusqueda, BorderLayout.NORTH);

        JPanel panelCentro = new JPanel(new BorderLayout(10, 10));
        panelCentro.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        JPanel panelTarjetas = new JPanel(new GridLayout(1, 2, 15, 0));

        JPanel cardSaldo = crearTarjetaKPI("Saldo Total Adeudado", "$0.00", new Color(180, 40, 40));
        lblSaldoTotal = (JLabel) cardSaldo.getComponent(1);

        JPanel cardPago = crearTarjetaKPI("Fecha del Último Pago", "--/--/----", new Color(40, 120, 180));
        lblUltimoPago = (JLabel) cardPago.getComponent(1);

        panelTarjetas.add(cardSaldo);
        panelTarjetas.add(cardPago);

        panelCentro.add(panelTarjetas, BorderLayout.NORTH);

        String[] columnas = {"Fecha del Pago", "Monto Abonado ($)", "Método de Pago", "Observación"};
        tableModel = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Hacer tabla de solo lectura
            }
        };
        tablaAbonos = new JTable(tableModel);
        tablaAbonos.setRowHeight(25);

        JScrollPane scrollTabla = new JScrollPane(tablaAbonos);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Historial de Abonos Realizados"));
        panelCentro.add(scrollTabla, BorderLayout.CENTER);

        add(panelCentro, BorderLayout.CENTER);

        btnBuscar.addActionListener(e -> realizarConsulta());
    }

    private JButton crearBotonEstilizado(String texto, Color bg) {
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
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(160, 35));
        return btn;
    }

    private JPanel crearTarjetaKPI(String titulo, String valorInicial, Color colorTexto) {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblTitulo.setForeground(Color.GRAY);

        JLabel lblValor = new JLabel(valorInicial, SwingConstants.CENTER);
        lblValor.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblValor.setForeground(colorTexto);

        panel.add(lblTitulo);
        panel.add(lblValor);
        return panel;
    }

    private void realizarConsulta() {
        String idCliente = txtBuscarCliente.getText().trim();
        if (idCliente.isEmpty()) {
            mostrarAvisoPersonalizado("Por favor ingrese el identificador del cliente.", "Atención");
            return;
        }

        ResumenDeudaCliente resumen = deudaDAO.obtenerResumenDeuda(idCliente);

        lblSaldoTotal.setText(String.format("$%.2f", resumen.saldoPendiente));
        lblUltimoPago.setText(resumen.fechaUltimoPago);

        tableModel.setRowCount(0);
        for (Document abono : resumen.historialAbonos) {
            Object[] fila = {
                    abono.getString("fecha"),
                    String.format("$%.2f", abono.getDouble("monto")),
                    abono.getString("metodoPago") != null ? abono.getString("metodoPago") : "Efectivo",
                    abono.getString("observacion") != null ? abono.getString("observacion") : "-"
            };
            tableModel.addRow(fila);
        }

        if (resumen.historialAbonos.isEmpty()) {
            mostrarAvisoPersonalizado("El cliente no registra deudas o abonos previos.", "Información");
        }
    }

    private void mostrarAvisoPersonalizado(String msj, String titulo) {
        JDialog dlg = new JDialog(this, titulo, true);
        dlg.setSize(380, 160);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JLabel lbl = new JLabel("<html><center>" + msj + "</center></html>", SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lbl.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton btnOk = crearBotonEstilizado("Aceptar", new Color(37, 99, 235));
        btnOk.addActionListener(e -> dlg.dispose());

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlBotones.add(btnOk);

        dlg.add(lbl, BorderLayout.CENTER);
        dlg.add(pnlBotones, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }
}