package com.example.recipeservice.integration;

import com.example.recipeservice.enums.CookingNeed;
import com.example.recipeservice.repository.DishIngredientRepository;
import com.example.recipeservice.repository.DishRepository;
import com.example.recipeservice.repository.ProductRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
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

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.isEmptyOrNullString;
import static org.hamcrest.Matchers.not;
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
class ProductApiIntegrationTest {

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
    @DisplayName("CRUD: create product")
    void shouldCreateProduct() throws Exception {
        var createPayload = productPayload(
                "Tomato",
                List.of("https://img/1.jpg"),
                18.0,
                1.0,
                0.2,
                3.5,
                "fresh",
                "VEGETABLES",
                "READY",
                true,
                true,
                true
        );

        postJson("/api/products", createPayload)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name", is("Tomato")));
    }

    @Test
    @DisplayName("CRUD: get product by id")
    void shouldGetProductById() throws Exception {
        long productId = createValidProduct("Tomato", true, true, true);

        mockMvc.perform(get("/api/products/" + productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) productId)))
                .andExpect(jsonPath("$.name", is("Tomato")));
    }

    @Test
    @DisplayName("CRUD: update product")
    void shouldUpdateProduct() throws Exception {
        long productId = createValidProduct("Tomato", true, true, true);

        var updatePayload = productPayload(
                "Tomato Updated",
                List.of("https://img/2.jpg"),
                20.0,
                2.0,
                0.5,
                4.0,
                "updated",
                "VEGETABLES",
                "SEMI_READY",
                true,
                true,
                false
        );

        putJson("/api/products/" + productId, updatePayload)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Tomato Updated")))
                .andExpect(jsonPath("$.caloriesPer100g", is(20.0)))
                .andExpect(jsonPath("$.proteinsPer100g", is(2.0)))
                .andExpect(jsonPath("$.noSugar", is(false)))
                .andExpect(jsonPath("$.cookingNeed", is(CookingNeed.SEMI_READY.getLabel())));
    }

    @Test
    @DisplayName("CRUD: delete product")
    void shouldDeleteProduct() throws Exception {
        long productId = createValidProduct("Tomato", true, true, true);

        mockMvc.perform(delete("/api/products/" + productId))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("CRUD: return not found after delete")
    void shouldReturnNotFoundAfterDelete() throws Exception {
        long productId = createValidProduct("Tomato", true, true, true);

        mockMvc.perform(delete("/api/products/" + productId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/products/" + productId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", is("NOT_FOUND")));
    }

    @ParameterizedTest(name = "Длина названия {0} должна быть некорректной")
    @ValueSource(ints = {1, 256})
    @DisplayName("Проверка на невалидные значения длины названия")
    void shouldRejectProductWithInvalidNameLength(int length) throws Exception {
        var payload = productPayload(
                "a".repeat(length),
                List.of(),
                100.0,
                10.0,
                10.0,
                10.0,
                "x",
                "VEGETABLES",
                "READY",
                true,
                true,
                true
        );

        postJson("/api/products", payload)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("VALIDATION_ERROR")))
                .andExpect(jsonPath("$.fieldErrors.name", notNullValue()));
    }

    @ParameterizedTest(name = "Длина названия {0} должна быть корректной")
    @ValueSource(ints = {2, 255})
    @DisplayName("Проверка на валидные значения длины названия")
    void shouldCreateProductAtValidNameBoundaries(int length) throws Exception {
        String expectedName = "b".repeat(length);
        var payload = productPayload(
                expectedName,
                List.of(),
                100.0,
                10.0,
                10.0,
                10.0,
                "x",
                "VEGETABLES",
                "READY",
                true,
                true,
                true
        );

        postJson("/api/products", payload)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is(expectedName)));
    }

    @Test
    @DisplayName("Максимальное количество фотографий")
    void shouldValidatePhotosBoundary() throws Exception {
        List<String> fivePhotos = IntStream.rangeClosed(1, 5)
                .mapToObj(i -> "https://img/" + i + ".jpg")
                .toList();

        var validPayload = productPayload(
                "Five Photos",
                fivePhotos,
                100.0,
                10.0,
                10.0,
                10.0,
                "x",
                "VEGETABLES",
                "READY",
                true,
                true,
                true
        );

        postJson("/api/products", validPayload)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.photos", hasSize(5)));

        List<String> sixPhotos = IntStream.rangeClosed(1, 6)
                .mapToObj(i -> "https://img/" + i + ".jpg")
                .toList();

        var invalidPayload = productPayload(
                "Six Photos",
                sixPhotos,
                100.0,
                10.0,
                10.0,
                10.0,
                "x",
                "VEGETABLES",
                "READY",
                true,
                true,
                true
        );

        postJson("/api/products", invalidPayload)
                .andExpect(status().isBadRequest());
    }

    @ParameterizedTest(name = "Сумма бжу {0} -> ожидаемый статус {1}")
    @CsvSource({
            "100.0, 201",
            "100.1, 400"
    })
    @DisplayName("Граница суммы макронутриентов")
    void shouldValidateBjuSumBoundary(double sum, int expectedStatus) throws Exception {
        double proteins = 40.0;
        double fats = 30.0;
        double carbs = sum - proteins - fats;

        var payload = productPayload(
                "Macros Product",
                List.of(),
                200.0,
                proteins,
                fats,
                carbs,
                "x",
                "VEGETABLES",
                "READY",
                true,
                true,
                true
        );

        if (expectedStatus == 201) {
            postJson("/api/products", payload)
                    .andExpect(status().isCreated());
            return;
        }

        postJson("/api/products", payload)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Sum of proteins, fats and carbs")));
    }

    @Test
    @DisplayName("Неизвестная категория должна вернуть статус 400")
    void shouldRejectUnknownCategoryInListFilter() throws Exception {
        mockMvc.perform(get("/api/products").param("category", "UNKNOWN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("BAD_REQUEST")))
                .andExpect(jsonPath("$.message", containsString("Unknown product category")));
    }

    @Test
    @DisplayName("Фильтрация и сортировка: вегетерианский, сортировка по калориям")
    void shouldFilterAndSortProducts() throws Exception {
        var lowCalories = productPayload(
                "AA",
                List.of(),
                120.0,
                10.0,
                10.0,
                10.0,
                "x",
                "VEGETABLES",
                "READY",
                true,
                true,
                true
        );
        postJson("/api/products", lowCalories).andExpect(status().isCreated());

        var highCalories = productPayload(
                "CC",
                List.of(),
                300.0,
                10.0,
                10.0,
                10.0,
                "x",
                "VEGETABLES",
                "READY",
                true,
                true,
                true
        );
        postJson("/api/products", highCalories).andExpect(status().isCreated());

        var second = productPayload(
                "BB",
                List.of(),
                300.0,
                10.0,
                10.0,
                10.0,
                "x",
                "MEAT",
                "READY",
                false,
                true,
                true
        );
        postJson("/api/products", second).andExpect(status().isCreated());

        mockMvc.perform(get("/api/products")
                        .param("vegan", "true")
                        .param("sortBy", "calories")
                        .param("sortDir", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", is("CC")))
                .andExpect(jsonPath("$[1].name", is("AA")));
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
}
