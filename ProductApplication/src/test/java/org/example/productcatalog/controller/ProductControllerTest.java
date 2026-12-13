package org.example.productcatalog.controller;

import org.instancio.Instancio;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import tools.jackson.core.type.TypeReference;
import org.example.productcatalog.AbstractTest;
import org.example.productcatalog.dto.MessageDto;
import org.example.productcatalog.dto.ProductDto;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.Collection;

import static org.example.productcatalog.preset.ProductCatalogInit.*;
import static org.example.productcatalog.preset.ProductCatalogInit.objectMapper;
import static org.instancio.Select.field;

public class ProductControllerTest extends AbstractTest {
    @Test
    @WithUserDetails(value = "name@hostname")
    @DisplayName("Product creation.")
    void givenNewProductDetails_whenTryToCreateProduct_thenReturnCorrectResult() throws Exception {
        var productDto = Instancio.of(ProductDto.class)
                .set(field(ProductDto::getItem), "I22")
                .set(field(ProductDto::getBrand), "Puma")
                .set(field(ProductDto::getTitle), "Flip-flop")
                .set(field(ProductDto::getCategory), "Shoes")
                .set(field(ProductDto::getPrice), 12.99)
                .create();
        mockMvc.perform(MockMvcRequestBuilders.post("/product")
                        .content(objectMapper.writeValueAsString(productDto))
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message")
                        .value(CREATED))
                .andExpect(MockMvcResultMatchers.jsonPath("$.description")
                        .value("I22"));
    }


    @Test
    @WithUserDetails(value = "name@hostname")
    @DisplayName("Product update.")
    void givenNewProductDetails_whenTryToUpdateProduct_thenReturnCorrectResult() throws Exception {
        var productDto = Instancio.of(ProductDto.class)
                .set(field(ProductDto::getItem), "I21")
                .set(field(ProductDto::getBrand), "Nike")
                .set(field(ProductDto::getTitle), "Moccasins")
                .set(field(ProductDto::getCategory), "Shoes")
                .set(field(ProductDto::getPrice), 99.99)
                .create();
        mockMvc.perform(MockMvcRequestBuilders.put("/product")
                        .content(objectMapper.writeValueAsString(productDto))
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message")
                        .value(UPDATED))
                .andExpect(MockMvcResultMatchers.jsonPath("$.description")
                        .value("I21"));
    }

    @Test
    @WithUserDetails(value = "name@hostname")
    @DisplayName("Product delete.")
    void givenNewProductDetails_whenTryToDelete_thenReturnCorrectResult() throws Exception {
        var productDto = Instancio.of(ProductDto.class)
                .set(field(ProductDto::getItem), "I21")
                .create();
        mockMvc.perform(MockMvcRequestBuilders.delete("/product")
                        .content(objectMapper.writeValueAsString(productDto))
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isNoContent())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message")
                        .value(DELETED))
                .andExpect(MockMvcResultMatchers.jsonPath("$.description")
                        .value("I21"));
    }

    @Test
    @WithUserDetails(value = "name@hostname")
    @DisplayName("List products.")
    void givenProductTemplate_whenTryToList_thenReturnCorrectResult() throws Exception {
        var productDto = Instancio.of(ProductDto.class)
                .set(field(ProductDto::getItem), "I21")
                .create();
        mockMvc.perform(MockMvcRequestBuilders
                        .get("/product")
                        .content(objectMapper.writeValueAsString(productDto))
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(result -> {
                    var dto = objectMapper.readValue(result.getResponse().getContentAsByteArray(), MessageDto.class);
                    var innerPage = objectMapper.readTree(dto.getMessage());

                    Assertions.assertTrue(objectMapper.convertValue(innerPage.get("content"), new TypeReference<Collection<ProductDto>>() {})
                            .stream().filter(x -> !x.getItem().equals("I21")).toList().isEmpty());
                });
    }
}
