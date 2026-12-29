package com.stay.tajirai.service;

import com.stay.tajirai.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductQueryService {

    private final ProductRepository productRepository;

    public String getPrice(String productName) {

        if (productName == null || productName.isBlank()) {
            return "تقصد يا منتج؟";
        }

        return productRepository
                .findFirstByNameIgnoreCase(productName.trim())
                .map(product ->
                        "سعر المنتج %s دينار عراقي."
                                .formatted(product.getPrice()))
                .orElse("ما لگيت المنتج المطلوب.");
    }

    public String getAvailability(String productName) {

        if (productName == null || productName.isBlank()) {
            return "تقصد يا منتج؟";
        }

        return productRepository
                .findFirstByNameIgnoreCase(productName.trim())
                .map(product -> product.getStock() > 0
                        ? "إي، المنتج متوفر."
                        : "حالياً المنتج مو متوفر.")
                .orElse("ما لگيت المنتج المطلوب.");
    }

}
