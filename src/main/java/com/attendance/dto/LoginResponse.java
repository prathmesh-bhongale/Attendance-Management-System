package com.attendance.attendance_management.dto;

public class LoginResponse {

    private String token;
    private String tokenType;
    private String username;
    private String role;
    private String message;

    public LoginResponse() {
    }

    public LoginResponse(
            String token,
            String tokenType,
            String username,
            String role,
            String message) {

        this.token = token;
        this.tokenType = tokenType;
        this.username = username;
        this.role = role;
        this.message = message;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
