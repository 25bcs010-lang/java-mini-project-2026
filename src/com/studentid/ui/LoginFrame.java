package com.studentid.ui;

import com.studentid.dao.StudentDAO;
import com.studentid.model.Admin;

import javax.swing.*;
import java.awt.*;

/**
 * Login screen for the Digital Student ID System.
 * Demonstrates: Swing GUI (JFrame, JTextField, JPasswordField, JButton, JLabel),
 *               Exception Handling, Encapsulation.
 */
public class LoginFrame extends JFrame {

    private JTextField     txtUsername;
    private JPasswordField txtPassword;
    private Admin          admin;
    private StudentDAO     dao;

    public LoginFrame() {
        admin = new Admin("Administrator", "admin", "admin123");
        dao   = new StudentDAO();
        initUI();
    }

    private void initUI() {
        setTitle("KG College of Arts and Science – Login");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setResizable(true);

        // ── Root panel: light blue surface ───────────────────────────
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(237, 242, 255));

        // ── Top header bar ────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(5, 55, 114));
        header.setPreferredSize(new Dimension(0, 72));
        header.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 30));

        JPanel headLeft = new JPanel(new GridBagLayout());
        headLeft.setOpaque(false);
        JLabel headTitle = new JLabel("🎓  KG College of Arts and Science");
        headTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        headTitle.setForeground(Color.WHITE);
        headLeft.add(headTitle);

        JPanel headRight = new JPanel(new GridBagLayout());
        headRight.setOpaque(false);
        JLabel headSub = new JLabel("Student ID & Profile Management System");
        headSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        headSub.setForeground(new Color(180, 210, 255));
        headRight.add(headSub);

        header.add(headLeft,  BorderLayout.WEST);
        header.add(headRight, BorderLayout.EAST);


        
        // ── Load Background Image ──────────────────────────────────────
        Image bgImage = null;
        try {
            java.net.URL url = getClass().getResource("/com/studentid/ui/login_bg.png");
            if (url != null) bgImage = new ImageIcon(url).getImage();
            else System.err.println("Could not find login_bg.png");
        } catch (Exception e) {}
        final Image finalBgImage = bgImage;

        // ── Center: login card floated to top-center ──────────────────
        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 60)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (finalBgImage != null) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g2.drawImage(finalBgImage, 0, 0, getWidth(), getHeight(), this);
                    g2.setColor(new Color(15, 30, 60, 130)); // Navy blue dark overlay for readability
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        center.setOpaque(true);
        center.setBackground(new Color(237, 242, 255));

        // White card
        JPanel card = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.setColor(new Color(210, 220, 240));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(420, 350));
        card.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill  = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 0);

        // ── Card title ────────────────────────────
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 24, 0);
        JPanel cardTitle = new JPanel(new GridLayout(2, 1, 0, 4));
        cardTitle.setOpaque(false);
        JLabel loginHead = new JLabel("Welcome back");
        loginHead.setFont(new Font("Segoe UI", Font.BOLD, 20));
        loginHead.setForeground(new Color(5, 55, 114));
        JLabel loginSub = new JLabel("Sign in to your administrator account");
        loginSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        loginSub.setForeground(new Color(100, 116, 139));
        cardTitle.add(loginHead);
        cardTitle.add(loginSub);
        card.add(cardTitle, gbc);

        // ── Username label ────────────────────────
        gbc.gridy = 1; gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 4, 0);
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setForeground(new Color(50, 65, 100));
        card.add(lblUser, gbc);

        // ── Username field ────────────────────────
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 18, 0);
        txtUsername = new JTextField();
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtUsername.setPreferredSize(new Dimension(0, 40));
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 215, 240), 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        card.add(txtUsername, gbc);

        // ── Password label ────────────────────────
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 4, 0);
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPass.setForeground(new Color(50, 65, 100));
        card.add(lblPass, gbc);

        // ── Password field ────────────────────────
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 28, 0);
        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtPassword.setPreferredSize(new Dimension(0, 40));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 215, 240), 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        card.add(txtPassword, gbc);

        // ── Login button ──────────────────────────
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 14, 0);
        JButton btnLogin = new JButton("Sign In") {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Normal = brand blue, Pressed = darker blue, no rollover animation
                // Faded dim blue when pointer moves over it (rollover)
                Color bg = getModel().isRollover()
                    ? new Color(40, 85, 140)
                    : new Color(5, 55, 114);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnLogin.setContentAreaFilled(false);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setPreferredSize(new Dimension(0, 42));
        btnLogin.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.add(btnLogin, gbc);

        // ── Hint ──────────────────────────────────
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 0, 0);
        JLabel hint = new JLabel("Default: admin / admin123", JLabel.CENTER);
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(new Color(150, 165, 190));
        card.add(hint, gbc);

        // Listeners
        btnLogin.addActionListener(e -> performLogin());
        txtPassword.addActionListener(e -> performLogin());

        center.add(card);

        // ── Footer ───────────────────────────────────────────────────
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        footer.setBackground(new Color(237, 242, 255));
        footer.setPreferredSize(new Dimension(0, 40));
        JLabel footerLbl = new JLabel("© KG College of Arts and Science  |  Student ID Management System");
        footerLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerLbl.setForeground(new Color(150, 165, 190));
        footer.add(footerLbl);

        root.add(header, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        add(root);
    }

    private void performLogin() {
        try {
            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword()).trim();

            if (username.isEmpty()) throw new IllegalArgumentException("Username cannot be empty.");
            if (password.isEmpty()) throw new IllegalArgumentException("Password cannot be empty.");

            if (admin.authenticate(username, password)) {
                dispose();
                new DashboardFrame(dao).setVisible(true);
            } else {
                throw new SecurityException("Invalid credentials. Please try again.");
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtUsername.requestFocus();
        } catch (SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Failed", JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
            txtPassword.requestFocus();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unexpected error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
