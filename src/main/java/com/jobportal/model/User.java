package com.jobportal.model;

public class User {

    // These are the fields — they match the columns in your users table
    private int userId;
    private String username;
    private String email;
    private String password;
    private String role;  // "seeker", "recruiter", or "admin"

    // Constructor — used to create a new User object with all fields
    public User(int userId, String username, String email, String password, String role) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    // Empty constructor — needed when we create a User object before filling it
    public User() {}

    // Getters — used to READ the value of each field
    public int getUserId()       { return userId; }
    public String getUsername()  { return username; }
    public String getEmail()     { return email; }
    public String getPassword()  { return password; }
    public String getRole()      { return role; }

    // Setters — used to SET/UPDATE the value of each field
    public void setUserId(int userId)          { this.userId = userId; }
    public void setUsername(String username)   { this.username = username; }
    public void setEmail(String email)         { this.email = email; }
    public void setPassword(String password)   { this.password = password; }
    public void setRole(String role)           { this.role = role; }
}