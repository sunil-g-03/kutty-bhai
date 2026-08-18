package com.ecommerce.ims.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object for creating and updating notifications manually.
 */
public class NotificationRequestDto {

    @NotBlank(message = "Notification message cannot be blank")
    @Size(max = 500, message = "Message must not exceed 500 characters")
    private String message;

    private String status; // e.g., "UNREAD", "READ", "ARCHIVED"

    // Getters and Setters
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}