package com.studentid;

import com.studentid.ui.LoginFrame;

import javax.swing.*;

/**
 * Entry point for the Digital Student ID & Profile Management System.
 *
 * Packages used:
 *   com.studentid          – Main entry
 *   com.studentid.model    – Person, Student, Admin (OOP entities)
 *   com.studentid.dao      – StudentDAO (Data Access Object)
 *   com.studentid.util     – IDGenerator, FileHandler (Utilities)
 *   com.studentid.ui       – All Swing GUI frames
 *
 * Java Concepts Demonstrated:
 *   ✔ Classes & Objects       – All model and UI classes
 *   ✔ Constructors            – Overloaded in Student, StudentTableFrame
 *   ✔ Encapsulation           – Private fields + getters/setters throughout
 *   ✔ Inheritance             – Student, Admin extend Person
 *   ✔ Polymorphism            – Overriding (getRole, getDisplayInfo, toString)
 *                               Overloading (getSummary, constructors)
 *   ✔ Exception Handling      – try-catch in all UI and DAO operations
 *   ✔ File Handling           – Object serialization + BufferedWriter export
 *   ✔ Packages                – 5 well-organised packages
 *   ✔ Java Swing GUI          – JFrame, JButton, JLabel, JTextField,
 *                               JComboBox, JTable, GridBagLayout, etc.
 */
public class Main {

    public static void main(String[] args) {
        // Enable font anti-aliasing globally
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // Launch Swing UI on the Event Dispatch Thread (EDT) – best practice
        SwingUtilities.invokeLater(() -> {
            try {
                // Use the system's native look-and-feel
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Fall back to default Swing L&F if system L&F unavailable
                System.err.println("Could not set system Look & Feel: " + e.getMessage());
            }

            // Open the Login window
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
