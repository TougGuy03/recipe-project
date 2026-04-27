package com.example.recipeservice.controller;

import com.example.recipeservice.dto.DishResponse;
import com.example.recipeservice.dto.DishUpsertRequest;
import com.example.recipeservice.enums.DishCategory;
import com.example.recipeservice.exception.BadRequestException;
import com.example.recipeservice.service.DishService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;

@RestController
@RequestMapping("/api/dishes")
@CrossOrigin(origins = {
        "http://localhost:5173",
        "http://127.0.0.1:5173",
        "http://localhost:4173",
        "http://127.0.0.1:4173"
})
public class DishController {
    private final DishService dishService;

    public DishController(DishService dishService) {
        this.dishService = dishService;
    }

    @PostMapping
    public ResponseEntity<DishResponse> create(@Valid @RequestBody DishUpsertRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(dishService.create(req));
    }

    @GetMapping
    public List<DishResponse> list(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean vegan,
            @RequestParam(required = false, name = "noGluten") Boolean noGluten,
            @RequestParam(required = false, name = "noSugar") Boolean noSugar,
            @RequestParam(required = false, name = "search") String search
    ) {
        DishCategory dishCategory = null;
        if (category != null) {
            try {
                dishCategory = DishCategory.fromJson(category);
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Unknown dish category: " + category);
            }
        }

        return dishService.list(dishCategory, vegan, noGluten, noSugar, search);
    }

    @GetMapping("/{id}")
    public DishResponse get(@PathVariable long id) {
        return dishService.get(id);
    }

    @PutMapping("/{id}")
    public DishResponse update(@PathVariable long id, @Valid @RequestBody DishUpsertRequest req) {
        return dishService.update(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        dishService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

