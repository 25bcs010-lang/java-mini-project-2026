package com.studentid.model;

/**
 * Abstract base class representing a Person.
 * Demonstrates: Abstraction, Encapsulation, Inheritance foundation.
 */
public abstract class Person {

    // Encapsulation: private fields
    private String name;
    private String email;
    private String phone;

    // Default constructor
    public Person() {}

    // Parameterized constructor
    public Person(String name, String email, String phone) {
        this.name  = name;
        this.email = email;
        this.phone = phone;
    }

    // ---------- Getters & Setters (Encapsulation) ----------
    public String getName()            { return name; }
    public void   setName(String name) { this.name = name; }

    public String getEmail()             { return email; }
    public void   setEmail(String email) { this.email = email; }

    public String getPhone()             { return phone; }
    public void   setPhone(String phone) { this.phone = phone; }

    // ---------- Abstract methods (Polymorphism) ----------
    public abstract String getRole();
    public abstract String getDisplayInfo();

    // toString override (Polymorphism - method overriding)
    @Override
    public String toString() {
        return "Name: " + name + " | Email: " + email + " | Phone: " + phone;
    }
}
