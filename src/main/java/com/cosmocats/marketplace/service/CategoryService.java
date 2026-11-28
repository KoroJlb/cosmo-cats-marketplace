package com.cosmocats.marketplace.service;

import com.cosmocats.marketplace.domain.Category;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    private final Map<Long, Category> categories = List.of(
            Category.builder().id(1L).name("Toys").build(),
            Category.builder().id(2L).name("Food").build()
    ).stream().collect(Collectors.toMap(Category::getId, Function.identity()));

    public boolean exists(Long id) {
        return categories.containsKey(id);
    }
}