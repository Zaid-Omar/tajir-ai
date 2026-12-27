package com.stay.tajirai.dto;

public record ProductPriceResponse(
        boolean found,
        String productName,
        Integer price,
        String currency
) {
}