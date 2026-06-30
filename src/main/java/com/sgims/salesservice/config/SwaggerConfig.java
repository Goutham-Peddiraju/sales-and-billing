package com.sgims.salesservice.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI salesOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("SGIMS Sales Service")
                        .description("Billing, invoice, and sales reporting APIs")
                        .version("v1")
                        .contact(new Contact().name("SGIMS Team")))
                .externalDocs(new ExternalDocumentation()
                        .description("Sales service documentation"));
    }
}
