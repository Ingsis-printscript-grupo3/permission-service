package org.snippetsearcher.permission.common

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain

// API stateless autenticada con JWT de Auth0 (el usuario viene en el claim sub)
@Configuration
class SecurityConfig {
    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http {
            csrf { disable() }
            // Usa la configuración de CorsConfig (permite preflight OPTIONS sin token)
            cors { }
            sessionManagement { sessionCreationPolicy = SessionCreationPolicy.STATELESS }
            authorizeHttpRequests {
                // Incluye subrutas como /actuator/health/liveness para el healthcheck del contenedor
                authorize("/actuator/health/**", permitAll)
                // Abierto solo en la red interna (nginx no lo expone); pendiente autenticarlo con M2M (ADR-003)
                authorize("/internal/**", permitAll)
                authorize(anyRequest, authenticated)
            }
            oauth2ResourceServer { jwt { } }
        }
        return http.build()
    }
}
