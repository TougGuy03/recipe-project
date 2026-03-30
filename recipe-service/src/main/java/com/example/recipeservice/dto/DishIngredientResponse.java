package com.example.recipeservice.dto;

public record DishIngredientResponse(
        Long productId,
        String productName,
        Double quantityGrams
) {
}

