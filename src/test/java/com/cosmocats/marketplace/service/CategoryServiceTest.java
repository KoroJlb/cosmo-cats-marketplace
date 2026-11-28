package com.cosmocats.marketplace.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CategoryServiceTest {

    private final CategoryService service = new CategoryService();

    @Test
    void exists_knownId_true() {
        assertTrue(service.exists(1L));
    }

    @Test
    void exists_unknownId_false() {
        assertFalse(service.exists(99999L));
    }
}