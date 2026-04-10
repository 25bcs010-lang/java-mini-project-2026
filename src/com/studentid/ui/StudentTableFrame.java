package com.studentid.ui;

import com.studentid.dao.StudentDAO;
import com.studentid.model.Student;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Displays all student records in a JTable with search and action buttons.
 * Double-clicking a student (or clicking "View ID Card") shows the ID card
 * inline on the RIGHT side of the page. Clicking outside the ID card hides it.
 *
 * Demonstrates: JTable, TableModel, Swing Layout, Exception Handling,
 *               Constructor Overloading (Polymorphism).
 */
public class StudentTableFrame extends JFrame {

    private final StudentDAO        dao;
    private final JFrame            parentFrame;
    private final Runnable          onDataChanged;
    private       List<Student>     students;
    private       JTable            table;
    private       DefaultTableModel tableModel;
    private       JLabel            countLabel;
    private       JTextField        searchField;
    private       JComboBox<String> cbDeptFilter, cbYearFilter, cbCourseFilter;

    // ── Inline ID Card panel ─────────────────────────────────────────
    private JPanel      idCardPanel;
    private boolean     idCardVisible = false;

    private static final String[] COLUMNS = {
            "Student ID", "Full Name", "Reg Number",
            "Department", "Year", "Section", "Blood Group", "Phone"
    };

    // ── Constructors (Overloading – Polymorphism) ────────────────────
    public StudentTableFrame(StudentDAO dao, JFrame parent, Runnable refreshCallback) {
        this(dao, parent, dao.getAllStudents(), "All Students", refreshCallback);
    }

    public StudentTableFrame(StudentDAO dao, JFrame parent, List<Student> filteredList, Runnable refreshCallback) {
        this(dao, parent, filteredList, "Search Results", refreshCallback);
    }

    public StudentTableFrame(StudentDAO dao, JFrame parent,
                             List<Student> students, String subtitle, Runnable refreshCallback) {
        this.dao           = dao;
        this.parentFrame   = parent;
        this.students      = students;
        this.onDataChanged = refreshCallback;
        initUI(subtitle);
    }

    private void initUI(String subtitle) {
        setTitle("Student Records — " + subtitle);
        setSize(1000, 580);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(780, 420));

        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(ThemeConstants.SURFACE);

