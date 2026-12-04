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
import static org.mockito.Mockito.reset;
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
        reset(categoryService);
    }

    private Product newProduct(String name, Long categoryId) {
        return Product.builder()
                .name(name)
                .description("desc")
                .price(new BigDecimal("10.00"))
                .categoryId(categoryId)
                .build();
    }

    // ---------- seed ----------
    @Test
    void seedData_containsInitialProducts() {
        assertEquals(3, productService.count());
        assertEquals("Antigravity Star Yarn", productService.findById(1L).getName());
    }

    // ---------- findAll / count ----------
    @Test
    void findAll_returnsRequestedPageSize() {
        when(categoryService.exists(1L)).thenReturn(true);
        productService.create(newProduct("Star A", 1L));
        productService.create(newProduct("Star B", 1L));

        List<Product> result = productService.findAll(0, 2);

        assertEquals(2, result.size());
        assertTrue(result.get(0).getId() < result.get(1).getId());
    }

    @Test
    void findAll_pageBeyondEnd_returnsEmptyList() {
        assertTrue(productService.findAll(10, 10).isEmpty());
    }

    @Test
    void findAll_lastPartialPage_returnsRemainingProducts() {
        when(categoryService.exists(1L)).thenReturn(true);
        productService.create(newProduct("Star A", 1L));
        productService.create(newProduct("Star B", 1L));
        int pageSize = (int) productService.count() - 1;

        List<Product> lastPage = productService.findAll(1, pageSize);

        assertEquals(1, lastPage.size());
    }

    @Test
    void count_increasesAfterCreate() {
        when(categoryService.exists(1L)).thenReturn(true);
        long before = productService.count();

        productService.create(newProduct("Star Toy", 1L));

        assertEquals(before + 1, productService.count());
    }

    // ---------- findById ----------
    @Test
    void findById_existing_returnsProduct() {
        when(categoryService.exists(1L)).thenReturn(true);
        Product created = productService.create(newProduct("Star Toy", 1L));

        assertEquals("Star Toy", productService.findById(created.getId()).getName());
    }

    @Test
    void findById_missing_throwsNotFound() {
        assertThrows(ProductNotFoundException.class, () -> productService.findById(999L));
    }

    // ---------- create ----------
    @Test
    void create_assignsIdAndStores() {
        when(categoryService.exists(1L)).thenReturn(true);

        Product created = productService.create(newProduct("Star Toy", 1L));

        assertNotNull(created.getId());
        assertEquals(created, productService.findById(created.getId()));
    }

    @Test
    void create_unknownCategory_throws() {
        when(categoryService.exists(99L)).thenReturn(false);

        assertThrows(CategoryNotFoundException.class,
                () -> productService.create(newProduct("Star Toy", 99L)));
    }

    // ---------- update ----------
    @Test
    void update_existing_replacesProduct() {
        when(categoryService.exists(1L)).thenReturn(true);
        Product created = productService.create(newProduct("Star Toy", 1L));

        Product updated = productService.update(created.getId(), newProduct("Comet Toy", 1L));

        assertEquals(created.getId(), updated.getId());
        assertEquals("Comet Toy", productService.findById(created.getId()).getName());
    }

    @Test
    void update_missing_throwsNotFound() {
        when(categoryService.exists(1L)).thenReturn(true);

        assertThrows(ProductNotFoundException.class,
                () -> productService.update(999L, newProduct("Star Toy", 1L)));
    }

    @Test
    void update_unknownCategory_throws() {
        when(categoryService.exists(1L)).thenReturn(true);
        when(categoryService.exists(99L)).thenReturn(false);
        Product created = productService.create(newProduct("Star Toy", 1L));

        assertThrows(CategoryNotFoundException.class,
                () -> productService.update(created.getId(), newProduct("Star Toy", 99L)));
    }

    // ---------- delete ----------
    @Test
    void delete_existing_removesProduct() {
        when(categoryService.exists(1L)).thenReturn(true);
        Product created = productService.create(newProduct("Star Toy", 1L));

        productService.delete(created.getId());

        assertThrows(ProductNotFoundException.class,
                () -> productService.findById(created.getId()));
    }

    @Test
    void delete_missing_throwsNotFound() {
        assertThrows(ProductNotFoundException.class, () -> productService.delete(999L));
    }
}