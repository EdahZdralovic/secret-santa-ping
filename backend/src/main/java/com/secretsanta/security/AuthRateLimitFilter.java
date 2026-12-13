package com.secretsanta.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class AuthRateLimitFilter extends OncePerRequestFilter {

   private static final int MAX_CLIENTS = 10_000;
   private final Map<String, AttemptWindow> attempts = new HashMap<>();
   private final Set<String> paths;
   private final Clock clock;
   private final int maxAttempts;
   private final Duration window;

   public AuthRateLimitFilter(Clock clock, int maxAttempts, Duration window) {
      this(clock, maxAttempts, window, Set.of("/api/auth/login", "/api/auth/register"));
   }

   public AuthRateLimitFilter(Clock clock, int maxAttempts, Duration window, Set<String> paths) {
      this.paths = Set.copyOf(paths);
      if (maxAttempts < 1 || window.isZero() || window.isNegative()) {
         throw new IllegalArgumentException("Rate limit settings must be positive");
      }
      this.clock = clock;
      this.maxAttempts = maxAttempts;
      this.window = window;
   }

   @Override
   protected boolean shouldNotFilter(HttpServletRequest request) {
      String path = request.getServletPath();
      return !"POST".equals(request.getMethod()) ||
         !paths.contains(path);
   }

   @Override
   protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
      // Use the connection address; untrusted forwarding headers must not bypass the limit.
      long retryAfter = reserveAttempt(request.getRemoteAddr());
      if (retryAfter > 0) {
         response.setStatus(429);
         response.setHeader("Retry-After", Long.toString(retryAfter));
         response.setContentType("application/problem+json");
         response.getWriter().write("{\"title\":\"Too Many Requests\",\"status\":429,\"detail\":\"Too many requests. Try again later.\"}");
         return;
      }
      chain.doFilter(request, response);
   }

   private synchronized long reserveAttempt(String client) {
      long now = clock.millis();
      attempts.values().removeIf(value -> value.expiresAt() <= now);
      AttemptWindow current = attempts.get(client);
      if (current == null) {
         if (attempts.size() >= MAX_CLIENTS) {
            return Math.max(1, window.toSeconds());
         }
         attempts.put(client, new AttemptWindow(1, now + window.toMillis()));
         return 0;
      }
      if (current.count() >= maxAttempts) {
         return Math.max(1, (current.expiresAt() - now + 999) / 1000);
      }
      attempts.put(client, new AttemptWindow(current.count() + 1, current.expiresAt()));
      return 0;
   }

   private record AttemptWindow(int count, long expiresAt) {}
}
