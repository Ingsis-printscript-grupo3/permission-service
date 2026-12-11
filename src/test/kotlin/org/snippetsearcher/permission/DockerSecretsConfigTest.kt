package org.snippetsearcher.permission

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.springframework.boot.Banner
import org.springframework.boot.WebApplicationType
import org.springframework.boot.builder.SpringApplicationBuilder
import java.nio.file.Path
import kotlin.io.path.writeText
import kotlin.test.assertEquals

// Verifica la carga de secretos vía configtree usando un directorio temporal (simula /run/secrets).
// Falla si DB_PASSWORD o AUTH0_M2M_CLIENT_SECRET están definidas como variables de entorno.
class DockerSecretsConfigTest {
    @Test
    fun `la contrasena de la base y el secret M2M salen de los archivos de Docker secrets`(
        @TempDir secrets: Path,
    ) {
        // con salto de linea final, como queda si alguien lo escribe a mano
        secrets.resolve("DB_PASSWORD").writeText("clave-de-la-base\n")
        secrets.resolve("AUTH0_M2M_CLIENT_SECRET").writeText("secret-m2m\n")
        // sin optional: si la ruta estuviera mal, el arranque falla en vez de caer al default
        val directorio = secrets.toAbsolutePath().toString().replace('\\', '/') + "/"

        SpringApplicationBuilder(ConfigVacia::class.java)
            .web(WebApplicationType.NONE)
            .bannerMode(Banner.Mode.OFF)
            .logStartupInfo(false)
            .run("--spring.config.import=configtree:$directorio")
            .use { context ->
                assertEquals("clave-de-la-base", context.environment.getProperty("spring.datasource.password"))
                assertEquals("secret-m2m", context.environment.getProperty("auth0.m2m.client-secret"))
            }
    }

    // sin @Configuration a proposito: asi el escaneo de componentes de los otros tests no la levanta
    class ConfigVacia
}
