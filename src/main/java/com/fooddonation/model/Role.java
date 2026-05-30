package com.fooddonation.model;

public enum Role {
    DONOR,
    NGO,
    ADMIN;

    public static Role from(String value) {
        if (value == null || value.isBlank()) {
            return DONOR;
        }
        return Role.valueOf(value.trim().toUpperCase());
    }
}
