package com.lockin.app.data.model;

/** Answer of /auth/login and /auth/register. */
public class AuthResponse {
    private String token;
    private User user;

    public String getToken() { return token; }
    public User getUser() { return user; }
}
