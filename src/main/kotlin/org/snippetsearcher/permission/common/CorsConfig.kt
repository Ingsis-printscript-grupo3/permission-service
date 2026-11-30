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
            // /** y no /users/**: asi un Origin ajeno da 403 en cualquier ruta del servicio. Incluye
            // /internal/**, que nginx no expone y que snippet-service llama sin Origin. No incluye
            // /actuator/**, que tiene su propio mapping (tampoco lo expone nginx)
            .addMapping("/**")
            .allowedOrigins(*origins.toTypedArray())
            // lo unico que la UI llama es GET /users
            .allowedMethods("GET")
            // ninguno de los dos es "simple", asi que el navegador los pregunta antes con un OPTIONS.
            // Content-Type tambien en los GET: el apiClient de la UI lo agrega a todo pedido
            .allowedHeaders("Authorization", "Content-Type")
    }
}
