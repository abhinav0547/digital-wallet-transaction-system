package com.vertexhire.wallet.model;

public class User {
    private final String userId;
    private final String email;
    private final String passwordHash;
    private final String fullName;
    private final Role role;

    public User(String userId, String email, String passwordHash, String fullName, Role role) {
        this.userId = userId;
        this.email = email;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.role = role;
    }

    public String getUserId() { return userId; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public Role getRole() { return role; }

    public enum Role { USER, ADMIN }
}
