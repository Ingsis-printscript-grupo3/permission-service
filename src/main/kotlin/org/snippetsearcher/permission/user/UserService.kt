package org.snippetsearcher.permission.user

import org.snippetsearcher.permission.common.InvalidRequestException
import org.springframework.stereotype.Service

@Service
class UserService(
    private val directory: UserDirectory,
) {
    // Lista usuarios paginados filtrando por texto y excluyendo al usuario que consulta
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
