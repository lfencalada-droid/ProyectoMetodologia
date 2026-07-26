package org.example.view;

import org.example.controller.AgendaController;
import org.example.controller.CitaController;
import org.example.controller.ClienteController;
import org.example.controller.ProductoController;
import org.example.controller.VentaController;
import org.example.dao.ProductoDAO;
import org.example.dao.VentaDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DashboardView extends JFrame {

    private CardLayout cardLayout;
    private JPanel panelContenido;
    private JLabel lblRuta;
    private JLabel lblReloj;

    private ConsultaClientesView consultaClientesView;
    private RegistroClientesView registroClientesView;
    private ClienteController clienteController;

    private AgendaView agendaView;
    private CitaController citaController;
    private AgendaController agendaController;

    private VentaView ventaView;
    private VentaController ventaController;

    private InventarioView inventarioView;
    private ProductoController productoController;
    private HistorialReportesView historialReportesView;

    private final Color colorFondoContenido = Color.decode("#F8FAFC");
    private final Color colorHeader = Color.decode("#0F172A");
    private final Color colorSidebar = Color.decode("#0F172A");
    private final Color colorTeal = Color.decode("#0D9488");
    private final Color colorBoton = Color.decode("#1E293B");
    private final Color colorBotonHover = Color.decode("#334155");
    private final Color colorTextoGris = Color.decode("#CBD5E1");

    public DashboardView() {
        setTitle("Medy Ances - Panel de Control Principal");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 750);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        setLayout(new BorderLayout());

        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(colorHeader);
        panelHeader.setPreferredSize(new Dimension(getWidth(), 75));
        panelHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Color.decode("#334155")));

        JPanel panelHeaderIzquierdo = new JPanel(new FlowLayout(FlowLayout.LEFT, 25, 20));
        panelHeaderIzquierdo.setOpaque(false);

        JLabel lblLogo = new JLabel("Medy Ances");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblLogo.setForeground(colorTeal);

        lblRuta = new JLabel("Módulos  >  Agenda y Citas");
        lblRuta.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblRuta.setForeground(colorTextoGris);

        panelHeaderIzquierdo.add(lblLogo);
        panelHeaderIzquierdo.add(new JLabel("   |   "));
        panelHeaderIzquierdo.add(lblRuta);

        JPanel panelHeaderDerecho = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 18));
        panelHeaderDerecho.setOpaque(false);

        JLabel lblUsuario = new JLabel("medyances");
        lblUsuario.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblUsuario.setForeground(Color.WHITE);

        JButton btnSalir = new JButton("Cerrar Sesión") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? Color.decode("#DC2626") : Color.decode("#EF4444"));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnSalir.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSalir.setForeground(Color.WHITE);
        btnSalir.setFocusPainted(false);
        btnSalir.setContentAreaFilled(false);
        btnSalir.setBorderPainted(false);
        btnSalir.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSalir.setPreferredSize(new Dimension(130, 38));

        btnSalir.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "¿Desea cerrar la sesión actual?",
                    "Cerrar Sesión",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                this.dispose();
                new LoginView().setVisible(true);
            }
        });

        panelHeaderDerecho.add(lblUsuario);
        panelHeaderDerecho.add(btnSalir);

        panelHeader.add(panelHeaderIzquierdo, BorderLayout.WEST);
        panelHeader.add(panelHeaderDerecho, BorderLayout.EAST);

        JPanel panelSidebar = new JPanel();
        panelSidebar.setLayout(new BoxLayout(panelSidebar, BoxLayout.Y_AXIS));
        panelSidebar.setBackground(colorSidebar);
        panelSidebar.setPreferredSize(new Dimension(260, getHeight()));
        panelSidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 2, Color.decode("#334155")));

        panelSidebar.add(Box.createVerticalStrut(20));

        JButton btnAgenda = crearBotonMenu("Agenda y Citas");
        JButton btnClientes = crearBotonMenu("Gestión de Clientes");
        JButton btnVentas = crearBotonMenu("Punto de Ventas");
        JButton btnInventario = crearBotonMenu("Inventario");
        JButton btnReportes = crearBotonMenu("Historial y Reportes");

        panelSidebar.add(btnAgenda);
        panelSidebar.add(Box.createVerticalStrut(10));
        panelSidebar.add(btnClientes);
        panelSidebar.add(Box.createVerticalStrut(10));
        panelSidebar.add(btnVentas);
        panelSidebar.add(Box.createVerticalStrut(10));
        panelSidebar.add(btnInventario);
        panelSidebar.add(Box.createVerticalStrut(10));
        panelSidebar.add(btnReportes);

        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);
        panelContenido.setBackground(colorFondoContenido);

        consultaClientesView = new ConsultaClientesView();
        registroClientesView = new RegistroClientesView(this);
        clienteController = new ClienteController(registroClientesView, consultaClientesView);

        citaController = new CitaController();
        agendaView = new AgendaView();
        agendaView.setControladores(citaController, clienteController);
        agendaController = new AgendaController(agendaView, citaController, clienteController);
        agendaController.cargarTodasLasCitasSemana();

        VentaDAO ventaDAO = new VentaDAO();
        ProductoDAO productoDAO = new ProductoDAO();
        ventaController = new VentaController(ventaDAO, productoDAO);
        ventaView = new VentaView();
        ventaController.setVistaVenta(ventaView);

        inventarioView = new InventarioView();
        productoController = new ProductoController(productoDAO);
        productoController.setVistaInventario(inventarioView);

        historialReportesView = new HistorialReportesView(citaController, clienteController);

        panelContenido.add(agendaView.getContentPane(), "AGENDA");
        panelContenido.add(consultaClientesView, "CLIENTES");
        panelContenido.add(ventaView.getContentPane(), "VENTAS");
        panelContenido.add(inventarioView, "INVENTARIO");
        panelContenido.add(historialReportesView.getContentPane(), "REPORTES");

        btnAgenda.addActionListener(e -> {
            cambiarModulo("AGENDA", "Módulos  >  Agenda y Citas");
            if (agendaController != null) {
                agendaController.cargarTodasLasCitasSemana();
            }
        });

        btnClientes.addActionListener(e -> {
            cambiarModulo("CLIENTES", "Módulos  >  Gestión de Clientes");
            if (clienteController != null) {
                clienteController.procesarFiltrado();
            }
        });

        btnVentas.addActionListener(e -> {
            cambiarModulo("VENTAS", "Módulos  >  Punto de Ventas");
            if (ventaController != null) {
                ventaController.cargarCatalogoProductos();
            }
        });

        btnInventario.addActionListener(e -> {
            cambiarModulo("INVENTARIO", "Módulos  >  Inventario");
            if (productoController != null) {
                productoController.cargarProductos();
            }
        });

        btnReportes.addActionListener(e -> cambiarModulo("REPORTES", "Módulos  >  Historial y Reportes"));

        JPanel panelFooter = new JPanel(new BorderLayout());
        panelFooter.setBackground(colorHeader);
        panelFooter.setPreferredSize(new Dimension(getWidth(), 50));
        panelFooter.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, Color.decode("#334155")));
        panelFooter.setBorder(new EmptyBorder(10, 25, 10, 25));

        JLabel lblDerechos = new JLabel("© 2026 Medy Ances. Todos los derechos reservados.");
        lblDerechos.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblDerechos.setForeground(colorTextoGris);

        JLabel lblSlogan = new JLabel("Baño de florecimiento, salud y prosperidad");
        lblSlogan.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSlogan.setForeground(colorTextoGris);
        lblSlogan.setHorizontalAlignment(SwingConstants.CENTER);

        lblReloj = new JLabel();
        lblReloj.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblReloj.setForeground(Color.WHITE);

        Timer timerReloj = new Timer(1000, e -> actualizarReloj());
        timerReloj.start();
        actualizarReloj();

        panelFooter.add(lblDerechos, BorderLayout.WEST);
        panelFooter.add(lblSlogan, BorderLayout.CENTER);
        panelFooter.add(lblReloj, BorderLayout.EAST);

        add(panelHeader, BorderLayout.NORTH);
        add(panelSidebar, BorderLayout.WEST);
        add(panelContenido, BorderLayout.CENTER);
        add(panelFooter, BorderLayout.SOUTH);
    }

    public ConsultaClientesView getConsultaClientesView() {
        return consultaClientesView;
    }

    private void cambiarModulo(String nombreCard, String textoRuta) {
        cardLayout.show(panelContenido, nombreCard);
        lblRuta.setText(textoRuta);
    }

    private JButton crearBotonMenu(String texto) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(colorBotonHover);
                } else if (getModel().isRollover()) {
                    g2.setColor(colorBotonHover);
                } else {
                    g2.setColor(colorBoton);
                }
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(230, 48));
        btn.setPreferredSize(new Dimension(230, 48));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#334155"), 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        return btn;
    }

    private void actualizarReloj() {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        lblReloj.setText("Contacto: 0980207040   |   " + sdf.format(new Date()));
    }
}