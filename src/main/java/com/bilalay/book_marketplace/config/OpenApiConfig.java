package com.bilalay.book_marketplace.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bookmarketplaceOpenAPI(){
        return new OpenAPI()
                .info(new Info()
                        .title("Second-Hand Book Marketplace API")
                        .description("C2C Second-Hand Book Marketplace REST API built with Spring Boot 3, JPA/Hibernate, and MySQL. Features DTO pattern, custom HTTP exception handling, transactional order locking, and post-delivery damage reporting. ")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Bilal Ay")
                                .email("aybilal2340@gmail.com")
                                .url("https://github.com/Bilal-hub2114/book-marketplace")));
    }
}
