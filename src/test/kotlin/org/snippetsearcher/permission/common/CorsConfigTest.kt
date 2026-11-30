package org.snippetsearcher.permission.common

import org.junit.jupiter.api.Test
import org.snippetsearcher.permission.support.FakeUserDirectoryConfig
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.http.HttpHeaders
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.options

// el default de cors.allowed-origins: la UI de Vite en local
private const val UI_ORIGIN = "http://localhost:5173"
private const val OTHER_ORIGIN = "https://sitio-ajeno.com"

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(FakeUserDirectoryConfig::class)
class CorsConfigTest(
    @Autowired private val mockMvc: MockMvc,
) {
    // Cuando la UI esta en otro origen (en local, Vite en :5173 llamando directo a :8081), el navegador
    // manda este OPTIONS antes del GET: si no lo aprueban, no manda el pedido de verdad. Pregunta por los
    // dos headers que agrega el apiClient de la UI, y tiene que recibir permiso para los dos
    @Test
    fun `el preflight de la UI pasa`() {
        mockMvc
            .options("/users") {
                header(HttpHeaders.ORIGIN, UI_ORIGIN)
                header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization,content-type")
            }.andExpect {
                status { isOk() }
                header { string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, UI_ORIGIN) }
                header { string(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, "authorization, content-type") }
            }
    }

    @Test
    fun `el preflight de otro origen es un 403`() {
        mockMvc
            .options("/users") {
                header(HttpHeaders.ORIGIN, OTHER_ORIGIN)
                header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization")
            }.andExpect {
                status { isForbidden() }
            }
    }

    @Test
    fun `un pedido de la UI pasa`() {
        mockMvc
            .get("/users") {
                header(HttpHeaders.ORIGIN, UI_ORIGIN)
                with(jwt().jwt { it.subject("auth0|ana") })
            }.andExpect {
                status { isOk() }
                header { string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, UI_ORIGIN) }
            }
    }

    // aunque traiga un token valido: el servidor no espera a que el navegador lo frene
    @Test
    fun `un pedido de otro origen es un 403 aunque traiga token`() {
        mockMvc
            .get("/users") {
                header(HttpHeaders.ORIGIN, OTHER_ORIGIN)
                with(jwt().jwt { it.subject("auth0|ana") })
            }.andExpect {
                status { isForbidden() }
            }
    }
}
