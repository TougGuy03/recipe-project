package com.example.recipeservice.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum DishCategory {
    DESSERT("Десерт"),
    FIRST("Первое"),
    SECOND("Второе"),
    DRINK("Напиток"),
    SALAD("Салат"),
    SOUP("Суп"),
    SNACK("Перекус");

    private final String label;

    DishCategory(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static DishCategory fromJson(String value) {
        if (value == null) {
            throw new IllegalArgumentException("DishCategory value is null");
        }
        for (DishCategory c : values()) {
            if (c.label.equalsIgnoreCase(value) || c.name().equalsIgnoreCase(value)) {
                return c;
            }
        }
        throw new IllegalArgumentException("Unknown DishCategory: " + value);
    }
}

