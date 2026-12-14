package com.dentalcloud.api;

import java.util.Objects;
import org.flywaydb.core.Flyway;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DentalCloudApplication {
  public static void main(String[] args) {
    if (args.length == 1 && "--migrate-only".equals(args[0])) {
      var url = Objects.requireNonNull(System.getenv("MIGRATION_URL"), "Falta MIGRATION_URL");
      if (!url.matches("jdbc:postgresql://(localhost|127[.]0[.]0[.]1)[:/].*")
          && !url.matches(".*[?&]sslmode=verify-full(&.*)?"))
        throw new IllegalArgumentException("Se requiere sslmode=verify-full");
      Flyway.configure()
          .dataSource(
              url,
              Objects.requireNonNull(System.getenv("MIGRATION_USER")),
              Objects.requireNonNull(System.getenv("MIGRATION_PASSWORD")))
          .defaultSchema("dental")
          .schemas("dental")
          .locations("classpath:db/migration")
          .load()
          .migrate();
      return;
    }
    SpringApplication.run(DentalCloudApplication.class, args);
  }
}
