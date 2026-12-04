package com.cosmocats.marketplace.repository;

import com.cosmocats.marketplace.domain.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}