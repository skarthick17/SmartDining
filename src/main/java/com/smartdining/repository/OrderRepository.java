package com.smartdining.repository;

import com.smartdining.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("""
           SELECT o FROM Order o
           LEFT JOIN FETCH o.items i
           LEFT JOIN FETCH i.menuItem
           WHERE o.id = :id
           """)
    Optional<Order> findByIdWithItems(@Param("id") Long id);

    @Query("""
           SELECT DISTINCT o FROM Order o
           LEFT JOIN FETCH o.items i
           LEFT JOIN FETCH i.menuItem
           """)
    List<Order> findAllWithItems();

    @Query("""
           SELECT DISTINCT o FROM Order o
           LEFT JOIN FETCH o.items i
           LEFT JOIN FETCH i.menuItem
           WHERE o.customer.id = :customerId
           """)
    List<Order> findAllByCustomerIdWithItems(@Param("customerId") Long customerId);

    /**
     * ✅ Fetch ONLY today’s orders for the given email.
     * Uses date range: [CURDATE(), CURDATE() + 1 day).
     * DB already stores timestamps in Asia/Kolkata → no need for CONVERT_TZ().
     */
    @Query(value = """
           SELECT o.* 
           FROM orders o
           JOIN customer c ON o.customer_id = c.id
           WHERE c.email = :email
             AND o.created_at >= CURDATE()
             AND o.created_at < CURDATE() + INTERVAL 1 DAY
           ORDER BY o.created_at DESC
           """, nativeQuery = true)
    List<Order> findTodayOrdersByEmail(@Param("email") String email);
}
