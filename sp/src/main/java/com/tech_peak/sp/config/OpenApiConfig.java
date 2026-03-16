package com.tech_peak.sp.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("School Peak - Super Admin API")
                        .version("1.0")
                        .description("""
                                Super Admin Module API for managing tenants, subscriptions, and platform settings.
                                
                                ## Authentication
                                All endpoints require JWT authentication. Use the `/api/v1/super-admin/auth/login` 
                                endpoint to obtain an access token.
                                
                                ## Rate Limiting
                                - Read operations: 100 requests/minute
                                - Write operations: 20 requests/minute
                                """)
                        .contact(new Contact()
                                .name("School Peak Team")
                                .email("support@schoolpeak.com")
                                .url("https://schoolpeak.com"))
                        .license(new License()
                                .name("Proprietary")
                                .url("https://schoolpeak.com/licenses")))
                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
                .components(new Components()
                        .addSecuritySchemes("Bearer Authentication",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Enter JWT token with Bearer prefix")));
    }
}
