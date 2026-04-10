package com.example.recipeservice.service;

import com.example.recipeservice.domain.DishIngredient;
import com.example.recipeservice.domain.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.data.Offset.offset;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Модульные тесты для {@link NutritionCalculator}.
 *
 * <p>Структура тестов:
 *
 * <p>- Разбиение на классы эквивалентности:
 * корректные ингредиенты, игнорируемые ингредиенты
 * (количество <= 0 или null), размер порции <= 0 или null.
 *
 * <p>- Анализ граничных значений:
 * значения количества ингредиента и размера порции,
 * близкие к нулю.
 */
@DisplayName("NutritionCalculator")
class NutritionCalculatorTest {

    private NutritionCalculator calculator;
    private Product tomato;
    private Product tofu;

    @BeforeEach
    void setUp() {
        calculator = new NutritionCalculator();
        tomato = product(100.0, 2.0, 3.0, 4.0);
        tofu = product(200.0, 10.0, 5.0, 1.0);
    }

    @Nested
    @DisplayName("Эквивалентное разбиение")
    class EquivalencePartitioning {

        @Test
        @DisplayName("Валидные данные один продукт")
        void ep1_shouldCalculateForValidComposition() {
            List<DishIngredient> ingredients = List.of(ingredient(tomato, 100.0));

            NutritionCalculator.Nutrition result = calculator.calculate(ingredients, 100.0);

            assertThat(result.calories()).isCloseTo(100.0, offset(1e-7));
            assertThat(result.proteins()).isCloseTo(2.0, offset(1e-7));
            assertThat(result.fats()).isCloseTo(3.0, offset(1e-7));
            assertThat(result.carbs()).isCloseTo(4.0, offset(1e-7));
        }

        @Test
        @DisplayName("Валидные данные несколько продуктов")
        void ep2_shouldSumAcrossMultipleProducts() {
            List<DishIngredient> ingredients = List.of(
                    ingredient(tomato, 100.0),
                    ingredient(tofu, 100.0)
            );

            NutritionCalculator.Nutrition result = calculator.calculate(ingredients, 100.0);

            assertThat(result.calories()).isCloseTo(150.0, offset(1e-7));
            assertThat(result.proteins()).isCloseTo(6.0, offset(1e-7));
            assertThat(result.fats()).isCloseTo(4.0, offset(1e-7));
            assertThat(result.carbs()).isCloseTo(2.5, offset(1e-7));
        }

        @Test
        @DisplayName("Следует игнорировать ингредиенты с неположительным или нулевым количеством")
        void ep3_shouldIgnoreNonPositiveOrNullQuantities() {
            List<DishIngredient> ingredients = List.of(
                    ingredient(tomato, 100.0),
                    ingredient(tofu, null),
                    ingredient(tofu, 0.0),
                    ingredient(tofu, -1.0)
            );

            NutritionCalculator.Nutrition result = calculator.calculate(ingredients, 100.0);

            assertThat(result.calories()).isCloseTo(100.0, offset(1e-7));
            assertThat(result.proteins()).isCloseTo(2.0, offset(1e-7));
            assertThat(result.fats()).isCloseTo(3.0, offset(1e-7));
            assertThat(result.carbs()).isCloseTo(4.0, offset(1e-7));
        }

        @Test
        @DisplayName("Следует возвращать нули для пустого набора ингридиентов")
        void ep4_shouldReturnZerosForEmptyComposition() {
            NutritionCalculator.Nutrition result = calculator.calculate(List.of(), 100.0);

            assertThat(result.calories()).isZero();
            assertThat(result.proteins()).isZero();
            assertThat(result.fats()).isZero();
            assertThat(result.carbs()).isZero();
        }

        @Test
        @DisplayName("Следует корректно расчитывать дробные значения")
        void ep5_shouldCalculateFractionalValues() {
            Product p1 = product(51.7, 1.33, 2.71, 3.09);
            Product p2 = product(128.4, 7.05, 4.22, 9.81);
            List<DishIngredient> ingredients = List.of(
                    ingredient(p1, 33.3),
                    ingredient(p2, 66.7)
            );

            NutritionCalculator.Nutrition result = calculator.calculate(ingredients, 100.0);

            assertThat(result.calories()).isCloseTo(102.8589, offset(1e-7));
            assertThat(result.proteins()).isCloseTo(5.14524, offset(1e-7));
            assertThat(result.fats()).isCloseTo(3.71717, offset(1e-7));
            assertThat(result.carbs()).isCloseTo(7.57224, offset(1e-7));
        }

        @ParameterizedTest(name = "размер порции={0}")
        @NullSource
        @ValueSource(doubles = {-1.0, 0.0})
        @DisplayName("Следует возвращать нули, если размер порции равен нулю или неположителен")
        void ep6_shouldReturnZerosWhenPortionSizeIsInvalid(Double portionSize) {
            List<DishIngredient> ingredients = List.of(ingredient(tomato, 100.0));

            NutritionCalculator.Nutrition result = calculator.calculate(ingredients, portionSize);

            assertThat(result.calories()).isZero();
            assertThat(result.proteins()).isZero();
            assertThat(result.fats()).isZero();
            assertThat(result.carbs()).isZero();
        }
    }

