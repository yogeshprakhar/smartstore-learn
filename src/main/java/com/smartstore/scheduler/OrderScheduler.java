package com.smartstore.scheduler;

import com.smartstore.repository.OrderRepository;
import com.smartstore.enums.OrderStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * ============================================================
 *  SCHEDULED TASKS — Spring @Scheduled
 * ============================================================
 *
 *  Requires @EnableScheduling on the main application class.
 *
 *  @Scheduled variants:
 *
 *  fixedRate    → runs every N ms, measured from START of last run
 *                 (overlapping possible if task takes longer than interval)
 *
 *  fixedDelay   → runs every N ms, measured from END of last run
 *                 (no overlap — next run waits for previous to finish)
 *
 *  cron         → UNIX cron expression: "sec min hour day month weekday"
 *                 "0 0 2 * * ?"  → every day at 2:00 AM
 *                 "0 *\/15 * * * ?" → every 15 minutes
 *                 "0 0 9 ? * MON-FRI" → weekdays at 9:00 AM
 *
 *  initialDelay → wait this long before the FIRST execution
 *
 *  zone         → timezone (default = server timezone, always specify in prod!)
 *
 *  WARNING: @Scheduled runs on a single thread by default.
 *  Long tasks block other schedules. Use @Async on heavy tasks,
 *  or configure a TaskScheduler with a thread pool.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderScheduler {

    private final OrderRepository orderRepository;

    /**
     * Every 15 minutes: log how many pending orders exist.
     * fixedDelay ensures we wait for the previous run to finish.
     */
    @Scheduled(fixedDelay = 900_000, initialDelay = 60_000)
    public void logPendingOrderCount() {
        long count = orderRepository.countByStatus(OrderStatus.PENDING);
        log.info("⏰ [SCHEDULER] Pending orders: {}", count);
    }

    /**
     * Every day at 1:00 AM: auto-cancel orders stuck in PENDING for 24h.
     *
     * cron = "second minute hour day-of-month month day-of-week"
     *   0  1    *    *     *    → at 01:00:00 every day
     */
    @Scheduled(cron = "0 1 * * * ?", zone = "UTC")
    @Transactional
    public void autoExpireStaleOrders() {
        log.info("⏰ [SCHEDULER] Running stale order cleanup at {}", LocalDateTime.now());

        var staleOrders = orderRepository.findByStatus(OrderStatus.PENDING).stream()
                .filter(o -> o.getCreatedAt().isBefore(LocalDateTime.now().minusHours(24)))
                .toList();

        staleOrders.forEach(order -> {
            order.setStatus(OrderStatus.CANCELLED);
            log.info("  Auto-cancelled stale order: {}", order.getOrderNumber());
        });

        if (!staleOrders.isEmpty()) {
            orderRepository.saveAll(staleOrders);
            log.info("⏰ [SCHEDULER] Auto-cancelled {} stale orders", staleOrders.size());
        }
    }

    /**
     * Every day at 6:00 AM: log daily revenue summary.
     */
    @Scheduled(cron = "0 0 6 * * ?", zone = "UTC")
    @Transactional(readOnly = true)
    public void dailyRevenueSummary() {
        var totalRevenue = orderRepository.calculateTotalRevenue();
        long deliveredCount = orderRepository.countByStatus(OrderStatus.DELIVERED);
        log.info("📊 [DAILY SUMMARY] Total revenue: {} | Delivered orders: {}",
                totalRevenue, deliveredCount);
    }
}
