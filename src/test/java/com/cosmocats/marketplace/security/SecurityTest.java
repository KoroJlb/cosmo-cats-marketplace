package com.cosmocats.marketplace.security;

import com.cosmocats.marketplace.mapper.ProductMapperImpl;
import com.cosmocats.marketplace.service.ProductService;
import com.cosmocats.marketplace.web.ProductController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import({ProductMapperImpl.class, SecurityConfig.class})
class SecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void noCredentials_401() throws Exception {
        mockMvc.perform(get("/api/products")).andExpect(status().isUnauthorized());
    }

    @Test
    void validJwt_200() throws Exception {
        when(productService.findAll(0, 10)).thenReturn(List.of());
        mockMvc.perform(get("/api/products").with(jwt())).andExpect(status().isOk());
    }

    @Test
    void validApiKey_200() throws Exception {
        when(productService.findAll(0, 10)).thenReturn(List.of());
        mockMvc.perform(get("/api/products").header("X-API-KEY", "test-key"))
                .andExpect(status().isOk());
    }

    @Test
    void invalidApiKey_401_problemJson() throws Exception {
        mockMvc.perform(get("/api/products").header("X-API-KEY", "bad"))
                .andExpect(status().isUnauthorized());
    }
}