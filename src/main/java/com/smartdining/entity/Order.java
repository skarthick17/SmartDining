package com.smartdining.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders") // avoid reserved keyword
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double totalPrice;

    @Column(nullable = false)
    private String status; // default set in lifecycle hook

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @OneToMany(
        mappedBy = "order",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<OrderItem> items = new ArrayList<>();

    // Track created timestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // --- Lifecycle hooks ---
    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.status == null) {
            this.status = "Preparing";
        }
        applyBackRefs();
        recalcTotal();
    }

    @PreUpdate
    protected void onUpdate() {
        applyBackRefs();
        recalcTotal();
    }

    private void applyBackRefs() {
        for (OrderItem i : items) {
            i.setOrder(this);
        }
    }

    // --- helper methods ---
    public void addItem(OrderItem item) {
        if (item != null) {
            this.items.add(item);
            item.setOrder(this);
            recalcTotal();
        }
    }

    public void removeItem(OrderItem item) {
        if (item != null && this.items.remove(item)) {
            item.setOrder(null);
            recalcTotal();
        }
    }

    private void recalcTotal() {
        this.totalPrice = this.items.stream()
                .mapToDouble(i -> (i.getMenuItem() != null ? i.getMenuItem().getPrice() : 0) * i.getQuantity())
                .sum();
    }

    // --- getters & setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) {
        this.items = (items != null ? items : new ArrayList<>());
        applyBackRefs();
        recalcTotal();
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
