package com.task.config;


import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI taskManagementOpenAPI() {

        Server devServer = new Server()
                .url("http://localhost:1370")
                .description("Development Server");

        Contact contact = new Contact()
                .name("Task Management System")
                .email("support@task-system.local")
                .url("http://localhost");

        License license = new License()
                .name("Internal Project License")
                .url("https://example.com/license");

        Info info = new Info()
                .title("Task Management System API")
                .version("1.0.0")
                .description("Backend API for Task Management System (Spring Boot + JPA + Security)")
                .contact(contact)
                .license(license);

        return new OpenAPI()
                .info(info)
                .servers(List.of(devServer));
    }

}
