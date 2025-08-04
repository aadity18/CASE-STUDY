package com.hms.entity;

import lombok.Data;

@Data
public class Staff {
    private String code;
    private String occupation;

    // Default constructor
    public Staff() {}

    // Parameterized constructor
    public Staff(String code, String occupation) {
        this.code = code;
        this.occupation = occupation;
    }
}