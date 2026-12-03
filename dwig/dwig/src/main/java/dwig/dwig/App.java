package dwig.dwig;

import org.springframework.context.annotation.Configuration;

/**
 * Module marker configuration for Dwig's Solar Estimation Engine.
 * Note: The single Spring Boot application entry point resides in the riya module.
 */
@Configuration
public class App {
    public static final String MODULE_NAME = "dwig-solar-estimation";
}
