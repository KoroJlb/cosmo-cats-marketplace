package com.cosmocats.marketplace.security;

import com.cosmocats.marketplace.repository.ProductRepository;
import com.cosmocats.marketplace.service.CategoryService;
import com.cosmocats.marketplace.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringJUnitConfig({ProductService.class, MethodSecurityConfig.class})
class MethodSecurityTest {

    @Autowired
    private ProductService productService;

    @MockitoBean
    private ProductRepository productRepository;

    @MockitoBean
    private CategoryService categoryService;

    @Test
    @WithMockUser(roles = "USER")
    void delete_asUser_denied() {
        assertThrows(AccessDeniedException.class, () -> productService.delete(1L));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void delete_asAdmin_allowed() {
        when(productRepository.existsById(1L)).thenReturn(true);
        productService.delete(1L);
        verify(productRepository).deleteById(1L);
    }
}