package com.studentid.ui;

import java.awt.*;
import javax.swing.*;

/**
 * Centralized design token system for the Digital Student ID System.
 * All frames reference this class for colours and fonts.
 */
public class ThemeConstants {

    // ── Colour Palette ───────────────────────────────────────────────
    public static final Color PRIMARY        = new Color(5,   55,  114); // New brand blue
    public static final Color PRIMARY_HOVER  = new Color(40,  85,  140); // Faded dim blue for hover
    public static final Color PRIMARY_LIGHT  = new Color(230, 237, 255);
    public static final Color ACCENT         = new Color(180, 210, 255);
    public static final Color ACCENT_DARK    = new Color(5,   55,  114); // Same as primary
    public static final Color SURFACE        = new Color(237, 242, 255);
    public static final Color CARD_BG        = Color.WHITE;
    public static final Color HEADER_BG      = new Color(5,   55,  114);
    public static final Color TEXT_PRIMARY   = new Color(25,  40,  80);
    public static final Color TEXT_MUTED     = new Color(100, 116, 139);
    public static final Color BORDER         = new Color(210, 220, 240);
    public static final Color SUCCESS        = new Color(22,  163, 74);
    public static final Color DANGER         = new Color(220, 38,  38);
    public static final Color TABLE_STRIPE   = new Color(237, 242, 255);
    public static final Color TABLE_HEADER   = new Color(5,   55,  114);
    public static final Color TABLE_SELECT   = new Color(210, 225, 255);

    // ── Font Scale ───────────────────────────────────────────────────
    public static final Font FONT_HEADING    = new Font("Segoe UI", Font.BOLD,  18);
    public static final Font FONT_SUBHEAD    = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_BODY       = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_CAPTION    = new Font("Segoe UI", Font.PLAIN, 10);
    public static final Font FONT_STAT_NUM   = new Font("Segoe UI", Font.BOLD,  26);
    public static final Font FONT_STAT_LBL   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BTN        = new Font("Segoe UI", Font.BOLD,  12);
    public static final Font FONT_MONOSPACE  = new Font("Consolas",  Font.PLAIN, 11);

    // ── Dimension Tokens ─────────────────────────────────────────────
    public static final int RADIUS           = 10;
    public static final int CARD_PAD_H       = 20;
    public static final int CARD_PAD_V       = 14;

    // ── Utility Helpers ──────────────────────────────────────────────

    /** Shared dialog style – apply before every JOptionPane call. */
    public static void styleDialogs() {
        UIManager.put("OptionPane.background",    Color.WHITE);
        UIManager.put("Panel.background",         Color.WHITE);
        UIManager.put("OptionPane.messageFont",   FONT_BODY);
        UIManager.put("Button.font",              FONT_BTN);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
    }

    /** Builds a consistently styled action button. */
    public static JButton makeBtn(String text, Color bg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Hover effect: faded dim blue when pointer moves over it
                Color c = getModel().isRollover() ? ThemeConstants.PRIMARY_HOVER : bg;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setFont(FONT_BTN);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private ThemeConstants() {}
}
