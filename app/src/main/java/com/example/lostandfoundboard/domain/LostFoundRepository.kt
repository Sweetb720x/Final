package com.example.lostandfoundboard.domain

interface LostFoundRepository {
    fun getCurrentUser(): UsuarioPerfil?
    fun getCurrentUserId(): String?

    fun login(email: String, pass: String, onSuccess: () -> Unit, onError: (String) -> Unit)
    fun registrar(email: String, username: String, pass: String, onSuccess: () -> Unit, onError: (String) -> Unit)
    fun logout()
    fun actualizarUsername(nuevoNombre: String, onSuccess: () -> Unit, onError: (String) -> Unit)
    fun obtenerPerfilUsuario(onResult: (String) -> Unit)

    fun escucharPublicaciones(onUpdate: (List<ItemObjeto>) -> Unit): Cancellable
    fun escucharChat(itemId: String, onUpdate: (List<Mensaje>) -> Unit): Cancellable
    fun subirPublicacion(item: ItemObjeto, imagenBase64: String, onResult: (Boolean) -> Unit)
    fun enviarMensaje(itemId: String, mensaje: Mensaje)
    fun borrarPublicacion(itemId: String)
}

interface Cancellable {
    fun cancel()
}