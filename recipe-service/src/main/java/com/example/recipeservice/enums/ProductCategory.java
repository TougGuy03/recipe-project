package com.example.recipeservice.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ProductCategory {
    FROZEN("Замороженный"),
    MEAT("Мясной"),
    VEGETABLES("Овощи"),
    GREENS("Зелень"),
    SPICES("Специи"),
    GRAINS("Крупы"),
    CANNED("Консервы"),
    LIQUID("Жидкость"),
    SWEETS("Сладости");

    private final String label;

    ProductCategory(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static ProductCategory fromJson(String value) {
        if (value == null) {
            throw new IllegalArgumentException("ProductCategory value is null");
        }

        for (ProductCategory c : values()) {
            if (c.label.equalsIgnoreCase(value) || c.name().equalsIgnoreCase(value)) {
                return c;
            }
        }

        throw new IllegalArgumentException("Unknown ProductCategory: " + value);
    }
}

