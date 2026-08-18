package com.ecommerce.ims.inventory.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.ims.inventory.dto.InventoryRequestDto;
import com.ecommerce.ims.inventory.dto.InventoryResponseDto;
import com.ecommerce.ims.inventory.entity.Inventory;
import com.ecommerce.ims.inventory.repository.InventoryRepository;

@Service
public class InventoryServiceImpl implements InventoryService {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Override
    public InventoryResponseDto initializeInventory(InventoryRequestDto requestDto) {
        // Ensure we don't create duplicate inventory records for the same item
        if (inventoryRepository.findByItemId(requestDto.getItemId()).isPresent()) {
            throw new RuntimeException("Inventory for Item ID " + requestDto.getItemId() + " already exists.");
        }

        Inventory inventory = new Inventory();
        inventory.setItemId(requestDto.getItemId());
        inventory.setQuantity(requestDto.getQuantity());
        inventory.setWarehouseLocation(requestDto.getWarehouseLocation());

        Inventory savedInventory = inventoryRepository.save(inventory);
        return mapToDto(savedInventory);
    }

    @Override
    public InventoryResponseDto getInventoryByItemId(Long itemId) {
        Inventory inventory = inventoryRepository.findByItemId(itemId)
                .orElseThrow(() -> new RuntimeException("Inventory record not found for Item ID: " + itemId));
        return mapToDto(inventory);
    }

    @Override
    public InventoryResponseDto deductStock(Long itemId, int quantityToDeduct) {
        Inventory inventory = inventoryRepository.findByItemId(itemId)
                .orElseThrow(() -> new RuntimeException("Inventory record not found for Item ID: " + itemId));

        if (inventory.getQuantity() < quantityToDeduct) {
            throw new RuntimeException("Insufficient stock. Available: " + inventory.getQuantity());
        }

        inventory.setQuantity(inventory.getQuantity() - quantityToDeduct);
        Inventory updatedInventory = inventoryRepository.save(inventory);
        
        // Note: Kafka Connection goes here later! (e.g. if updatedInventory.getQuantity() < 5)
        
        return mapToDto(updatedInventory);
    }

    private InventoryResponseDto mapToDto(Inventory inventory) {
        InventoryResponseDto dto = new InventoryResponseDto();
        dto.setId(inventory.getId());
        dto.setItemId(inventory.getItemId());
        dto.setQuantity(inventory.getQuantity());
        dto.setWarehouseLocation(inventory.getWarehouseLocation());
        dto.setLastUpdated(inventory.getLastUpdated());
        return dto;
    }
}