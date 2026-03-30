package com.example.recipeservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.jayway.jsonpath.JsonPath;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.beans.factory.annotation.Autowired;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:recipe-service-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.open-in-view=false"
})
class RecipeServiceApiTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Test
    void dishMacroNutritionAndFlagsAndProductDeleteConstraint() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        long productId;
        {
            String productJson = """
                    {
                      "name":"Томат",
                      "photos":[],
                      "caloriesPer100g":100.0,
                      "proteinsPer100g":2.0,
                      "fatsPer100g":3.0,
                      "carbsPer100g":4.0,
                      "compositionText":null,
                      "category":"Овощи",
                      "cookingNeed":"Готовый к употреблению",
                      "vegan":true,
                      "noGluten":true,
                      "noSugar":false
                    }
                    """;

            var mvc = mockMvc.perform(post("/api/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(productJson))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id", notNullValue()));
            String body = mvc.andReturn().getResponse().getContentAsString();
            productId = ((Number) JsonPath.read(body, "$.id")).longValue();
        }

        long dishId;
        {
            String dishJson = """
                    {
                      "name":"!десерт Пирог",
                      "photos":[],
                      "portionSize":150.0,
                      "vegan":true,
                      "noGluten":true,
                      "noSugar":true,
                      "ingredients":[
                        {"productId": %d, "quantityGrams": 50.0}
                      ]
                    }
                    """.formatted(productId);

            var mvc = mockMvc.perform(post("/api/dishes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(dishJson))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id", notNullValue()))
                    .andExpect(jsonPath("$.name", not(containsString("!десерт"))))
                    .andExpect(jsonPath("$.category", is("Десерт")))
                    .andExpect(jsonPath("$.caloriesPerPortion", closeTo(50.0, 0.0001)))
                    .andExpect(jsonPath("$.proteinsPerPortion", closeTo(1.0, 0.0001)))
                    .andExpect(jsonPath("$.fatsPerPortion", closeTo(1.5, 0.0001)))
                    .andExpect(jsonPath("$.carbsPerPortion", closeTo(2.0, 0.0001)))
                    .andExpect(jsonPath("$.vegan", is(true)))
                    .andExpect(jsonPath("$.noGluten", is(true)))
                    .andExpect(jsonPath("$.noSugar", is(false)));

            String body = mvc.andReturn().getResponse().getContentAsString();
            dishId = ((Number) JsonPath.read(body, "$.id")).longValue();
        }

        // product deletion should be blocked (409)
        mockMvc.perform(delete("/api/products/" + productId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error", is("PRODUCT_IN_USE")))
                .andExpect(jsonPath("$.usedInDishNames", hasItem("Пирог")));

        // dish list filter should work
        mockMvc.perform(get("/api/dishes").param("vegan", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].id", notNullValue()))
                .andExpect(jsonPath("$[0].vegan", is(true)));
    }

    @Test
    void rejectsBjuSumGreaterThan100ForProductAndDish() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        String invalidProduct = """
                {
                  "name":"Protein Bomb",
                  "photos":[],
                  "caloriesPer100g":250.0,
                  "proteinsPer100g":50.0,
                  "fatsPer100g":30.0,
                  "carbsPer100g":30.1,
                  "compositionText":null,
                  "category":"VEGETABLES",
                  "cookingNeed":"READY",
                  "vegan":true,
                  "noGluten":true,
                  "noSugar":true
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidProduct))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Sum of proteins, fats and carbs")));

        String validProduct = """
                {
                  "name":"Base Product",
                  "photos":[],
                  "caloriesPer100g":100.0,
                  "proteinsPer100g":20.0,
                  "fatsPer100g":20.0,
                  "carbsPer100g":20.0,
                  "compositionText":null,
                  "category":"VEGETABLES",
                  "cookingNeed":"READY",
                  "vegan":true,
                  "noGluten":true,
                  "noSugar":true
                }
                """;

        String body = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validProduct))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        long productId = ((Number) JsonPath.read(body, "$.id")).longValue();

        String invalidDish = """
                {
                  "name":"High Macros Dish",
                  "photos":[],
                  "portionSize":200.0,
                  "category":"SECOND",
                  "caloriesPerPortion":500.0,
                  "proteinsPerPortion":60.0,
                  "fatsPerPortion":25.0,
                  "carbsPerPortion":20.1,
                  "vegan":true,
                  "noGluten":true,
                  "noSugar":true,
                  "ingredients":[
                    {"productId": %d, "quantityGrams": 100.0}
                  ]
                }
                """.formatted(productId);

        mockMvc.perform(post("/api/dishes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidDish))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Sum of proteins, fats and carbs")));
    }
}

