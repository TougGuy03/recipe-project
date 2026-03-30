package com.example.recipeservice.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum CookingNeed {
    READY("Готовый к употреблению"),
    SEMI_READY("Полуфабрикат"),
    REQUIRES("Требует приготовления");

    private final String label;

    CookingNeed(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static CookingNeed fromJson(String value) {
        if (value == null) {
            throw new IllegalArgumentException("CookingNeed value is null");
        }
        for (CookingNeed n : values()) {
            if (n.label.equalsIgnoreCase(value) || n.name().equalsIgnoreCase(value)) {
                return n;
            }
        }
        throw new IllegalArgumentException("Unknown CookingNeed: " + value);
    }
}

