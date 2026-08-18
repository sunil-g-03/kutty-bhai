package com.ecommerce.ims.select.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.ims.select.client.InventoryFeignClient;
import com.ecommerce.ims.select.client.ItemFeignClient;
import com.ecommerce.ims.select.dto.SelectionRequestDto;
import com.ecommerce.ims.select.dto.SelectionResponseDto;
import com.ecommerce.ims.select.entity.SelectionRecord;
import com.ecommerce.ims.select.repository.SelectionRepository;

import feign.FeignException;

@Service
public class SelectionServiceImpl implements SelectionService {

    @Autowired
    private SelectionRepository selectionRepository;

    @Autowired
    private ItemFeignClient itemFeignClient;

    @Autowired
    private InventoryFeignClient inventoryFeignClient;

    @Override
    public SelectionResponseDto processSelection(SelectionRequestDto requestDto) {
        
        // 1. STEP 3 SYNC: Verify the Item exists in the catalog
        try {
            itemFeignClient.getItemById(requestDto.getItemId());
        } catch (FeignException.NotFound ex) {
            throw new RuntimeException("Validation Failed: Item ID " + requestDto.getItemId() + " does not exist in the product catalog.");
        } catch (FeignException ex) {
            throw new RuntimeException("Dependency Error: Item Service is currently unreachable.");
        }

        // 2. STEP 3 SYNC: Deduct the stock quantity in the inventory database
        try {
            inventoryFeignClient.deductStock(requestDto.getItemId(), requestDto.getQuantity());
        } catch (FeignException.NotFound ex) {
            throw new RuntimeException("Validation Failed: No active inventory records found matching Item ID " + requestDto.getItemId());
        } catch (FeignException.InternalServerError ex) {
            // Catches "Insufficient Stock" messages sent by the Inventory Service
            throw new RuntimeException("Stock Check Failed: Requested selection exceeds available physical warehouse stock.");
        } catch (FeignException ex) {
            throw new RuntimeException("Dependency Error: Inventory Service is currently unreachable.");
        }

        // 3. LOG TRANSACTION: Save the transaction to the selection database table
        SelectionRecord record = new SelectionRecord();
        record.setItemId(requestDto.getItemId());
        record.setQuantity(requestDto.getQuantity());
        record.setStatus("SUCCESS");

        SelectionRecord savedRecord = selectionRepository.save(record);
        
        // Return the DTO so it matches the interface!
        return mapToDto(savedRecord);
    }

    private SelectionResponseDto mapToDto(SelectionRecord record) {
        SelectionResponseDto dto = new SelectionResponseDto();
        dto.setTransactionId(record.getId());
        dto.setItemId(record.getItemId());
        dto.setQuantity(record.getQuantity());
        dto.setSelectedAt(record.getSelectedAt());
        dto.setStatus(record.getStatus());
        dto.setMessage("Selection verified and stock deducted successfully!");
        return dto;
    }
}