package com.pagewise.user.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "users")
public class User {
    @Id
    private String id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserType type;
    
    private LocalDate registrationDate;
    private boolean isActive;
    
    public enum UserType {
        READER, LIBRARIAN
    }
    
    public User() {
        this.registrationDate = LocalDate.now();
        this.isActive = true;
    }
    
    public User(String id, String name, String email, UserType type) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.type = type;
        this.registrationDate = LocalDate.now();
        this.isActive = true;
    }
    
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public UserType getType() { return type; }
    public void setType(UserType type) { this.type = type; }
    
    public LocalDate getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDate registrationDate) { this.registrationDate = registrationDate; }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    
    public boolean isLibrarian() {
        return type == UserType.LIBRARIAN;
    }
    
    public boolean isReader() {
        return type == UserType.READER;
    }
}

