package com.skillswap.dto;

public class ProfileUpdateResponse {

    private String message;
    private boolean emailUpdateAllowed;
    private String emailMessage;
    private PublicUserResponse user;

    public ProfileUpdateResponse(
            String message,
            boolean emailUpdateAllowed,
            String emailMessage,
            PublicUserResponse user) {
        this.message = message;
        this.emailUpdateAllowed = emailUpdateAllowed;
        this.emailMessage = emailMessage;
        this.user = user;
    }
    public String getMessage() {
        return message;
    }
    public boolean isEmailUpdateAllowed() {
        return emailUpdateAllowed;
    }

    public String getEmailMessage() {
        return emailMessage;
    }
    public PublicUserResponse getUser() {
        return user;
    }
}