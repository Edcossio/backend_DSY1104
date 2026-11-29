package com.figuras.pos.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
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
                        .title("POS Shinobi7 - API Figuras Coleccionables")
                        .version("1.0.0")
                        .description("""
                            API REST para sistema POS de figuras coleccionables.
                            
                            **Roles:** ADMINISTRADOR, VENDEDOR, CLIENTE
                            
                            **Endpoints principales:**
                            - `/api/auth` - Login, registro, refresh token
                            - `/api/productos` - CRUD productos (público y admin)
                            - `/api/usuarios` - Gestión usuarios (solo ADMIN)
                            - `/api/pos` - Punto de venta (turnos, ventas, boletas)
                            - `/api/ventas` - Reportes y resúmenes (ADMIN)
                            - `/api/categorias` - Listado categorías
                            """)
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Ingresa el token JWT obtenido en /api/auth/login")));
    }
}