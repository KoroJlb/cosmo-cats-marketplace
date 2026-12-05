package com.cosmocats.marketplace.repository;

import com.cosmocats.marketplace.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}