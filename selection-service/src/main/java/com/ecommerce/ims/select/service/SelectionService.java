package com.ecommerce.ims.select.service;

import com.ecommerce.ims.select.dto.SelectionRequestDto;
import com.ecommerce.ims.select.dto.SelectionResponseDto;

public interface SelectionService {
    SelectionResponseDto processSelection(SelectionRequestDto requestDto);
}