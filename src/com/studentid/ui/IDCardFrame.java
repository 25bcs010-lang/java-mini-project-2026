package com.studentid.ui;

import com.studentid.model.Student;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/**
 * Displays a beautiful digital student ID card using custom Graphics2D painting.
 * Demonstrates: Swing (JFrame, JPanel, JScrollPane, JButton),
 *               Custom painting with Graphics2D, Inner class.
 */
public class IDCardFrame extends JFrame {

    private final Student student;

    public IDCardFrame(Student student) {
        this.student = student;
        initUI();
    }

    private void initUI() {
        setTitle("Digital ID Card — " + student.getName());
        setSize(440, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setResizable(true);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(ThemeConstants.SURFACE);

        // ── Header ──────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout(15, 0));
        header.setBackground(ThemeConstants.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 14));

        JButton btnBack = new JButton("\u2190");
        btnBack.setFont(new Font("Arial", Font.BOLD, 28));
        btnBack.setForeground(Color.WHITE);
        btnBack.setContentAreaFilled(false);
        btnBack.setBorderPainted(false);
        btnBack.setFocusPainted(false);
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBack.addActionListener(e -> dispose());

        JLabel title = new JLabel("🪪  Digital Student Identity Card");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(Color.WHITE);

        header.add(btnBack, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);

        // ── ID Card Panel (custom-painted) ───────────────────────────
        IDCardCanvas canvas = new IDCardCanvas(student);

        JScrollPane scrollPane = new JScrollPane(canvas);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // ── Buttons ──────────────────────────────────────────────────
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnPanel.setBackground(new Color(237, 242, 255));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 215, 230)));

        JButton btnPrint = makeBtn("🖨️  Print", new Color(0, 105, 92));
        JButton btnClose = makeBtn("✖  Close",  new Color(190, 30, 30));

        btnPrint.addActionListener(e -> {
            try {
                java.awt.print.PrinterJob job = java.awt.print.PrinterJob.getPrinterJob();
                job.setPrintable((g, pf, page) -> {
                    if (page > 0) return java.awt.print.Printable.NO_SUCH_PAGE;
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.translate(pf.getImageableX(), pf.getImageableY());
                    canvas.printAll(g);
                    return java.awt.print.Printable.PAGE_EXISTS;
                });
                if (job.printDialog()) {
                    job.print();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Print error: " + ex.getMessage(), "Print Failed", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnClose.addActionListener(e -> dispose());

        btnPanel.add(btnPrint);
        btnPanel.add(btnClose);

        wrapper.add(header,     BorderLayout.NORTH);
        wrapper.add(scrollPane, BorderLayout.CENTER);
        wrapper.add(btnPanel,   BorderLayout.SOUTH);
        add(wrapper);
    }

    private JButton makeBtn(String text, Color color) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? getBackground().brighter() : getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setContentAreaFilled(false);
        btn.setFont(ThemeConstants.FONT_BTN);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(7, 20, 7, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}

// ════════════════════════════════════════════════════════════════════
// Inner class: Custom-painted ID Card Canvas
// Demonstrates: Inner class, Graphics2D, custom paintComponent override
// ════════════════════════════════════════════════════════════════════
class IDCardCanvas extends JPanel {

    private final Student student;

    IDCardCanvas(Student student) {
        this.student = student;
        setPreferredSize(new Dimension(390, 530));
        setBackground(new Color(237, 242, 255));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();

        // Enable anti-aliasing for smooth graphics
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,       RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,  RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,          RenderingHints.VALUE_RENDER_QUALITY);

        int cx = 25, cy = 20, cw = 340, ch = 490;

        drawCardShadow(g2, cx, cy, cw, ch);
        drawCardBackground(g2, cx, cy, cw, ch);
        drawCardBorder(g2, cx, cy, cw, ch);
        drawCardHeader(g2, cx, cy, cw);
        drawPhotoPlaceholder(g2, cx, cy);
        drawStudentDetails(g2, cx, cy, cw);
        drawDivider(g2, cx, cy, cw, 230);
        drawPersonalDetails(g2, cx, cy, cw);
        drawFooter(g2, cx, cy, cw, ch);

        g2.dispose();
    }

    // ── Sub-draw methods (Modular design) ────────────────────────────

    private void drawCardShadow(Graphics2D g2, int x, int y, int w, int h) {
        g2.setColor(new Color(0, 0, 0, 25));
        g2.fillRoundRect(x + 6, y + 6, w, h, 22, 22);
    }

    private void drawCardBackground(Graphics2D g2, int x, int y, int w, int h) {
        GradientPaint bg = new GradientPaint(
                x, y, Color.WHITE, x, y + h, new Color(228, 238, 255));
        g2.setPaint(bg);
        g2.fillRoundRect(x, y, w, h, 20, 20);
    }

    private void drawCardBorder(Graphics2D g2, int x, int y, int w, int h) {
        g2.setColor(new Color(21, 101, 192));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(x, y, w, h, 20, 20);
    }

    private void drawCardHeader(Graphics2D g2, int x, int y, int w) {
        // Blue gradient header band
        GradientPaint headerGrad = new GradientPaint(
                x, y, ThemeConstants.PRIMARY, x + w, y, new Color(40, 120, 180));
        g2.setPaint(headerGrad);
        g2.fillRoundRect(x, y, w, 85, 20, 20);
        g2.fillRect(x, y + 65, w, 20); // flatten bottom corners

        // Institution name
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        drawCentered(g2, "KG COLLEGE OF ARTS AND SCIENCE", x, y + 32, w);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        drawCentered(g2, "Autonomous | NAAC Accredited | Coimbatore", x, y + 50, w);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2.setColor(new Color(255, 230, 100));
        drawCentered(g2, "\u2B25  STUDENT IDENTITY CARD  \u2B25", x, y + 72, w);
    }

    private void drawPhotoPlaceholder(Graphics2D g2, int x, int y) {
        int px = x + 22, py = y + 100, pw = 82, ph = 100;

        // Photo frame
        g2.setColor(new Color(200, 218, 248));
        g2.fillRoundRect(px, py, pw, ph, 10, 10);
        g2.setColor(new Color(21, 101, 192));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(px, py, pw, ph, 10, 10);

        // Photo icon
        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 34));
        g2.setColor(new Color(21, 101, 192));
        drawCentered(g2, "👤", px, py + 62, pw);

        g2.setFont(new Font("Segoe UI", Font.ITALIC, 9));
        g2.setColor(Color.GRAY);
        drawCentered(g2, "Photo", px, py + ph + 14, pw);
    }

    private void drawStudentDetails(Graphics2D g2, int x, int y, int w) {
        int dx = x + 118, dy = y + 108;

        // Full Name
        g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
        g2.setColor(ThemeConstants.PRIMARY);
        g2.drawString(safe(student.getName()), dx, dy);
        dy += 20;

        // Course & Department
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g2.setColor(new Color(80, 80, 80));
        String course = safe(student.getCourseName()) + " – " + safe(student.getDepartment());
        if (course.length() > 28) course = course.substring(0, 26) + "…";
        g2.drawString(course, dx, dy);
        dy += 18;

        // Student ID (highlighted)
        g2.setColor(new Color(21, 101, 192));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g2.drawString("ID: " + safe(student.getStudentId()), dx, dy);
        dy += 18;

        g2.setColor(Color.DARK_GRAY);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2.drawString("Reg No: " + safe(student.getRegNumber()), dx, dy);
        dy += 16;
        g2.drawString("Year: " + safe(student.getYear()) + "   Sec: " + safe(student.getSection()), dx, dy);
    }

    private void drawDivider(Graphics2D g2, int x, int y, int w, int offset) {
        g2.setColor(new Color(180, 210, 240));
        g2.setStroke(new BasicStroke(1f));
        g2.drawLine(x + 15, y + offset, x + w - 15, y + offset);
    }

    private void drawPersonalDetails(Graphics2D g2, int x, int y, int w) {
        int infoX = x + 20, infoY = y + 248;
        int colMid = x + 130;

        // Section title
        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g2.setColor(ThemeConstants.PRIMARY);
        g2.drawString("PERSONAL DETAILS", infoX, infoY);
        infoY += 18;

        String[][] details = {
                {"Date of Birth",  safe(student.getDob())},
                {"Blood Group",    safe(student.getBloodGroup())},
                {"Gender",         safe(student.getGender())},
                {"Phone",          safe(student.getPhone())},
                {"Email",          safe(student.getEmail())}
        };

        for (String[] d : details) {
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g2.setColor(new Color(80, 80, 80));
            g2.drawString(d[0] + ":", infoX, infoY);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.setColor(Color.BLACK);
            String val = d[1].isEmpty() ? "—" : d[1];
            if (val.length() > 26) val = val.substring(0, 24) + "…";
            g2.drawString(val, colMid, infoY);
            infoY += 17;
        }

        // Address
        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g2.setColor(new Color(80, 80, 80));
        g2.drawString("Address:", infoX, infoY);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g2.setColor(Color.BLACK);
        String addr = safe(student.getAddress());
        if (addr.isEmpty()) addr = "—";
        if (addr.length() > 26) addr = addr.substring(0, 24) + "…";
        g2.drawString(addr, colMid, infoY);
    }

    private void drawFooter(Graphics2D g2, int x, int y, int w, int h) {
        int fy = y + h - 68;

        drawDivider(g2, x, y, w, h - 70);

        // ── Real drawn barcode ─────────────────────────────────────
        drawBarcode(g2, x + 30, fy + 4, w - 60, 36, safe(student.getStudentId()));

        g2.setFont(new Font("Monospaced", Font.PLAIN, 9));
        g2.setColor(ThemeConstants.PRIMARY);
        drawCentered(g2, safe(student.getStudentId()), x, fy + 46, w);


        // Valid year text
        g2.setFont(new Font("Segoe UI", Font.ITALIC, 9));
        g2.setColor(new Color(120, 120, 140));
        drawCentered(g2, "Valid for Academic Year 2024–2025", x, fy + 44, w);

        // Signature area
        g2.setColor(new Color(180, 200, 230));
        g2.setStroke(new BasicStroke(0.8f));
        g2.drawLine(x + 20,       fy + 58, x + 100,       fy + 58);
        g2.drawLine(x + w - 110,  fy + 58, x + w - 20,    fy + 58);

        g2.setFont(new Font("Segoe UI", Font.ITALIC, 8));
        g2.setColor(Color.GRAY);
        g2.drawString("Student Signature", x + 20,      fy + 68);
        g2.drawString("Authorised Signatory", x + w - 110, fy + 68);
    }

    // ── Utilities ────────────────────────────────────────────────────

    /** Draws centered text within a bounding box. */
    private void drawCentered(Graphics2D g2, String text, int x, int y, int width) {
        FontMetrics fm = g2.getFontMetrics();
        int textX = x + (width - fm.stringWidth(text)) / 2;
        g2.drawString(text, textX, y);
    }

    /** Returns empty string if value is null. */
    private String safe(String val) {
        return (val == null) ? "" : val.trim();
    }

    /**
     * Draws a realistic barcode using Graphics2D filled rectangles.
     * Bar widths and gaps are derived from the student ID characters.
     */
    private void drawBarcode(Graphics2D g2, int x, int y, int totalWidth, int barHeight, String data) {
        if (data == null || data.isEmpty()) data = "000000";

        // Generate a deterministic bar pattern from the data
        int[] barWidths = new int[60];
        for (int i = 0; i < barWidths.length; i++) {
            char c = data.charAt(i % data.length());
            // Alternate between narrow (1–2) and wide (3–4) bars based on char value
            barWidths[i] = ((c + i) % 3 == 0) ? 3 : ((c + i) % 2 == 0) ? 2 : 1;
        }

        // Calculate total units to scale into totalWidth
        int totalUnits = 0;
        for (int w : barWidths) totalUnits += w;
        // Add gaps (1 unit each) between bars
        totalUnits += barWidths.length - 1;
        float unitPx = (float) totalWidth / totalUnits;

        // Draw alternating filled bars and white gaps
        float drawX = x;
        for (int i = 0; i < barWidths.length; i++) {
            float barPx = barWidths[i] * unitPx;
            if (i % 2 == 0) {
                // Dark bar
                g2.setColor(ThemeConstants.PRIMARY);
                g2.fillRect(Math.round(drawX), y, Math.max(1, Math.round(barPx)), barHeight);
            }
            // else: white gap (background shows through)
            drawX += barPx + unitPx; // bar + 1-unit gap
        }

        // Left and right guard bars (always present on real barcodes)
        g2.setColor(ThemeConstants.PRIMARY);
        g2.fillRect(x, y, 2, barHeight + 4);
        g2.fillRect(x + totalWidth - 2, y, 2, barHeight + 4);
    }
}
