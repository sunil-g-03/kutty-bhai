package com.ecommerce.ims.item.service;

import com.ecommerce.ims.item.dto.ItemRequestDto;
import com.ecommerce.ims.item.dto.ItemResponseDto;
import java.util.List;


// Domain Service interface outlining core logic operations regarding the item catalog.
 
public interface ItemService {
	
//      Extracts all items currently cataloged inside the database.
//      @return list of processed item response entities
    List<ItemResponseDto> getAllItems();

//     Extracts a target item payload via its primary database identification key.
//     @param id primary unique identification key of the catalog item
//     @return matching data object values
    
    ItemResponseDto getItemById(Long id);

    /**
     * Safely executes processing and insertion parameters for a new item record.
     *
     * @param requestDto validated client data requirements
     * @return populated target outcome information frame
     */
    ItemResponseDto createItem(ItemRequestDto requestDto);

    /**
     * Executes localized modifications on a specific item entry.
     *
     * @param id database mapping key target
     * @param requestDto revised state details mapping rules
     * @return freshly serialized response values mapping outcome state
     */
    ItemResponseDto updateItem(Long id, ItemRequestDto requestDto);

    /**
     * Removes an item record permanently out of system catalog repositories.
     *
     * @param id targeted deletion identification key
     */
    void deleteItem(Long id);
}