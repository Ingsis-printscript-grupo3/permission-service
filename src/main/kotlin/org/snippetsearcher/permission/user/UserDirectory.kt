package org.snippetsearcher.permission.user

// Abstracción del directorio de usuarios (Auth0 en prod, implementación en memoria en tests)
interface UserDirectory {
    // Busca usuarios por prefijo en email, nombre o nickname excluyendo al usuario indicado
    fun search(
        text: String,
        excludedUserId: String,
        page: Int,
        pageSize: Int,
    ): UserPage

    fun exists(userId: String): Boolean
}

data class User(
    val id: String,
    val name: String,
    val email: String?,
)

// total es la cantidad de usuarios que coinciden, no los de esta pagina
data class UserPage(
    val users: List<User>,
    val total: Int,
)

// el proveedor no respondio, respondio con error o con 429: el pedido se puede reintentar
class UserDirectoryUnavailableException(
    cause: Throwable,
) : RuntimeException("No se pudo consultar el directorio de usuarios", cause)
