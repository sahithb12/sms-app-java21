package com.example.smsapp.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class SingleMessageRequest {
    private String recipientName;

    private String recipientPhone; // Optional, required for SMS/WhatsApp

    private String message;

    private String channel; // EMAIL, SMS, WHATSAPP

    private String recipientEmail; // Optional, required for EMAIL channel

    @AssertTrue(message = "Phone number is required for SMS and WhatsApp; Email is required for EMAIL channel.")
    public boolean isValidForChannel() {
        if ("EMAIL".equalsIgnoreCase(channel)) {
            return recipientEmail != null && !recipientEmail.isBlank();
        } else {
            return recipientPhone != null && !recipientPhone.isBlank() && recipientPhone.matches("^\\+?[1-9]\\d{1,14}$");
        }
    }
}
