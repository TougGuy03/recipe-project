package com.example.recipeservice.dto;

import com.example.recipeservice.enums.DishCategory;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record DishUpsertRequest(
        @NotBlank
        @Size(min = 2, max = 255)
        String name,

        @Size(max = 5)
        List<String> photos,

        // These values are "drafts" computed on server. User may override by providing them.
        @DecimalMin("0")
        Double caloriesPerPortion,

        @DecimalMin("0")
        Double proteinsPerPortion,

        @DecimalMin("0")
        Double fatsPerPortion,

        @DecimalMin("0")
        Double carbsPerPortion,

        @NotNull
        @Positive
        Double portionSize,

        DishCategory category,

        Boolean vegan,
        Boolean noGluten,
        Boolean noSugar,

        @NotNull
        @Size(min = 1)
        @Valid
        List<DishIngredientRequest> ingredients
) {
}

