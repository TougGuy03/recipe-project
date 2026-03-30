package com.example.recipeservice.repository;

import com.example.recipeservice.domain.Dish;
import com.example.recipeservice.domain.DishIngredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DishIngredientRepository extends JpaRepository<DishIngredient, Long> {
    long countByProduct_Id(Long productId);

    @Query("select distinct di.dish from DishIngredient di where di.product.id = :productId")
    List<Dish> findDistinctDishesByProductId(@Param("productId") Long productId);
}

