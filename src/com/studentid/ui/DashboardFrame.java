package com.studentid.ui;

import com.studentid.dao.StudentDAO;
import com.studentid.model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Map;

/**
 * Main Dashboard – Split Screen Layout.
 */
public class DashboardFrame extends JFrame {

    private final StudentDAO dao;
    
    // UI Containers to allow refreshing
    private JPanel rightStatsPanel;
    
    // Constants
    private static final Color HEADER_BLUE = ThemeConstants.PRIMARY;
    private static final Color SURFACE     = ThemeConstants.SURFACE;

    private JTextField txtSearch;

    public DashboardFrame(StudentDAO dao) {
        this.dao = dao;
        initUI();
    }

    private void initUI() {
        setTitle("Digital Student ID System – Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1000, 700));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(SURFACE);

        root.add(buildHeader(), BorderLayout.NORTH);

        JPanel splitBody = new JPanel(new GridLayout(1, 2, 20, 0));
        splitBody.setBackground(SURFACE);
        splitBody.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        splitBody.add(buildLeftPanel());

        rightStatsPanel = new JPanel(new BorderLayout());
        rightStatsPanel.setBackground(SURFACE);
        splitBody.add(rightStatsPanel);

        root.add(splitBody, BorderLayout.CENTER);
        add(root);
        
        // Populate stats asynchronously to ensure immediate UI display after login
        SwingUtilities.invokeLater(() -> refreshStats()); 
    }

    // ── Header ────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(14, 25, 14, 25));

        JLabel collegeName = new JLabel("🎓  KG College of Arts and Science");
        collegeName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        collegeName.setForeground(Color.WHITE);
        header.add(collegeName, BorderLayout.WEST);

        JButton btnLogout = new JButton("⏻  Logout") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(HEADER_BLUE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnLogout.setContentAreaFilled(false);
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.setFocusPainted(false);
        btnLogout.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 255, 255, 120), 1, true),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        btnLogout.addActionListener(e -> logout());
        
