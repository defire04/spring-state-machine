package com.ua.springstatemachine.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Banking Transfer Microservice API",
        version = "1.0.0",
        description = "Microservice for processing banking transfers using Spring State Machine",
        contact = @Contact(
            name = "Test Development Team",
            email = "dev@test.ua"
        )
    ),
    servers = @Server(url = "http://localhost:8080", description = "Development Server")
)
public class SwaggerConfig {
}