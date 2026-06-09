package com.example.ethiopiadestinations;

public class AuthResponse {
    private boolean success;
    private int userId;
    private String username;
    private String email;
    private String error;

    public boolean isSuccess() { return success; }
    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getError() { return error; }
}