        header.add(btnLogout, BorderLayout.EAST);
        return header;
    }



    // ── Left Panel (Actions) ──────────────────────────────────────────
    private JPanel buildLeftPanel() {
        JPanel actions = new JPanel(new GridLayout(2, 1, 0, 24));
        actions.setBackground(SURFACE);

        actions.add(makeBigCard("➕", "Register New Student", "Add a new record to the system database.", e -> openAddStudent()));
        actions.add(makeBigCard("👥", "View All Students", "Browse, edit and manage existing student records.", e -> new StudentTableFrame(dao, this, this::refreshStats).setVisible(true)));

        JPanel leftPanel = new JPanel(new BorderLayout(0, 20)); // Reduced gap
        leftPanel.setBackground(SURFACE);
        // Reduced gap here translates to slightly wider boxes
        leftPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20)); 
        leftPanel.add(actions, BorderLayout.CENTER);
        leftPanel.add(buildSearchPanel(), BorderLayout.SOUTH);
        
        return leftPanel;
    }

    private JPanel buildSearchPanel() {
        JPanel card = new JPanel(new BorderLayout(0, 15)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(new Color(210, 220, 240));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 14, 14);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        // Reduce padding to make the search panel smaller
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        card.setMaximumSize(new Dimension(800, 140));

        JLabel title = new JLabel("🔍  Quick Student Search");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(ThemeConstants.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        JPanel inputArea = new JPanel(new BorderLayout(10, 0));
        inputArea.setOpaque(false);

        txtSearch = new JTextField();
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 215, 240), 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        txtSearch.addActionListener(e -> performPersistentSearch()); // Enter key to search

        JButton btnSearch = new JButton("Search") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(HEADER_BLUE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnSearch.setContentAreaFilled(false);
        btnSearch.setFocusPainted(false);
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSearch.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSearch.setPreferredSize(new Dimension(90, 32));
        btnSearch.addActionListener(e -> performPersistentSearch());

        inputArea.add(txtSearch, BorderLayout.CENTER);
        inputArea.add(btnSearch, BorderLayout.EAST);
        
        JPanel labelArea = new JPanel(new GridLayout(1, 1));
        labelArea.setOpaque(false);
        JLabel hint = new JLabel("Enter Student Name, ID or Register Number");
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(new Color(150, 165, 190));
        labelArea.add(hint);

        JPanel bottomGroup = new JPanel(new BorderLayout(0, 4));
        bottomGroup.setOpaque(false);
        bottomGroup.add(inputArea, BorderLayout.CENTER);
        bottomGroup.add(labelArea, BorderLayout.SOUTH);

        card.add(bottomGroup, BorderLayout.CENTER);
        return card;
    }

    private void performPersistentSearch() {
        String query = txtSearch.getText().trim();
        if (query.isEmpty()) return;

        try {
            Student found = dao.findById(query);
            new IDCardFrame(found).setVisible(true);
        } catch (Exception ex1) {
            try {
                Student found = dao.findByRegNumber(query);
                new IDCardFrame(found).setVisible(true);
            } catch (Exception ex2) {
                List<Student> results = dao.searchByName(query);
                if (results.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No student found matching: \"" + query + "\"",
                        "Search Result", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    new StudentTableFrame(dao, this, results, "Search Results", this::refreshStats).setVisible(true);
                }
            }
        }
    }

    private JButton makeBigCard(String icon, String title, String sub, ActionListener action) {
        JButton card = new JButton() {
            private boolean hovered = false;
            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                    @Override public void mouseExited (MouseEvent e) { hovered = false; repaint(); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                if (hovered) {
                    for (int i = 3; i >= 1; i--) {
                        g2.setColor(new Color(0, 0, 0, 8 * i));
                        g2.fillRoundRect(i, i, w, h, 14, 14);
                    }
                }
                g2.setColor(hovered ? new Color(245, 248, 255) : Color.WHITE);
                g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
                g2.setColor(hovered ? HEADER_BLUE : new Color(210, 220, 240));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, w - 2, h - 2, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override protected void paintBorder(Graphics g) {}
        };

        card.setContentAreaFilled(false);
        card.setFocusPainted(false);
        card.setLayout(new GridBagLayout());
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.addActionListener(action);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        
        JLabel iconLbl = new JLabel(icon, JLabel.CENTER);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 56));
        iconLbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        card.add(iconLbl, gbc);

        gbc.gridy = 1;
        JLabel titleLbl = new JLabel(title, JLabel.CENTER);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLbl.setForeground(ThemeConstants.TEXT_PRIMARY);
        card.add(titleLbl, gbc);

        gbc.gridy = 2;
        JLabel subLbl = new JLabel(sub, JLabel.CENTER);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subLbl.setForeground(new Color(100, 116, 139));
        subLbl.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        card.add(subLbl, gbc);

        return card;
    }

    // ── Right Panel (Stats) ──────────────────────────────────────────
    public void refreshStats() {
        if (rightStatsPanel == null) return;
        
        rightStatsPanel.removeAll();
        rightStatsPanel.setLayout(new BorderLayout());

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // Header Title
        JLabel stTitle = new JLabel("📊  Live Statistics & Reports");
        stTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        stTitle.setForeground(ThemeConstants.TEXT_PRIMARY);
        stTitle.setBorder(BorderFactory.createEmptyBorder(0, 5, 15, 0));
        
        JPanel titleWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleWrap.setBackground(Color.WHITE);
        titleWrap.add(stTitle);
        centerPanel.add(titleWrap);

        int total = dao.getTotalCount();
        int deptCount = dao.getDistinctDepartments().size();

        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 14, 0));
        cardsPanel.setBackground(Color.WHITE);
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        cardsPanel.add(makeSummaryCard("Total Students", String.valueOf(total), ThemeConstants.PRIMARY));
        cardsPanel.add(makeSummaryCard("Departments", String.valueOf(deptCount), ThemeConstants.PRIMARY));
        cardsPanel.add(makeSummaryCard("Data File", "students.txt", ThemeConstants.PRIMARY));
        centerPanel.add(cardsPanel);

        JPanel tablesPanel = new JPanel(new GridLayout(1, 2, 14, 0));
        tablesPanel.setBackground(Color.WHITE);
        tablesPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        tablesPanel.add(buildDepartmentTable());
        tablesPanel.add(buildYearTable());
        centerPanel.add(tablesPanel);

        JPanel listPanel = buildStudentSummaryTable();
        centerPanel.add(listPanel);

        JPanel outerPaper = new JPanel(new BorderLayout());
        outerPaper.setBackground(SURFACE);
        outerPaper.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        outerPaper.add(centerPanel, BorderLayout.CENTER);

        JScrollPane scrollCenter = new JScrollPane(outerPaper);
        scrollCenter.setBorder(BorderFactory.createEmptyBorder());
        scrollCenter.getVerticalScrollBar().setUnitIncrement(16);
        scrollCenter.setBackground(SURFACE);
        scrollCenter.getViewport().setBackground(SURFACE);

        rightStatsPanel.add(scrollCenter, BorderLayout.CENTER);
        rightStatsPanel.revalidate();
        rightStatsPanel.repaint();
    }

    private JPanel makeSummaryCard(String label, String value, Color color) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 6)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(new Color(255, 255, 255, 60));
                g2.fillRoundRect(0, 0, 5, getHeight() - 1, 4, 4);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 14));
        card.setPreferredSize(new Dimension(0, 80));

        JLabel valLabel = new JLabel(value, JLabel.LEFT);
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valLabel.setForeground(Color.WHITE);
        
        JLabel lblLabel = new JLabel(label, JLabel.LEFT);
        lblLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblLabel.setForeground(new Color(210, 220, 240));

        card.add(valLabel);
        card.add(lblLabel);
        return card;
    }

    private JPanel buildDepartmentTable() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);
        JLabel title = new JLabel("By Department");
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setForeground(Color.BLACK);
        DefaultTableModel model = new DefaultTableModel(new String[]{"Department", "Count"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        List<String> depts = dao.getDistinctDepartments();
        if (depts.isEmpty()) model.addRow(new Object[]{"No data", "0"});
        else for (String d : depts) model.addRow(new Object[]{d, dao.getCountByDepartment(d)});
        
        JTable table = buildStyledTable(model);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(0, 160));
        scroll.setBorder(BorderFactory.createLineBorder(ThemeConstants.BORDER, 1));
        panel.add(title, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildYearTable() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);
        JLabel title = new JLabel("By Year of Study");
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setForeground(Color.BLACK);
        DefaultTableModel model = new DefaultTableModel(new String[]{"Year", "Count"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        Map<String, Long> yearMap = dao.getCountByYear();
        if (yearMap.isEmpty()) model.addRow(new Object[]{"No data", "0"});
        else yearMap.entrySet().stream().sorted(Map.Entry.comparingByKey())
                    .forEach(e -> model.addRow(new Object[]{e.getKey(), e.getValue()}));

        JTable table = buildStyledTable(model);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(0, 160));
        scroll.setBorder(BorderFactory.createLineBorder(ThemeConstants.BORDER, 1));
        panel.add(title, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildStudentSummaryTable() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);
        JLabel title = new JLabel("Recently Registered");
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setForeground(Color.BLACK);
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Name", "Department", "Year"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        List<Student> all = dao.getAllStudents();
        if (all.isEmpty()) {
            model.addRow(new Object[]{"—", "No students", "—", "—"});
        } else {
            for (int i = Math.max(0, all.size() - 20); i < all.size(); i++) {
                Student s = all.get(i);
                model.addRow(new Object[]{s.getStudentId(), s.getName(), s.getDepartment(), s.getYear()});
            }
        }
        JTable table = buildStyledTable(model);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(0, 200));
        scroll.setBorder(BorderFactory.createLineBorder(ThemeConstants.BORDER, 1));
        panel.add(title, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JTable buildStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setGridColor(ThemeConstants.BORDER);
        table.setShowGrid(true);
        
        // Force header colors
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setBackground(HEADER_BLUE); // Unified brand blue
        headerRenderer.setForeground(Color.WHITE);
        headerRenderer.setFont(new Font("Segoe UI", Font.BOLD, 12));
        headerRenderer.setHorizontalAlignment(JLabel.CENTER);
        headerRenderer.setOpaque(true);
        
        for (int i = 0; i < table.getModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }
        
        table.getTableHeader().setReorderingAllowed(false);
        table.setSelectionBackground(ThemeConstants.TABLE_SELECT);
        table.setSelectionForeground(Color.BLACK);
        table.setBackground(Color.WHITE);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tbl, Object val,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                if (!sel) c.setBackground(row % 2 == 0 ? Color.WHITE : ThemeConstants.TABLE_STRIPE);
                ((JComponent) c).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                c.setForeground(Color.BLACK);
                return c;
            }
        });
        return table;
    }

    // ================================================================
    // Menu Actions
    // ================================================================
    private void openAddStudent() {
        new StudentFormFrame(dao, null, this::refreshStats).setVisible(true);
    }



    private void openIDCard() {
        String id = JOptionPane.showInputDialog(this,
            "Enter Student ID to view Digital ID Card:", "View ID Card",
            JOptionPane.QUESTION_MESSAGE);
        if (id == null || id.trim().isEmpty()) return;
        try {
            Student s = dao.findById(id.trim());
            new IDCardFrame(s).setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Not Found", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportRecords() {
        try {
            dao.exportToText("student_records_export.txt");
            JOptionPane.showMessageDialog(this, "✅ Records exported to student_records_export.txt",
                "Export Successful", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showFileInfo() {
        String info = "📁  FILE STORAGE INFORMATION\n─────────────────────────────────────\n"
            + "Primary File : students.txt\n"
            + "Activity Log : activity_log.txt\n"
            + "Export File  : student_records_export.txt\n";
        JOptionPane.showMessageDialog(this, info, "File Storage Info", JOptionPane.INFORMATION_MESSAGE);
    }

    private void logout() {
        int c = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) { dispose(); new LoginFrame().setVisible(true); }
    }
}
