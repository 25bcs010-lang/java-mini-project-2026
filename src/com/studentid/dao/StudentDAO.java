package com.studentid.dao;

import com.studentid.model.Student;
import com.studentid.util.FileHandler;
import com.studentid.util.IDGenerator;
import com.studentid.util.Validator;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Data Access Object – handles all CRUD operations for Student records.
 *
 * Demonstrates:
 *   - Encapsulation     : private fields with public methods
 *   - Exception Handling: multiple catch types, meaningful messages
 *   - File Handling     : read/write via FileHandler (students.txt)
 *   - Modular Methods   : each operation is a separate method
 */
public class StudentDAO {

    private List<Student> students;
    private int           idCounter;

    /**
     * Constructor – loads students.txt on startup.
     * Exception Handling: graceful fallback if file missing or corrupted.
     */
    public StudentDAO() {
        try {
            students  = FileHandler.readAllStudents();   // READ RECORD from students.txt
            idCounter = 1000 + students.size();
        } catch (Exception e) {
            System.err.println("[DAO] Could not load students.txt: " + e.getMessage());
            students  = new ArrayList<>();
            idCounter = 1000;
        }
    }

    // ================================================================
    // CREATE – Add new student
    // ================================================================
    public void addStudent(Student s) throws Exception {
        // Validate via Validator (throws IllegalArgumentException on failure)
        Validator.validateName(s.getName());
        Validator.validateRegNumber(s.getRegNumber());
        Validator.validatePhone(s.getPhone());
        Validator.validateEmail(s.getEmail());
        Validator.validateDob(s.getDob());

        // Duplicate reg number check
        for (Student existing : students) {
            if (existing.getRegNumber().equalsIgnoreCase(s.getRegNumber())) {
                throw new IllegalArgumentException(
                    "Register number already exists: " + s.getRegNumber());
            }
        }

        // Auto-generate Student ID
        String id = IDGenerator.generateStudentID(s.getDepartment(), "2024", ++idCounter);
        s.setStudentId(id);

        students.add(s);
        FileHandler.saveAllStudents(students);                        // SAVE RECORD
        FileHandler.appendActivityLog("ADD", "Student: " + id + " – " + s.getName());
    }

    // ================================================================
    // READ – retrieve records
    // ================================================================
    public List<Student> getAllStudents() {
        return new ArrayList<>(students);
    }

    public Student findById(String studentId) throws Exception {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }
        return students.stream()
                .filter(s -> s.getStudentId().equalsIgnoreCase(studentId.trim()))
                .findFirst()
                .orElseThrow(() -> new Exception("No student found with ID: " + studentId));
    }

    public Student findByRegNumber(String regNo) throws Exception {
        if (regNo == null || regNo.trim().isEmpty()) {
            throw new IllegalArgumentException("Register Number cannot be empty.");
        }
        return students.stream()
                .filter(s -> s.getRegNumber().equalsIgnoreCase(regNo.trim()))
                .findFirst()
                .orElseThrow(() -> new Exception("No student found with Reg No: " + regNo));
    }

    public List<Student> searchByName(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return getAllStudents();
        String kw = keyword.trim().toLowerCase();
        return students.stream()
                .filter(s -> s.getName().toLowerCase().contains(kw) || 
                            s.getStudentId().toLowerCase().contains(kw) ||
                            s.getRegNumber().toLowerCase().contains(kw))
                .collect(Collectors.toList());
    }

    public List<Student> filterStudents(String keyword, String dept, String year, String course) {
        return students.stream()
            .filter(s -> (keyword == null || keyword.trim().isEmpty()) || 
                         (s.getName().toLowerCase().contains(keyword.toLowerCase()) || 
                          s.getStudentId().toLowerCase().contains(keyword.toLowerCase())))
            .filter(s -> (dept == null || dept.equals("All Departments")) || s.getDepartment().equalsIgnoreCase(dept))
            .filter(s -> (year == null || year.equals("All Years")) || s.getYear().equalsIgnoreCase(year))
            .filter(s -> (course == null || course.equals("All Courses")) || s.getCourseName().equalsIgnoreCase(course))
            .collect(Collectors.toList());
    }

    public List<Student> searchByDepartment(String dept) {
        if (dept == null || dept.trim().isEmpty()) return getAllStudents();
        return students.stream()
                .filter(s -> s.getDepartment().equalsIgnoreCase(dept.trim()))
                .collect(Collectors.toList());
    }

    // ================================================================
    // UPDATE – modify existing record
    // ================================================================
    public void updateStudent(Student updated) throws Exception {
        Validator.validateName(updated.getName());
        Validator.validatePhone(updated.getPhone());
        Validator.validateEmail(updated.getEmail());

        FileHandler.updateStudentRecord(students, updated);           // UPDATE RECORD
        FileHandler.appendActivityLog("UPDATE", "Student: " + updated.getStudentId());
    }

    // ================================================================
    // DELETE – remove record
    // ================================================================
    public void deleteStudent(String studentId) throws Exception {
        Student toRemove = findById(studentId);
        students.remove(toRemove);
        FileHandler.saveAllStudents(students);                        // SAVE after delete
        FileHandler.appendActivityLog("DELETE", "Student: " + studentId);
    }

    // ================================================================
    // EXPORT
    // ================================================================
    public void exportToText(String filename) throws Exception {
        try {
            FileHandler.exportToText(students, filename);
            FileHandler.appendActivityLog("EXPORT", "File: " + filename);
        } catch (Exception e) {
            throw new Exception("Export failed: " + e.getMessage());
        }
    }

    // ================================================================
    // STATISTICS helpers
    // ================================================================
    public int getTotalCount() { return students.size(); }

    /** Returns count of students in a specific department. */
    public int getCountByDepartment(String dept) {
        return (int) students.stream()
                .filter(s -> s.getDepartment().equalsIgnoreCase(dept))
                .count();
    }

    /** Returns list of distinct departments present in the data. */
    public List<String> getDistinctDepartments() {
        return students.stream()
                .map(Student::getDepartment)
                .filter(d -> d != null && !d.isEmpty())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public List<String> getDistinctCourses() {
        return students.stream()
                .map(Student::getCourseName)
                .filter(c -> c != null && !c.isEmpty())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public List<String> getDistinctYears() {
        return students.stream()
                .map(Student::getYear)
                .filter(y -> y != null && !y.isEmpty())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /** Returns count of students per year. */
    public java.util.Map<String, Long> getCountByYear() {
        return students.stream()
                .collect(Collectors.groupingBy(Student::getYear, Collectors.counting()));
    }
}
