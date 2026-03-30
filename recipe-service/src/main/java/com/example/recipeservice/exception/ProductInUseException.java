package com.example.recipeservice.exception;

import java.util.List;

public class ProductInUseException extends RuntimeException {
    private final List<String> usedInDishNames;

    public ProductInUseException(String message, List<String> usedInDishNames) {
        super(message);
        this.usedInDishNames = usedInDishNames;
    }

    public List<String> getUsedInDishNames() {
        return usedInDishNames;
    }
}

