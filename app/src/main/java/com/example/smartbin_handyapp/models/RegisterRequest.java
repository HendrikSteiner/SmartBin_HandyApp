package com.example.smartbin_handyapp.models;

public class RegisterRequest {
    public String user_name;
    public String email;
    public String password;

    public RegisterRequest(String userName, String email, String password) {
        this.user_name = userName;
        this.email = email;
        this.password = password;
    }
}
