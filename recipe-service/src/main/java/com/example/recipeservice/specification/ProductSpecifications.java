package com.example.recipeservice.specification;

import com.example.recipeservice.domain.Product;
import com.example.recipeservice.enums.CookingNeed;
import com.example.recipeservice.enums.ProductCategory;
import org.springframework.data.jpa.domain.Specification;

public class ProductSpecifications {
    private ProductSpecifications() {
    }

    public static Specification<Product> byFilters(
            ProductCategory category,
            CookingNeed cookingNeed,
            Boolean vegan,
            Boolean noGluten,
            Boolean noSugar,
            String nameSearch
    ) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();

            if (category != null) {
                predicates = cb.and(predicates, cb.equal(root.get("category"), category));
            }
            if (cookingNeed != null) {
                predicates = cb.and(predicates, cb.equal(root.get("cookingNeed"), cookingNeed));
            }
            if (vegan != null) {
                predicates = cb.and(predicates, cb.equal(root.get("vegan"), vegan));
            }
            if (noGluten != null) {
                predicates = cb.and(predicates, cb.equal(root.get("noGluten"), noGluten));
            }
            if (noSugar != null) {
                predicates = cb.and(predicates, cb.equal(root.get("noSugar"), noSugar));
            }
            if (nameSearch != null && !nameSearch.isBlank()) {
                var like = "%" + nameSearch.trim().toLowerCase() + "%";
                predicates = cb.and(predicates, cb.like(cb.lower(root.get("name")), like));
            }

            return predicates;
        };
    }
}

