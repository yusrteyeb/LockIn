package com.lockin.app.data.model;

public class RegisterRequest {
    private final String fullName;
    private final String email;
    private final String password;

    public RegisterRequest(String fullName, String email, String password) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
    }
}
