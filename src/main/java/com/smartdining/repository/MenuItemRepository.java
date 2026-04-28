package com.smartdining.repository;

import com.smartdining.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    // ✅ search by keyword (dish name only)
    List<MenuItem> findByNameContainingIgnoreCase(String keyword);
}
