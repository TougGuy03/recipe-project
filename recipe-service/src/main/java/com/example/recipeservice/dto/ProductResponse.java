package com.example.recipeservice.dto;

import com.example.recipeservice.enums.CookingNeed;
import com.example.recipeservice.enums.ProductCategory;

import java.time.Instant;
import java.util.List;

public record ProductResponse(
        Long id,
        String name,
        List<String> photos,
        Double caloriesPer100g,
        Double proteinsPer100g,
        Double fatsPer100g,
        Double carbsPer100g,
        String compositionText,
        ProductCategory category,
        CookingNeed cookingNeed,
        boolean vegan,
        boolean noGluten,
        boolean noSugar,
        Instant createdAt,
        Instant updatedAt
) {
}

