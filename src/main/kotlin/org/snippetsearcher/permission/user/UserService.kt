package org.snippetsearcher.permission.user

import org.snippetsearcher.permission.common.InvalidRequestException
import org.springframework.stereotype.Service

@Service
class UserService(
    private val directory: UserDirectory,
) {
    // la consigna (historia 7) pide elegir de un listado que se va filtrando a medida que se escribe:
    // sin texto se devuelve la pagina pedida de todos los usuarios y desde la primera letra se filtra.
    // Quien busca nunca aparece: no puede compartir consigo mismo
    fun search(
        text: String,
        callerId: String,
        page: Int,
        pageSize: Int,
    ): UserPage {
        if (page < 0) throw InvalidRequestException("El parámetro 'page' no puede ser negativo")
        if (pageSize !in 1..MAX_PAGE_SIZE) {
            throw InvalidRequestException("El parámetro 'page_size' tiene que estar entre 1 y $MAX_PAGE_SIZE")
        }
        return directory.search(text.trim(), callerId, page, pageSize)
    }

    private companion object {
        const val MAX_PAGE_SIZE = 50
    }
}
