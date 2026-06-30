package com.smartstore.service;

import com.smartstore.dto.request.OrderRequest;
import com.smartstore.dto.response.OrderResponse;
import com.smartstore.dto.response.PageResponse;
import com.smartstore.entity.*;
import com.smartstore.enums.OrderStatus;
import com.smartstore.event.OrderPlacedEvent;
import com.smartstore.exception.BusinessException;
import com.smartstore.exception.InsufficientStockException;
import com.smartstore.exception.ResourceNotFoundException;
import com.smartstore.mapper.OrderMapper;
import com.smartstore.repository.OrderRepository;
import com.smartstore.repository.ProductRepository;
import com.smartstore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ============================================================
 *  ORDER SERVICE
 * ============================================================
 *
 *  Demonstrates:
 *  1. @Transactional isolation levels — preventing race conditions
 *  2. Pessimistic locking concept (stock decrement)
 *  3. Optimistic locking (Product @Version field)
 *  4. ApplicationEventPublisher — decoupled event firing
 *  5. SecurityContextHolder — getting the current user
 *  6. Complex business logic — order state machine
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderMapper orderMapper;
    private final ApplicationEventPublisher eventPublisher;

    private static final AtomicInteger orderCounter = new AtomicInteger(0);

    /**
     * Place an order.
     *
     * @Transactional(isolation = REPEATABLE_READ):
     *   - Prevents "phantom reads" — ensures stock we read doesn't change mid-transaction.
     *   - Combined with @Version on Product (Optimistic Locking):
     *     if two users buy the last item simultaneously, one will get
     *     OptimisticLockException → retry or return "out of stock" error.
     *
     * Isolation levels (from weakest to strongest):
     *   READ_UNCOMMITTED → dirty reads possible (never use)
     *   READ_COMMITTED   → default in most DBs (dirty reads prevented)
     *   REPEATABLE_READ  → same row read twice = same data (phantom reads possible)
     *   SERIALIZABLE     → full isolation (slowest, rarely needed)
     */
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public OrderResponse placeOrder(OrderRequest request) {
        // 1. Resolve current authenticated user
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // 2. Build Order entity
        Order order = Order.builder()
                .orderNumber(generateOrderNumber())
                .user(user)
                .shippingAddress(buildShippingAddress(request.getShippingAddress()))
                .notes(request.getNotes())
                .build();

        // 3. Process each line item
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", itemRequest.getProductId()));

            // Stock check — throws if insufficient
            if (product.getStockQuantity() < itemRequest.getQuantity()) {
                throw new InsufficientStockException(
                        product.getName(),
                        product.getStockQuantity(),
                        itemRequest.getQuantity()
                );
            }

            // Decrement stock (Hibernate will UPDATE with version check)
            product.setStockQuantity(product.getStockQuantity() - itemRequest.getQuantity());

            // Snapshot price at order time (not live price — prices change!)
            OrderItem item = OrderItem.builder()
                    .product(product)
                    .quantity(itemRequest.getQuantity())
                    .unitPrice(product.getPrice())
                    .build();

            order.addOrderItem(item);
            totalAmount = totalAmount.add(item.getSubtotal());
        }

        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatus.CONFIRMED);

        Order savedOrder = orderRepository.save(order);
        log.info("Order placed: {} for user: {}, total: {}",
                savedOrder.getOrderNumber(), email, totalAmount);

        // 4. Publish event — email sent asynchronously AFTER TX commits
        eventPublisher.publishEvent(new OrderPlacedEvent(this, savedOrder, user));

        return orderMapper.toResponse(savedOrder);
    }

    public PageResponse<OrderResponse> getUserOrders(int page, int size) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow();

        var pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        var orderPage = orderRepository.findByUserId(user.getId(), pageable);
        return PageResponse.from(orderPage.map(orderMapper::toResponse));
    }

    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
        ensureOwnerOrAdmin(order);
        return orderMapper.toResponse(order);
    }

    /**
     * Cancel an order — demonstrates the state machine pattern.
     * Only PENDING or CONFIRMED orders can be cancelled.
     */
    @Transactional
    public OrderResponse cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));

        ensureOwnerOrAdmin(order);

        if (!order.getStatus().equals(OrderStatus.PENDING)
                && !order.getStatus().equals(OrderStatus.CONFIRMED)) {
            throw new BusinessException(
                    "Cannot cancel order in status: " + order.getStatus() +
                    ". Only PENDING or CONFIRMED orders can be cancelled.");
        }

        // Restore stock for each item
        order.getOrderItems().forEach(item -> {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
        });

        order.setStatus(OrderStatus.CANCELLED);
        log.info("Order cancelled: {}", order.getOrderNumber());
        return orderMapper.toResponse(order);
    }

    // ── Helpers ───────────────────────────────────────────────────

    private String generateOrderNumber() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return "ORD-" + datePart + "-" + String.format("%04d", orderCounter.incrementAndGet());
    }

    private ShippingAddress buildShippingAddress(OrderRequest.ShippingAddressRequest req) {
        return ShippingAddress.builder()
                .street(req.getStreet())
                .city(req.getCity())
                .state(req.getState())
                .zipCode(req.getZipCode())
                .country(req.getCountry())
                .build();
    }

    private void ensureOwnerOrAdmin(Order order) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && !order.getUser().getEmail().equals(email)) {
            throw new com.smartstore.exception.BusinessException("You don't own this order");
        }
    }
}
