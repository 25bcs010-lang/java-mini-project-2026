package com.studentid.ui;

import com.studentid.dao.StudentDAO;
import com.studentid.model.Student;
import com.studentid.util.Validator;

import javax.swing.*;
import java.awt.*;

/**
 * Student Registration / Edit Form.
 * Demonstrates: JFrame, JLabel, JTextField, JComboBox, JButton (Swing),
 *               Exception Handling, Boundary Conditions, Encapsulation.
 */
public class StudentFormFrame extends JFrame {

    private final StudentDAO dao;
    private final Student    existingStudent;
    private final Runnable   onSuccessCallback;
    private final boolean    isEditMode;

    private JTextField  txtName, txtRegNo, txtEmail, txtPhone, txtDob, txtAddress;
    private JComboBox<String> cbDept, cbYear, cbSection, cbBloodGroup, cbGender, cbCourse;
    private JLabel      statusLabel;
    
    // Character limit constant for phone
    private static final int PHONE_MAX_LEN = 10;

    private static final String[] DEPARTMENTS  = { 
        "Computer Science", "Information Technology", "AI & Data Science", "Cyber Security",
        "Mechanical Engineering", "Civil Engineering", "Electronics & Comm.", "Electrical & Electronics",
        "Physics", "Chemistry", "Mathematics", "English", "Tamil", "Commerce", "Business Admin"
    };
    private static final String[] YEARS        = { "I Year", "II Year", "III Year", "IV Year" };
    private static final String[] SECTIONS     = { "A", "B", "C", "D" };
    private static final String[] BLOOD_GROUPS = { "A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-" };
    private static final String[] GENDERS      = { "Male", "Female", "Other" };
    private static final String[] COURSES      = { 
        "B.E.", "B.Tech", "M.E.", "M.Tech", "MCA", "MBA", "B.Sc.", "M.Sc.", "B.A.", "M.A.", "B.Com", "M.Com"
    };

    public StudentFormFrame(StudentDAO dao, Student existingStudent, Runnable onSuccessCallback) {
        this.dao               = dao;
        this.existingStudent   = existingStudent;
        this.onSuccessCallback = onSuccessCallback;
        this.isEditMode        = (existingStudent != null);
        initUI();
        if (isEditMode) populateFields();
    }

