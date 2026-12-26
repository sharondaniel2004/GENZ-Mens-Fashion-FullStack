package com.genz.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI genzOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("GENZ Men's Fashion & Custom Stitching API")
                        .version("1.0.0")
                        .description("RESTful backend for GENZ (Coimbatore, Tamil Nadu, India) — Product Catalogue, Custom Stitching Appointments, Order Enquiries, Email Notifications, and JWT-protected Admin Dashboard.")
                        .contact(new Contact().name("GENZ").email("sharondaniel24@gmail.com")))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
