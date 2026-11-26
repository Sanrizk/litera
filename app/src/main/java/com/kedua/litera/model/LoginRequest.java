package com.kedua.litera.model;

import com.google.gson.annotations.SerializedName;

public class LoginRequest {
    @SerializedName("email")
    private String email;

    @SerializedName("password")
    private String password;

    @SerializedName("device_name")
    private String deviceName = "android_mobile";

    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
        this.deviceName = "android_mobile";
    }

    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getDeviceName() { return deviceName; }
}
