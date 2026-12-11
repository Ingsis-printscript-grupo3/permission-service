package org.snippetsearcher.permission.common

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

// Orígenes habilitados para llamadas desde el navegador (separados por coma).
// Se incluye el propio dominio porque detrás de nginx Spring ve el request como HTTP frente a un Origin HTTPS.
@Configuration
class CorsConfig(
    @Value("\${cors.allowed-origins}") allowedOrigins: String,
) : WebMvcConfigurer {
    private val origins = allowedOrigins.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    override fun addCorsMappings(registry: CorsRegistry) {
        registry
            // Aplicado a todas las rutas para rechazar con 403 cualquier Origin no permitido
            .addMapping("/**")
            .allowedOrigins(*origins.toTypedArray())
            // lo unico que la UI llama es GET /users
            .allowedMethods("GET")
            // Headers que envía el cliente de la UI y requieren preflight
            .allowedHeaders("Authorization", "Content-Type")
    }
}
