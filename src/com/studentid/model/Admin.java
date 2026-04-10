package com.studentid.model;

/**
 * Admin entity class.
 * Demonstrates: Inheritance (extends Person), Encapsulation, Method overriding (Polymorphism).
 */
public class Admin extends Person {

    // Encapsulation: private fields
    private String username;
    private String password;

    // Parameterized constructor
    public Admin(String name, String username, String password) {
        super(name, "", "");
        this.username = username;
        this.password = password;
    }

    // ---------- Getters & Setters ----------
    public String getUsername()              { return username; }
    public void   setUsername(String uname) { this.username = uname; }

    public String getPassword()              { return password; }
    public void   setPassword(String pwd)   { this.password = pwd; }

    /**
     * Authenticates admin credentials.
     * Demonstrates: Method with validation logic.
     */
    public boolean authenticate(String inputUsername, String inputPassword) {
        if (inputUsername == null || inputPassword == null) return false;
        return this.username.equals(inputUsername) && this.password.equals(inputPassword);
    }

    // ---------- Overridden abstract methods (Polymorphism) ----------
    @Override
    public String getRole() {
        return "Admin";
    }

    @Override
    public String getDisplayInfo() {
        return "Admin: " + getName() + " | Username: " + username;
    }

    @Override
    public String toString() {
        return getDisplayInfo();
    }
}
