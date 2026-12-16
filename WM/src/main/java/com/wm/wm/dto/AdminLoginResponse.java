package com.wm.wm.dto;

public class AdminLoginResponse {

    private String message;
    private String fullName;
    private String email;
    private String communityName;

    public AdminLoginResponse() {
    }

    public AdminLoginResponse(
            String message,
            String fullName,
            String email,
            String communityName) {

        this.message = message;
        this.fullName = fullName;
        this.email = email;
        this.communityName = communityName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCommunityName() {
        return communityName;
    }

    public void setCommunityName(String communityName) {
        this.communityName = communityName;
    }
}