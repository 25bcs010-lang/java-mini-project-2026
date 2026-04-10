package com.studentid.model;

import java.io.Serializable;

/**
 * Student entity class.
 * Demonstrates: Inheritance (extends Person), Encapsulation, Polymorphism
 *               (method overloading & overriding), Serializable (File Handling).
 */
public class Student extends Person implements Serializable {

    private static final long serialVersionUID = 1L;

    // Encapsulation: all fields are private
    private String studentId;
    private String regNumber;
    private String department;
    private String year;
    private String section;
    private String bloodGroup;
    private String dob;
    private String address;
    private String gender;
    private String courseName;

    // ---------- Constructors ----------

    // Default constructor
    public Student() {
        super();
    }

    // Full parameterized constructor
    public Student(String studentId, String name, String regNumber, String department,
                   String year, String section, String email, String phone,
                   String bloodGroup, String dob, String address,
                   String gender, String courseName) {
        super(name, email, phone);
        this.studentId   = studentId;
        this.regNumber   = regNumber;
        this.department  = department;
        this.year        = year;
        this.section     = section;
        this.bloodGroup  = bloodGroup;
        this.dob         = dob;
        this.address     = address;
        this.gender      = gender;
        this.courseName  = courseName;
    }

    // Overloaded constructor (Polymorphism - constructor overloading)
    public Student(String name, String regNumber, String department, String year) {
        super(name, "", "");
        this.regNumber  = regNumber;
        this.department = department;
        this.year       = year;
    }

    // ---------- Getters & Setters (Encapsulation) ----------
    public String getStudentId()               { return studentId; }
    public void   setStudentId(String id)      { this.studentId = id; }

    public String getRegNumber()               { return regNumber; }
    public void   setRegNumber(String rn)      { this.regNumber = rn; }

    public String getDepartment()              { return department; }
    public void   setDepartment(String dept)   { this.department = dept; }

    public String getYear()                    { return year; }
    public void   setYear(String year)         { this.year = year; }

    public String getSection()                 { return section; }
    public void   setSection(String section)   { this.section = section; }

    public String getBloodGroup()              { return bloodGroup; }
    public void   setBloodGroup(String bg)     { this.bloodGroup = bg; }

    public String getDob()                     { return dob; }
    public void   setDob(String dob)           { this.dob = dob; }

    public String getAddress()                 { return address; }
    public void   setAddress(String address)   { this.address = address; }

    public String getGender()                  { return gender; }
    public void   setGender(String gender)     { this.gender = gender; }

    public String getCourseName()              { return courseName; }
    public void   setCourseName(String cn)     { this.courseName = cn; }

    // ---------- Overridden abstract methods (Polymorphism) ----------
    @Override
    public String getRole() {
        return "Student";
    }

    @Override
    public String getDisplayInfo() {
        return "ID: " + studentId + " | " + getName() + " | " + department + " | " + year;
    }

    // ---------- Overloaded methods (Method Overloading - Polymorphism) ----------

    /** Brief summary */
    public String getSummary() {
        return "[" + studentId + "] " + getName() + " - " + department;
    }

    /** Detailed summary - overloaded version */
    public String getSummary(boolean detailed) {
        if (!detailed) return getSummary();
        return  "Student ID   : " + studentId    + "\n" +
                "Name         : " + getName()     + "\n" +
                "Reg Number   : " + regNumber     + "\n" +
                "Course       : " + courseName    + "\n" +
                "Department   : " + department    + "\n" +
                "Year         : " + year          + "\n" +
                "Section      : " + section       + "\n" +
                "Email        : " + getEmail()    + "\n" +
                "Phone        : " + getPhone()    + "\n" +
                "Blood Group  : " + bloodGroup    + "\n" +
                "Date of Birth: " + dob           + "\n" +
                "Gender       : " + gender        + "\n" +
                "Address      : " + address;
    }

    @Override
    public String toString() {
        return getSummary();
    }
}
