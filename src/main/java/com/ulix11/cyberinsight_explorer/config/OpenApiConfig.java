package com.ulix11.cyberinsight_explorer.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Metadados OpenAPI 3 e esquema de autenticação HTTP Basic para documentação dos endpoints REST.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "CyberInsight Explorer API",
                version = "v1",
                description = "API REST para consulta, filtros combinados, estatísticas, CRUD com "
                        + "exclusão lógica e relatórios assíncronos de ataques cibernéticos."),
        security = @SecurityRequirement(name = "basicAuth"))
@SecurityScheme(
        name = "basicAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "basic")
public class OpenApiConfig {
}
