package com.stay.tajirai.dto;

public record ProductRequest(
        String product,
        String color,
        String size,
        Integer quantity
){}
