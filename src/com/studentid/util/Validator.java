package com.studentid.util;

/**
 * Utility class for input validation and boundary condition checks.
 *
 * Demonstrates:
 *   - Exception Handling  : throws IllegalArgumentException for invalid inputs
 *   - Boundary Conditions : empty field, length limits, format checks
 *   - Static Methods      : utility pattern (no instantiation needed)
 *   - Method Overloading  : validatePhone(String) vs validatePhone(String, int)
 */
public class Validator {

    // Constants – boundary values
    public static final int MIN_NAME_LENGTH  = 3;
    public static final int MAX_NAME_LENGTH  = 60;
    public static final int PHONE_LENGTH     = 10;
    public static final int MIN_REGNO_LENGTH = 4;
    public static final int MAX_REGNO_LENGTH = 15;

    // Private constructor – utility class, not meant to be instantiated
    private Validator() {}

    // ================================================================
    // Name Validation
    // ================================================================

    /**
     * Validates student name.
     * Boundary conditions checked:
     *   - Empty / blank           → Warning
     *   - Too short (< 3 chars)   → Warning
     *   - Too long  (> 60 chars)  → Warning
     *   - Contains digits         → Error
     *
     * @throws IllegalArgumentException with descriptive message on failure
     */
    public static void validateName(String name) throws IllegalArgumentException {
        // Empty field check
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "⚠ Full Name cannot be empty.\nPlease enter the student's full name.");
        }

        name = name.trim();

        // Minimum length boundary
        if (name.length() < MIN_NAME_LENGTH) {
            throw new IllegalArgumentException(
                "⚠ Name is too short.\nMinimum " + MIN_NAME_LENGTH + " characters required.");
        }

        // Maximum length boundary
        if (name.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException(
                "⚠ Name is too long.\nMaximum " + MAX_NAME_LENGTH + " characters allowed.");
        }

        // Must not contain digits
        if (name.matches(".*\\d.*")) {
            throw new IllegalArgumentException(
                "⚠ Name cannot contain numbers.\nPlease enter a valid name.");
        }
    }

    // ================================================================
    // Register Number Validation
    // ================================================================

    /**
     * Validates register number.
     * Boundary conditions:
     *   - Empty             → Warning
     *   - Too short/long    → Warning
     */
    public static void validateRegNumber(String regNo) throws IllegalArgumentException {
        if (regNo == null || regNo.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "⚠ Register Number cannot be empty.");
        }
        regNo = regNo.trim();
        if (regNo.length() < MIN_REGNO_LENGTH) {
            throw new IllegalArgumentException(
                "⚠ Register Number is too short.\nMinimum " + MIN_REGNO_LENGTH + " characters.");
        }
        if (regNo.length() > MAX_REGNO_LENGTH) {
            throw new IllegalArgumentException(
                "⚠ Register Number is too long.\nMaximum " + MAX_REGNO_LENGTH + " characters.");
        }
    }

    // ================================================================
    // Phone Validation  (Method Overloading – Polymorphism)
    // ================================================================

    /**
     * Validates phone number – must be exactly 10 digits.
     */
    public static void validatePhone(String phone) throws IllegalArgumentException {
        validatePhone(phone, PHONE_LENGTH);   // calls overloaded version
    }

    /**
     * Overloaded: validates phone with a custom expected length.
     * Demonstrates: Method Overloading (Polymorphism).
     */
    public static void validatePhone(String phone, int expectedLength)
            throws IllegalArgumentException {
        if (phone == null || phone.trim().isEmpty()) return; // Phone is optional

        phone = phone.trim();

        // Boundary: must contain only digits
        if (!phone.matches("\\d+")) {
            throw new IllegalArgumentException(
                "⚠ Phone number must contain digits only.\nNo spaces, dashes or letters.");
        }

        // Boundary: exact length check
        if (phone.length() != expectedLength) {
            throw new IllegalArgumentException(
                "⚠ Phone number must be exactly " + expectedLength + " digits.\n"
                + "You entered " + phone.length() + " digit(s).");
        }
    }

    // ================================================================
    // Email Validation
    // ================================================================

    /**
     * Validates email address format.
     * Empty email is allowed (optional field).
     */
    public static void validateEmail(String email) throws IllegalArgumentException {
        if (email == null || email.trim().isEmpty()) return; // Email is optional

        if (!email.trim().matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException(
                "⚠ Invalid email address format.\nAn email address must contain an '@' symbol.\nExample: student@college.edu");
        }
    }

    // ================================================================
    // Date of Birth Validation
    // ================================================================

    /**
     * Validates date in DD/MM/YYYY format.
     * Empty DOB is allowed (optional field).
     */
    public static void validateDob(String dob) throws IllegalArgumentException {
        if (dob == null || dob.trim().isEmpty()) return; // DOB is optional

        if (!dob.trim().matches("^(0[1-9]|[12]\\d|3[01])/(0[1-9]|1[0-2])/\\d{4}$")) {
            throw new IllegalArgumentException(
                "⚠ Invalid date format.\nExpected format: DD/MM/YYYY\nExample: 15/08/2004");
        }
    }

    // ================================================================
    // Negative Value Check (General Utility)
    // ================================================================

    /**
     * Ensures a numeric value is not negative.
     * Demonstrates: Boundary condition (Negative value → Exception handled).
     */
    public static void validatePositive(int value, String fieldName)
            throws IllegalArgumentException {
        if (value < 0) {
            throw new IllegalArgumentException(
                "⚠ " + fieldName + " cannot be a negative value.");
        }
    }
}
