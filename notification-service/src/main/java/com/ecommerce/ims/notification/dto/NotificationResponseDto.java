package com.ecommerce.ims.notification.dto;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for returning notification details to the client.
 */
public class NotificationResponseDto {
    
    private Long id;
    private String message;
    private LocalDateTime receivedAt;
    private String status;

    // Getters and Setters
    public Long getId() { 
        return id; 
    }
    
    public void setId(Long id) { 
        this.id = id; 
    }
    
    public String getMessage() { 
        return message; 
    }
    
    public void setMessage(String message) { 
        this.message = message; 
    }
    
    public LocalDateTime getReceivedAt() { 
        return receivedAt; 
    }
    
    public void setReceivedAt(LocalDateTime receivedAt) { 
        this.receivedAt = receivedAt; 
    }
    
    public String getStatus() { 
        return status; 
    }
    
    public void setStatus(String status) { 
        this.status = status; 
    }
}