package com.cosmocats.marketplace.service;

import com.cosmocats.marketplace.domain.Product;
import com.cosmocats.marketplace.exception.CategoryNotFoundException;
import com.cosmocats.marketplace.exception.ProductNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private CategoryService categoryService;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        when(categoryService.exists(anyLong())).thenReturn(true);
        productService = new ProductService(categoryService);
    }

    private Product newProduct(String name, Long categoryId) {
        return Product.builder()
                .name(name)
                .description("desc")
                .price(new BigDecimal("10.00"))
                .categoryId(categoryId)
                .build();
    }

    @Test
    void findAll_returnsFirstPage() {
        List<Product> result = productService.findAll(0, 2);
        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getId());
    }

    @Test
    void findAll_pageBeyondEnd_returnsEmptyList() {
        assertTrue(productService.findAll(10, 10).isEmpty());
    }

    @Test
    void findAll_lastPartialPage() {
        assertEquals(1, productService.findAll(1, 2).size());
    }

    @Test
    void count_returnsNumberOfMockProducts() {
        assertEquals(3, productService.count());
    }

    @Test
    void findById_existing_returnsProduct() {
        assertEquals("Antigravity Star Yarn", productService.findById(1L).getName());
    }

    @Test
    void findById_missing_throwsNotFound() {
        assertThrows(ProductNotFoundException.class, () -> productService.findById(999L));
    }

    @Test
    void create_assignsIdAndStores() {
        Product created = productService.create(newProduct("Star Toy", 1L));
        assertNotNull(created.getId());
        assertEquals(created, productService.findById(created.getId()));
        assertEquals(4, productService.count());
    }

    @Test
    void create_unknownCategory_throws() {
        when(categoryService.exists(99L)).thenReturn(false);
        assertThrows(CategoryNotFoundException.class,
                () -> productService.create(newProduct("Star Toy", 99L)));
    }

    @Test
    void update_existing_replacesProduct() {
        Product updated = productService.update(1L, newProduct("Comet Toy", 2L));
        assertEquals(1L, updated.getId());
        assertEquals("Comet Toy", productService.findById(1L).getName());
    }

    @Test
    void update_missing_throwsNotFound() {
        assertThrows(ProductNotFoundException.class,
                () -> productService.update(999L, newProduct("Star Toy", 1L)));
    }

    @Test
    void update_unknownCategory_throws() {
        when(categoryService.exists(99L)).thenReturn(false);
        assertThrows(CategoryNotFoundException.class,
                () -> productService.update(1L, newProduct("Star Toy", 99L)));
    }

    @Test
    void delete_existing_removesProduct() {
        productService.delete(1L);
        assertThrows(ProductNotFoundException.class, () -> productService.findById(1L));
    }

    @Test
    void delete_missing_throwsNotFound() {
        assertThrows(ProductNotFoundException.class, () -> productService.delete(999L));
    }
}