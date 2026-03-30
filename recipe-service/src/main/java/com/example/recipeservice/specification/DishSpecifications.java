package com.example.recipeservice.specification;

import com.example.recipeservice.domain.Dish;
import com.example.recipeservice.enums.DishCategory;
import org.springframework.data.jpa.domain.Specification;

public class DishSpecifications {
    private DishSpecifications() {
    }

    public static Specification<Dish> byFilters(
            DishCategory category,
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

