package com.ecommerce.ims.select;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.ResponseEntity;

import com.ecommerce.ims.select.client.InventoryFeignClient;
import com.ecommerce.ims.select.client.ItemFeignClient;
import com.ecommerce.ims.select.dto.SelectionRequestDto;
import com.ecommerce.ims.select.dto.SelectionResponseDto;
import com.ecommerce.ims.select.entity.SelectionRecord;
import com.ecommerce.ims.select.repository.SelectionRepository;
import com.ecommerce.ims.select.service.SelectionServiceImpl;

import feign.FeignException;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SelectionServiceTest {

    @Mock
    private SelectionRepository selectionRepository;

    @Mock
    private ItemFeignClient itemFeignClient;

    @Mock
    private InventoryFeignClient inventoryFeignClient;

    @InjectMocks
    private SelectionServiceImpl selectionService;

    private SelectionRequestDto requestDto;
    private SelectionRecord savedRecord;

    @BeforeEach
    void setUp() {
        requestDto = new SelectionRequestDto();
        requestDto.setItemId(1L);
        requestDto.setQuantity(5);

        savedRecord = new SelectionRecord();
        savedRecord.setId(100L);
        savedRecord.setItemId(1L);
        savedRecord.setQuantity(5);
        savedRecord.setStatus("SUCCESS");
        savedRecord.setSelectedAt(LocalDateTime.now());
    }

    // ==========================================
    // TESTS FOR: processSelection()
    // ==========================================

    @Test
    void processSelection_ShouldReturnRecord_WhenItemExistsAndStockIsAvailable() {
        // Arrange: Both Feign clients return HTTP 200 OK
        when(itemFeignClient.getItemById(1L)).thenReturn(ResponseEntity.ok().build());
        when(inventoryFeignClient.deductStock(1L, 5)).thenReturn(ResponseEntity.ok().build());
        when(selectionRepository.save(any(SelectionRecord.class))).thenReturn(savedRecord);

        // Act
        SelectionResponseDto response = selectionService.processSelection(requestDto);

        // Assert
        assertNotNull(response);
        assertEquals("SUCCESS", response.getStatus());
        assertEquals(100L, response.getTransactionId());
        
        // Verify both external services and database were called exactly once
        verify(itemFeignClient, times(1)).getItemById(1L);
        verify(inventoryFeignClient, times(1)).deductStock(1L, 5);
        verify(selectionRepository, times(1)).save(any(SelectionRecord.class));
    }

    @Test
    void processSelection_ShouldThrowException_WhenItemNotFound() {
        // Arrange: Mock the Item Service throwing a 404 Not Found via Feign
        FeignException.NotFound notFoundException = mock(FeignException.NotFound.class);
        when(itemFeignClient.getItemById(1L)).thenThrow(notFoundException);

        // Act & Assert
        Exception exception = assertThrows(RuntimeException.class, () -> {
            selectionService.processSelection(requestDto);
        });

        assertTrue(exception.getMessage().contains("does not exist in the product catalog"));
        
        // Verify that because the Item check failed, the Inventory check was NEVER called!
        verify(inventoryFeignClient, never()).deductStock(anyLong(), anyInt());
        verify(selectionRepository, never()).save(any());
    }

    @Test
    void processSelection_ShouldThrowException_WhenItemServiceUnreachable() {
        // Arrange: Mock a general failure (e.g., Item Service is offline)
        FeignException.ServiceUnavailable serviceDown = mock(FeignException.ServiceUnavailable.class);
        when(itemFeignClient.getItemById(1L)).thenThrow(serviceDown);

        // Act & Assert
        Exception exception = assertThrows(RuntimeException.class, () -> {
            selectionService.processSelection(requestDto);
        });

        assertTrue(exception.getMessage().contains("Item Service is currently unreachable"));
        verify(inventoryFeignClient, never()).deductStock(anyLong(), anyInt());
    }

    @Test
    void processSelection_ShouldThrowException_WhenInventoryInsufficient() {
        // Arrange: Item check passes...
        when(itemFeignClient.getItemById(1L)).thenReturn(ResponseEntity.ok().build());
        
        // Arrange: ...but Inventory check fails with a 500 Server Error (Insufficient Stock)
        FeignException.InternalServerError serverError = mock(FeignException.InternalServerError.class);
        when(inventoryFeignClient.deductStock(1L, 5)).thenThrow(serverError);

        // Act & Assert
        Exception exception = assertThrows(RuntimeException.class, () -> {
            selectionService.processSelection(requestDto);
        });

        assertTrue(exception.getMessage().contains("exceeds available physical warehouse stock"));
        
        // Verify database save was aborted
        verify(selectionRepository, never()).save(any());
    }

    @Test
    void processSelection_ShouldThrowException_WhenInventoryServiceUnreachable() {
        // Arrange: Item check passes...
        when(itemFeignClient.getItemById(1L)).thenReturn(ResponseEntity.ok().build());
        
        // Arrange: ...but Inventory service is offline
        FeignException.ServiceUnavailable serviceDown = mock(FeignException.ServiceUnavailable.class);
        when(inventoryFeignClient.deductStock(1L, 5)).thenThrow(serviceDown);

        // Act & Assert
        Exception exception = assertThrows(RuntimeException.class, () -> {
            selectionService.processSelection(requestDto);
        });

        assertTrue(exception.getMessage().contains("Inventory Service is currently unreachable"));
        
        // Verify database save was aborted
        verify(selectionRepository, never()).save(any());
    }
}