    private void initUI() {
        setTitle(isEditMode ? "Edit Student Profile" : "Register New Student");
        setSize(780, 700);     // restore size if un-maximized
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setResizable(true);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(ThemeConstants.SURFACE);

        // ── Header ──────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setBackground(ThemeConstants.PRIMARY);
        header.setPreferredSize(new Dimension(0, 60));
        header.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 22));

        JButton btnBack = new JButton("\u2190");
        btnBack.setFont(new Font("Arial", Font.BOLD, 28));
        btnBack.setForeground(Color.WHITE);
        btnBack.setContentAreaFilled(false);
        btnBack.setBorderPainted(false);
        btnBack.setFocusPainted(false);
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBack.addActionListener(e -> dispose());

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 2));
        titleStack.setOpaque(false);
        JLabel headerLabel = new JLabel(isEditMode
            ? "\u270F  Edit Student Profile"
            : "\u2795  Register New Student");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        headerLabel.setForeground(Color.WHITE);
        JLabel subHeaderLabel = new JLabel("All data stored in students.txt");
        subHeaderLabel.setFont(ThemeConstants.FONT_CAPTION);
        subHeaderLabel.setForeground(new Color(180, 210, 255));
        titleStack.add(headerLabel);
        titleStack.add(subHeaderLabel);

        header.add(btnBack, BorderLayout.WEST);
        header.add(titleStack, BorderLayout.CENTER);

        // ── Form ──────────────────────────────────────────────────
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(ThemeConstants.CARD_BG);
        formPanel.setBorder(BorderFactory.createEmptyBorder(28, 40, 20, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 8, 10, 8);   // taller row spacing
        gbc.anchor = GridBagConstraints.WEST;

        txtName    = styledField(22);
        txtRegNo   = styledField(22);
        txtEmail   = styledField(22);
        txtPhone   = styledField(22);
        setupPhoneRestriction(); // Apply 10-digit only logic
        
        txtDob     = styledField(22);
        setupDobAutoFormat(); // Apply auto-slash logic
        txtAddress = styledField(22);
        cbDept      = styledCombo(DEPARTMENTS);
        cbYear      = styledCombo(YEARS);
        cbSection   = styledCombo(SECTIONS);
        cbBloodGroup = styledCombo(BLOOD_GROUPS);
        cbGender    = styledCombo(GENDERS);
        cbCourse    = styledCombo(COURSES);

        Object[][] fields = {
            { "Full Name *",       txtName,      true,  "Min 3 chars, letters only"  },
            { "Register Number *", txtRegNo,     true,  "Unique register number"      },
            { "Department *",      cbDept,       true,  ""                            },
            { "Course",            cbCourse,     false, ""                            },
            { "Year of Study *",   cbYear,       true,  ""                            },
            { "Section",           cbSection,    false, ""                            },
            { "Date of Birth",     txtDob,       false, "Format: DD/MM/YYYY"          },
            { "Blood Group",       cbBloodGroup, false, ""                            },
            { "Gender",            cbGender,     false, ""                            },
            { "Email Address",     txtEmail,     false, "example@college.edu"         },
            { "Phone Number",      txtPhone,     false, "10 digits only"              },
            { "Address",           txtAddress,   false, ""                            },
        };

        int row = 0;
        for (Object[] f : fields) {
            String    label    = (String)    f[0];
            Component comp     = (Component) f[1];
            boolean   required = (boolean)   f[2];
            String    hint     = (String)    f[3];

            gbc.gridx = 0; gbc.gridy = row; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
            JLabel lbl = new JLabel(label + ":");
            lbl.setFont(required ? ThemeConstants.FONT_SUBHEAD : ThemeConstants.FONT_BODY);
            lbl.setForeground(required ? ThemeConstants.PRIMARY : ThemeConstants.TEXT_PRIMARY);
            formPanel.add(lbl, gbc);

            gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
            
            // Special handling for Date of Birth to add Calendar button
            if (comp == txtDob) {
                JPanel dobWrapper = new JPanel(new BorderLayout(5, 0));
                dobWrapper.setOpaque(false);
                dobWrapper.add(txtDob, BorderLayout.CENTER);
                
                JButton btnCal = new JButton("\uD83D\uDCC5"); // 📅
                btnCal.setToolTipText("Open Calendar");
                btnCal.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
                btnCal.setFocusPainted(false);
                btnCal.setContentAreaFilled(false);
                btnCal.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));
                btnCal.setCursor(new Cursor(Cursor.HAND_CURSOR));
                btnCal.addActionListener(e -> {
                    DateChooser dc = new DateChooser(txtDob);
                    dc.show(btnCal, 0, btnCal.getHeight());
                });
                dobWrapper.add(btnCal, BorderLayout.EAST);
                formPanel.add(dobWrapper, gbc);
            } else {
                formPanel.add(comp, gbc);
            }

            if (!hint.isEmpty()) {
                gbc.gridx = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
                JLabel hintLbl = new JLabel("  " + hint);
                hintLbl.setFont(ThemeConstants.FONT_CAPTION);
                hintLbl.setForeground(ThemeConstants.TEXT_MUTED);
                formPanel.add(hintLbl, gbc);
            }
            row++;
        }

        // Status label
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        gbc.insets = new Insets(12, 5, 2, 5);
        statusLabel = new JLabel("  * Required fields.  All data saved to students.txt");
        statusLabel.setFont(ThemeConstants.FONT_CAPTION);
        statusLabel.setForeground(ThemeConstants.TEXT_MUTED);
        formPanel.add(statusLabel, gbc);

        // ── Button Bar ───────────────────────────────────────────────
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        btnPanel.setBackground(ThemeConstants.SURFACE);
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, ThemeConstants.BORDER));

        Color saveColor  = ThemeConstants.PRIMARY;
        JButton btnSave   = ThemeConstants.makeBtn(isEditMode ? "\u2714  Update Record" : "\u2714  Register Student", saveColor);
        JButton btnClear  = ThemeConstants.makeBtn("\u21BA  Clear Form",  new Color(80, 90, 110));
        JButton btnCancel = ThemeConstants.makeBtn("\u2716  Cancel",       ThemeConstants.DANGER);

        btnSave.addActionListener(e   -> saveStudent());
        btnClear.addActionListener(e  -> clearForm());
        btnCancel.addActionListener(e -> dispose());

        btnPanel.add(btnSave);
        btnPanel.add(btnClear);
        btnPanel.add(btnCancel);

        // ── Centre the form at a fixed width so it doesn't stretch on full screen ──
        JPanel formOuter = new JPanel(new GridBagLayout());
        formOuter.setBackground(ThemeConstants.SURFACE);
        GridBagConstraints outerGbc = new GridBagConstraints();
        outerGbc.anchor  = GridBagConstraints.NORTH;
        outerGbc.fill    = GridBagConstraints.NONE;
        outerGbc.weighty = 1.0;
        formPanel.setPreferredSize(new Dimension(920, formPanel.getPreferredSize().height));
        formOuter.add(formPanel, outerGbc);

        JScrollPane scroll = new JScrollPane(formOuter);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setBackground(ThemeConstants.SURFACE);
        scroll.getViewport().setBackground(ThemeConstants.SURFACE);

        mainPanel.add(header,   BorderLayout.NORTH);
        mainPanel.add(scroll,   BorderLayout.CENTER);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);
        add(mainPanel);
    }

    // ================================================================
    // Save logic (unchanged)
    // ================================================================
    private void saveStudent() {
        statusLabel.setText("  Validating input...");
        statusLabel.setForeground(ThemeConstants.PRIMARY);
        try {
            String name    = txtName.getText().trim();
            String regNo   = txtRegNo.getText().trim();
            String email   = txtEmail.getText().trim();
            String phone   = txtPhone.getText().trim();
            String dob     = txtDob.getText().trim();
            String address = txtAddress.getText().trim();

            Validator.validateName(name);
            Validator.validateRegNumber(regNo);
            Validator.validatePhone(phone);
            Validator.validateEmail(email);
            Validator.validateDob(dob);

            Student s = new Student(
                isEditMode ? existingStudent.getStudentId() : null,
                name, regNo,
                (String) cbDept.getSelectedItem(),
                (String) cbYear.getSelectedItem(),
                (String) cbSection.getSelectedItem(),
                email, phone,
                (String) cbBloodGroup.getSelectedItem(),
                dob, address,
                (String) cbGender.getSelectedItem(),
                (String) cbCourse.getSelectedItem()
            );

            if (isEditMode) {
                dao.updateStudent(s);
                ThemeConstants.styleDialogs();
                JOptionPane.showMessageDialog(this, "Student profile updated!\nRecord saved in students.txt.", "Update Successful", JOptionPane.INFORMATION_MESSAGE);
            } else {
                dao.addStudent(s);
                ThemeConstants.styleDialogs();
                JOptionPane.showMessageDialog(this,
                    "Student registered successfully!\nGenerated ID: " + s.getStudentId() + "\nData saved to: students.txt",
                    "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
            }
            if (onSuccessCallback != null) onSuccessCallback.run();
            dispose();

        } catch (IllegalArgumentException ex) {
            statusLabel.setText("  \u26A0  " + ex.getMessage().split("\n")[0]);
            statusLabel.setForeground(new Color(200, 100, 0));
            ThemeConstants.styleDialogs();
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Warning", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            statusLabel.setText("  \u2716  " + ex.getMessage());
            statusLabel.setForeground(ThemeConstants.DANGER);
            ThemeConstants.styleDialogs();
            JOptionPane.showMessageDialog(this, "Operation failed:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ================================================================
    // Helpers
    // ================================================================
    private void populateFields() {
        txtName.setText(existingStudent.getName());
        txtRegNo.setText(existingStudent.getRegNumber());
        txtRegNo.setEditable(false);
        txtEmail.setText(existingStudent.getEmail());
        txtPhone.setText(existingStudent.getPhone());
        txtDob.setText(existingStudent.getDob());
        txtAddress.setText(existingStudent.getAddress());
        setCombo(cbDept,       existingStudent.getDepartment());
        setCombo(cbYear,       existingStudent.getYear());
        setCombo(cbSection,    existingStudent.getSection());
        setCombo(cbBloodGroup, existingStudent.getBloodGroup());
        setCombo(cbGender,     existingStudent.getGender());
        setCombo(cbCourse,     existingStudent.getCourseName());
    }

    private void clearForm() {
        txtName.setText(""); txtRegNo.setText(""); txtEmail.setText("");
        txtPhone.setText(""); txtDob.setText(""); txtAddress.setText("");
        cbDept.setSelectedIndex(0); cbYear.setSelectedIndex(0);
        cbSection.setSelectedIndex(0); cbBloodGroup.setSelectedIndex(0);
        cbGender.setSelectedIndex(0); cbCourse.setSelectedIndex(0);
        statusLabel.setText("  * Required fields.  All data saved to students.txt");
        statusLabel.setForeground(ThemeConstants.TEXT_MUTED);
        txtName.requestFocus();
    }

    private void setCombo(JComboBox<String> cb, String value) {
        if (value == null) return;
        for (int i = 0; i < cb.getItemCount(); i++) {
            if (cb.getItemAt(i).equalsIgnoreCase(value)) { cb.setSelectedIndex(i); return; }
        }
    }

    private JTextField styledField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setUI(new javax.swing.plaf.basic.BasicTextFieldUI());
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setForeground(Color.BLACK);
        tf.setPreferredSize(new Dimension(tf.getPreferredSize().width, 36));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ThemeConstants.BORDER, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        return tf;
    }

    private JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            // This suppresses the blue box that appears over the selected value after clicking
            @Override
            public void paintCurrentValueBackground(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
                g.setColor(comboBox.getBackground());
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
            @Override protected JButton createArrowButton() {
                JButton btn = new JButton("\u25BC");
                btn.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                btn.setBackground(ThemeConstants.CARD_BG);
                btn.setForeground(new Color(80, 80, 80));
                btn.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                btn.setFocusPainted(false);
                btn.setContentAreaFilled(false);
                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                return btn;
            }
        });
        // Renderer for the open dropdown list: no blue, thin row dividers
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 225, 235)),
                    BorderFactory.createEmptyBorder(6, 12, 6, 12)));
                if (isSelected) {
                    lbl.setBackground(ThemeConstants.PRIMARY); // Brand blue hover
                    lbl.setForeground(Color.WHITE);
                } else {
                    lbl.setBackground(Color.WHITE);
                    lbl.setForeground(Color.BLACK);
                }
                return lbl;
            }
        });
        cb.setFocusable(false);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cb.setBackground(ThemeConstants.CARD_BG);
        cb.setPreferredSize(new Dimension(cb.getPreferredSize().width, 36));
        cb.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ThemeConstants.BORDER, 1, true),
            BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        return cb;
    }

    private void setupPhoneRestriction() {
        ((javax.swing.text.AbstractDocument) txtPhone.getDocument()).setDocumentFilter(new javax.swing.text.DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, javax.swing.text.AttributeSet attr) throws javax.swing.text.BadLocationException {
                if (string == null) return;
                if ((fb.getDocument().getLength() + string.length()) <= PHONE_MAX_LEN && string.matches("\\d+")) {
                    super.insertString(fb, offset, string, attr);
                }
            }
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, javax.swing.text.AttributeSet attrs) throws javax.swing.text.BadLocationException {
                if (text == null) return;
                if ((fb.getDocument().getLength() + text.length() - length) <= PHONE_MAX_LEN && text.matches("\\d+")) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }
        });
    }

    private void setupDobAutoFormat() {
        ((javax.swing.text.AbstractDocument) txtDob.getDocument()).setDocumentFilter(new javax.swing.text.DocumentFilter() {
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, javax.swing.text.AttributeSet attrs) throws javax.swing.text.BadLocationException {
                if (text == null) return;
                
                // Only digits allowed
                if (!text.isEmpty() && !text.matches("\\d+") && !text.equals("/")) {
                    return;
                }

                String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
                StringBuilder sb = new StringBuilder(currentText);
                sb.replace(offset, offset + length, text);
                
                String newText = sb.toString();
                
                // Max length 10 (DD/MM/YYYY)
                if (newText.length() > 10) return;

                // Auto-append slash logic
                if (text.length() == 1 && !text.equals("/")) {
                    if (newText.length() == 2 || newText.length() == 5) {
                        text += "/";
                    }
                }
                
                super.replace(fb, offset, length, text, attrs);
            }
            
            @Override
            public void remove(FilterBypass fb, int offset, int length) throws javax.swing.text.BadLocationException {
                // If removing a slash, remove the preceding digit too to avoid getting stuck
                String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
                if (length == 1 && offset > 0 && currentText.charAt(offset) == '/') {
                    super.remove(fb, offset - 1, length + 1);
                } else {
                    super.remove(fb, offset, length);
                }
            }
        });
    }
}
