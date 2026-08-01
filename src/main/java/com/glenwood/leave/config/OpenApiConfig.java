package com.glenwood.leave.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI leaveManagementOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Employee Leave Management System API")
                        .description("APIs to apply for, view, approve, reject and cancel employee leave requests.")
                        .version("v1.0")
                        .contact(new Contact().name("Glenwood Systems Assessment")));
    }
}
