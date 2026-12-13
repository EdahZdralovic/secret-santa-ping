package com.secretsanta.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.util.Map;

public final class DatabaseUrlEnvironmentPostProcessor
   implements EnvironmentPostProcessor, Ordered {

   private static final String DATABASE_URL = "DATABASE_URL";
   private static final String DB_URL = "DB_URL";

   @Override
   public void postProcessEnvironment(
      ConfigurableEnvironment environment,
      SpringApplication application
   ) {
      String configuredUrl = environment.getProperty(DB_URL);
      if (configuredUrl == null || configuredUrl.isBlank()) {
         configuredUrl = environment.getProperty(DATABASE_URL);
      }

      if (configuredUrl == null || configuredUrl.isBlank()) {
         return;
      }

      String jdbcUrl = toJdbcUrl(configuredUrl.trim());
      if (!jdbcUrl.equals(configuredUrl.trim())) {
         environment.getPropertySources().addFirst(
            new MapPropertySource(
               "railwayDatabaseJdbcUrl",
               Map.of(DB_URL, jdbcUrl)
            )
         );
      }
   }

   private String toJdbcUrl(String url) {
      if (url.startsWith("postgres://")) {
         return "jdbc:postgresql://" + url.substring("postgres://".length());
      }
      if (url.startsWith("postgresql://")) {
         return "jdbc:postgresql://" + url.substring("postgresql://".length());
      }
      return url;
   }

   @Override
   public int getOrder() {
      return Ordered.HIGHEST_PRECEDENCE;
   }
}
