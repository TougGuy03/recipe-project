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

import java.lang.reflect.Field;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.data.Offset.offset;

/**
 * Unit tests for {@link NutritionCalculator}.
 *
 * <p>Test design:
 * <p>- Equivalence partitioning: valid ingredients, ignored ingredients (q <= 0 / null),
 * non-positive or null portion size.
 * <p>- Boundary value analysis: values around zero for quantity and portion size.
 */
@DisplayName("NutritionCalculator")
class NutritionCalculatorTest {

    private NutritionCalculator calculator;
    private Product tomato;
    private Product tofu;

    @BeforeEach
    void setUp() {
        calculator = new NutritionCalculator();
        tomato = product(1L, 100.0, 2.0, 3.0, 4.0);
        tofu = product(2L, 200.0, 10.0, 5.0, 1.0);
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
            Product p1 = product(3L, 51.7, 1.33, 2.71, 3.09);
            Product p2 = product(4L, 128.4, 7.05, 4.22, 9.81);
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
        @DisplayName("Должен обрабатывать величину, близкую к нулевому пределу.")
        void bva1_shouldHandleQuantityNearZero(double quantity, double expectedCalories) {
            List<DishIngredient> ingredients = List.of(ingredient(tomato, quantity));

            NutritionCalculator.Nutrition result = calculator.calculate(ingredients, 100.0);

            assertThat(result.calories()).isCloseTo(expectedCalories, offset(1e-7));
        }

        @ParameterizedTest(name = "калорийность продукта 100гр={0} -> итоговая калорийность={1}")
        @CsvSource({
                "0.0,0.0",
                "0.0001,0.0001"
        })
        @DisplayName("Должен учитывать ограничение по калориям на 100 г.")
        void bva2_shouldHandleCaloriesPer100gBoundary(double caloriesPer100g, double expectedCalories) {
            Product boundaryProduct = product(5L, caloriesPer100g, 0.0, 0.0, 0.0);
            List<DishIngredient> ingredients = List.of(ingredient(boundaryProduct, 100.0));

            NutritionCalculator.Nutrition result = calculator.calculate(ingredients, 100.0);

            assertThat(result.calories()).isCloseTo(expectedCalories, offset(1e-9));
        }

        @ParameterizedTest(name = "калорийность на 100г внутри диапазона={0}")
        @ValueSource(doubles = {0.0001, 10.5, 250.75})
        @DisplayName("Должен корректно считать калории для внутренних значений диапазона")
        void bva2_1_shouldHandleCaloriesPer100gInsideRange(double caloriesPer100g) {
            Product boundaryProduct = product(55L, caloriesPer100g, 0.0, 0.0, 0.0);
            List<DishIngredient> ingredients = List.of(ingredient(boundaryProduct, 100.0));

            NutritionCalculator.Nutrition result = calculator.calculate(ingredients, 100.0);

            assertThat(result.calories()).isCloseTo(caloriesPer100g, offset(1e-9));
        }

        @ParameterizedTest(name = "количество макронутриентов на 100гр={0}")
        @ValueSource(doubles = {0.0, 100.0})
        @DisplayName("Следует учитывать лимиты белков, жиров и углеводов.")
        void bva3_shouldHandleMacroBoundaries(double macroPer100g) {
            Product boundaryProduct = product(6L, 0.0, macroPer100g, macroPer100g, macroPer100g);
            List<DishIngredient> ingredients = List.of(ingredient(boundaryProduct, 100.0));

            NutritionCalculator.Nutrition result = calculator.calculate(ingredients, 100.0);

            assertThat(result.proteins()).isCloseTo(macroPer100g, offset(1e-7));
            assertThat(result.fats()).isCloseTo(macroPer100g, offset(1e-7));
            assertThat(result.carbs()).isCloseTo(macroPer100g, offset(1e-7));
        }

        @ParameterizedTest(name = "макронутриенты внутри диапазона={0}")
        @ValueSource(doubles = {0.0001, 50.0, 99.9999})
        @DisplayName("Следует корректно считать белки, жиры и углеводы для внутренних значений диапазона")
        void bva3_1_shouldHandleMacroInsideRange(double macroPer100g) {
            Product boundaryProduct = product(66L, 0.0, macroPer100g, macroPer100g, macroPer100g);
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

            assertThat(result.calories()).isCloseTo(expectedCalories, offset(1e-9));
        }

        @ParameterizedTest(name = "внутренний размер порции={0}")
        @ValueSource(doubles = {0.0001, 1.0, 250.0})
        @DisplayName("Должен корректно считать для внутренних положительных значений размера порции")
        void bva4_1_shouldHandlePortionSizeInsideRange(double portionSize) {
            List<DishIngredient> ingredients = List.of(ingredient(tomato, 100.0));

            NutritionCalculator.Nutrition result = calculator.calculate(ingredients, portionSize);

            assertThat(result.calories()).isCloseTo(portionSize, offset(1e-9));
        }

    }

    private static DishIngredient ingredient(Product product, Double quantity) {
        DishIngredient dishIngredient = new DishIngredient();
        dishIngredient.setProduct(product);
        dishIngredient.setQuantityGrams(quantity);
        return dishIngredient;
    }

    private static Product product(
            long id,
            double caloriesPer100g,
            double proteinsPer100g,
            double fatsPer100g,
            double carbsPer100g
    ) {
        Product product = new Product();
        setIdReflectively(product, id);
        product.setName("P-" + id);
        product.setCaloriesPer100g(caloriesPer100g);
        product.setProteinsPer100g(proteinsPer100g);
        product.setFatsPer100g(fatsPer100g);
        product.setCarbsPer100g(carbsPer100g);
        return product;
    }

    private static void setIdReflectively(Product product, long id) {
        try {
            Field idField = Product.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(product, id);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Failed to set Product.id for test setup", e);
        }
    }
}
