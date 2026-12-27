package com.stay.tajirai.controller;

import com.stay.tajirai.dto.ProductRequest;
import com.stay.tajirai.service.ProductExtractionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/extract")
public class ProductExtractionController {
    private final ProductExtractionService service;

    public ProductExtractionController (ProductExtractionService service){
        this.service=service;
    }

    @GetMapping
    public ProductRequest extract(@RequestParam String message){
        return service.extract(message);
    }

}
