package org.example.view;

import org.example.model.DetalleVenta;
import org.example.model.Venta;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.text.SimpleDateFormat;

public class PrevisualizacionComprobanteDialog extends JDialog {

    public PrevisualizacionComprobanteDialog(Window padre, Venta venta) {
        super(padre, "Comprobante de Venta - Previsualización e Impresión", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(560, 760);
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout());

        JPanel panelHeaderVentana = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 12));
        panelHeaderVentana.setBackground(Color.decode("#0F172A"));

        JLabel lblTituloHeader = new JLabel("Comprobante Digital de Venta");
        lblTituloHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTituloHeader.setForeground(Color.WHITE);
        panelHeaderVentana.add(lblTituloHeader);

        JPanel panelHojaWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 15));
        panelHojaWrapper.setBackground(Color.decode("#E2E8F0"));

        JPanel panelTicket = new JPanel();
        panelTicket.setLayout(new BoxLayout(panelTicket, BoxLayout.Y_AXIS));
        panelTicket.setPreferredSize(new Dimension(480, 620));
        panelTicket.setBackground(Color.WHITE);
        panelTicket.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.BLACK, 1),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JPanel panelTopHeader = new JPanel(new BorderLayout(10, 0));
        panelTopHeader.setOpaque(false);
        panelTopHeader.setMaximumSize(new Dimension(450, 90));

        JPanel panelEmpresaInfo = new JPanel();
        panelEmpresaInfo.setLayout(new BoxLayout(panelEmpresaInfo, BoxLayout.Y_AXIS));
        panelEmpresaInfo.setOpaque(false);

        JLabel lblEmpresa = new JLabel("MEDY ANCES");
        lblEmpresa.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblEmpresa.setForeground(Color.BLACK);

        JLabel lblSubEmpresa = new JLabel("Centro de Salud & Bienestar");
        lblSubEmpresa.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblSubEmpresa.setForeground(Color.BLACK);

        JLabel lblDir = new JLabel("Avenida Vía Quito, El Paraíso");
        lblDir.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblDir.setForeground(Color.BLACK);

        JLabel lblTel = new JLabel("Teléfono: (02) 234-5678");
        lblTel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblTel.setForeground(Color.BLACK);

        panelEmpresaInfo.add(lblEmpresa);
        panelEmpresaInfo.add(lblSubEmpresa);
        panelEmpresaInfo.add(Box.createVerticalStrut(4));
        panelEmpresaInfo.add(lblDir);
        panelEmpresaInfo.add(lblTel);

        JPanel panelRucBox = new JPanel();
        panelRucBox.setLayout(new BoxLayout(panelRucBox, BoxLayout.Y_AXIS));
        panelRucBox.setBackground(Color.WHITE);
        panelRucBox.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.BLACK, 2),
                new EmptyBorder(8, 12, 8, 12)
        ));

        JLabel lblRucNum = new JLabel("R.U.C. 1792345678001");
        lblRucNum.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblRucNum.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblRucNum.setForeground(Color.BLACK);

        JLabel lblTipoDoc = new JLabel("FACTURA");
        lblTipoDoc.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTipoDoc.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTipoDoc.setForeground(Color.BLACK);

        String numFact = venta.getNumeroFactura() != null ? venta.getNumeroFactura() : "FAC-00001";
        JLabel lblNumFac = new JLabel("N° " + numFact);
        lblNumFac.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblNumFac.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblNumFac.setForeground(Color.BLACK);

        panelRucBox.add(lblRucNum);
        panelRucBox.add(Box.createVerticalStrut(4));
        panelRucBox.add(lblTipoDoc);
        panelRucBox.add(Box.createVerticalStrut(4));
        panelRucBox.add(lblNumFac);

        panelTopHeader.add(panelEmpresaInfo, BorderLayout.CENTER);
        panelTopHeader.add(panelRucBox, BorderLayout.EAST);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        String fechaTexto = venta.getFecha() != null ? sdf.format(venta.getFecha()) : sdf.format(new java.util.Date());

        JPanel panelClienteBox = new JPanel(new GridLayout(3, 2, 5, 3));
        panelClienteBox.setBackground(Color.WHITE);
        panelClienteBox.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.BLACK, 1),
                new EmptyBorder(6, 10, 6, 10)
        ));
        panelClienteBox.setMaximumSize(new Dimension(450, 65));

        JLabel lblFec = new JLabel("Fecha: " + fechaTexto);
        lblFec.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblFec.setForeground(Color.BLACK);

        JLabel lblFormaPago = new JLabel("Forma de pago: " + (venta.getMetodoPago() != null ? venta.getMetodoPago() : "Efectivo"));
        lblFormaPago.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblFormaPago.setForeground(Color.BLACK);

        JLabel lblCli = new JLabel("Cliente: Consumidor Final");
        lblCli.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblCli.setForeground(Color.BLACK);

        JLabel lblRucCed = new JLabel("RUC/Cédula: 9999999999999");
        lblRucCed.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblRucCed.setForeground(Color.BLACK);

        JLabel lblDirCli = new JLabel("Dirección: S/N");
        lblDirCli.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDirCli.setForeground(Color.BLACK);

        panelClienteBox.add(lblFec);
        panelClienteBox.add(lblFormaPago);
        panelClienteBox.add(lblCli);
        panelClienteBox.add(lblRucCed);
        panelClienteBox.add(lblDirCli);

        String[] cols = {"CANT.", "DESCRIPCIÓN", "P. UNIT.", "IMPORTE"};
        DefaultTableModel modelTicket = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        if (venta.getDetalles() != null) {
            for (DetalleVenta d : venta.getDetalles()) {
                modelTicket.addRow(new Object[]{
                        d.getCantidad(),
                        d.getNombreProducto(),
                        "$" + String.format("%.2f", d.getPrecioUnitario()).replace(".", ","),
                        "$" + String.format("%.2f", d.getSubtotal()).replace(".", ",")
                });
            }
        }

        JTable tablaTicket = new JTable(modelTicket);
        tablaTicket.setRowHeight(22);
        tablaTicket.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tablaTicket.setForeground(Color.BLACK);
        tablaTicket.setShowGrid(true);
        tablaTicket.setGridColor(Color.BLACK);

        tablaTicket.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        tablaTicket.getTableHeader().setBackground(Color.WHITE);
        tablaTicket.getTableHeader().setForeground(Color.BLACK);
        tablaTicket.getTableHeader().setBorder(new LineBorder(Color.BLACK, 1));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tablaTicket.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tablaTicket.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        tablaTicket.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        JScrollPane scrollTabla = new JScrollPane(tablaTicket);
        scrollTabla.setPreferredSize(new Dimension(450, 220));
        scrollTabla.setMaximumSize(new Dimension(450, 220));
        scrollTabla.setBorder(new LineBorder(Color.BLACK, 1));

        JPanel panelTotalesWrapper = new JPanel(new BorderLayout());
        panelTotalesWrapper.setOpaque(false);
        panelTotalesWrapper.setMaximumSize(new Dimension(450, 70));

        JPanel panelTotales = new JPanel(new GridLayout(3, 2, 5, 2));
        panelTotales.setBackground(Color.WHITE);
        panelTotales.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.BLACK, 1),
                new EmptyBorder(5, 10, 5, 10)
        ));

        JLabel lblSub = new JLabel("Subtotal:", SwingConstants.RIGHT);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSub.setForeground(Color.BLACK);
        JLabel lblSubVal = new JLabel("$" + String.format("%.2f", venta.getSubtotal()).replace(".", ","), SwingConstants.RIGHT);
        lblSubVal.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSubVal.setForeground(Color.BLACK);

        JLabel lblIva = new JLabel("IVA (15%):", SwingConstants.RIGHT);
        lblIva.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblIva.setForeground(Color.BLACK);
        JLabel lblIvaVal = new JLabel("$" + String.format("%.2f", venta.getIva()).replace(".", ","), SwingConstants.RIGHT);
        lblIvaVal.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblIvaVal.setForeground(Color.BLACK);

        JLabel lblTot = new JLabel("TOTAL:", SwingConstants.RIGHT);
        lblTot.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTot.setForeground(Color.BLACK);
        JLabel lblTotVal = new JLabel("$" + String.format("%.2f", venta.getTotal()).replace(".", ","), SwingConstants.RIGHT);
        lblTotVal.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTotVal.setForeground(Color.BLACK);

        panelTotales.add(lblSub); panelTotales.add(lblSubVal);
        panelTotales.add(lblIva); panelTotales.add(lblIvaVal);
        panelTotales.add(lblTot); panelTotales.add(lblTotVal);

        panelTotalesWrapper.add(panelTotales, BorderLayout.EAST);

        panelTicket.add(panelTopHeader);
        panelTicket.add(Box.createVerticalStrut(10));
        panelTicket.add(panelClienteBox);
        panelTicket.add(Box.createVerticalStrut(10));
        panelTicket.add(scrollTabla);
        panelTicket.add(Box.createVerticalStrut(10));
        panelTicket.add(panelTotalesWrapper);

        panelHojaWrapper.add(panelTicket);

        JScrollPane scrollHoja = new JScrollPane(panelHojaWrapper);
        scrollHoja.setBorder(null);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        panelBotones.setBackground(Color.decode("#F8FAFC"));

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCerrar.setBackground(Color.decode("#E2E8F0"));
        btnCerrar.setForeground(Color.decode("#334155"));
        btnCerrar.setFocusPainted(false);
        btnCerrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCerrar.addActionListener(e -> dispose());

        JButton btnImprimir = new JButton("Generar Comprobante");
        btnImprimir.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnImprimir.setBackground(Color.decode("#0D9488"));
        btnImprimir.setForeground(Color.WHITE);
        btnImprimir.setFocusPainted(false);
        btnImprimir.setOpaque(true);
        btnImprimir.setBorderPainted(false);
        btnImprimir.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnImprimir.addActionListener(e -> {
            try {
                BufferedImage image = new BufferedImage(panelTicket.getWidth(), panelTicket.getHeight(), BufferedImage.TYPE_INT_RGB);
                Graphics2D g2 = image.createGraphics();
                panelTicket.paint(g2);
                g2.dispose();

                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("Guardar Factura como Imagen");
                fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Imagen PNG (*.png)", "png"));
                fileChooser.setSelectedFile(new File("Factura_" + numFact + ".png"));

                int userSelection = fileChooser.showSaveDialog(this);
                if (userSelection == JFileChooser.APPROVE_OPTION) {
                    File fileToSave = fileChooser.getSelectedFile();
                    if (!fileToSave.getName().toLowerCase().endsWith(".png")) {
                        fileToSave = new File(fileToSave.getAbsolutePath() + ".png");
                    }
                    ImageIO.write(image, "png", fileToSave);
                    JOptionPane.showMessageDialog(this, "Factura guardada exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al generar la imagen: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panelBotones.add(btnCerrar);
        panelBotones.add(btnImprimir);

        add(panelHeaderVentana, BorderLayout.NORTH);
        add(scrollHoja, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);
    }
}