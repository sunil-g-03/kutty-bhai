package com.ecommerce.ims.item.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.ims.item.dto.ItemRequestDto;
import com.ecommerce.ims.item.dto.ItemResponseDto;
import com.ecommerce.ims.item.entity.Item;
import com.ecommerce.ims.item.exception.ResourceNotFoundException;
import com.ecommerce.ims.item.repository.ItemRepository;

/**
 * Concrete business implementation class processing transformations and transactions 
 * between the API and database tiers.
 */
@Service
public class ItemServiceImpl implements ItemService {

    @Autowired
    private ItemRepository itemRepository;

    @Override
    public List<ItemResponseDto> getAllItems() {
        return itemRepository.findAll().stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public ItemResponseDto getItemById(Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Target catalog entry matching ID " + id + " does not exist."));
        return mapToResponseDto(item);
    }

    @Override
    public ItemResponseDto createItem(ItemRequestDto requestDto) {
        Item item = new Item();
        item.setName(requestDto.getName());
        item.setDescription(requestDto.getDescription());
        item.setCategory(requestDto.getCategory());

        Item savedItem = itemRepository.save(item);
        return mapToResponseDto(savedItem);
    }

    @Override
    public ItemResponseDto updateItem(Long id, ItemRequestDto requestDto) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Target update entry matching ID " + id + " does not exist."));

        item.setName(requestDto.getName());
        item.setDescription(requestDto.getDescription());
        item.setCategory(requestDto.getCategory());

        Item updatedItem = itemRepository.save(item);
        return mapToResponseDto(updatedItem);
    }

    @Override
    public void deleteItem(Long id) {
        if (!itemRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cannot purge item entry; ID " + id + " is invalid.");
        }
        itemRepository.deleteById(id);
    }

    /**
     * Internal manual mapping translation utility changing internal database models 
     * into public sanitized responses.
     */
    private ItemResponseDto mapToResponseDto(Item item) {
        ItemResponseDto response = new ItemResponseDto();
        response.setId(item.getId());
        response.setName(item.getName());
        response.setDescription(item.getDescription());
        response.setCategory(item.getCategory());
        response.setCreatedAt(item.getCreatedAt());
        return response;
    }
}