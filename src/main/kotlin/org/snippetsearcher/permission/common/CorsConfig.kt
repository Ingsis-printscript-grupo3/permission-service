package org.snippetsearcher.permission.common

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

// Lista blanca de origenes que pueden llamar a la API desde un navegador. En la VM la UI y la API
// comparten dominio (nginx), pero igual se valida: un pedido que trae un Origin que no esta aca se
// rechaza con 403 (ADR-004). Hace falta el dominio propio porque el servicio no tiene
// forward-headers-strategy: Spring ve el pedido como http y un Origin https del mismo dominio le
// parece cruzado. Los origenes entran por variable de entorno, separados por coma
@Configuration
class CorsConfig(
    @Value("\${cors.allowed-origins}") allowedOrigins: String,
) : WebMvcConfigurer {
    private val origins = allowedOrigins.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    override fun addCorsMappings(registry: CorsRegistry) {
        registry
            .addMapping("/**")
            .allowedOrigins(*origins.toTypedArray())
            // la UI solo busca usuarios (GET /users): lo demas son endpoints internos
            .allowedMethods("GET")
            // Authorization no es un header "simple": el navegador lo pregunta antes con un OPTIONS
            .allowedHeaders("Authorization")
    }
}
