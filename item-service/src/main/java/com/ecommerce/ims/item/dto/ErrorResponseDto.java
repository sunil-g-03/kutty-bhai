package com.ecommerce.ims.item.dto;

import java.time.LocalDateTime;

/**
 * Unified data transfer object mapping system error characteristics for public consumption.
 */
public class ErrorResponseDto {
    private int statusCode;
    private String message;
    private LocalDateTime timestamp;

    public ErrorResponseDto(int statusCode, String message, LocalDateTime timestamp) {
        this.statusCode = statusCode;
        this.message = message;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public int getStatusCode() { return statusCode; }
    public void setStatusCode(int statusCode) { this.statusCode = statusCode; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}