package com.oned.hostelmess.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/** Swagger / OpenAPI documentation, available at /swagger-ui.html */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Hostel-Mess API",
                version = "1.0.0",
                description = "REST API of the Hostel Mess Management System. "
                        + "Call POST /api/auth/login, copy the token and press Authorize."),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
