package com.brewly.app.data.model;

import java.util.Date;

/** A document of the "users" collection. Firestore fills it through the setters. */
public class User {

    public static final String ROLE_CUSTOMER = "customer";
    public static final String ROLE_STAFF = "staff";

    private String displayName = "";
    private String email = "";
    private String phone;
    private String role = ROLE_CUSTOMER;
    private Date createdAt;

    /** Firestore needs an empty constructor. */
    public User() {
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public boolean hasStaffRole() {
        return ROLE_STAFF.equals(role);
    }
}
