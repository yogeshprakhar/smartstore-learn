package com.smartstore.event;

import com.smartstore.entity.Order;
import com.smartstore.entity.User;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * ============================================================
 *  APPLICATION EVENTS — Spring Event System
 * ============================================================
 *
 *  Spring's event system implements the Observer pattern:
 *  - Publisher fires an event (without knowing who listens)
 *  - Listeners react to events (decoupled from publisher)
 *
 *  Why use events instead of direct method calls?
 *  → DECOUPLING: OrderService doesn't need to know about EmailService.
 *    It just fires "OrderPlacedEvent" and any number of listeners can react.
 *
 *  Event types:
 *  - Synchronous (default): listener runs in same thread as publisher
 *  - Asynchronous (@Async on listener): listener runs on separate thread
 *
 *  Flow:
 *    OrderService → applicationEventPublisher.publishEvent(new OrderPlacedEvent(...))
 *    EmailListener ← @EventListener → sendConfirmationEmail()
 */

// ─────────────────────────────────────────────
//  Order Placed Event
// ─────────────────────────────────────────────
@Getter
public class OrderPlacedEvent extends ApplicationEvent {

    private final Order order;
    private final User user;

    public OrderPlacedEvent(Object source, Order order, User user) {
        super(source);
        this.order = order;
        this.user = user;
    }
}
