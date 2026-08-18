package com.ecommerce.ims.select.client;

import com.ecommerce.ims.select.dto.InventoryResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Feign Client to communicate with the INVENTORY-SERVICE register.
 */
@FeignClient(name = "INVENTORY-SERVICE", path = "/api/inventory")
public interface InventoryFeignClient {

    /**
     * Executes a synchronous HTTP PUT request: PUT /api/inventory/deduct/{itemId}?quantity=X
     */
    @PutMapping("/deduct/{itemId}")
    ResponseEntity<InventoryResponseDto> deductStock(
            @PathVariable("itemId") Long itemId,
            @RequestParam("quantity") int quantity);
}