package com.secretsanta.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import java.time.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.assertj.core.api.Assertions.assertThat;

class AuthRateLimitFilterTest {
   @Test
   void limitsAttemptsPerConnectionAndResetsAfterWindow() throws Exception {
      var now = new java.util.concurrent.atomic.AtomicLong(0);
      Clock clock = new Clock() {
         public ZoneId getZone() { return ZoneOffset.UTC; }
         public Clock withZone(ZoneId zone) { return this; }
         public Instant instant() { return Instant.ofEpochMilli(now.get()); }
      };
      var filter = new AuthRateLimitFilter(clock, 2, Duration.ofMinutes(1));
      var calls = new AtomicInteger();
      for (int i = 0; i < 3; i++) {
         var request = request("127.0.0.1", "/api/auth/login");
         request.addHeader("X-Forwarded-For", "client-" + i);
         var response = new MockHttpServletResponse();
         filter.doFilter(request, response, (req, res) -> calls.incrementAndGet());
         assertThat(response.getStatus()).isEqualTo(i == 2 ? 429 : 200);
         if (i == 2) assertThat(response.getHeader("Retry-After")).isEqualTo("60");
      }
      filter.doFilter(request("127.0.0.2", "/api/auth/register"), new MockHttpServletResponse(), (req, res) -> calls.incrementAndGet());
      now.set(60_000);
      filter.doFilter(request("127.0.0.1", "/api/auth/login"), new MockHttpServletResponse(), (req, res) -> calls.incrementAndGet());
      assertThat(calls.get()).isEqualTo(4);
   }

   @Test
   void doesNotLimitOtherEndpoints() throws Exception {
      var filter = new AuthRateLimitFilter(Clock.systemUTC(), 1, Duration.ofMinutes(1));
      var calls = new AtomicInteger();
      for (int i = 0; i < 3; i++) {
         filter.doFilter(request("127.0.0.1", "/api/other"), new MockHttpServletResponse(), (req, res) -> calls.incrementAndGet());
      }
      assertThat(calls.get()).isEqualTo(3);
   }

   private MockHttpServletRequest request(String address, String path) {
      var request = new MockHttpServletRequest("POST", path);
      request.setServletPath(path);
      request.setRemoteAddr(address);
      return request;
   }
}
