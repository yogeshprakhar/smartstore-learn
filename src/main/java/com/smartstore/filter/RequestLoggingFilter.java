package com.smartstore.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.io.IOException;
import java.util.UUID;

/**
 * ============================================================
 *  REQUEST LOGGING FILTER — Servlet Filter
 * ============================================================
 *
 *  A Servlet Filter runs for every HTTP request, even before
 *  Spring's DispatcherServlet. Great for:
 *  - Logging request/response details
 *  - Adding request IDs (tracing)
 *  - Rate limiting
 *  - CORS headers
 *
 *  @Component → Spring registers it as a bean and auto-adds it to the filter chain
 *  @Order(1)  → runs first among all filters (lower = earlier)
 *
 *  vs OncePerRequestFilter (Spring's base class):
 *  - Plain Filter: raw Servlet API, runs even for non-Spring requests
 *  - OncePerRequestFilter: Spring-aware, guaranteed single execution per request
 *
 *  This filter:
 *  1. Generates a unique X-Request-ID for tracing across microservices
 *  2. Logs incoming request (method + URI)
 *  3. Measures response time
 *  4. Logs response status + duration
 */
@Component
@Order(1)
@Slf4j
public class RequestLoggingFilter implements Filter {

    @Override
    public void doFilter(
            ServletRequest servletRequest,
            ServletResponse servletResponse,
            FilterChain chain
    ) throws IOException, ServletException {

        HttpServletRequest  request  = (HttpServletRequest)  servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        // Generate a unique ID for this request (useful for distributed tracing)
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        response.setHeader("X-Request-ID", requestId);

        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        log.info("[{}] → {} {}", requestId, request.getMethod(), request.getRequestURI());

        try {
            chain.doFilter(request, response);    // proceed to next filter / controller
        } finally {
            stopWatch.stop();
            log.info("[{}] ← {} {} {}ms",
                    requestId,
                    response.getStatus(),
                    request.getRequestURI(),
                    stopWatch.getTotalTimeMillis());
        }
    }
}
