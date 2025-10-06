package com.careerconnect.config;

import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;

@OpenAPIDefinition(
        info = @Info(
                title = "CareerConnect App for Job Seakers",
                version = "1.0",
                description = """
                        OpenAPI documentation for CareerConnect app.
                        **Test user list for development:** [View here](https://docs.google.com/document/d/1sg7YWOT_y_XObO8B5kHeOCY6k2UO_M8Xb5jUz64iK_Q/edit?usp=sharing    )
                        """
        ),
        security = {@SecurityRequirement(name = "bearerAuth")},
        servers = {
                @Server(url = "http://localhost:9000", description = "Local Server"),

        }
)
@SecurityScheme(
        name = "bearerAuth",
        description = "JWT authentication",
        scheme = "bearer",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER
)
@Configuration
public class OpenApiConfig {
}

