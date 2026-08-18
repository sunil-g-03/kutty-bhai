package com.ecommerce.ims.inventory;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.kafka.core.KafkaTemplate;

import com.ecommerce.ims.inventory.dto.InventoryRequestDto;
import com.ecommerce.ims.inventory.dto.InventoryResponseDto;
import com.ecommerce.ims.inventory.entity.Inventory;
import com.ecommerce.ims.inventory.repository.InventoryRepository;
import com.ecommerce.ims.inventory.service.InventoryServiceImpl;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class InventoryServiceTest {

    @Mock
    private InventoryRepository repository;

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @InjectMocks
    private InventoryServiceImpl inventoryService;

    private Inventory testInventory;
    private InventoryRequestDto requestDto;

    @BeforeEach
    void setUp() {
        testInventory = new Inventory();
        testInventory.setId(1L);
        testInventory.setItemId(100L);
        testInventory.setQuantity(20);
        testInventory.setWarehouseLocation("Aisle-1");
        testInventory.setLastUpdated(LocalDateTime.now());

        requestDto = new InventoryRequestDto();
        requestDto.setItemId(100L);
        requestDto.setQuantity(20);
        requestDto.setWarehouseLocation("Aisle-1");
    }

    // ==========================================
    // TESTS FOR: initializeInventory()
    // ==========================================

    @Test
    void initializeInventory_ShouldCreateNewStock_WhenItemDoesNotExist() {
        // Arrange
        when(repository.findByItemId(100L)).thenReturn(Optional.empty());
        when(repository.save(any(Inventory.class))).thenReturn(testInventory);

        // Act
        InventoryResponseDto response = inventoryService.initializeInventory(requestDto);

        // Assert
        assertNotNull(response);
        assertEquals(20, response.getQuantity());
        verify(repository, times(1)).save(any(Inventory.class));
    }

    @Test
    void initializeInventory_ShouldThrowException_WhenItemAlreadyExists() {
        // Arrange
        when(repository.findByItemId(100L)).thenReturn(Optional.of(testInventory));

        // Act & Assert
        Exception exception = assertThrows(Exception.class, () -> {
            inventoryService.initializeInventory(requestDto);
        });
        assertTrue(exception.getMessage().contains("already exists"));
        verify(repository, never()).save(any(Inventory.class));
    }

    // ==========================================
    // TESTS FOR: getInventoryByItemId()
    // ==========================================

    @Test
    void getInventoryByItemId_ShouldReturnDto_WhenItemExists() {
        // Arrange
        when(repository.findByItemId(100L)).thenReturn(Optional.of(testInventory));

        // Act
        InventoryResponseDto response = inventoryService.getInventoryByItemId(100L);

        // Assert
        assertNotNull(response);
        assertEquals(100L, response.getItemId());
        assertEquals(20, response.getQuantity());
    }

    @Test
    void getInventoryByItemId_ShouldThrowException_WhenItemDoesNotExist() {
        // Arrange
        when(repository.findByItemId(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(Exception.class, () -> {
            inventoryService.getInventoryByItemId(99L);
        });
    }

    // ==========================================
    // TESTS FOR: deductStock()
    // ==========================================

    @Test
    void deductStock_ShouldDeductSuccessfully_WithoutKafkaEvent() {
        // Arrange: Start with 20, deduct 5. End result is 15 (which is >= 5, so NO Kafka alert)
        when(repository.findByItemId(100L)).thenReturn(Optional.of(testInventory));
        when(repository.save(any(Inventory.class))).thenReturn(testInventory); // testInventory quantity will be mutated to 15

        // Act
        InventoryResponseDto response = inventoryService.deductStock(100L, 5);

        // Assert
        assertEquals(15, testInventory.getQuantity()); // Verify entity was updated
        assertEquals(15, response.getQuantity());      // Verify DTO reflects update
        verify(kafkaTemplate, never()).send(anyString(), anyString()); // Ensure NO Kafka message was sent
    }

    @Test
    void deductStock_ShouldDeductAndFireKafkaEvent_WhenStockDropsBelowThreshold() {
        // Arrange: Start with 20, deduct 18. End result is 2 (which is < 5, so Kafka alert SHOULD fire)
        when(repository.findByItemId(100L)).thenReturn(Optional.of(testInventory));
        when(repository.save(any(Inventory.class))).thenReturn(testInventory);

        // Act
        InventoryResponseDto response = inventoryService.deductStock(100L, 18);

        // Assert
        assertEquals(2, testInventory.getQuantity());
        
        // Verify Kafka Template was called EXACTLY once targeting our topic
        verify(kafkaTemplate, times(1)).send(
                eq("inventory-events-topic"), 
                contains("LOW STOCK ALERT")
        );
    }

    @Test
    void deductStock_ShouldThrowException_WhenInsufficientStock() {
        // Arrange: Try to deduct 50 from a stock of 20
        when(repository.findByItemId(100L)).thenReturn(Optional.of(testInventory));

        // Act & Assert
        Exception exception = assertThrows(Exception.class, () -> {
            inventoryService.deductStock(100L, 50);
        });

        assertTrue(exception.getMessage().contains("Insufficient stock"));
        verify(repository, never()).save(any(Inventory.class)); // Ensure database is never touched
    }

    @Test
    void deductStock_ShouldThrowException_WhenItemNotFound() {
        // Arrange
        when(repository.findByItemId(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(Exception.class, () -> {
            inventoryService.deductStock(99L, 5);
        });
        verify(repository, never()).save(any(Inventory.class));
    }

    // ==========================================
    // TESTS FOR: deleteInventoryByItemId()
    // ==========================================

    @Test
    void deleteInventoryByItemId_ShouldDelete_WhenItemExists() {
        // Arrange
        when(repository.findByItemId(100L)).thenReturn(Optional.of(testInventory));

        // Act & Assert
        assertDoesNotThrow(() -> inventoryService.deleteInventoryByItemId(100L));
        verify(repository, atLeastOnce()).delete(any(Inventory.class));
    }

    @Test
    void deleteInventoryByItemId_ShouldThrowException_WhenItemDoesNotExist() {
        // Arrange
        when(repository.findByItemId(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(Exception.class, () -> {
            inventoryService.deleteInventoryByItemId(99L);
        });
        verify(repository, never()).delete(any(Inventory.class));
    }
}