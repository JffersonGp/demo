package com.management.demo.domain.model;

import java.util.Objects;

public class User {
    private final UserId id;
    private final String username;
    private final String email;
    private final String password;

    public User(UserId id, String username, String email, String password) {
        this.id = Objects.requireNonNull(id, "User ID cannot be null");
        this.username = validateUsername(username);
        this.email = validateEmail(email);
        this.password = Objects.requireNonNull(password, "Password cannot be null");
    }

    public static User create(String username, String email, String password) {
        return new User(UserId.generate(), username, email, password);
    }

    private String validateUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        if (username.length() < 3) {
            throw new IllegalArgumentException("Username must be at least 3 characters long");
        }
        return username.trim();
    }

    private String validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Email must be valid");
        }
        return email.trim().toLowerCase();
    }

    // Getters
    public UserId getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        User user = (User) obj;
        return Objects.equals(id, user.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}
