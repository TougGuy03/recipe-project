package com.example.recipeservice.dto;

import com.example.recipeservice.enums.DishCategory;

import java.time.Instant;
import java.util.List;

public record DishResponse(
        Long id,
        String name,
        List<String> photos,
        Double caloriesPerPortion,
        Double proteinsPerPortion,
        Double fatsPerPortion,
        Double carbsPerPortion,
        Double portionSize,
        DishCategory category,
        boolean vegan,
        boolean noGluten,
        boolean noSugar,
        Instant createdAt,
        Instant updatedAt,
        List<DishIngredientResponse> ingredients
) {
}

