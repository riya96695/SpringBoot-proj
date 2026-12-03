package riya.riya;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Unified Spring Boot application entry point combining dwig, dev, priyanka, and riya modules.
 */
@SpringBootApplication(scanBasePackages = {"riya.riya", "dwig.dwig", "dev.dev", "priyanka.priyanka"})
@EntityScan(basePackages = {"riya.riya", "dwig.dwig", "dev.dev", "priyanka.priyanka"})
@EnableJpaRepositories(basePackages = {"riya.riya", "dwig.dwig", "dev.dev", "priyanka.priyanka"})
public class SolarLeadEngineApplication {

    public static void main(String[] args) {
        SpringApplication.run(SolarLeadEngineApplication.class, args);
    }
}
