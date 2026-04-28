package com.smartdining.repository;

import com.smartdining.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // ✅ Since email is unique, return single customer
    Optional<Customer> findByEmail(String email);
}
