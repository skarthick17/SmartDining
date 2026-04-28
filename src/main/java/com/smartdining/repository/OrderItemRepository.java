package com.smartdining.repository;

import com.smartdining.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;


// OrderItemRepository.java
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {}

