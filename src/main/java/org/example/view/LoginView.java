package org.example.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.net.URL;

public class LoginView extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtClave;

    private final Color colorFondoForm = Color.decode("#0F172A");
    private final Color colorCampos = Color.decode("#1E293B");
    private final Color colorTeal = Color.decode("#0D9488");
    private final Color colorTextoGris = Color.decode("#94A3B8");

    public LoginView() {
        setTitle("MEDY ANCES - Acceso al Sistema");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(850, 520);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new GridLayout(1, 2));

        JPanel panelIzquierdo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                URL imgUrl = getClass().getResource("/quilatoa-and-wild-flowers.jpg");
                File fileImg = new File("src/main/resources/quilatoa-and-wild-flowers.jpg");

                Image img = null;
                if (imgUrl != null) {
                    img = new ImageIcon(imgUrl).getImage();
                } else if (fileImg.exists()) {
                    img = new ImageIcon(fileImg.getAbsolutePath()).getImage();
                }

                if (img != null) {
                    g2d.drawImage(img, 0, 0, getWidth(), getHeight(), this);
                } else {
                    GradientPaint gp = new GradientPaint(0, 0, Color.decode("#0F172A"), getWidth(), getHeight(), Color.decode("#1E293B"));
                    g2d.setPaint(gp);
                    g2d.fillRect(0, 0, getWidth(), getHeight());

                    g2d.setColor(Color.WHITE);
                    g2d.setFont(new Font("Segoe UI", Font.BOLD, 26));
                    g2d.drawString("MEDY ANCES", 40, getHeight() / 2 - 10);
                    g2d.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                    g2d.drawString("Centro de Salud & Bienestar", 40, getHeight() / 2 + 20);
                }
            }
        };

        JPanel panelDerecho = new JPanel(new GridBagLayout());
        panelDerecho.setBackground(colorFondoForm);

        JPanel formContainer = new JPanel();
        formContainer.setOpaque(false);
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));

        JLabel lblTitulo = new JLabel("Iniciar Sesión");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubtitulo = new JLabel("Ingresa tus credenciales para continuar");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitulo.setForeground(colorTextoGris);
        lblSubtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblUser = new JLabel("Usuario");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUser.setForeground(Color.WHITE);
        lblUser.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtUsuario = new JTextField();
        txtUsuario.setMaximumSize(new Dimension(320, 42));
        txtUsuario.setPreferredSize(new Dimension(320, 42));
        txtUsuario.setBackground(colorCampos);
        txtUsuario.setForeground(Color.WHITE);
        txtUsuario.setCaretColor(Color.WHITE);
        txtUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsuario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#334155"), 1),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));
        txtUsuario.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblPass = new JLabel("Contraseña");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblPass.setForeground(Color.WHITE);
        lblPass.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtClave = new JPasswordField();
        txtClave.setMaximumSize(new Dimension(320, 42));
        txtClave.setPreferredSize(new Dimension(320, 42));
        txtClave.setBackground(colorCampos);
        txtClave.setForeground(Color.WHITE);
        txtClave.setCaretColor(Color.WHITE);
        txtClave.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtClave.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#334155"), 1),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));
        txtClave.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnIngresar = new JButton("Acceder");
        btnIngresar.setMaximumSize(new Dimension(320, 45));
        btnIngresar.setPreferredSize(new Dimension(320, 45));
        btnIngresar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnIngresar.setBackground(colorTeal);
        btnIngresar.setForeground(Color.WHITE);
        btnIngresar.setFocusPainted(false);
        btnIngresar.setOpaque(true);
        btnIngresar.setBorderPainted(false);
        btnIngresar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnIngresar.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnIngresar.addActionListener(e -> validarYAcceder());

        txtClave.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    validarYAcceder();
                }
            }
        });

        formContainer.add(lblTitulo);
        formContainer.add(Box.createVerticalStrut(6));
        formContainer.add(lblSubtitulo);
        formContainer.add(Box.createVerticalStrut(30));
        formContainer.add(lblUser);
        formContainer.add(Box.createVerticalStrut(8));
        formContainer.add(txtUsuario);
        formContainer.add(Box.createVerticalStrut(18));
        formContainer.add(lblPass);
        formContainer.add(Box.createVerticalStrut(8));
        formContainer.add(txtClave);
        formContainer.add(Box.createVerticalStrut(28));
        formContainer.add(btnIngresar);

        panelDerecho.add(formContainer);

        add(panelIzquierdo);
        add(panelDerecho);
    }

    private void validarYAcceder() {
        String usuario = txtUsuario.getText().trim();
        String clave = new String(txtClave.getPassword()).trim();

        if (usuario.equalsIgnoreCase("medyances") && clave.equals("medyances")) {
            this.dispose();
            new DashboardView().setVisible(true);
        } else if (usuario.isEmpty() || clave.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor complete todos los campos.", "Campos vacíos", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.", "Error de Autenticación", JOptionPane.ERROR_MESSAGE);
        }
    }
}