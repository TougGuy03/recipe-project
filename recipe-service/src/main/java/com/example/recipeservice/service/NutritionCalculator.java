package com.example.recipeservice.service;

import com.example.recipeservice.domain.DishIngredient;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NutritionCalculator {

    public record Nutrition(double calories, double proteins, double fats, double carbs) {
    }

    public Nutrition calculate(List<DishIngredient> ingredients, Double portionSize) {
        double calories = 0;
        double proteins = 0;
        double fats = 0;
        double carbs = 0;
        double totalQuantity = 0;

        for (DishIngredient di : ingredients) {
            var p = di.getProduct();
            Double q = di.getQuantityGrams();
            if (q == null || q <= 0) {
                continue;
            }
            totalQuantity += q;
            calories += p.getCaloriesPer100g() * q / 100.0;
            proteins += p.getProteinsPer100g() * q / 100.0;
            fats += p.getFatsPer100g() * q / 100.0;
            carbs += p.getCarbsPer100g() * q / 100.0;
        }

        if (totalQuantity <= 0 || portionSize == null || portionSize <= 0) {
            return new Nutrition(0, 0, 0, 0);
        }

        double scale = portionSize / totalQuantity;
        return new Nutrition(calories * scale, proteins * scale, fats * scale, carbs * scale);
    }
}
