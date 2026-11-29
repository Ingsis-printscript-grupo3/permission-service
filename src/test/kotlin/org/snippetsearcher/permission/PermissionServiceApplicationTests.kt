package org.snippetsearcher.permission

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PermissionServiceApplicationTests(
    @Autowired private val mockMvc: MockMvc,
) {
    @Test
    fun `el servicio levanta y responde el health`() {
        mockMvc.get("/actuator/health").andExpect {
            status { isOk() }
            jsonPath("$.status") { value("UP") }
        }
    }

    // es la ruta a la que apunta el HEALTHCHECK de la imagen: si el SecurityConfig dejara de
    // dejarla pasar, el contenedor nunca quedaria healthy y el deploy haria rollback
    @Test
    fun `el health de liveness responde sin token`() {
        mockMvc.get("/actuator/health/liveness").andExpect {
            status { isOk() }
            jsonPath("$.status") { value("UP") }
        }
    }
}
