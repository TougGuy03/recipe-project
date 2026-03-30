package com.example.recipeservice.dto;

import com.example.recipeservice.enums.CookingNeed;
import com.example.recipeservice.enums.ProductCategory;
import jakarta.validation.constraints.*;

import java.util.List;

public record ProductUpsertRequest(
        @NotBlank
        @Size(min = 2, max = 255)
        String name,

        @Size(max = 5)
        List<String> photos,

        @NotNull
        @DecimalMin("0")
        Double caloriesPer100g,

        @NotNull
        @DecimalMin("0")
        @DecimalMax("100")
        Double proteinsPer100g,

        @NotNull
        @DecimalMin("0")
        @DecimalMax("100")
        Double fatsPer100g,

        @NotNull
        @DecimalMin("0")
        @DecimalMax("100")
        Double carbsPer100g,

        @Size(max = 4000)
        String compositionText,

        @NotNull
        ProductCategory category,

        @NotNull
        CookingNeed cookingNeed,

        Boolean vegan,
        Boolean noGluten,
        Boolean noSugar
) {
}

