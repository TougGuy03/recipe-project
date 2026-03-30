package com.example.recipeservice.service;

import com.example.recipeservice.domain.Dish;
import com.example.recipeservice.domain.Product;
import com.example.recipeservice.dto.ProductResponse;
import com.example.recipeservice.dto.ProductUpsertRequest;
import com.example.recipeservice.enums.CookingNeed;
import com.example.recipeservice.enums.ProductCategory;
import com.example.recipeservice.exception.BadRequestException;
import com.example.recipeservice.exception.NotFoundException;
import com.example.recipeservice.exception.ProductInUseException;
import com.example.recipeservice.repository.DishIngredientRepository;
import com.example.recipeservice.repository.ProductRepository;
import com.example.recipeservice.specification.ProductSpecifications;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final DishIngredientRepository dishIngredientRepository;

    public ProductService(ProductRepository productRepository, DishIngredientRepository dishIngredientRepository) {
        this.productRepository = productRepository;
        this.dishIngredientRepository = dishIngredientRepository;
    }

    @Transactional
    public ProductResponse create(ProductUpsertRequest req) {
        if (req.photos() != null && req.photos().size() > 5) {
            throw new BadRequestException("photos max size is 5");
        }

        var p = new Product();
        applyUpsert(p, req);
        productRepository.save(p);
        return toResponse(p);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> list(
            ProductCategory category,
            CookingNeed cookingNeed,
            Boolean vegan,
            Boolean noGluten,
            Boolean noSugar,
            String nameSearch,
            Sort sort
    ) {
        Specification<Product> spec = ProductSpecifications.byFilters(category, cookingNeed, vegan, noGluten, noSugar, nameSearch);
        return productRepository.findAll(spec, sort)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse get(long id) {
        var p = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found: id=" + id));
        return toResponse(p);
    }

    @Transactional
    public ProductResponse update(long id, ProductUpsertRequest req) {
        var p = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found: id=" + id));
        if (req.photos() != null && req.photos().size() > 5) {
            throw new BadRequestException("photos max size is 5");
        }

        applyUpsert(p, req);
        productRepository.save(p);
        return toResponse(p);
    }

    @Transactional
    public void delete(long id) {
        var p = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found: id=" + id));

        List<Dish> usedInDishes = dishIngredientRepository.findDistinctDishesByProductId(id);
        if (!usedInDishes.isEmpty()) {
            var names = usedInDishes.stream().map(Dish::getName).toList();
            throw new ProductInUseException("Can't delete product: it is used in one or more dishes", names);
        }

        productRepository.delete(p);
    }

    private void applyUpsert(Product p, ProductUpsertRequest req) {
        validateBju(req.proteinsPer100g(), req.fatsPer100g(), req.carbsPer100g(), "product");

        p.setName(req.name());
        p.setPhotos(req.photos());
        p.setCaloriesPer100g(req.caloriesPer100g());
        p.setProteinsPer100g(req.proteinsPer100g());
        p.setFatsPer100g(req.fatsPer100g());
        p.setCarbsPer100g(req.carbsPer100g());
        p.setCompositionText(req.compositionText());
        p.setCategory(req.category());
        p.setCookingNeed(req.cookingNeed());

        p.setVegan(Boolean.TRUE.equals(req.vegan()));
        p.setNoGluten(Boolean.TRUE.equals(req.noGluten()));
        p.setNoSugar(Boolean.TRUE.equals(req.noSugar()));
    }

    private void validateBju(Double proteins, Double fats, Double carbs, String entityName) {
        if (proteins == null || fats == null || carbs == null) {
            throw new BadRequestException("Proteins, fats and carbs are required for " + entityName);
        }
        if (proteins + fats + carbs > 100.0) {
            throw new BadRequestException("Sum of proteins, fats and carbs must be <= 100");
        }
    }

    private ProductResponse toResponse(Product p) {
        // Force initialization of lazy element collections before leaving transaction.
        var photos = new java.util.ArrayList<>(p.getPhotos());
        return new ProductResponse(
                p.getId(),
                p.getName(),
                photos,
                p.getCaloriesPer100g(),
                p.getProteinsPer100g(),
                p.getFatsPer100g(),
                p.getCarbsPer100g(),
                p.getCompositionText(),
                p.getCategory(),
                p.getCookingNeed(),
                p.isVegan(),
                p.isNoGluten(),
                p.isNoSugar(),
                p.getCreatedAt(),
                p.getUpdatedAt()
        );
    }
}

