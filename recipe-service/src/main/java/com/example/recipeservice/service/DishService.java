package com.example.recipeservice.service;

import com.example.recipeservice.domain.Dish;
import com.example.recipeservice.domain.DishIngredient;
import com.example.recipeservice.domain.Product;
import com.example.recipeservice.dto.DishIngredientRequest;
import com.example.recipeservice.dto.DishIngredientResponse;
import com.example.recipeservice.dto.DishResponse;
import com.example.recipeservice.dto.DishUpsertRequest;
import com.example.recipeservice.enums.DishCategory;
import com.example.recipeservice.exception.BadRequestException;
import com.example.recipeservice.exception.NotFoundException;
import com.example.recipeservice.repository.DishRepository;
import com.example.recipeservice.repository.ProductRepository;
import com.example.recipeservice.specification.DishSpecifications;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class DishService {
    private final DishRepository dishRepository;
    private final ProductRepository productRepository;
    private final NutritionCalculator nutritionCalculator;

    public DishService(
            DishRepository dishRepository,
            ProductRepository productRepository,
            NutritionCalculator nutritionCalculator
    ) {
        this.dishRepository = dishRepository;
        this.productRepository = productRepository;
        this.nutritionCalculator = nutritionCalculator;
    }

    @Transactional
    public DishResponse create(DishUpsertRequest req) {
        var processed = DishMacroUtil.applyFirstMacro(req.name());
        var finalName = processed.cleanedName();
        DishCategory finalCategory = req.category() != null ? req.category() : processed.derivedCategory();
        if (finalCategory == null) {
            throw new BadRequestException("Dish category is required (either in request.category or via macro in name)");
        }

        var dish = new Dish();
        dish.setName(finalName);
        dish.setPhotos(req.photos());
        dish.setPortionSize(req.portionSize());
        dish.setCategory(finalCategory);

        buildAndAttachIngredients(dish, req.ingredients());
        NutritionCalculator.Nutrition computed = nutritionCalculator.calculate(dish.getIngredients(), dish.getPortionSize());
        dish.setCaloriesPerPortion(req.caloriesPerPortion() != null ? req.caloriesPerPortion() : computed.calories());
        dish.setProteinsPerPortion(req.proteinsPerPortion() != null ? req.proteinsPerPortion() : computed.proteins());
        dish.setFatsPerPortion(req.fatsPerPortion() != null ? req.fatsPerPortion() : computed.fats());
        dish.setCarbsPerPortion(req.carbsPerPortion() != null ? req.carbsPerPortion() : computed.carbs());
        validateBju(dish.getProteinsPerPortion(), dish.getFatsPerPortion(), dish.getCarbsPerPortion(), dish.getPortionSize(), "dish");

        applyFlagsForComposition(dish, req.vegan(), req.noGluten(), req.noSugar());
        dishRepository.save(dish);
        return toResponse(dish);
    }

    @Transactional(readOnly = true)
    public List<DishResponse> list(
            DishCategory category,
            Boolean vegan,
            Boolean noGluten,
            Boolean noSugar,
            String nameSearch
    ) {
        Specification<Dish> spec = DishSpecifications.byFilters(category, vegan, noGluten, noSugar, nameSearch);
        return dishRepository.findAll(spec)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DishResponse get(long id) {
        var dish = dishRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Dish not found: id=" + id));
        return toResponse(dish);
    }

    @Transactional
    public DishResponse update(long id, DishUpsertRequest req) {
        var dish = dishRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Dish not found: id=" + id));

        var processed = DishMacroUtil.applyFirstMacro(req.name());
        var finalName = processed.cleanedName();
        DishCategory finalCategory = req.category() != null ? req.category() : processed.derivedCategory();
        if (finalCategory == null) {
            throw new BadRequestException("Dish category is required (either in request.category or via macro in name)");
        }

        dish.setName(finalName);
        dish.setPhotos(req.photos());
        dish.setPortionSize(req.portionSize());
        dish.setCategory(finalCategory);

        buildAndAttachIngredients(dish, req.ingredients());
        NutritionCalculator.Nutrition computed = nutritionCalculator.calculate(dish.getIngredients(), dish.getPortionSize());
        dish.setCaloriesPerPortion(req.caloriesPerPortion() != null ? req.caloriesPerPortion() : computed.calories());
        dish.setProteinsPerPortion(req.proteinsPerPortion() != null ? req.proteinsPerPortion() : computed.proteins());
        dish.setFatsPerPortion(req.fatsPerPortion() != null ? req.fatsPerPortion() : computed.fats());
        dish.setCarbsPerPortion(req.carbsPerPortion() != null ? req.carbsPerPortion() : computed.carbs());
        validateBju(dish.getProteinsPerPortion(), dish.getFatsPerPortion(), dish.getCarbsPerPortion(), dish.getPortionSize(), "dish");

        applyFlagsForComposition(dish, req.vegan(), req.noGluten(), req.noSugar());
        dishRepository.save(dish);
        return toResponse(dish);
    }

    @Transactional
    public void delete(long id) {
        var dish = dishRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Dish not found: id=" + id));
        dishRepository.delete(dish);
    }

    private List<Product> buildAndAttachIngredients(Dish dish, List<DishIngredientRequest> ingredientRequests) {
        if (ingredientRequests == null || ingredientRequests.isEmpty()) {
            throw new BadRequestException("Dish ingredients must not be empty");
        }

        var ids = ingredientRequests.stream().map(DishIngredientRequest::productId).toList();
        if (new HashSet<>(ids).size() != ids.size()) {
            throw new BadRequestException("Dish ingredients contains duplicate productId");
        }

        var products = productRepository.findAllById(ids);
        if (products.size() != ids.size()) {
            var existing = products.stream().map(Product::getId).collect(HashSet::new, Set::add, Set::addAll);
            var missing = new HashSet<>(ids);
            missing.removeAll(existing);
            throw new BadRequestException("Some products not found for ids: " + missing);
        }

        Map<Long, Product> byId = new HashMap<>();
        for (Product p : products) {
            byId.put(p.getId(), p);
        }

        // Replace composition completely.
        dish.getIngredients().clear();
        // Force DELETE of old rows before INSERT of new rows to avoid
        // unique constraint conflicts on (dish_id, product_id) during update.
        dishRepository.flush();
        for (DishIngredientRequest ir : ingredientRequests) {
            var product = byId.get(ir.productId());
            if (product == null) {
                // Shouldn't happen because we verified product ids above.
                throw new BadRequestException("Product not found: id=" + ir.productId());
            }
            var ingredient = new DishIngredient();
            ingredient.setDish(dish);
            ingredient.setProduct(product);
            ingredient.setQuantityGrams(ir.quantityGrams());
            dish.getIngredients().add(ingredient);
        }

        return products;
    }

    private void applyFlagsForComposition(Dish dish, Boolean veganRequest, Boolean noGlutenRequest, Boolean noSugarRequest) {
        // Allowed flags: only if all products in the composition have the respective product flag.
        if (dish.getIngredients().isEmpty()) {
            // DTO validation ensures non-empty, but keep it safe.
            dish.setVegan(false);
            dish.setNoGluten(false);
            dish.setNoSugar(false);
            return;
        }

        boolean allowedVegan = true;
        boolean allowedNoGluten = true;
        boolean allowedNoSugar = true;

        for (DishIngredient di : dish.getIngredients()) {
            var p = di.getProduct();
            allowedVegan = allowedVegan && p.isVegan();
            allowedNoGluten = allowedNoGluten && p.isNoGluten();
            allowedNoSugar = allowedNoSugar && p.isNoSugar();
        }

        boolean desiredVegan = veganRequest != null ? veganRequest : dish.isVegan();
        boolean desiredNoGluten = noGlutenRequest != null ? noGlutenRequest : dish.isNoGluten();
        boolean desiredNoSugar = noSugarRequest != null ? noSugarRequest : dish.isNoSugar();

        dish.setVegan(desiredVegan && allowedVegan);
        dish.setNoGluten(desiredNoGluten && allowedNoGluten);
        dish.setNoSugar(desiredNoSugar && allowedNoSugar);
    }

    private void validateBju(Double proteins, Double fats, Double carbs, Double portionSize, String entityName) {
        if (proteins == null || fats == null || carbs == null) {
            throw new BadRequestException("Proteins, fats and carbs are required for " + entityName);
        }
        if (portionSize == null || portionSize <= 0) {
            throw new BadRequestException("Portion size must be > 0 for " + entityName);
        }
        if (proteins > portionSize || fats > portionSize || carbs > portionSize) {
            throw new BadRequestException("Proteins, fats and carbs must each be <= portion size");
        }
        if (proteins + fats + carbs > portionSize) {
            throw new BadRequestException("Sum of proteins, fats and carbs must be <= portion size");
        }
    }

    private DishResponse toResponse(Dish dish) {
        // Force initialization of lazy element collections before leaving transaction.
        var photos = new ArrayList<>(dish.getPhotos());
        var ingredients = dish.getIngredients().stream()
                .map(di -> new DishIngredientResponse(
                        di.getProduct().getId(),
                        di.getProduct().getName(),
                        di.getQuantityGrams()
                ))
                .toList();

        return new DishResponse(
                dish.getId(),
                dish.getName(),
                photos,
                dish.getCaloriesPerPortion(),
                dish.getProteinsPerPortion(),
                dish.getFatsPerPortion(),
                dish.getCarbsPerPortion(),
                dish.getPortionSize(),
                dish.getCategory(),
                dish.isVegan(),
                dish.isNoGluten(),
                dish.isNoSugar(),
                dish.getCreatedAt(),
                dish.getUpdatedAt(),
                ingredients
        );
    }
}



