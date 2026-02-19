package com.josedavid.franchise_api.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI franchiseApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Franchise Management API")
                        .description("""
                                Reactive REST API built with Spring WebFlux.
                                
                                Features:
                                - Franchise management
                                - Branch management
                                - Product inventory management
                                - Top-stock analytics per branch
                                
                                Architecture:
                                - Spring Boot WebFlux (Reactive)
                                - DynamoDB (Single Table Design)
                                - ECS Fargate
                                - Application Load Balancer
                                - Infrastructure as Code (CloudFormation)
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Jose David Parra Uribe")
                                .email("your-email@example.com"))
                        .license(new License()
                                .name("Technical Test Implementation")));
    }
}

