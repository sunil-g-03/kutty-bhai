package com.ecommerce.ims.select.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.ims.select.dto.SelectionRequestDto;
import com.ecommerce.ims.select.dto.SelectionResponseDto;
import com.ecommerce.ims.select.service.SelectionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/select")
public class SelectionController {

    @Autowired
    private SelectionService selectionService;

    @PostMapping
    public ResponseEntity<SelectionResponseDto> selectItem(@Valid @RequestBody SelectionRequestDto requestDto) {
        // The service now returns the fully mapped DTO directly!
        SelectionResponseDto response = selectionService.processSelection(requestDto);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}