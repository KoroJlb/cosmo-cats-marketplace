package com.cosmocats.marketplace.web;

import com.cosmocats.marketplace.domain.Product;
import com.cosmocats.marketplace.exception.CategoryNotFoundException;
import com.cosmocats.marketplace.exception.ProductNotFoundException;
import com.cosmocats.marketplace.mapper.ProductMapperImpl;
import com.cosmocats.marketplace.security.SecurityConfig;
import com.cosmocats.marketplace.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@Import({ProductMapperImpl.class, SecurityConfig.class})
@WithMockUser
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    private Product sample() {
        return Product.builder().id(1L).name("Star Toy")
                .description("d").price(new BigDecimal("9.99")).categoryId(1L).build();
    }

    private static final String VALID =
            "{\"name\":\"Star Toy\",\"price\":9.99,\"categoryId\":1}";

    //GET list
    @Test
    void getProducts_ok() throws Exception {
        when(productService.findAll(0, 10)).thenReturn(List.of(sample()));
        when(productService.count()).thenReturn(1L);

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Star Toy"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getProducts_sizeZero_400() throws Exception {
        mockMvc.perform(get("/api/products?size=0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"));
    }

    @Test
    void getProducts_negativePage_400() throws Exception {
        mockMvc.perform(get("/api/products?page=-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getProducts_sizeTooBig_400() throws Exception {
        mockMvc.perform(get("/api/products?size=101"))
                .andExpect(status().isBadRequest());
    }

    //GET by id
    @Test
    void getById_ok() throws Exception {
        when(productService.findById(1L)).thenReturn(sample());
        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getById_notFound_404() throws Exception {
        when(productService.findById(999L)).thenThrow(new ProductNotFoundException(999L));
        mockMvc.perform(get("/api/products/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("https://cosmo-cats.market/errors/not-found"));
    }

    //POST
    @Test
    void create_valid_201() throws Exception {
        when(productService.create(any(Product.class))).thenReturn(sample());
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void create_shortName_400() throws Exception {
        mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"ab\",\"price\":9.99,\"categoryId\":1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_negativePrice_400() throws Exception {
        mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Star Toy\",\"price\":-5,\"categoryId\":1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_noCosmicWord_400() throws Exception {
        mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Plain Toy\",\"price\":9.99,\"categoryId\":1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_missingCategory_400() throws Exception {
        mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Star Toy\",\"price\":9.99}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_malformedJson_400() throws Exception {
        mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Malformed request body"));
    }

    @Test
    void create_unknownCategory_404() throws Exception {
        when(productService.create(any(Product.class)))
                .thenThrow(new CategoryNotFoundException(99L));
        mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Star Toy\",\"price\":9.99,\"categoryId\":99}"))
                .andExpect(status().isNotFound());
    }

    //PUT
    @Test
    void update_valid_200() throws Exception {
        when(productService.update(eq(1L), any(Product.class))).thenReturn(sample());
        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isOk());
    }

    @Test
    void update_invalid_400() throws Exception {
        mockMvc.perform(put("/api/products/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"ab\",\"price\":9.99,\"categoryId\":1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_notFound_404() throws Exception {
        when(productService.update(eq(999L), any(Product.class)))
                .thenThrow(new ProductNotFoundException(999L));
        mockMvc.perform(put("/api/products/999")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isNotFound());
    }

    //DELETE
    @Test
    void delete_204() throws Exception {
        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_notFound_404() throws Exception {
        doThrow(new ProductNotFoundException(999L)).when(productService).delete(999L);
        mockMvc.perform(delete("/api/products/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_accessDenied_403() throws Exception {
        doThrow(new org.springframework.security.access.AccessDeniedException("no"))
                .when(productService).delete(1L);
        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isForbidden());
    }
}