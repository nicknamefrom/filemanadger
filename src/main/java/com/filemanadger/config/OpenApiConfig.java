package com.filemanadger.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("filemanadger API")
                        .version("v1")
                        .description("Файлообменник: JWT, роли USER/ADMIN, защита /api/v1/files. " +
                                "Ограничение попыток входа и rate limit по IP (см. app.security.*)."))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Введите JWT, полученный после POST /api/v1/auth/login (префикс Bearer добавляется автоматически в Swagger UI)")));
    }
}
