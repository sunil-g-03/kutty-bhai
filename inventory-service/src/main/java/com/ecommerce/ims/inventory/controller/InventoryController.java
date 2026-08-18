package com.ecommerce.ims.inventory.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.ims.inventory.dto.InventoryRequestDto;
import com.ecommerce.ims.inventory.dto.InventoryResponseDto;
import com.ecommerce.ims.inventory.service.InventoryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @PostMapping
    public ResponseEntity<InventoryResponseDto> initializeInventory(@Valid @RequestBody InventoryRequestDto requestDto) {
        return new ResponseEntity<>(inventoryService.initializeInventory(requestDto), HttpStatus.CREATED);
    }

    @GetMapping("/item/{itemId}")
    public ResponseEntity<InventoryResponseDto> getInventoryByItemId(@PathVariable Long itemId) {
        return new ResponseEntity<>(inventoryService.getInventoryByItemId(itemId), HttpStatus.OK);
    }

    // This is the endpoint the Select Service will call later!
    @PutMapping("/deduct/{itemId}")
    public ResponseEntity<InventoryResponseDto> deductStock(
            @PathVariable Long itemId, 
            @RequestParam int quantity) {
        return new ResponseEntity<>(inventoryService.deductStock(itemId, quantity), HttpStatus.OK);
    }

    @DeleteMapping("/item/{itemId}")
    public ResponseEntity<Void> deleteInventory(@PathVariable Long itemId) {
        inventoryService.deleteInventoryByItemId(itemId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}