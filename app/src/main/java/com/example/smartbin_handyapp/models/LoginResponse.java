package com.example.smartbin_handyapp.models;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {
    @SerializedName("message")
    public String message;

    @SerializedName("token")
    public String token;
}
