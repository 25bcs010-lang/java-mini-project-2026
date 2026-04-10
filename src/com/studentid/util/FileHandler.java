package com.studentid.util;

import com.studentid.model.Student;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all file I/O operations using students.txt (CSV text file).
 *
 * Demonstrates:
 *   File Handling using TEXT FILES (.txt):
 *     - Save record   → saveAllStudents()
 *     - Read record   → readAllStudents()
 *     - Update record → updateStudentRecord()
 *     - Append log    → appendActivityLog()
 *
 *   Exception Handling:
 *     - try-with-resources   → auto-closes streams
 *     - IOException          → file read/write failure
 *
 * File format (students.txt) — pipe-delimited:
 *   StudentID|Name|RegNumber|Department|Year|Section|Email|Phone|BloodGroup|DOB|Address|Gender|Course
 */
public class FileHandler {

    public static final String STUDENTS_FILE = "students.txt";
    public static final String LOG_FILE      = "activity_log.txt";

    private static final String DELIMITER   = "|";
    private static final String REGEX_DELIM = "\\|";

    private FileHandler() {}

    // ================================================================
    //  SAVE RECORD
    // ================================================================
    public static void saveAllStudents(List<Student> students) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(STUDENTS_FILE))) {
            writer.write("# Digital Student ID System - Student Records");
            writer.newLine();
            writer.write("# Format: ID|Name|RegNo|Dept|Year|Section|Email|Phone|Blood|DOB|Address|Gender|Course");
            writer.newLine();
            for (Student s : students) {
                writer.write(buildCSVLine(s));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new IOException("Failed to save students.txt: " + e.getMessage());
        }
    }

    // ================================================================
    //  READ RECORD
    // ================================================================
    public static List<Student> readAllStudents() throws IOException {
        List<Student> students = new ArrayList<>();
        File file = new File(STUDENTS_FILE);
        if (!file.exists()) return students;

        try (BufferedReader reader = new BufferedReader(new FileReader(STUDENTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                try {
                    Student s = parseCSVLine(line);
                    if (s != null) students.add(s);
                } catch (Exception e) {
                    System.err.println("[FileHandler] Skipping corrupted line: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new IOException("Failed to read students.txt: " + e.getMessage());
        }
        return students;
    }

    // ================================================================
    //  UPDATE RECORD
    // ================================================================
    public static void updateStudentRecord(List<Student> allStudents, Student updated)
            throws IOException {
        boolean found = false;
        for (int i = 0; i < allStudents.size(); i++) {
            if (allStudents.get(i).getStudentId().equals(updated.getStudentId())) {
                allStudents.set(i, updated);
                found = true;
                break;
            }
        }
        if (!found) {
            throw new IOException("Student ID not found for update: " + updated.getStudentId());
        }
        saveAllStudents(allStudents);
    }

    // ================================================================
    //  EXPORT – readable text report
    // ================================================================
    public static void exportToText(List<Student> students, String filename) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write("==========================================");
            writer.newLine();
            writer.write("   DIGITAL STUDENT ID SYSTEM");
            writer.newLine();
            writer.write("       COMPLETE STUDENT RECORDS");
            writer.newLine();
            writer.write("==========================================");
            writer.newLine();
            writer.write("Total Students: " + students.size());
            writer.newLine();
            writer.write("Generated on  : " + new java.util.Date());
            writer.newLine();
            writer.write("==========================================");
            writer.newLine();
            writer.newLine();
            int serial = 1;
            for (Student s : students) {
                writer.write("Record #" + serial++);
                writer.newLine();
                writer.write("------------------------------------------");
                writer.newLine();
                writer.write(s.getSummary(true));
                writer.newLine();
                writer.newLine();
            }
            writer.write("==========================================");
            writer.newLine();
            writer.write("              END OF REPORT");
            writer.newLine();
            writer.write("==========================================");
        }
    }

    // ================================================================
    //  ACTIVITY LOG APPEND
    // ================================================================
    public static void appendActivityLog(String action, String details) {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(LOG_FILE, true))) {
            writer.write("[" + new java.util.Date() + "]"
                       + "  ACTION: " + action + "  |  " + details);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("[Log Error] " + e.getMessage());
        }
    }

    // ================================================================
    //  PRIVATE HELPERS
    // ================================================================
    private static String buildCSVLine(Student s) {
        return safe(s.getStudentId())  + DELIMITER
             + safe(s.getName())       + DELIMITER
             + safe(s.getRegNumber())  + DELIMITER
             + safe(s.getDepartment()) + DELIMITER
             + safe(s.getYear())       + DELIMITER
             + safe(s.getSection())    + DELIMITER
             + safe(s.getEmail())      + DELIMITER
             + safe(s.getPhone())      + DELIMITER
             + safe(s.getBloodGroup()) + DELIMITER
             + safe(s.getDob())        + DELIMITER
             + safe(s.getAddress())    + DELIMITER
             + safe(s.getGender())     + DELIMITER
             + safe(s.getCourseName());
    }

    private static Student parseCSVLine(String line) {
        String[] parts = line.split(REGEX_DELIM, -1);
        if (parts.length != 13) {
            throw new IllegalArgumentException("Expected 13 fields, found " + parts.length);
        }
        return new Student(
            parts[0].trim(), parts[1].trim(), parts[2].trim(),
            parts[3].trim(), parts[4].trim(), parts[5].trim(),
            parts[6].trim(), parts[7].trim(), parts[8].trim(),
            parts[9].trim(), parts[10].trim(), parts[11].trim(),
            parts[12].trim()
        );
    }

    private static String safe(String val) {
        return (val == null) ? "" : val.trim();
    }
}
