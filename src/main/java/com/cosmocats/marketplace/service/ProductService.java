package com.cosmocats.marketplace.service;

import com.cosmocats.marketplace.domain.Product;
import com.cosmocats.marketplace.exception.CategoryNotFoundException;
import com.cosmocats.marketplace.exception.ProductNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProductService {

    private final Map<Long, Product> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);
    private final CategoryService categoryService;

    public ProductService(CategoryService categoryService) {
        this.categoryService = categoryService;

        // mock-дані
        create(Product.builder()
                .name("Antigravity Star Yarn")
                .description("Yarn ball that floats in zero gravity")
                .price(new BigDecimal("19.99"))
                .categoryId(1L)
                .build());
        create(Product.builder()
                .name("Cosmic Galaxy Milk")
                .description("Milk from the Andromeda dairy")
                .price(new BigDecimal("7.50"))
                .categoryId(2L)
                .build());
        create(Product.builder()
                .name("Comet Scratching Post")
                .description("Scratching post made of comet dust")
                .price(new BigDecimal("42.00"))
                .categoryId(1L)
                .build());
    }

    public List<Product> findAll(int page, int size) {
        List<Product> all = new ArrayList<>(storage.values());
        all.sort(Comparator.comparing(Product::getId));

        long from = (long) page * size;
        if (from >= all.size()) {
            return List.of();
        }
        int to = (int) Math.min(from + size, all.size());
        return all.subList((int) from, to);
    }

    public long count() {
        return storage.size();
    }

    public Product findById(Long id) {
        Product product = storage.get(id);
        if (product == null) {
            throw new ProductNotFoundException(id);
        }
        return product;
    }

    public Product create(Product product) {
        requireCategory(product.getCategoryId());
        long id = idGenerator.incrementAndGet();
        product.setId(id);
        storage.put(id, product);
        return product;
    }

    public Product update(Long id, Product product) {
        requireCategory(product.getCategoryId());
        Product updated = storage.computeIfPresent(id, (key, existing) -> {
            product.setId(key);
            return product;
        });
        if (updated == null) {
            throw new ProductNotFoundException(id);
        }
        return updated;
    }

    public void delete(Long id) {
        if (storage.remove(id) == null) {
            throw new ProductNotFoundException(id);
        }
    }

    private void requireCategory(Long categoryId) {
        if (!categoryService.exists(categoryId)) {
            throw new CategoryNotFoundException(categoryId);
        }
    }
}