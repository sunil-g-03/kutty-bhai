package com.ecommerce.ims.select.client;

import com.ecommerce.ims.select.dto.ItemResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign Client to communicate with the ITEM-SERVICE register.
 * Eureka dynamically resolves 'ITEM-SERVICE' to its active IP/Port on the network.
 */
@FeignClient(name = "ITEM-SERVICE", path = "/api/items")
public interface ItemFeignClient {

    /**
     * Executes a synchronous HTTP GET request: GET /api/items/{id}
     */
    @GetMapping("/{id}")
    ResponseEntity<ItemResponseDto> getItemById(@PathVariable("id") Long id);
}