    @Nested
    @DisplayName("Анализ граничных значений")
    class BoundaryValueAnalysis {

        @ParameterizedTest(name = "количество продукта={0} -> итоговая калорийность={1}")
        @CsvSource({
                "-0.0001,0.0",
                "0.0,0.0",
                "0.0001,100.0"
        })
        @DisplayName("Должен обрабатывать количество продукта, близкую к нулевому пределу.")
        void bva1_shouldHandleQuantityNearZero(double quantity, double expectedCalories) {
            List<DishIngredient> ingredients = List.of(ingredient(tomato, quantity));

            NutritionCalculator.Nutrition result = calculator.calculate(ingredients, 100.0);

            assertThat(result.calories()).isCloseTo(expectedCalories, offset(1e-7));
        }

        @ParameterizedTest(name = "калорийность продукта 100гр={0} -> итоговая калорийность={1}")
        @CsvSource({
                "-0.0001, 0.0",
                "0.0,0.0",
                "0.0001,0.0001"
        })
        @DisplayName("Должен учитывать ограничение по калориям на 100 г.")
        void bva2_shouldHandleCaloriesPer100gBoundary(double caloriesPer100g, double expectedCalories) {
            Product boundaryProduct = product(caloriesPer100g, 0.0, 0.0, 0.0);
            List<DishIngredient> ingredients = List.of(ingredient(boundaryProduct, 100.0));

            NutritionCalculator.Nutrition result = calculator.calculate(ingredients, 100.0);

            assertThat(result.calories()).isCloseTo(expectedCalories, offset(1e-7));
        }

        @ParameterizedTest(name = "количество макронутриентов на 100гр={0}")
        @ValueSource(doubles = {0.0, 33.3333})
        @DisplayName("Следует учитывать лимиты белков, жиров и углеводов.")
        void bva3_shouldHandleMacroBoundaries(double macroPer100g) {
            Product boundaryProduct = product(0.0, macroPer100g, macroPer100g, macroPer100g);
            List<DishIngredient> ingredients = List.of(ingredient(boundaryProduct, 100.0));

            NutritionCalculator.Nutrition result = calculator.calculate(ingredients, 100.0);

            assertThat(result.proteins()).isCloseTo(macroPer100g, offset(1e-7));
            assertThat(result.fats()).isCloseTo(macroPer100g, offset(1e-7));
            assertThat(result.carbs()).isCloseTo(macroPer100g, offset(1e-7));
        }

        @ParameterizedTest(name = "макронутриенты внутри диапазона={0}")
        @ValueSource(doubles = {0.0001, 16.5, 33.3332})
        @DisplayName("Следует корректно считать белки, жиры и углеводы для внутренних значений диапазона")
        void bva3_1_shouldHandleMacroInsideRange(double macroPer100g) {
            Product boundaryProduct = product(0.0, macroPer100g, macroPer100g, macroPer100g);
            List<DishIngredient> ingredients = List.of(ingredient(boundaryProduct, 100.0));

            NutritionCalculator.Nutrition result = calculator.calculate(ingredients, 100.0);

            assertThat(result.proteins()).isCloseTo(macroPer100g, offset(1e-7));
            assertThat(result.fats()).isCloseTo(macroPer100g, offset(1e-7));
            assertThat(result.carbs()).isCloseTo(macroPer100g, offset(1e-7));
        }

        @ParameterizedTest(name = "размер порции={0} -> итоговая калорийность={1}")
        @CsvSource({
                "-0.0001,0.0",
                "0.0,0.0",
                "0.0001,0.0001"
        })
        @DisplayName("Должен обрабатывать величину порции близкую к нулевому пределу")
        void bva4_shouldHandlePortionSizeNearZero(double portionSize, double expectedCalories) {
            List<DishIngredient> ingredients = List.of(ingredient(tomato, 100.0));

            NutritionCalculator.Nutrition result = calculator.calculate(ingredients, portionSize);

            assertThat(result.calories()).isCloseTo(expectedCalories, offset(1e-7));
        }

    }

    private static DishIngredient ingredient(Product product, Double quantity) {
        DishIngredient dishIngredient = mock(DishIngredient.class);
        when(dishIngredient.getProduct()).thenReturn(product);
        when(dishIngredient.getQuantityGrams()).thenReturn(quantity);
        return dishIngredient;
    }

    private static Product product(
            double caloriesPer100g,
            double proteinsPer100g,
            double fatsPer100g,
            double carbsPer100g
    ) {
        Product product = mock(Product.class);
        when(product.getCaloriesPer100g()).thenReturn(caloriesPer100g);
        when(product.getProteinsPer100g()).thenReturn(proteinsPer100g);
        when(product.getFatsPer100g()).thenReturn(fatsPer100g);
        when(product.getCarbsPer100g()).thenReturn(carbsPer100g);
        return product;
    }
}
