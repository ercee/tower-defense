package edu.akdenizcse5051.towerdefense.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Metadata for the generated OpenAPI document (Swagger UI at /swagger-ui.html). */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI gameOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Tower Defense Engine API")
                .version("2.0")
                .description("Local game engine for the CSE5051 term project. The client "
                        + "drives time with POST /api/game/tick; every mutating call "
                        + "returns the full snapshot. Errors use { \"error\": \"...\" } "
                        + "with 400 (bad input), 404 (unknown tower), 409 (rule conflict)."));
    }
}
