package com.kedua.litera.model;

import com.google.gson.annotations.SerializedName;

public class AuthResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName(value = "token", alternate = {"access_token", "plainTextToken", "jwt"})
    private String token;

    @SerializedName("user")
    private User user;

    @SerializedName("data")
    private AuthData data;

    public static class AuthData {
        @SerializedName(value = "token", alternate = {"access_token", "plainTextToken", "jwt"})
        private String token;

        @SerializedName("user")
        private User user;

        public String getToken() { return token; }
        public User getUser() { return user; }
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getToken() {
        if (token != null && !token.isEmpty()) return token;
        if (data != null && data.getToken() != null) return data.getToken();
        return null;
    }

    public void setToken(String token) { this.token = token; }

    public User getUser() {
        if (user != null) return user;
        if (data != null && data.getUser() != null) return data.getUser();
        return null;
    }

    public void setUser(User user) { this.user = user; }
}
