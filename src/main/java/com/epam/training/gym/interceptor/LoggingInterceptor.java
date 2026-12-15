package com.epam.training.gym.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Provides centralized REST request logging and transaction correlation.
 */
@Component
public class LoggingInterceptor implements HandlerInterceptor {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoggingInterceptor.class);

    private static final String TRANSACTION_ID = "transactionId";
    private static final String START_TIME = "requestStartTime";
    private static final String TRANSACTION_HEADER = "X-Transaction-Id";

    /**
     * Initializes request tracking before controller execution.
     * Generates a transaction ID, stores it in the MDC and records incoming request metadata.
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String transactionId = UUID.randomUUID().toString();

        // Associates the transaction ID with the current thread.
        MDC.put(TRANSACTION_ID, transactionId);
        request.setAttribute(START_TIME, System.nanoTime());
        response.setHeader(TRANSACTION_HEADER, transactionId);

        LOGGER.debug("Request received. method={}, endpoint={}, contentLength={}", request.getMethod(), getEndpoint(request), request.getContentLengthLong());

        return true;
    }

    /**
     * Logs the HTTP response status and request execution time.
     * Clears the MDC to prevent context leakage between requests.
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception exception) {

        try {
            long startTime = (long) request.getAttribute(START_TIME);

            long duration = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startTime);

            int status = response.getStatus();

            // Accounts for unresolved exceptions.
            if (exception != null && status < 400) {
                status = HttpStatus.INTERNAL_SERVER_ERROR.value();
            }

            HttpStatus httpStatus = HttpStatus.resolve(status);

            String message = httpStatus != null ? httpStatus.getReasonPhrase() : "Unknown HTTP status";

            String logMessage = "Request completed. method={}, endpoint={}, status={}, message={}, durationMs={}";

            if (status >= 500) {
                LOGGER.error(logMessage, request.getMethod(), getEndpoint(request), status, message, duration);

            } else if (status >= 400) {
                LOGGER.warn(logMessage, request.getMethod(), getEndpoint(request), status, message, duration);

            } else {
                LOGGER.info(logMessage, request.getMethod(), getEndpoint(request), status, message, duration);
            }

        } finally {
            // Prevents context leakage between reused server threads.
            MDC.remove(TRANSACTION_ID);
        }
    }

    /**
     * Retrieves the matched endpoint pattern instead of the actual URI
     * to avoid exposing sensitive path variable values.
     */
    private String getEndpoint(HttpServletRequest request) {
        // Logs the route template instead of sensitive path values.
        Object pattern = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        return pattern != null ? pattern.toString() : "unmatched";
    }
}