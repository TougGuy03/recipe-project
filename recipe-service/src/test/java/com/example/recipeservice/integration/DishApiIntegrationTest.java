package com.example.recipeservice.integration;

import com.example.recipeservice.enums.DishCategory;
import com.example.recipeservice.repository.DishIngredientRepository;
import com.example.recipeservice.repository.DishRepository;
import com.example.recipeservice.repository.ProductRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DishApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private DishRepository dishRepository;

    @Autowired
    private DishIngredientRepository dishIngredientRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        cleanDatabase();
    }

    @Test
    @DisplayName("CRUD: create dish ")
    void shouldCreateDishWithCalculatedNutritionAndFlags() throws Exception {
        long veganProductId = createValidProduct("AA", true, true, true);
        long nonSugarFreeProductId = createValidProduct("BB", true, true, false);

        var payload = dishPayload(
                "Test Dish",
                List.of("https://img/dish.jpg"),
                200.0,
                "DESSERT",
                null,
                null,
                null,
                null,
                true,
                true,
                false,
                List.of(
                        ingredient(veganProductId, 100.0),
                        ingredient(nonSugarFreeProductId, 100.0)
                )
        );

        postJson("/api/dishes", payload)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name", is("Test Dish")))
                .andExpect(jsonPath("$.caloriesPerPortion", closeTo(240.0, 0.0001)))
                .andExpect(jsonPath("$.proteinsPerPortion", closeTo(20.0, 0.0001)))
                .andExpect(jsonPath("$.fatsPerPortion", closeTo(10.0, 0.0001)))
                .andExpect(jsonPath("$.carbsPerPortion", closeTo(40.0, 0.0001)))
                .andExpect(jsonPath("$.vegan", is(true)))
                .andExpect(jsonPath("$.noGluten", is(true)))
                .andExpect(jsonPath("$.noSugar", is(false)))
                .andExpect(jsonPath("$.ingredients", hasSize(2)));
    }

    @Test
    @DisplayName("CRUD: get dish by id")
    void shouldGetDishById() throws Exception {
        long dishId = createValidDish("Get Dish");

        mockMvc.perform(get("/api/dishes/" + dishId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) dishId)))
                .andExpect(jsonPath("$.name", is("Get Dish")));
    }

    @Test
    @DisplayName("CRUD: update dish and replace ingredients")
    void shouldUpdateDishIngredients() throws Exception {
        long productIdA = createValidProduct("AA", true, true, true);
        long productIdB = createValidProduct("BB", true, true, true);

        var createPayload = dishPayload(
                "Update Dish",
                List.of(),
                100.0,
                "SECOND",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(ingredient(productIdA, 20.0))
        );

        MvcResult created = postJson("/api/dishes", createPayload)
                .andExpect(status().isCreated())
                .andReturn();
        long dishId = extractId(created);

        var updatePayload = dishPayload(
                "Update Dish",
                List.of(),
                50.0,
                "SECOND",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(ingredient(productIdB, 50.0))
        );

        putJson("/api/dishes/" + dishId, updatePayload)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Update Dish")))
                .andExpect(jsonPath("$.portionSize", is(50.0)))
                .andExpect(jsonPath("$.ingredients", hasSize(1)))
                .andExpect(jsonPath("$.ingredients[0].productId", is((int) productIdB)))
                .andExpect(jsonPath("$.ingredients[0].quantityGrams", is(50.0)));
    }

    @Test
    @DisplayName("CRUD: delete dish")
    void shouldDeleteDish() throws Exception {
        long dishId = createValidDish("Delete Me");

        mockMvc.perform(delete("/api/dishes/" + dishId))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("CRUD: return not found after dish delete")
    void shouldReturnDishNotFoundAfterDelete() throws Exception {
        long dishId = createValidDish("Delete Me");

        mockMvc.perform(delete("/api/dishes/" + dishId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/dishes/" + dishId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", is("NOT_FOUND")));
    }

    @ParameterizedTest(name = "Название блюда длинны {0} должно быть некорректным")
    @ValueSource(ints = {1, 256})
    @DisplayName("Некорректная длина названия блюда")
    void shouldRejectDishWithInvalidNameLength(int length) throws Exception {
        long productId = createValidProduct("Base Product", true, true, true);

        var payload = dishPayload(
                "n".repeat(length),
                List.of(),
                150.0,
                "SECOND",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(ingredient(productId, 50.0))
        );

        postJson("/api/dishes", payload)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("VALIDATION_ERROR")))
                .andExpect(jsonPath("$.fieldErrors.name", notNullValue()));
    }

    @Test
    @DisplayName("Максимальное количество фотографий у блюда")
    void shouldValidateDishPhotosBoundary() throws Exception {
        long productId = createValidProduct("Photos Product", true, true, true);

        List<String> fivePhotos = IntStream.rangeClosed(1, 5)
                .mapToObj(i -> "https://img/dish-" + i + ".jpg")
                .toList();

        var validPayload = dishPayload(
                "Five Photos Dish",
                fivePhotos,
                150.0,
                "SECOND",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(ingredient(productId, 50.0))
        );

        postJson("/api/dishes", validPayload)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.photos", hasSize(5)));

        List<String> sixPhotos = IntStream.rangeClosed(1, 6)
                .mapToObj(i -> "https://img/dish-" + i + ".jpg")
                .toList();

        var invalidPayload = dishPayload(
                "Six Photos Dish",
                sixPhotos,
                150.0,
                "SECOND",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(ingredient(productId, 50.0))
        );

        postJson("/api/dishes", invalidPayload)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("VALIDATION_ERROR")))
                .andExpect(jsonPath("$.fieldErrors.photos", notNullValue()));
    }

    @ParameterizedTest(name = "Название блюда длинны {0} должно быть некорректным")
    @ValueSource(ints = {2, 255})
    @DisplayName("Некорректная длина названия блюда")
    void shouldAcceptDishWithInvalidNameLength(int length) throws Exception {
        long productId = createValidProduct("Base Product2", true, true, true);

        var payload = dishPayload(
                "n".repeat(length),
                List.of(),
                150.0,
                "SECOND",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(ingredient(productId, 50.0))
        );

        postJson("/api/dishes", payload)
                .andExpect(status().isCreated());

    }

    @ParameterizedTest(name = "размер порции {0} -> ожидаемый статус {1}")
    @CsvSource({
            "0.0, 400",
            "0.1, 201"
    })
    @DisplayName("Граничные значения размера порции")
    void shouldValidatePortionSizeBoundary(double portionSize, int expectedStatus) throws Exception {
        long productId = createValidProduct("Portion Product", true, true, true);

        var payload = dishPayload(
                "Portion Dish",
                List.of(),
                portionSize,
                "SECOND",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(ingredient(productId, 50.0))
        );

        if (expectedStatus == 201) {
            postJson("/api/dishes", payload).andExpect(status().isCreated());
            return;
        }

        postJson("/api/dishes", payload).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Пустой список ингридиентов должен вернуть ошибку валидации")
    void shouldRejectDishWithEmptyIngredients() throws Exception {
        var payload = dishPayload(
                "Empty Ingredients",
                List.of(),
                100.0,
                "SECOND",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of()
        );

        postJson("/api/dishes", payload)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("VALIDATION_ERROR")))
                .andExpect(jsonPath("$.fieldErrors.ingredients", notNullValue()));
    }

    @Test
    @DisplayName("Дубликаты продуктов в блюде должны вернуть статус 400")
    void shouldRejectDishWithDuplicateIngredientProductIds() throws Exception {
        long productId = createValidProduct("Duplicate Product", true, true, true);

        var payload = dishPayload(
                "Duplicate Ingredients",
                List.of(),
                100.0,
                "SECOND",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(
                        ingredient(productId, 20.0),
                        ingredient(productId, 30.0)
                )
        );

        postJson("/api/dishes", payload)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("BAD_REQUEST")))
                .andExpect(jsonPath("$.message", containsString("duplicate productId")));
    }

    @Test
    @DisplayName("Неизвестный ингридиент в блюде должен вернуть статус 400")
    void shouldRejectDishWithUnknownIngredientProductId() throws Exception {
        var payload = dishPayload(
                "Unknown Ingredient",
                List.of(),
                100.0,
                "SECOND",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(ingredient(999999, 30.0))
        );

        postJson("/api/dishes", payload)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("BAD_REQUEST")))
                .andExpect(jsonPath("$.message", containsString("Some products not found")));
    }

    @ParameterizedTest(name = "сумма бжу блюда {0} на порцию 100гр -> ожидаемый статус {1}")
    @CsvSource({
            "100.0, 201",
            "100.1, 400"
    })
    @DisplayName("Макронутриенты блюда. Суммарное значение в пересчете на размер порции")
    void shouldValidateDishMacroSumBoundary(double sum, int expectedStatus) throws Exception {
        long productId = createValidProduct("Macro Product", true, true, true);
        double proteins = 40.0;
        double fats = 30.0;
        double carbs = sum - proteins - fats;

        var payload = dishPayload(
                "Macro Dish",
                List.of(),
                100.0,
                "SECOND",
                300.0,
                proteins,
                fats,
                carbs,
                null,
                null,
                null,
                List.of(ingredient(productId, 80.0))
        );

        if (expectedStatus == 201) {
            postJson("/api/dishes", payload).andExpect(status().isCreated());
            return;
        }

        postJson("/api/dishes", payload)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Sum of proteins, fats and carbs")));
    }

    @Test
    @DisplayName("Макрос в имени должен определять категорию, если она отсутствует.")
    void shouldDeriveCategoryFromNameMacro() throws Exception {
        long productId = createValidProduct("Macro Category Product", true, true, true);

        var payload = dishPayload(
                "!десерт Honey toast",
                List.of(),
                100.0,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(ingredient(productId, 40.0))
        );

        postJson("/api/dishes", payload)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Honey toast")))
                .andExpect(jsonPath("$.category", is(DishCategory.DESSERT.getLabel())));
    }

    @Test
    @DisplayName("Категория обязательна, если в имени отсутствуют категория и макрос.")
    void shouldRequireCategoryWhenNameHasNoMacro() throws Exception {
        long productId = createValidProduct("No Category Product", true, true, true);

        var payload = dishPayload(
                "Plain dish",
                List.of(),
                100.0,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(ingredient(productId, 40.0))
        );

        postJson("/api/dishes", payload)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("BAD_REQUEST")))
                .andExpect(jsonPath("$.message", containsString("Dish category is required")));
    }

    @Test
    @DisplayName("Заданная категория должна иметь приоритет над макросом категории в имени.")
    void shouldPreferExplicitCategoryOverMacro() throws Exception {
        long productId = createValidProduct("Explicit Category Product", true, true, true);

        var payload = dishPayload(
                "!десерт Honey toast",
                List.of(),
                100.0,
                "SECOND",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(ingredient(productId, 40.0))
        );

        postJson("/api/dishes", payload)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Honey toast")))
                .andExpect(jsonPath("$.category", is(DishCategory.SECOND.getLabel())));
    }

    @Test
    @DisplayName("Удаление продукта, который находится в составе блюда должен вернуть PRODUCT_IN_USE ошибку")
    void shouldReturnConflictWhenDeletingProductUsedInDish() throws Exception {
        long productId = createValidProduct("Used Product", true, true, true);

        var dishPayload = dishPayload(
                "Used Dish",
                List.of(),
                120.0,
                "SECOND",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(ingredient(productId, 60.0))
        );
        postJson("/api/dishes", dishPayload).andExpect(status().isCreated());

        mockMvc.perform(delete("/api/products/" + productId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error", is("PRODUCT_IN_USE")))
                .andExpect(jsonPath("$.usedInDishNames", hasSize(1)));
    }

    private void cleanDatabase() {
        dishIngredientRepository.deleteAll();
        dishRepository.deleteAll();
        productRepository.deleteAll();
    }

    private long createValidProduct(String name, boolean vegan, boolean noGluten, boolean noSugar) throws Exception {
        var payload = productPayload(
                name,
                List.of("https://img/1.jpg"),
                120.0,
                10.0,
                5.0,
                20.0,
                "test",
                "VEGETABLES",
                "READY",
                vegan,
                noGluten,
                noSugar
        );
        return extractId(postJson("/api/products", payload).andExpect(status().isCreated()).andReturn());
    }

    private long createValidDish(String dishName) throws Exception {
        long productId = createValidProduct(dishName + " Product", true, true, true);
        var payload = dishPayload(
                dishName,
                List.of(),
                100.0,
                "SECOND",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(ingredient(productId, 60.0))
        );
        return extractId(postJson("/api/dishes", payload).andExpect(status().isCreated()).andReturn());
    }

    private ResultActions postJson(String path, Object body) throws Exception {
        return mockMvc.perform(post(path)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));
    }

    private ResultActions putJson(String path, Object body) throws Exception {
        return mockMvc.perform(put(path)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));
    }

    private long extractId(MvcResult mvcResult) throws Exception {
        String body = mvcResult.getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private Map<String, Object> ingredient(long productId, double quantityGrams) {
        Map<String, Object> ingredient = new LinkedHashMap<>();
        ingredient.put("productId", productId);
        ingredient.put("quantityGrams", quantityGrams);
        return ingredient;
    }

    private Map<String, Object> productPayload(
            String name,
            List<String> photos,
            double caloriesPer100g,
            double proteinsPer100g,
            double fatsPer100g,
            double carbsPer100g,
            String compositionText,
            String category,
            String cookingNeed,
            Boolean vegan,
            Boolean noGluten,
            Boolean noSugar
    ) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("name", name);
        payload.put("photos", photos);
        payload.put("caloriesPer100g", caloriesPer100g);
        payload.put("proteinsPer100g", proteinsPer100g);
        payload.put("fatsPer100g", fatsPer100g);
        payload.put("carbsPer100g", carbsPer100g);
        payload.put("compositionText", compositionText);
        payload.put("category", category);
        payload.put("cookingNeed", cookingNeed);
        payload.put("vegan", vegan);
        payload.put("noGluten", noGluten);
        payload.put("noSugar", noSugar);
        return payload;
    }

    private Map<String, Object> dishPayload(
            String name,
            List<String> photos,
            double portionSize,
            String category,
            Double caloriesPerPortion,
            Double proteinsPerPortion,
            Double fatsPerPortion,
            Double carbsPerPortion,
            Boolean vegan,
            Boolean noGluten,
            Boolean noSugar,
            List<Map<String, Object>> ingredients
    ) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("name", name);
        payload.put("photos", photos);
        payload.put("portionSize", portionSize);
        if (category != null) {
            payload.put("category", category);
        }
        if (caloriesPerPortion != null) {
            payload.put("caloriesPerPortion", caloriesPerPortion);
        }
        if (proteinsPerPortion != null) {
            payload.put("proteinsPerPortion", proteinsPerPortion);
        }
        if (fatsPerPortion != null) {
            payload.put("fatsPerPortion", fatsPerPortion);
        }
        if (carbsPerPortion != null) {
            payload.put("carbsPerPortion", carbsPerPortion);
        }
        if (vegan != null) {
            payload.put("vegan", vegan);
        }
        if (noGluten != null) {
            payload.put("noGluten", noGluten);
        }
        if (noSugar != null) {
            payload.put("noSugar", noSugar);
        }
        payload.put("ingredients", ingredients);
        return payload;
    }
}
