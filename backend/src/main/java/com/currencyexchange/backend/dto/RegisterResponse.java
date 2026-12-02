package com.currencyexchange.backend.dto;

import java.util.UUID;

public class RegisterResponse {

    private final UUID userId;
    private final String email;
    private final String fullName;
    private final String message;

    public RegisterResponse(UUID userId, String email,
                            String fullName, String message) {
        this.userId = userId;
        this.email = email;
        this.fullName = fullName;
        this.message = message;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public String getFullName() {
        return fullName;
    }

    public String getMessage() {
        return message;
    }
}