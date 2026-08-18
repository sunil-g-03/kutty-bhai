package com.ecommerce.ims.inventory.service;

import com.ecommerce.ims.inventory.dto.InventoryRequestDto;
import com.ecommerce.ims.inventory.dto.InventoryResponseDto;

public interface InventoryService {
    InventoryResponseDto initializeInventory(InventoryRequestDto requestDto);
    InventoryResponseDto getInventoryByItemId(Long itemId);
    InventoryResponseDto deductStock(Long itemId, int quantityToDeduct);
    void deleteInventoryByItemId(Long itemId);
}