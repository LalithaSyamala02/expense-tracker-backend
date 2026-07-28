package com.household.expense_tracker.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI expenseTrackerOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Expense Tracker API")
                        .description("REST API for Expense Tracker Application")
                        .version("1.0")
                        .contact(new Contact()
                                .name("Lalitha Syamala")
                                .email("2002syamala@gmail.com")));
    }
}