package com.example.recipeservice.controller;

import com.example.recipeservice.dto.ProductResponse;
import com.example.recipeservice.dto.ProductUpsertRequest;
import com.example.recipeservice.enums.CookingNeed;
import com.example.recipeservice.enums.ProductCategory;
import com.example.recipeservice.exception.BadRequestException;
import com.example.recipeservice.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = {
        "http://localhost:5173",
        "http://127.0.0.1:5173",
        "http://localhost:4173",
        "http://127.0.0.1:4173"
})
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductUpsertRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.create(req));
    }

    @GetMapping
    public List<ProductResponse> list(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String cookingNeed,
            @RequestParam(required = false) Boolean vegan,
            @RequestParam(required = false, name = "noGluten") Boolean noGluten,
            @RequestParam(required = false, name = "noSugar") Boolean noSugar,
            @RequestParam(required = false, name = "search") String search,
            @RequestParam(required = false, name = "sortBy", defaultValue = "name") String sortBy,
            @RequestParam(required = false, name = "sortDir", defaultValue = "asc") String sortDir
    ) {
        ProductCategory productCategory = null;
        CookingNeed need = null;

        if (category != null) {
            try {
                productCategory = ProductCategory.fromJson(category);
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Unknown product category: " + category);
            }
        }
        if (cookingNeed != null) {
            try {
                need = CookingNeed.fromJson(cookingNeed);
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Unknown cookingNeed: " + cookingNeed);
            }
        }

        Sort sort = resolveSort(sortBy, sortDir);
        return productService.list(productCategory, need, vegan, noGluten, noSugar, search, sort);
    }

    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable long id) {
        return productService.get(id);
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable long id, @Valid @RequestBody ProductUpsertRequest req) {
        return productService.update(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Sort resolveSort(String sortBy, String sortDir) {
        Sort.Direction dir;
        try {
            dir = Sort.Direction.fromString(sortDir);
        } catch (IllegalArgumentException e) {
            dir = Sort.Direction.ASC;
        }

        return switch (sortBy) {
            case "name" -> Sort.by(dir, "name");
            case "calories" -> Sort.by(dir, "caloriesPer100g");
            case "proteins" -> Sort.by(dir, "proteinsPer100g");
            case "fats" -> Sort.by(dir, "fatsPer100g");
            case "carbs" -> Sort.by(dir, "carbsPer100g");
            default -> Sort.by(Sort.Direction.ASC, "name");
        };
    }
}

