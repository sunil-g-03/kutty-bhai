package com.ecommerce.ims.notification.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Database entity mapping to the 'notifications' table to track system alerts.
 */
@Entity
@Table(name = "notifications")
public class NotificationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(name = "received_at", nullable = false, updatable = false)
    private LocalDateTime receivedAt;

    @Column(nullable = false, length = 50)
    private String status;

    @PrePersist
    protected void captureTimestamp() {
        this.receivedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = "UNREAD";
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public LocalDateTime getReceivedAt() { return receivedAt; }
    public void setReceivedAt(LocalDateTime receivedAt) { this.receivedAt = receivedAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}