package com.smartstore.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * ============================================================
 *  OPENAPI / SWAGGER CONFIGURATION
 * ============================================================
 *
 *  Accessible at: http://localhost:8080/swagger-ui.html
 *
 *  @SecurityScheme → tells Swagger UI that our API uses JWT Bearer tokens.
 *  Users can click "Authorize" and paste their JWT to test secured endpoints.
 *
 *  @OpenAPIDefinition → metadata about the API (title, version, servers).
 */
@Configuration
@OpenAPIDefinition(
    info = @Info(
        title       = "SmartStore API",
        version     = "v1.0",
        description = "Comprehensive Spring Boot E-Commerce REST API",
        contact     = @Contact(name = "SmartStore Team", email = "dev@smartstore.com"),
        license     = @License(name = "MIT", url = "https://opensource.org/licenses/MIT")
    ),
    servers = {
        @Server(url = "http://localhost:8080", description = "Local Development"),
        @Server(url = "https://api.smartstore.com", description = "Production")
    },
    security = @SecurityRequirement(name = "bearerAuth")  // apply globally
)
@SecurityScheme(
    name         = "bearerAuth",
    description  = "JWT Authorization — enter your token (without 'Bearer ' prefix)",
    scheme       = "bearer",
    type         = SecuritySchemeType.HTTP,
    bearerFormat = "JWT",
    in           = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
    // Configuration done via annotations — no methods needed
}
