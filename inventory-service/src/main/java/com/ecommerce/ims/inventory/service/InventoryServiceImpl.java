package com.ecommerce.ims.inventory.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.ecommerce.ims.inventory.dto.InventoryRequestDto;
import com.ecommerce.ims.inventory.dto.InventoryResponseDto;
import com.ecommerce.ims.inventory.entity.Inventory;
import com.ecommerce.ims.inventory.exception.ResourceNotFoundException;
import com.ecommerce.ims.inventory.repository.InventoryRepository;

@Service
public class InventoryServiceImpl implements InventoryService {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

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
                .orElseThrow(() -> new ResourceNotFoundException("Inventory record not found for Item ID: " + itemId));
        return mapToDto(inventory);
    }

    @Override
    public InventoryResponseDto deductStock(Long itemId, int quantityToDeduct) {
        Inventory inventory = inventoryRepository.findByItemId(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory record not found for Item ID: " + itemId));

        if (inventory.getQuantity() < quantityToDeduct) {
            throw new ResourceNotFoundException("Insufficient stock. Available: " + inventory.getQuantity());
        }

        inventory.setQuantity(inventory.getQuantity() - quantityToDeduct);
        Inventory updatedInventory = inventoryRepository.save(inventory);
        
        // KAFKA CONNECTION: Asynchronous Low-Stock Alert
        if (updatedInventory.getQuantity() < 5) {
            String alertMessage = "LOW STOCK ALERT: Item ID " + itemId + " has dropped to " + updatedInventory.getQuantity() + " units in " + updatedInventory.getWarehouseLocation();
            
            // Fire and forget: Publish to Kafka
            kafkaTemplate.send("inventory-events-topic", alertMessage);
            System.out.println("Published Kafka Event: " + alertMessage);
        }
        
        return mapToDto(updatedInventory);
    }

    @Override
    public void deleteInventoryByItemId(Long itemId) {
        Inventory inventory = inventoryRepository.findByItemId(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cannot delete; Inventory record not found for Item ID: " + itemId));
        
        inventoryRepository.delete(inventory);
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