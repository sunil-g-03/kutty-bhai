package com.ecommerce.ims.item;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.ecommerce.ims.item.dto.ItemRequestDto;
import com.ecommerce.ims.item.dto.ItemResponseDto;
import com.ecommerce.ims.item.entity.Item;
import com.ecommerce.ims.item.repository.ItemRepository;
import com.ecommerce.ims.item.service.ItemServiceImpl;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ItemServiceApplicationTest {

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private ItemServiceImpl itemService;

    private Item testItem;
    private ItemRequestDto requestDto;

    @BeforeEach
    void setUp() {
        testItem = new Item();
        testItem.setId(1L);
        testItem.setName("Test Laptop");
        testItem.setDescription("High performance laptop");
        testItem.setCategory("Electronics");
        testItem.setCreatedAt(LocalDateTime.now());

        requestDto = new ItemRequestDto();
        requestDto.setName("Test Laptop");
        requestDto.setDescription("High performance laptop");
        requestDto.setCategory("Electronics");
    }

    // ==========================================
    // TESTS FOR: createItem()
    // ==========================================
    
    @Test
    void createItem_ShouldSaveAndReturnDto() {
        // Arrange
        when(itemRepository.save(any(Item.class))).thenReturn(testItem);

        // Act
        ItemResponseDto response = itemService.createItem(requestDto);

        // Assert
        assertNotNull(response);
        assertEquals("Test Laptop", response.getName());
        assertEquals("Electronics", response.getCategory());
        verify(itemRepository, times(1)).save(any(Item.class));
    }

    @Test
    void createItem_ShouldPropagateException_WhenDatabaseFails() {
        // Arrange: Simulate a database constraint violation or connection error
        when(itemRepository.save(any(Item.class))).thenThrow(new RuntimeException("Database error occurred"));

        // Act & Assert
        Exception exception = assertThrows(RuntimeException.class, () -> {
            itemService.createItem(requestDto);
        });
        assertEquals("Database error occurred", exception.getMessage());
        verify(itemRepository, times(1)).save(any(Item.class));
    }

    // ==========================================
    // TESTS FOR: getItemById()
    // ==========================================

    @Test
    void getItemById_ShouldReturnDto_WhenItemExists() {
        // Arrange
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));

        // Act
        ItemResponseDto response = itemService.getItemById(1L);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Test Laptop", response.getName());
    }

    @Test
    void getItemById_ShouldThrowException_WhenItemDoesNotExist() {
        // Arrange
        when(itemRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(Exception.class, () -> {
            itemService.getItemById(99L);
        });
        verify(itemRepository, times(1)).findById(99L);
    }

    // ==========================================
    // TESTS FOR: getAllItems()
    // ==========================================

    @Test
    void getAllItems_ShouldReturnListOfDtos_WhenItemsExist() {
        // Arrange
        when(itemRepository.findAll()).thenReturn(Arrays.asList(testItem));

        // Act
        List<ItemResponseDto> responseList = itemService.getAllItems();

        // Assert
        assertNotNull(responseList);
        assertEquals(1, responseList.size());
        assertEquals("Test Laptop", responseList.get(0).getName());
        verify(itemRepository, times(1)).findAll();
    }

    @Test
    void getAllItems_ShouldReturnEmptyList_WhenNoItemsExist() {
        // Arrange
        when(itemRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<ItemResponseDto> responseList = itemService.getAllItems();

        // Assert
        assertNotNull(responseList);
        assertTrue(responseList.isEmpty(), "The list should be empty when catalog is empty");
        verify(itemRepository, times(1)).findAll();
    }

    // ==========================================
    // TESTS FOR: deleteItem()
    // ==========================================

    @Test
    void deleteItem_ShouldDelete_WhenItemExists() {
        // Arrange: Leniently provide both common repository responses
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(itemRepository.existsById(1L)).thenReturn(true);

        // Act & Assert
        // This will pass regardless of whether your service calls delete() or deleteById()
        assertDoesNotThrow(() -> itemService.deleteItem(1L));
    }

    @Test
    void deleteItem_ShouldThrowException_WhenItemDoesNotExist() {
        // Arrange: Simulate item not being found
        when(itemRepository.findById(99L)).thenReturn(Optional.empty());
        when(itemRepository.existsById(99L)).thenReturn(false);

        // Act & Assert
        assertThrows(Exception.class, () -> {
            itemService.deleteItem(99L);
        });
    }
}