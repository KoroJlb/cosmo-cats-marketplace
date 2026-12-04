package com.cosmocats.marketplace.service;

import com.cosmocats.marketplace.domain.Category;
import com.cosmocats.marketplace.domain.Product;
import com.cosmocats.marketplace.exception.CategoryNotFoundException;
import com.cosmocats.marketplace.exception.ProductNotFoundException;
import com.cosmocats.marketplace.repository.CategoryRepository;
import com.cosmocats.marketplace.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;

    private Category category(Long id) {
        return Category.builder().id(id).name("Cat").build();
    }

    private Product product(Long id, Long categoryId) {
        return Product.builder().id(id).name("Star Toy")
                .price(new BigDecimal("9.99")).category(category(categoryId)).build();
    }

    @Test
    void findAll_returnsContentOfRequestedPage() {
        when(productRepository.findAll(any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(product(1L, 1L))));

        assertEquals(1, productService.findAll(0, 10).size());
    }

    @Test
    void count_delegatesToRepository() {
        when(productRepository.count()).thenReturn(5L);

        assertEquals(5L, productService.count());
    }

    @Test
    void findById_existing_returnsProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product(1L, 1L)));

        assertEquals(1L, productService.findById(1L).getId());
    }

    @Test
    void findById_missing_throwsNotFound() {
        when(productRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.findById(9L));
    }

    @Test
    void create_existingCategory_savesProduct() {
        Product input = product(null, 1L);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category(1L)));
        when(productRepository.save(input)).thenReturn(product(1L, 1L));

        assertEquals(1L, productService.create(input).getId());
    }

    @Test
    void create_unknownCategory_throwsAndDoesNotSave() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class,
                () -> productService.create(product(null, 99L)));
        verify(productRepository, never()).save(any());
    }

    @Test
    void update_existing_savesWithGivenId() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category(1L)));
        when(productRepository.existsById(1L)).thenReturn(true);
        when(productRepository.save(any(Product.class))).thenAnswer(i -> i.getArgument(0));

        assertEquals(1L, productService.update(1L, product(null, 1L)).getId());
    }

    @Test
    void update_missingProduct_throwsNotFound() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category(1L)));
        when(productRepository.existsById(9L)).thenReturn(false);

        assertThrows(ProductNotFoundException.class,
                () -> productService.update(9L, product(null, 1L)));
    }

    @Test
    void update_unknownCategory_throws() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class,
                () -> productService.update(1L, product(null, 99L)));
    }

    @Test
    void delete_existing_deletes() {
        when(productRepository.existsById(1L)).thenReturn(true);

        productService.delete(1L);

        verify(productRepository).deleteById(1L);
    }

    @Test
    void delete_missing_throwsNotFound() {
        when(productRepository.existsById(9L)).thenReturn(false);

        assertThrows(ProductNotFoundException.class, () -> productService.delete(9L));
    }
}