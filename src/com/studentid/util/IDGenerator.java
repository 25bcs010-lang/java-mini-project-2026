package com.studentid.util;

/**
 * Utility class for generating unique Student IDs.
 * Demonstrates: Static methods, String manipulation, Method overloading (Polymorphism).
 */
public class IDGenerator {

    // Private constructor to prevent instantiation (utility class)
    private IDGenerator() {}

    /**
     * Generates a Student ID based on department, year, and sequence count.
     * Format: [DEPT_CODE][YEAR_SHORT][SEQUENCE]
     * Example: CSE241001
     * Demonstrates: Method overloading (Polymorphism).
     */
    public static String generateStudentID(String department, String year, int count) {
        // Extract dept code (first 3 chars, uppercase)
        String deptCode = (department != null && department.length() >= 3)
                ? department.substring(0, 3).toUpperCase().replaceAll("\\s+", "")
                : "STD";

        // Extract short year (last 2 digits)
        String yearCode = year.replaceAll("[^0-9]", "");
        if (yearCode.isEmpty()) yearCode = "24";
        if (yearCode.length() > 2) yearCode = yearCode.substring(yearCode.length() - 2);

        return deptCode + yearCode + String.format("%04d", count);
    }

    /**
     * Overloaded: Generates ID with a custom prefix.
     * Demonstrates: Method Overloading (Polymorphism).
     */
    public static String generateStudentID(String prefix, int count) {
        if (prefix == null || prefix.isEmpty()) prefix = "STU";
        return prefix.toUpperCase() + String.format("%06d", count);
    }

    /**
     * Validates a generated Student ID format.
     */
    public static boolean isValidID(String id) {
        if (id == null || id.trim().isEmpty()) return false;
        return id.matches("[A-Z]{3}\\d{6,}");
    }
}
