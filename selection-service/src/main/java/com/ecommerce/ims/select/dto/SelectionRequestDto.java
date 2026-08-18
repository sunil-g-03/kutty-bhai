package com.ecommerce.ims.select.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class SelectionRequestDto {

    @NotNull(message = "Item ID is required to make a selection")
    private Long itemId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "You must select at least 1 item")
    private Integer quantity;

    // Getters and Setters
    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}