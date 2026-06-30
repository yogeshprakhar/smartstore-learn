package com.smartstore.entity;

import com.smartstore.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================
 *  ORDER ENTITY
 * ============================================================
 *
 *  Demonstrates:
 *  - @ManyToOne (Order → User)
 *  - @OneToMany with CascadeType.ALL + orphanRemoval (Order → OrderItems)
 *  - @Enumerated for order status state machine
 *  - @Embedded for value objects (ShippingAddress)
 */
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String orderNumber;      // e.g. "ORD-20240101-001"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // CascadeType.ALL → persist/delete OrderItems along with Order
    // orphanRemoval = true → delete OrderItem if removed from this list
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<OrderItem> orderItems = new ArrayList<>();

    // @Embedded → ShippingAddress columns live in the orders table
    @Embedded
    private ShippingAddress shippingAddress;

    @Column(length = 500)
    private String notes;

    public void addOrderItem(OrderItem item) {
        orderItems.add(item);
        item.setOrder(this);
    }
}
