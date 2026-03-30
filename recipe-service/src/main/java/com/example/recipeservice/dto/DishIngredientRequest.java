package com.example.recipeservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DishIngredientRequest(
        @NotNull
        Long productId,

        @NotNull
        @Positive
        Double quantityGrams
) {
}

