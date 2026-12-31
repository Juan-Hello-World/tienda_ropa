package pe.edu.textil.cloth_shop_api.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final long WINDOW_MS = 60_000L;
    private final Map<String, WindowCounter> counters = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();
        String method = request.getMethod();

        int limit = -1;
        if ("POST".equalsIgnoreCase(method) && "/api/v1/auth/login".equals(path)) {
            limit = 15;
        } else if ("POST".equalsIgnoreCase(method) && "/api/v1/orders".equals(path)) {
            limit = 10;
        } else if ("POST".equalsIgnoreCase(method) && "/api/v1/auth/forgot-password".equals(path)){
            limit = 3;
        }

        if (limit > 0) {
            String key = extractClientIp(request) + ":" + path;
            if (!allowRequest(key, limit)) {
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.setHeader("Retry-After", "60");
                response.getWriter().write(
                        "{\"status\":429,\"message\":\"Demasiadas peticiones. Intenta nuevamente en 1 minuto.\"}"
                );
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean allowRequest(String key, int maxRequests) {
        long now = Instant.now().toEpochMilli();
        WindowCounter counter = counters.compute(key, (k, existing) -> {
            if (existing == null || now - existing.windowStart >= WINDOW_MS) {
                return new WindowCounter(now);
            }
            return existing;
        });
        return counter.count.incrementAndGet() <= maxRequests;
    }

    @Value("${app.rate-limit.trust-proxy:false}")
    private boolean trustProxy;

    @Scheduled(fixedRate = 60_000L)
    public void purgeExpiredCounters(){
        long now = Instant.now().toEpochMilli();
        counters.entrySet().removeIf(entry -> now - entry.getValue().windowStart >= WINDOW_MS);
    }

    private String extractClientIp(HttpServletRequest request) {
        if (trustProxy) {
            String cfIp = request.getHeader("CF-Connecting-IP");
            if (cfIp != null && !cfIp.isBlank()) {
                return cfIp.trim();
            }

            String forwarded = request.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                return forwarded.split(",")[0].trim();
            }
        }
        return request.getRemoteAddr();
    }

    private static class WindowCounter {
        final long windowStart;
        final AtomicInteger count = new AtomicInteger(0);

        WindowCounter(long windowStart) {
            this.windowStart = windowStart;
        }
    }
}