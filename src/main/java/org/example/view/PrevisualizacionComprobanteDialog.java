package org.example.view;

import org.example.model.DetalleVenta;
import org.example.model.Venta;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.PrinterException;
import java.text.SimpleDateFormat;

public class PrevisualizacionComprobanteDialog extends JDialog {

    private final Color colorHeaderBg = Color.decode("#0F172A");
    private final Color colorTeal = Color.decode("#0D9488");
    private final Color colorGrisBoton = Color.decode("#E2E8F0");

    public PrevisualizacionComprobanteDialog(Window padre, Venta venta) {
        super(padre, "Comprobante de Venta - Previsualización e Impresión", ModalityType.APPLICATION_MODAL);
        setSize(520, 720);
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout());

        JPanel panelHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        panelHeader.setBackground(colorHeaderBg);

        JLabel lblTituloHeader = new JLabel("Comprobante Digital de Venta");
        lblTituloHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTituloHeader.setForeground(Color.WHITE);
        panelHeader.add(lblTituloHeader);

        JPanel panelHojaWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 15));
        panelHojaWrapper.setBackground(Color.decode("#F1F5F9"));

        JPanel panelTicket = new JPanel();
        panelTicket.setLayout(new BoxLayout(panelTicket, BoxLayout.Y_AXIS));
        panelTicket.setPreferredSize(new Dimension(440, 560));
        panelTicket.setBackground(Color.WHITE);
        panelTicket.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.decode("#CBD5E1"), 1),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel lblEmpresa = new JLabel("CENTRO HOLÍSTICO & SALUD");
        lblEmpresa.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblEmpresa.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblRuc = new JLabel("RUC: 1792345678001 | Tel: (02) 234-5678");
        lblRuc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblRuc.setForeground(Color.GRAY);
        lblRuc.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblFacturaNum = new JLabel("FACTURA N°: " + venta.getNumeroFactura());
        lblFacturaNum.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblFacturaNum.setForeground(colorTeal);
        lblFacturaNum.setAlignmentX(Component.CENTER_ALIGNMENT);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        String fechaTexto = venta.getFecha() != null ? sdf.format(venta.getFecha()) : sdf.format(new java.util.Date());
        JLabel lblFecha = new JLabel("Fecha de emisión: " + fechaTexto);
        lblFecha.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblFecha.setAlignmentX(Component.CENTER_ALIGNMENT);

        JSeparator sep1 = new JSeparator();
        sep1.setMaximumSize(new Dimension(400, 10));

        JPanel panelClienteInfo = new JPanel(new GridLayout(2, 1, 2, 2));
        panelClienteInfo.setOpaque(false);
        panelClienteInfo.setAlignmentX(Component.CENTER_ALIGNMENT);

        String clienteNombre = venta.getCliente() != null ? venta.getCliente().getNombre() : "Consumidor Final";
        JLabel lblCliente = new JLabel("Cliente: " + clienteNombre);
        lblCliente.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JLabel lblMetodo = new JLabel("Forma de Pago: " + (venta.getMetodoPago() != null ? venta.getMetodoPago() : "Efectivo"));
        lblMetodo.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        panelClienteInfo.add(lblCliente);
        panelClienteInfo.add(lblMetodo);

        JSeparator sep2 = new JSeparator();
        sep2.setMaximumSize(new Dimension(400, 10));

        String[] cols = {"Cant.", "Descripción", "P. Unit", "Subtotal"};
        DefaultTableModel modelTicket = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        for (DetalleVenta d : venta.getDetalles()) {
            modelTicket.addRow(new Object[]{
                    d.getCantidad(),
                    d.getNombreProducto(),
                    "$" + String.format("%.2f", d.getPrecioUnitario()).replace(".", ","),
                    "$" + String.format("%.2f", d.getSubtotal()).replace(".", ",")
            });
        }

        JTable tablaTicket = new JTable(modelTicket);
        tablaTicket.setRowHeight(22);
        tablaTicket.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tablaTicket.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        tablaTicket.getTableHeader().setBackground(Color.decode("#F8FAFC"));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tablaTicket.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tablaTicket.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        tablaTicket.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        JScrollPane scrollTabla = new JScrollPane(tablaTicket);
        scrollTabla.setPreferredSize(new Dimension(390, 180));
        scrollTabla.setAlignmentX(Component.CENTER_ALIGNMENT);

        JSeparator sep3 = new JSeparator();
        sep3.setMaximumSize(new Dimension(400, 10));

        JPanel panelTotales = new JPanel(new GridLayout(3, 2, 5, 2));
        panelTotales.setOpaque(false);
        panelTotales.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("Subtotal:", SwingConstants.RIGHT);
        JLabel lblSubVal = new JLabel("$" + String.format("%.2f", venta.getSubtotal()).replace(".", ","), SwingConstants.RIGHT);

        JLabel lblIva = new JLabel("IVA (15%):", SwingConstants.RIGHT);
        JLabel lblIvaVal = new JLabel("$" + String.format("%.2f", venta.getIva()).replace(".", ","), SwingConstants.RIGHT);

        JLabel lblTot = new JLabel("TOTAL:", SwingConstants.RIGHT);
        lblTot.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JLabel lblTotVal = new JLabel("$" + String.format("%.2f", venta.getTotal()).replace(".", ","), SwingConstants.RIGHT);
        lblTotVal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTotVal.setForeground(colorTeal);

        panelTotales.add(lblSub); panelTotales.add(lblSubVal);
        panelTotales.add(lblIva); panelTotales.add(lblIvaVal);
        panelTotales.add(lblTot); panelTotales.add(lblTotVal);

        panelTicket.add(lblEmpresa);
        panelTicket.add(lblRuc);
        panelTicket.add(Box.createVerticalStrut(8));
        panelTicket.add(lblFacturaNum);
        panelTicket.add(lblFecha);
        panelTicket.add(Box.createVerticalStrut(8));
        panelTicket.add(sep1);
        panelTicket.add(panelClienteInfo);
        panelTicket.add(Box.createVerticalStrut(8));
        panelTicket.add(sep2);
        panelTicket.add(scrollTabla);
        panelTicket.add(Box.createVerticalStrut(8));
        panelTicket.add(sep3);
        panelTicket.add(panelTotales);

        panelHojaWrapper.add(panelTicket);

        JScrollPane scrollHoja = new JScrollPane(panelHojaWrapper);
        scrollHoja.setBorder(null);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        panelBotones.setBackground(Color.decode("#F8FAFC"));

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCerrar.setBackground(colorGrisBoton);
        btnCerrar.setForeground(Color.decode("#334155"));
        btnCerrar.setFocusPainted(false);
        btnCerrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCerrar.addActionListener(e -> dispose());

        JButton btnImprimir = new JButton("Imprimir Comprobante");
        btnImprimir.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnImprimir.setBackground(colorTeal);
        btnImprimir.setForeground(Color.WHITE);
        btnImprimir.setFocusPainted(false);
        btnImprimir.setOpaque(true);
        btnImprimir.setBorderPainted(false);
        btnImprimir.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnImprimir.addActionListener(e -> {
            try {
                boolean complete = tablaTicket.print();
                if (complete) {
                    JOptionPane.showMessageDialog(this, "Documento enviado a la impresora.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Error al imprimir: " + ex.getMessage(), "Error de Impresión", JOptionPane.ERROR_MESSAGE);
            }
        });

        panelBotones.add(btnCerrar);
        panelBotones.add(btnImprimir);

        add(panelHeader, BorderLayout.NORTH);
        add(scrollHoja, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);
    }
}