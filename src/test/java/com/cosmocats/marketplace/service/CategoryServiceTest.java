package com.cosmocats.marketplace.service;

import com.cosmocats.marketplace.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService service;

    @Test
    void exists_known_true() {
        when(categoryRepository.existsById(1L)).thenReturn(true);
        assertTrue(service.exists(1L));
    }

    @Test
    void exists_unknown_false() {
        when(categoryRepository.existsById(99L)).thenReturn(false);
        assertFalse(service.exists(99L));
    }
}