package org.snippetsearcher.permission.common

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain

// el servicio es un resource server: valida el JWT de Auth0 (firma con el JWKS, iss, aud y exp) y
// toma al usuario del claim sub. No hay sesiones ni cookies, asi que tampoco hace falta CSRF
@Configuration
class SecurityConfig {
    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http {
            csrf { disable() }
            // usa lo de CorsConfig: deja pasar el OPTIONS previo, que viaja sin token, y rechaza con
            // 403 los origenes que no estan en la lista
            cors { }
            sessionManagement { sessionCreationPolicy = SessionCreationPolicy.STATELESS }
            authorizeHttpRequests {
                // /** y no la ruta exacta: el HEALTHCHECK pega a /actuator/health/liveness y sin esto
                // responderia 401, el contenedor nunca quedaria healthy y el deploy haria rollback
                authorize("/actuator/health/**", permitAll)
                // /internal/** queda abierto: solo se llega desde la red interna, porque nginx no lo expone.
                // El snippet-service llama sin token y manda el userId en el body o en la query.
                // Pedirle un token M2M (ADR-003) esta pendiente
                authorize("/internal/**", permitAll)
                authorize(anyRequest, authenticated)
            }
            oauth2ResourceServer { jwt { } }
        }
        return http.build()
    }
}
