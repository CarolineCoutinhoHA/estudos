package com.example.demo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Sistema de Gestão de Produtos - API")
                        .version("1.0")
                        .description("API REST para gerenciamento de produtos com controle de estoque")
                        .contact(new Contact()
                                .name("Hackathon Team")
                                .email("team@hackathon.com")));
    }
}