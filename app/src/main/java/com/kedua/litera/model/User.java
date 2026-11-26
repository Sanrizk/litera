package com.kedua.litera.model;

import com.google.gson.annotations.SerializedName;

public class User {
    @SerializedName("id")
    private long id;

    @SerializedName("name")
    private String name;

    @SerializedName("email")
    private String email;

    @SerializedName("role")
    private String role; // "READER", "CONTRIBUTOR", "ADMIN"

    @SerializedName("is_suspended")
    private boolean isSuspended;

    public User() {}

    public User(long id, String name, String email, String role, boolean isSuspended) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.isSuspended = isSuspended;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isSuspended() { return isSuspended; }
    public void setSuspended(boolean suspended) { isSuspended = suspended; }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }

    public boolean isContributor() {
        return "CONTRIBUTOR".equalsIgnoreCase(role) || isAdmin();
    }
}
