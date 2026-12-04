package com.cosmocats.marketplace.repository;

import com.cosmocats.marketplace.domain.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class ProductRepositoryIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    @Autowired ProductRepository productRepository;
    @Autowired CategoryRepository categoryRepository;
    @Autowired CustomerRepository customerRepository;
    @Autowired OrderRepository orderRepository;
    @Autowired EntityManager em;

    private Category category(long id) {
        return categoryRepository.findById(id).orElseThrow();
    }

    private Product product(String name, Category category) {
        return Product.builder().name(name).price(new BigDecimal("9.99"))
                .category(category).build();
    }

    @Test
    void save_and_findById() {
        Product saved = productRepository.saveAndFlush(product("Star Toy", category(1)));
        assertEquals("Star Toy", productRepository.findById(saved.getId()).orElseThrow().getName());
    }

    @Test
    void update_changesName() {
        Product saved = productRepository.saveAndFlush(product("Star Toy", category(1)));
        saved.setName("Comet Toy");
        productRepository.saveAndFlush(saved);
        assertEquals("Comet Toy", productRepository.findById(saved.getId()).orElseThrow().getName());
    }

    @Test
    void delete_removesProduct() {
        Product saved = productRepository.saveAndFlush(product("Star Toy", category(1)));
        productRepository.deleteById(saved.getId());
        assertFalse(productRepository.existsById(saved.getId()));
    }

    @Test
    void duplicateNameInSameCategory_violatesUniqueConstraint() {
        productRepository.saveAndFlush(product("Star Toy", category(1)));
        assertThrows(DataIntegrityViolationException.class,
                () -> productRepository.saveAndFlush(product("Star Toy", category(1))));
    }

    @Test
    void sameNameInDifferentCategory_isAllowed() {
        productRepository.saveAndFlush(product("Star Toy", category(1)));
        assertDoesNotThrow(() -> productRepository.saveAndFlush(product("Star Toy", category(2))));
    }

    @Test
    void unknownCategory_violatesForeignKey() {
        Category ghost = Category.builder().id(99999L).name("Ghost").build();
        assertThrows(Exception.class,
                () -> productRepository.saveAndFlush(product("Star Toy", ghost)));
    }

    @Test
    void findAll_twoPages_doNotOverlap() {
        for (int i = 1; i <= 4; i++) {
            productRepository.save(product("Star Item " + i, category(1)));
        }
        productRepository.flush();

        List<Long> first = productRepository.findAll(PageRequest.of(0, 2, Sort.by("id")))
                .map(Product::getId).getContent();
        List<Long> second = productRepository.findAll(PageRequest.of(1, 2, Sort.by("id")))
                .map(Product::getId).getContent();

        assertEquals(2, first.size());
        assertEquals(2, second.size());
        Set<Long> common = new HashSet<>(first);
        common.retainAll(second);
        assertTrue(common.isEmpty());
    }

    @Test
    void order_findByNaturalId_orderNumber() {
        Customer customer = customerRepository.save(
                Customer.builder().email("cat@cosmo.market").name("Cat").build());
        Order order = Order.builder().orderNumber("ORD-001").customer(customer)
                .status(OrderStatus.NEW).totalPrice(new BigDecimal("19.98"))
                .createdAt(Instant.now()).build();
        order.addItem(OrderItem.builder()
                .product(productRepository.saveAndFlush(product("Star Toy", category(1))))
                .quantity(2).build());
        orderRepository.saveAndFlush(order);

        Order found = orderRepository.findByOrderNumber("ORD-001").orElseThrow();
        assertEquals(1, found.getItems().size());
    }

    @Test
    void order_duplicateOrderNumber_violatesUniqueConstraint() {
        Customer customer = customerRepository.save(
                Customer.builder().email("dog@cosmo.market").name("Dog").build());
        orderRepository.saveAndFlush(newOrder("ORD-777", customer));
        assertThrows(DataIntegrityViolationException.class,
                () -> orderRepository.saveAndFlush(newOrder("ORD-777", customer)));
    }

    private Order newOrder(String number, Customer customer) {
        return Order.builder().orderNumber(number).customer(customer)
                .status(OrderStatus.NEW).totalPrice(BigDecimal.TEN)
                .createdAt(Instant.now()).build();
    }
    @Autowired
    org.springframework.transaction.PlatformTransactionManager txManager;

    @Test
    @org.springframework.transaction.annotation.Transactional(
            propagation = org.springframework.transaction.annotation.Propagation.NOT_SUPPORTED)
    void rollback_leavesNothingBehind() {
        var tx = new org.springframework.transaction.support.TransactionTemplate(txManager);
        long before = productRepository.count();

        assertThrows(RuntimeException.class, () -> tx.executeWithoutResult(status -> {
            productRepository.saveAndFlush(product("Rollback Star", category(1)));
            throw new RuntimeException("force rollback");
        }));

        assertEquals(before, productRepository.count());
    }
}