package com.ecommerce.ims.item.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data transfer object mapping and validating incoming creation and update payloads.
 */
public class ItemRequestDto {

    @NotBlank(message = "Item item name cannot be blank or empty")
    @Size(max = 150, message = "Item name must not exceed 150 characters")
    private String name;

    private String description;

    @NotBlank(message = "Item item category cannot be blank or empty")
    @Size(max = 100, message = "Category description must not exceed 100 characters")
    private String category;

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}