        // ── Header ──────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setBackground(ThemeConstants.PRIMARY);
        header.setPreferredSize(new Dimension(0, 60));
        // White line separator at the bottom of the header
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Color.WHITE),
            BorderFactory.createEmptyBorder(0, 15, 0, 20)
        ));

        JButton btnBack = new JButton("\u2190");
        btnBack.setFont(new Font("Arial", Font.BOLD, 28));
        btnBack.setForeground(Color.WHITE);
        btnBack.setContentAreaFilled(false);
        btnBack.setBorderPainted(false);
        btnBack.setFocusPainted(false);
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBack.addActionListener(e -> dispose());

        countLabel = new JLabel("\u25A3  " + subtitle + "  (" + students.size() + " records)");
        countLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        countLabel.setForeground(Color.WHITE);

        JPanel leftW = new JPanel(new GridBagLayout()); 
        leftW.setOpaque(false);
        GridBagConstraints gbcLeft = new GridBagConstraints();
        gbcLeft.gridx = 0; leftW.add(btnBack, gbcLeft);
        gbcLeft.gridx = 1; 
        gbcLeft.insets = new Insets(0, 15, 0, 0);
        leftW.add(countLabel, gbcLeft);

        // Search bar (restored)
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBar.setOpaque(false);
        searchField = new JTextField(15);
        searchField.setFont(ThemeConstants.FONT_BODY);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.WHITE, 1, true),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        searchField.setBackground(Color.WHITE);

        JButton searchBtn = ThemeConstants.makeBtn("Search", ThemeConstants.ACCENT_DARK);
        JButton resetBtn  = ThemeConstants.makeBtn("Refresh", Color.GRAY);

        searchBar.add(searchField);
        searchBar.add(searchBtn);
        searchBar.add(resetBtn);

        JPanel rightW = new JPanel(new GridBagLayout()); 
        rightW.setOpaque(false);
        rightW.add(searchBar);

        header.add(leftW,  BorderLayout.WEST);
        header.add(rightW, BorderLayout.EAST);

        // ── Filter Bar ──────────────────────────────────────────────
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterBar.setBackground(ThemeConstants.SURFACE);
        filterBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeConstants.BORDER));

        JLabel filterIcon = new JLabel("  \uD83D\uDCC1  Filters:  ");
        filterIcon.setFont(ThemeConstants.FONT_SUBHEAD);
        filterBar.add(filterIcon);

        cbDeptFilter = createStyledFilterCombo("All Departments", dao.getDistinctDepartments());
        cbYearFilter = createStyledFilterCombo("All Years", dao.getDistinctYears());
        cbCourseFilter = createStyledFilterCombo("All Courses", dao.getDistinctCourses());

        filterBar.add(new JLabel("Dept:"));   filterBar.add(cbDeptFilter);
        filterBar.add(new JLabel("Year:"));   filterBar.add(cbYearFilter);
        filterBar.add(new JLabel("Course:")); filterBar.add(cbCourseFilter);

        JButton btnResetFilters = new JButton("\u21BA Reset");
        btnResetFilters.setFont(ThemeConstants.FONT_CAPTION);
        btnResetFilters.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnResetFilters.addActionListener(e -> {
            searchField.setText("");
            cbDeptFilter.setSelectedIndex(0);
            cbYearFilter.setSelectedIndex(0);
            cbCourseFilter.setSelectedIndex(0);
            applyFilters();
        });
        filterBar.add(btnResetFilters);

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(header, BorderLayout.NORTH);
        topContainer.add(filterBar, BorderLayout.SOUTH);

        // ── JTable ───────────────────────────────────────────────────
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(32);
        table.setFont(ThemeConstants.FONT_BODY);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(ThemeConstants.BORDER);
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setReorderingAllowed(false);
        
        // Force header colors
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setBackground(ThemeConstants.TABLE_HEADER); 
        headerRenderer.setForeground(Color.WHITE);
        headerRenderer.setFont(ThemeConstants.FONT_SUBHEAD);
        headerRenderer.setHorizontalAlignment(JLabel.CENTER);
        headerRenderer.setOpaque(true);
        headerRenderer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, Color.WHITE),
            BorderFactory.createEmptyBorder(0, 10, 0, 10)
        ));
        for (int i = 0; i < table.getModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }
        table.setSelectionBackground(ThemeConstants.TABLE_SELECT);
        table.setSelectionForeground(Color.BLACK);
        table.setBackground(ThemeConstants.CARD_BG);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val,
                                                           boolean sel, boolean foc,
                                                           int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                if (!sel) {
                    c.setBackground(row % 2 == 0 ? ThemeConstants.CARD_BG : ThemeConstants.TABLE_STRIPE);
                }
                ((JComponent) c).setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 0, 1, Color.WHITE),
                    BorderFactory.createEmptyBorder(0, 10, 0, 10)
                ));
                c.setForeground(Color.BLACK);
                return c;
            }
        });

        table.getColumnModel().getColumn(0).setPreferredWidth(110);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        table.getColumnModel().getColumn(3).setPreferredWidth(160);
        loadTableData(students);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(ThemeConstants.CARD_BG);
        scrollPane.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeConstants.BORDER));

        // ── Inline ID Card Panel (right side) ──────────────────────
        idCardPanel = new JPanel(new BorderLayout());
        idCardPanel.setBackground(ThemeConstants.SURFACE);
        idCardPanel.setPreferredSize(new Dimension(400, 0));
        idCardPanel.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, ThemeConstants.BORDER));
        idCardPanel.setVisible(false);

        // ── Content split: table on left, ID card on right ──────────
        JPanel contentPanel = new JPanel(new BorderLayout(0, 0));
        contentPanel.setBackground(ThemeConstants.SURFACE);
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(idCardPanel, BorderLayout.EAST);

        // Clicking on the table area (outside ID card) hides the panel
        scrollPane.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                // Only hide on single-click if not on a row (clicking outside rows)
                int row = table.rowAtPoint(e.getPoint());
                if (e.getClickCount() == 1 && row < 0 && idCardVisible) {
                    hideIdCard();
                }
            }
        });

        // ── Action Bar ───────────────────────────────────────────────
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actionBar.setBackground(ThemeConstants.CARD_BG);
        actionBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, ThemeConstants.BORDER));

        JButton btnViewID  = ThemeConstants.makeBtn("\uD83E\uDEAA  View ID Card",  ThemeConstants.PRIMARY);
        JButton btnEdit    = ThemeConstants.makeBtn("\u270F  Edit Profile",  ThemeConstants.PRIMARY);
        JButton btnDelete  = ThemeConstants.makeBtn("\u2716  Delete",         ThemeConstants.DANGER);
        JButton btnClose   = ThemeConstants.makeBtn("\u2715  Close",          new Color(90, 100, 120));

        actionBar.add(btnViewID);
        actionBar.add(btnEdit);
        actionBar.add(btnDelete);
        actionBar.add(Box.createHorizontalStrut(16));
        actionBar.add(btnClose);

        // ── Listeners ────────────────────────────────────────────────
        searchBtn.addActionListener(e -> applyFilters());
        searchField.addActionListener(e -> applyFilters());
        cbDeptFilter.addActionListener(e -> applyFilters());
        cbYearFilter.addActionListener(e -> applyFilters());
        cbCourseFilter.addActionListener(e -> applyFilters());
        
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            cbDeptFilter.setSelectedIndex(0);
            cbYearFilter.setSelectedIndex(0);
            cbCourseFilter.setSelectedIndex(0);
            students = dao.getAllStudents();
            loadTableData(students);
        });
        btnViewID.addActionListener(e  -> showIDCardInline());
        btnEdit.addActionListener(e    -> editSelectedStudent());
        btnDelete.addActionListener(e  -> deleteSelectedStudent());
        btnClose.addActionListener(e   -> dispose());

        // Double-click or single-click on table row shows ID card inline
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) showIDCardInline();
            }
        });

        mainPanel.add(topContainer, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(actionBar,    BorderLayout.SOUTH);
        add(mainPanel);
    }

    // ── Inline ID Card logic ──────────────────────────────────────────
    private void showIDCardInline() {
        Student s = getSelectedStudent();
        if (s == null) return;

        idCardPanel.removeAll();

        // ── ID card header ─────────────────────────────────────────
        JPanel panelHeader = new JPanel(new BorderLayout(8, 0));
        panelHeader.setBackground(ThemeConstants.PRIMARY);
        panelHeader.setPreferredSize(new Dimension(0, 48));
        panelHeader.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 10));

        JLabel title = new JLabel("\uD83E\uDEAA  Student ID Card");
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setForeground(Color.WHITE);

        // Close X button
        JButton btnX = new JButton("\u2715");
        btnX.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnX.setForeground(Color.WHITE);
        btnX.setContentAreaFilled(false);
        btnX.setBorderPainted(false);
        btnX.setFocusPainted(false);
        btnX.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnX.addActionListener(ev -> hideIdCard());

        panelHeader.add(title, BorderLayout.CENTER);
        panelHeader.add(btnX, BorderLayout.EAST);

        // ── ID canvas (reuse the existing IDCardCanvas) ────────────
        IDCardCanvas canvas = new IDCardCanvas(s);
        JScrollPane canvasScroll = new JScrollPane(canvas);
        canvasScroll.setBorder(BorderFactory.createEmptyBorder());
        canvasScroll.getVerticalScrollBar().setUnitIncrement(12);

        // ── Footer buttons ────────────────────────────────────────
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        footer.setBackground(new Color(237, 242, 255));
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, ThemeConstants.BORDER));

        JButton btnPrint = ThemeConstants.makeBtn("\uD83D\uDDA8  Print", new Color(0, 105, 92));
        JButton btnClose = ThemeConstants.makeBtn("\u2716  Close",  ThemeConstants.DANGER);

        btnPrint.addActionListener(ev -> {
            try {
                java.awt.print.PrinterJob job = java.awt.print.PrinterJob.getPrinterJob();
                job.setPrintable((g, pf, page) -> {
                    if (page > 0) return java.awt.print.Printable.NO_SUCH_PAGE;
                    ((Graphics2D) g).translate(pf.getImageableX(), pf.getImageableY());
                    canvas.printAll(g);
                    return java.awt.print.Printable.PAGE_EXISTS;
                });
                if (job.printDialog()) job.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Print error: " + ex.getMessage(), "Print Failed", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnClose.addActionListener(ev -> hideIdCard());

        footer.add(btnPrint);
        footer.add(btnClose);

        idCardPanel.add(panelHeader,  BorderLayout.NORTH);
        idCardPanel.add(canvasScroll, BorderLayout.CENTER);
        idCardPanel.add(footer,       BorderLayout.SOUTH);

        idCardPanel.setVisible(true);
        idCardVisible = true;
        idCardPanel.revalidate();
        idCardPanel.repaint();
    }

    private void hideIdCard() {
        idCardPanel.setVisible(false);
        idCardVisible = false;
        table.clearSelection();
        revalidate();
        repaint();
    }

    private JComboBox<String> createStyledFilterCombo(String defaultItem, List<String> items) {
        JComboBox<String> cb = new JComboBox<>();
        cb.addItem(defaultItem);
        for (String item : items) cb.addItem(item);
        cb.setFont(ThemeConstants.FONT_CAPTION);
        cb.setBackground(Color.WHITE);
        ((JComponent)cb.getRenderer()).setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
        return cb;
    }

    private void applyFilters() {
        String q = searchField.getText().trim();
        String d = (String) cbDeptFilter.getSelectedItem();
        String y = (String) cbYearFilter.getSelectedItem();
        String c = (String) cbCourseFilter.getSelectedItem();
        loadTableData(dao.filterStudents(q, d, y, c));
    }

    // ================================================================
    // Table helpers
    // ================================================================
    private void loadTableData(List<Student> list) {
        tableModel.setRowCount(0);
        for (Student s : list) {
            tableModel.addRow(new Object[]{
                    s.getStudentId(), s.getName(), s.getRegNumber(),
                    s.getDepartment(), s.getYear(), s.getSection(),
                    s.getBloodGroup(), s.getPhone()
            });
        }
        updateCountLabel(list.size());
    }

    private void updateCountLabel(int count) {
        if (countLabel != null) countLabel.setText("\u25A6  Student Records  (" + count + " records)");
    }

    private Student getSelectedStudent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            ThemeConstants.styleDialogs();
            JOptionPane.showMessageDialog(this, "Please select a student from the table.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String studentId = (String) tableModel.getValueAt(row, 0);
        try {
            return dao.findById(studentId);
        } catch (Exception ex) {
            ThemeConstants.styleDialogs();
            JOptionPane.showMessageDialog(this, "Error retrieving student: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void editSelectedStudent() {
        Student s = getSelectedStudent();
        if (s == null) return;
        new StudentFormFrame(dao, s, () -> { 
            students = dao.getAllStudents(); 
            loadTableData(students); 
            if (onDataChanged != null) onDataChanged.run();
        }).setVisible(true);
    }

    private void deleteSelectedStudent() {
        Student s = getSelectedStudent();
        if (s == null) return;
        ThemeConstants.styleDialogs();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete:\n" + s.getDisplayInfo() + "?",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                dao.deleteStudent(s.getStudentId());
                ThemeConstants.styleDialogs();
                JOptionPane.showMessageDialog(this, "Student deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                hideIdCard();
                students = dao.getAllStudents();
                loadTableData(students);
                if (onDataChanged != null) onDataChanged.run();
            } catch (Exception ex) {
                ThemeConstants.styleDialogs();
                JOptionPane.showMessageDialog(this, "Delete failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
