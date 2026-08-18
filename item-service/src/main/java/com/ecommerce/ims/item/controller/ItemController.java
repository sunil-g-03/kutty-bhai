package com.ecommerce.ims.item.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.ims.item.dto.ItemRequestDto;
import com.ecommerce.ims.item.dto.ItemResponseDto;
import com.ecommerce.ims.item.service.ItemService;

import jakarta.validation.Valid;

/**
 * Public facing API Controller mapping incoming HTTP routing verbs straight into the application domain.
 */
@RestController
@RequestMapping("/api/items")
public class ItemController {

    @Autowired
    private ItemService itemService;

    /**
     * Public gateway route returning complete lists of indexed commodities.
     *
     * @return Status 200 OK along with catalog collections array
     */
    @GetMapping
    public ResponseEntity<List<ItemResponseDto>> fetchAllCatalogItems() {
        return new ResponseEntity<>(itemService.getAllItems(), HttpStatus.OK);
    }

    /**
     * Fetches details of a specific individual item using its target ID value.
     *
     * @param id key identifier passed via the path URL
     * @return Status 200 OK along with requested entity values
     */
    @GetMapping("/{id}")
    public ResponseEntity<ItemResponseDto> fetchCatalogItemById(@PathVariable Long id) {
        return new ResponseEntity<>(itemService.getItemById(id), HttpStatus.OK);
    }

    /**
     * Inserts new structured commodities inside catalog index logs.
     *
     * @param requestDto input payload data validated through filter intercepts
     * @return Status 201 Created containing the fully indexed item state
     */
    @PostMapping
    public ResponseEntity<ItemResponseDto> createNewCatalogItem(@Valid @RequestBody ItemRequestDto requestDto) {
        return new ResponseEntity<>(itemService.createItem(requestDto), HttpStatus.CREATED);
    }

    /**
     * Modifies current catalog attributes mapping targeted identifiers.
     *
     * @param id target resource parameter mapped inside path variables
     * @param requestDto configuration updates structure details
     * @return Status 200 OK carrying the fully modified resource structure
     */
    @PutMapping("/{id}")
    public ResponseEntity<ItemResponseDto> modifyExistingCatalogItem(@PathVariable Long id, @Valid @RequestBody ItemRequestDto requestDto) {
        return new ResponseEntity<>(itemService.updateItem(id, requestDto), HttpStatus.OK);
    }

    /**
     * Removes transactional entities from the system registry catalog.
     *
     * @param id path identification target mapping criteria values
     * @return Status 204 No Content indicating success state completion
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> purgeCatalogItemFromRegistry(@PathVariable Long id) {
        itemService.deleteItem(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}