package org.snippetsearcher.permission.user

import org.hamcrest.Matchers.containsInAnyOrder
import org.hamcrest.Matchers.containsString
import org.hamcrest.Matchers.hasItem
import org.hamcrest.Matchers.not
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.snippetsearcher.permission.support.FakeUserDirectory
import org.snippetsearcher.permission.support.FakeUserDirectoryConfig
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(FakeUserDirectoryConfig::class)
class UserControllerTest(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val directory: FakeUserDirectory,
) {
    @BeforeEach
    fun reiniciarAuth0() {
        directory.reset()
    }

    @Test
    fun `sin token es un 401`() {
        mockMvc.get("/users") { param("search", "mar") }.andExpect { status { isUnauthorized() } }
    }

    @Test
    fun `devuelve los usuarios que empiezan con lo que se escribio`() {
        search("mar", callerId = "auth0|ana").andExpect {
            status { isOk() }
            jsonPath("$.count") { value(2) }
            jsonPath("$.page") { value(0) }
            jsonPath("$.page_size") { value(10) }
            jsonPath("$.users[*].id") { value(containsInAnyOrder("auth0|maria", "auth0|mario")) }
            jsonPath("$.users[*].email") { value(containsInAnyOrder("maria@example.com", "mario@example.com")) }
        }
    }

    @Test
    fun `quien busca no aparece en los resultados`() {
        search("mar", callerId = "auth0|maria").andExpect {
            jsonPath("$.count") { value(1) }
            jsonPath("$.users[0].id") { value("auth0|mario") }
        }
    }

    @Test
    fun `sin escribir nada devuelve la primera pagina de todos, menos quien busca`() {
        mockMvc
            .get("/users") {
                with(jwt().jwt { it.subject("auth0|ana") })
                param("page_size", "2")
            }.andExpect {
                status { isOk() }
                jsonPath("$.page") { value(0) }
                jsonPath("$.count") { value(4) }
                jsonPath("$.users.length()") { value(2) }
                jsonPath("$.users[*].id") { value(not(hasItem("auth0|ana"))) }
            }
    }

    @Test
    fun `desde la primera letra ya filtra`() {
        search("j", callerId = "auth0|ana").andExpect {
            status { isOk() }
            jsonPath("$.count") { value(1) }
            jsonPath("$.users[0].id") { value("auth0|juan") }
        }
    }

    @Test
    fun `si Auth0 no responde es un 503`() {
        directory.available = false

        search("mar", callerId = "auth0|ana").andExpect {
            status { isServiceUnavailable() }
            jsonPath("$.error") { exists() }
        }
    }

    @Test
    fun `un page_size fuera de rango es un 400`() {
        mockMvc
            .get("/users") {
                with(jwt().jwt { it.subject("auth0|ana") })
                param("search", "mar")
                param("page_size", "500")
            }.andExpect {
                status { isBadRequest() }
                jsonPath("$.error") { value("El parámetro 'page_size' tiene que estar entre 1 y 50") }
            }
    }

    @Test
    fun `una pagina negativa es un 400 que dice cual parametro esta mal`() {
        mockMvc
            .get("/users") {
                with(jwt().jwt { it.subject("auth0|ana") })
                param("page", "-1")
            }.andExpect {
                status { isBadRequest() }
                jsonPath("$.error") { value(containsString("'page'")) }
            }
    }

    @Test
    fun `una pagina que no es un numero es un 400 que dice cual parametro esta mal`() {
        mockMvc
            .get("/users") {
                with(jwt().jwt { it.subject("auth0|ana") })
                param("page", "dos")
            }.andExpect {
                status { isBadRequest() }
                jsonPath("$.error") { value(containsString("'page'")) }
            }
    }

    private fun search(
        text: String,
        callerId: String,
    ) = mockMvc.get("/users") {
        with(jwt().jwt { it.subject(callerId) })
        param("search", text)
    }
}
