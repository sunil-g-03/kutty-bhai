package com.ecommerce.ims.select.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Database entity mapping to the 'selection_records' table to track selection history.
 */
@Entity
@Table(name = "selection_records")
public class SelectionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "item_id", nullable = false)
    private Long itemId;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "selected_at", nullable = false, updatable = false)
    private LocalDateTime selectedAt;
    
    @Column(name = "status", nullable = false, length = 50)
    private String status;

    @PrePersist
    protected void captureTimestamp() {
        this.selectedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = "PROCESSED";
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public LocalDateTime getSelectedAt() { return selectedAt; }
    public void setSelectedAt(LocalDateTime selectedAt) { this.selectedAt = selectedAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}