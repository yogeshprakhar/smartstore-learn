package com.smartstore.event;

import com.smartstore.entity.User;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * ============================================================
 *  EVENT LISTENERS
 * ============================================================
 *
 *  @EventListener        → fires immediately when event is published.
 *
 *  @TransactionalEventListener(phase = AFTER_COMMIT)
 *    → fires ONLY after the DB transaction commits successfully.
 *    → CRITICAL for email/notification: don't send email if the
 *       order transaction rolled back (DB and email must stay in sync).
 *
 *  @Async → runs the listener on the async thread pool (non-blocking).
 *    Combined with @TransactionalEventListener, the email is sent
 *    asynchronously AFTER the transaction commits — perfect pattern.
 */

@Getter
public class UserRegisteredEvent extends ApplicationEvent {

    private final User user;

    public UserRegisteredEvent(Object source, User user) {
        super(source);
        this.user = user;
    }
}
