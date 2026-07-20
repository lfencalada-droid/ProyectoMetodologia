package org.example.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.function.BiConsumer;

public class AgendaView extends JFrame {

    private JButton btnDiaria;
    private JButton btnSemanal;
    private JButton btnRegresar;
    private JTable tablaCalendario;
    private DefaultTableModel modeloCalendario;

    private final Color colorPrimarioAzul = Color.decode("#153462");
    private final Color colorAccentTeal = Color.decode("#4FA095");
    private final Color colorSageClaro = Color.decode("#BAD1C2");
    private final Color colorCremaFondo = Color.decode("#F6F6C9");
    private final Color colorGrisTexto = Color.decode("#64748B");
    private final Color colorTituloTabla = Color.decode("#2B3674");

    public AgendaView() {
        setTitle("Dashboard de Citas - Agenda Profesional");
        setSize(1050, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panelLateral = new JPanel();
        panelLateral.setBackground(colorPrimarioAzul);
        panelLateral.setPreferredSize(new Dimension(210, 0));
        panelLateral.setLayout(new BoxLayout(panelLateral, BoxLayout.Y_AXIS));
        panelLateral.setBorder(new EmptyBorder(25, 20, 25, 20));

        JLabel lblTituloMenu = new JLabel("Menú Principal");
        lblTituloMenu.setForeground(Color.WHITE);
        lblTituloMenu.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTituloMenu.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnRegresar = new JButton("Regresar al Inicio");
        btnRegresar.setMaximumSize(new Dimension(170, 42));
        btnRegresar.setBackground(Color.WHITE);
        btnRegresar.setForeground(colorPrimarioAzul);
        btnRegresar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnRegresar.setFocusPainted(false);
        btnRegresar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnRegresar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        panelLateral.add(lblTituloMenu);
        panelLateral.add(Box.createRigidArea(new Dimension(0, 40)));
        panelLateral.add(btnRegresar);

        JPanel panelCentral = new JPanel();
        panelCentral.setBackground(Color.decode("#F8FAFC"));
        panelCentral.setLayout(new BorderLayout(20, 20));
        panelCentral.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        panelSuperior.setBackground(Color.decode("#F8FAFC"));

        JLabel lblTitulo = new JLabel("Calendario de Citas");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setForeground(colorTituloTabla);

        btnDiaria = new JButton("Vista Diaria");
        btnSemanal = new JButton("Vista Semanal");

        configurarBotonSuperior(btnDiaria);
        configurarBotonSuperior(btnSemanal);

        panelSuperior.add(lblTitulo);
        panelSuperior.add(Box.createRigidArea(new Dimension(30, 0)));
        panelSuperior.add(btnDiaria);
        panelSuperior.add(btnSemanal);

        String[] columnas = {"Hora", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
        modeloCalendario = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaCalendario = new JTable(modeloCalendario);
        tablaCalendario.setRowHeight(48);
        tablaCalendario.getTableHeader().setPreferredSize(new Dimension(0, 58));
        tablaCalendario.getTableHeader().setBackground(Color.WHITE);
        tablaCalendario.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaCalendario.setSelectionBackground(colorSageClaro);
        tablaCalendario.setSelectionForeground(colorPrimarioAzul);
        tablaCalendario.setGridColor(Color.decode("#E2E8F0"));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < tablaCalendario.getColumnCount(); i++) {
            tablaCalendario.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        actualizarFechasHeader();
        limpiarCitas();

        JScrollPane scrollTabla = new JScrollPane(tablaCalendario);
        scrollTabla.getViewport().setBackground(Color.WHITE);
        scrollTabla.setBorder(BorderFactory.createLineBorder(Color.decode("#E2E8F0")));

        panelCentral.add(panelSuperior, BorderLayout.NORTH);
        panelCentral.add(scrollTabla, BorderLayout.CENTER);

        add(panelLateral, BorderLayout.WEST);
        add(panelCentral, BorderLayout.CENTER);
    }

    private void configurarBotonSuperior(JButton boton) {
        boton.setBackground(Color.WHITE);
        boton.setForeground(colorPrimarioAzul);
        boton.setFocusPainted(false);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(colorAccentTeal, 1),
                new EmptyBorder(8, 16, 8, 16)
        ));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public void actualizarFechasHeader() {
        LocalDate lunesDeEstaSemana = LocalDate.now().with(java.time.temporal.TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String[] dias = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};

        tablaCalendario.getColumnModel().getColumn(0).setHeaderValue("<html><center><b>Hora</b></center></html>");
        for (int i = 0; i < 7; i++) {
            LocalDate diaCalculado = lunesDeEstaSemana.plusDays(i);
            String tituloColumna = "<html><center><font size='4' color='#153462'><b>" + dias[i] + "</b></font><br>" +
                    "<font size='2' color='#4FA095'>" + diaCalculado.format(formatoFecha) + "</font></center></html>";
            tablaCalendario.getColumnModel().getColumn(i + 1).setHeaderValue(tituloColumna);
        }
        tablaCalendario.getTableHeader().repaint();
    }

    public String obtenerFechaPorColumna(int columna) {
        if (columna < 1 || columna > 7) return "";
        LocalDate lunesDeEstaSemana = LocalDate.now().with(java.time.temporal.TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate diaCalculado = lunesDeEstaSemana.plusDays(columna - 1);
        return diaCalculado.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    public void mostrarPerfilCliente(String nombre, String cedula, String telefono, String direccion, String fecha, String hora, String servicio, String descripcion, BiConsumer<String, String> alGuardarNotas, Runnable alAñadirCita) {
        JDialog dialog = new JDialog(this, "Información del Cliente", true);
        dialog.setSize(400, 610);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);
        dialog.setLayout(new BorderLayout());

        JPanel panelCard = new JPanel(null);
        panelCard.setBackground(Color.WHITE);

        JPanel panelBanner = new JPanel();
        panelBanner.setBackground(colorPrimarioAzul);
        panelBanner.setBounds(0, 0, 400, 105);
        panelCard.add(panelBanner);

        JPanel panelAvatar = new JPanel(new GridBagLayout());
        panelAvatar.setBackground(colorAccentTeal);
        panelAvatar.setBounds(155, 55, 85, 85);
        panelAvatar.setBorder(BorderFactory.createLineBorder(Color.WHITE, 4));

        String inicial = nombre.isEmpty() ? "U" : nombre.substring(0, 1).toUpperCase();
        JLabel lblInicial = new JLabel(inicial);
        lblInicial.setFont(new Font("Segoe UI", Font.BOLD, 38));
        lblInicial.setForeground(Color.WHITE);
        panelAvatar.add(lblInicial);
        panelCard.add(panelAvatar);

        panelCard.setComponentZOrder(panelAvatar, 0);
        panelCard.setComponentZOrder(panelBanner, 1);

        JLabel lblNombre = new JLabel(nombre, SwingConstants.CENTER);
        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblNombre.setForeground(Color.decode("#0F172A"));
        lblNombre.setBounds(10, 150, 380, 30);
        panelCard.add(lblNombre);

        JLabel lblTag = new JLabel("@cliente_verificado", SwingConstants.CENTER);
        lblTag.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTag.setForeground(colorAccentTeal);
        lblTag.setBounds(10, 178, 380, 20);
        panelCard.add(lblTag);

        JSeparator sep = new JSeparator();
        sep.setBounds(30, 205, 340, 2);
        sep.setForeground(Color.decode("#F1F5F9"));
        panelCard.add(sep);

        int startY = 215;
        int rowHeight = 26;
        panelCard.add(crearFilaInfo("Cédula Identidad", cedula, startY));
        panelCard.add(crearFilaInfo("Teléfono Móvil", telefono, startY + rowHeight));
        panelCard.add(crearFilaInfo("Domicilio", direccion, startY + (rowHeight * 2)));
        panelCard.add(crearFilaInfo("Fecha Asignada", fecha, startY + (rowHeight * 3)));
        panelCard.add(crearFilaInfo("Bloque Horario", hora, startY + (rowHeight * 4)));
        panelCard.add(crearFilaInfo("Tipo de Servicio", servicio, startY + (rowHeight * 5)));

        JLabel lblDescTitulo = new JLabel("Descripción / Notas Internas (Editable):");
        lblDescTitulo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblDescTitulo.setForeground(colorPrimarioAzul);
        lblDescTitulo.setBounds(40, 385, 320, 20);
        panelCard.add(lblDescTitulo);

        JTextArea txtDesc = new JTextArea(descripcion);
        txtDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtDesc.setForeground(Color.decode("#1E293B"));
        txtDesc.setBackground(colorCremaFondo);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setEditable(true);
        txtDesc.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        JScrollPane scrollDesc = new JScrollPane(txtDesc);
        scrollDesc.setBounds(40, 410, 320, 65);
        scrollDesc.setBorder(BorderFactory.createLineBorder(colorSageClaro));
        panelCard.add(scrollDesc);

        JButton btnNuevaCita = new JButton("Añadir Cita");
        btnNuevaCita.setBounds(40, 495, 150, 40);
        btnNuevaCita.setBackground(colorAccentTeal);
        btnNuevaCita.setForeground(Color.WHITE);
        btnNuevaCita.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnNuevaCita.setFocusPainted(false);
        btnNuevaCita.setBorder(BorderFactory.createEmptyBorder());
        btnNuevaCita.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnNuevaCita.addActionListener(e -> {
            dialog.dispose();
            alAñadirCita.run();
        });
        panelCard.add(btnNuevaCita);

        JButton btnGuardar = new JButton("Guardar y Cerrar");
        btnGuardar.setBounds(210, 495, 150, 40);
        btnGuardar.setBackground(colorPrimarioAzul);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnGuardar.setFocusPainted(false);
        btnGuardar.setBorder(BorderFactory.createEmptyBorder());
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGuardar.addActionListener(e -> {
            alGuardarNotas.accept(cedula, txtDesc.getText());
            dialog.dispose();
        });
        panelCard.add(btnGuardar);

        dialog.add(panelCard, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private JPanel crearFilaInfo(String titulo, String valor, int y) {
        JPanel fila = new JPanel(null);
        fila.setBackground(Color.WHITE);
        fila.setBounds(40, y, 320, 24);

        JLabel lblT = new JLabel(titulo + ":");
        lblT.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblT.setForeground(colorGrisTexto);
        lblT.setBounds(0, 0, 115, 24);

        JLabel lblV = new JLabel(valor);
        lblV.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblV.setForeground(Color.decode("#334155"));
        lblV.setBounds(120, 0, 200, 24);

        fila.add(lblT);
        fila.add(lblV);
        return fila;
    }

    public void limpiarCitas() {
        modeloCalendario.setRowCount(0);
        for (int i = 6; i <= 23; i++) {
            String hora = String.format("%02d:00", i);
            modeloCalendario.addRow(new Object[]{hora, "", "", "", "", "", "", ""});
        }
    }

    public void registrarAccionDiaria(ActionListener listener) { btnDiaria.addActionListener(listener); }
    public void registrarAccionSemanal(ActionListener listener) { btnSemanal.addActionListener(listener); }
    public void registrarAccionRegresar(ActionListener listener) { btnRegresar.addActionListener(listener); }
    public void registrarClicTabla(MouseAdapter adapter) { tablaCalendario.addMouseListener(adapter); }

    public DefaultTableModel getModeloCalendario() { return modeloCalendario; }
    public JTable getTablaCalendario() { return tablaCalendario; }
}