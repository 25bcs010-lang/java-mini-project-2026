package com.studentid.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * An enhanced, professional custom Date Picker for the Digital Student ID System.
 * Synchronizes with text input, features a Year dropdown, and footer controls.
 */
public class DateChooser extends JPopupMenu {

    private final Calendar calendar;
    private final JComboBox<String> comboMonth;
    private final JComboBox<Integer> comboYear;
    private final JPanel panelDays;
    private final JTextField targetField;

    private boolean isUpdating = false;

    public DateChooser(JTextField targetField) {
        this.targetField = targetField;
        this.calendar = Calendar.getInstance();
        
        // Ensure calendar starts at the current text field date if valid
        syncWithTargetField();

        setBorder(BorderFactory.createLineBorder(ThemeConstants.BORDER, 1));
        setBackground(Color.WHITE);
        setLayout(new BorderLayout());

        // ── Header (Selection Controls) ──────────────────────────────
        JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 8));
        header.setBackground(ThemeConstants.PRIMARY);

        // Month Selection
        String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        comboMonth = new JComboBox<>(monthNames);
        comboMonth.setSelectedIndex(calendar.get(Calendar.MONTH));
        comboMonth.setFont(ThemeConstants.FONT_CAPTION);
        
        // Year Selection (±50 years)
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        Integer[] years = new Integer[101];
        for (int i = 0; i <= 100; i++) years[i] = currentYear - 80 + i;
        comboYear = new JComboBox<>(years);
        comboYear.setSelectedItem(calendar.get(Calendar.YEAR));
        comboYear.setFont(ThemeConstants.FONT_CAPTION);

        ActionListener comboListener = e -> {
            if (!isUpdating) {
                calendar.set(Calendar.MONTH, comboMonth.getSelectedIndex());
                calendar.set(Calendar.YEAR, (Integer) comboYear.getSelectedItem());
                updateCalendar();
            }
        };

        comboMonth.addActionListener(comboListener);
        comboYear.addActionListener(comboListener);

        header.add(comboMonth);
        header.add(comboYear);

        // ── Weekday Labels ──────────────────────────────────────────
        JPanel panelWeekdays = new JPanel(new GridLayout(1, 7));
        panelWeekdays.setBackground(ThemeConstants.PRIMARY_LIGHT);
        String[] days = {"S", "M", "T", "W", "T", "F", "S"};
        for (String day : days) {
            JLabel lbl = new JLabel(day, JLabel.CENTER);
            lbl.setFont(ThemeConstants.FONT_CAPTION);
            lbl.setForeground(ThemeConstants.PRIMARY);
            lbl.setPreferredSize(new Dimension(30, 20));
            panelWeekdays.add(lbl);
        }

        // ── Days Grid ──────────────────────────────────────────────
        panelDays = new JPanel(new GridLayout(0, 7));
        panelDays.setBackground(Color.WHITE);
        panelDays.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // ── Footer (Shortcuts) ──────────────────────────────────────
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        footer.setBackground(new Color(245, 248, 255));
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, ThemeConstants.BORDER));

        JButton btnToday = createFooterBtn("Today");
        JButton btnClear = createFooterBtn("Clear");

        btnToday.addActionListener(e -> {
            calendar.setTime(new Date());
            updateInputAndClose();
        });
        btnClear.addActionListener(e -> {
            targetField.setText("");
            setVisible(false);
        });

        footer.add(btnToday);
        footer.add(btnClear);

        JPanel content = new JPanel(new BorderLayout());
        content.add(panelWeekdays, BorderLayout.NORTH);
        content.add(panelDays, BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        updateCalendar();
    }

    private void syncWithTargetField() {
        String text = targetField.getText().trim();
        if (text.isEmpty()) return;
        
        // Split by / and try to parse even if not perfectly padded
        try {
            String[] parts = text.split("/");
            if (parts.length == 3) {
                int d = Integer.parseInt(parts[0]);
                int m = Integer.parseInt(parts[1]) - 1;
                int y = Integer.parseInt(parts[2]);
                
                // Allow years like "04" to be treated as 2004 or 1904 depending on logic
                if (y < 100) y += (y < 30 ? 2000 : 1900); 
                
                calendar.set(Calendar.YEAR, y);
                calendar.set(Calendar.MONTH, m);
                calendar.set(Calendar.DAY_OF_MONTH, d);
            }
        } catch (Exception ignore) {}
    }

    private void updateCalendar() {
        isUpdating = true;
        panelDays.removeAll();
        
        // Sync combo boxes
        comboMonth.setSelectedIndex(calendar.get(Calendar.MONTH));
        comboYear.setSelectedItem(calendar.get(Calendar.YEAR));

        // Get first day of month
        Calendar temp = (Calendar) calendar.clone();
        temp.set(Calendar.DAY_OF_MONTH, 1);
        int startDay = temp.get(Calendar.DAY_OF_WEEK) - 1;
        int maxDays  = temp.getActualMaximum(Calendar.DAY_OF_MONTH);

        Calendar today = Calendar.getInstance();

        // Leading blanks
        for (int i = 0; i < startDay; i++) panelDays.add(new JLabel(""));

        // Days
        for (int day = 1; day <= maxDays; day++) {
            final int selectedDay = day;
            JButton btn = new JButton(String.valueOf(day));
            btn.setFont(ThemeConstants.FONT_BODY);
            btn.setBackground(Color.WHITE);
            btn.setForeground(ThemeConstants.TEXT_PRIMARY);
            btn.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
            btn.setContentAreaFilled(false);
            btn.setFocusPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            // Highlight Logic
            boolean isSelected = (day == calendar.get(Calendar.DAY_OF_MONTH));
            boolean isToday = (day == today.get(Calendar.DAY_OF_MONTH) && 
                               calendar.get(Calendar.MONTH) == today.get(Calendar.MONTH) && 
                               calendar.get(Calendar.YEAR) == today.get(Calendar.YEAR));

            if (isSelected) {
                btn.setBackground(ThemeConstants.PRIMARY_LIGHT);
                btn.setOpaque(true);
                btn.setForeground(ThemeConstants.PRIMARY);
                btn.setBorder(BorderFactory.createLineBorder(ThemeConstants.PRIMARY, 1));
            } else if (isToday) {
                btn.setForeground(ThemeConstants.SUCCESS);
                btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            }

            btn.addActionListener(e -> {
                calendar.set(Calendar.DAY_OF_MONTH, selectedDay);
                updateInputAndClose();
            });

            // Hover effect
            btn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(245, 245, 255)); btn.setOpaque(true); }
                public void mouseExited(MouseEvent e) { 
                    if (selectedDay != calendar.get(Calendar.DAY_OF_MONTH)) btn.setOpaque(false); 
                    else btn.setBackground(ThemeConstants.PRIMARY_LIGHT);
                }
            });

            panelDays.add(btn);
        }

        panelDays.revalidate();
        panelDays.repaint();
        isUpdating = false;
    }

    private void updateInputAndClose() {
        String formatted = String.format("%02d/%02d/%04d", 
            calendar.get(Calendar.DAY_OF_MONTH), 
            calendar.get(Calendar.MONTH) + 1, 
            calendar.get(Calendar.YEAR));
        targetField.setText(formatted);
        setVisible(false);
    }

    private JButton createFooterBtn(String text) {
        JButton btn = new JButton(text);
        btn.setFont(ThemeConstants.FONT_CAPTION);
        btn.setForeground(ThemeConstants.PRIMARY);
        btn.setContentAreaFilled(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ThemeConstants.PRIMARY, 1),
            BorderFactory.createEmptyBorder(2, 8, 2, 8)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
