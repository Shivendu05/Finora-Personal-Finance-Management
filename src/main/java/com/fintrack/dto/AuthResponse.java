
package com.fintrack.dto;

public class AuthResponse {

    private Long userId;
    private String email;
    private String message;
    private String token;

    // Registration response
    public AuthResponse(
            Long userId,
            String email,
            String message) {

        this(userId, email, message, null);
    }

    // Login response
    public AuthResponse(
            Long userId,
            String email,
            String message,
            String token) {

        this.userId = userId;
        this.email = email;
        this.message = message;
        this.token = token;
    }

    public Long getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public String getMessage() {
        return message;
    }

    public String getToken() {
        return token;
    }
}
