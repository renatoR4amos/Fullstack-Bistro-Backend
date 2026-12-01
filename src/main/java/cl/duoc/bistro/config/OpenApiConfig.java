package cl.duoc.bistro.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bistroOpenAPI() {
        final String schemeName = "bearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("BISTRO Restaurante & Barra - API REST v1")
                        .version("1.0.0")
                        .description("API REST Spring Boot para gestión gastronómica, ventas/boletas, reservas de mesas y autenticación JWT por roles (ADMIN, VENDEDOR, CLIENTE). Evaluación Parcial N° 3 - DSY1104 Duoc UC.")
                        .contact(new Contact()
                                .name("Renato Ramos")
                                .email("renato.ramos@duocuc.cl")))
                .addSecurityItem(new SecurityRequirement().addList(schemeName))
                .components(new Components()
                        .addSecuritySchemes(schemeName, new SecurityScheme()
                                .name(schemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Ingrese el token JWT obtenido en POST /api/v1/auth/login")));
    }
}
