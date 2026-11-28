package com.cosmocats.marketplace.repository;

import com.cosmocats.marketplace.domain.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class ProductRepositoryIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    @Autowired
    private ProductRepository productRepository;

    private Product product(String name, Long categoryId) {
        return Product.builder().name(name).price(new BigDecimal("9.99"))
                .categoryId(categoryId).build();
    }

    @Test
    void save_and_findById() {
        Product saved = productRepository.saveAndFlush(product("Star Toy", 1L));
        assertNotNull(saved.getId());
        assertEquals("Star Toy", productRepository.findById(saved.getId()).orElseThrow().getName());
    }

    @Test
    void update_changesName() {
        Product saved = productRepository.saveAndFlush(product("Star Toy", 1L));
        saved.setName("Comet Toy");
        productRepository.saveAndFlush(saved);
        assertEquals("Comet Toy", productRepository.findById(saved.getId()).orElseThrow().getName());
    }

    @Test
    void delete_removesProduct() {
        Product saved = productRepository.saveAndFlush(product("Star Toy", 1L));
        productRepository.deleteById(saved.getId());
        assertFalse(productRepository.existsById(saved.getId()));
    }

    @Test
    void duplicateNameInSameCategory_violatesUniqueConstraint() {
        productRepository.saveAndFlush(product("Star Toy", 1L));
        assertThrows(DataIntegrityViolationException.class,
                () -> productRepository.saveAndFlush(product("Star Toy", 1L)));
    }

    @Test
    void sameNameInDifferentCategory_isAllowed() {
        productRepository.saveAndFlush(product("Star Toy", 1L));
        assertDoesNotThrow(() -> productRepository.saveAndFlush(product("Star Toy", 2L)));
    }
}