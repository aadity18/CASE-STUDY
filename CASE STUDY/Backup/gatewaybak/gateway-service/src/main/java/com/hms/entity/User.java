package com.hms.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "users")
@Data
public class User {

    @Id
    private String staffcode;
    private String password;
    private String role;

    // Constructors
    public User() {}

    public User(String staffcode, String password, String role) {
        this.staffcode = staffcode;
        this.password = password;
        this.role = role;
    }
}