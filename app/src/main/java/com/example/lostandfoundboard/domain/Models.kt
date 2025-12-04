package com.example.lostandfoundboard.domain

data class ItemObjeto(
    val id: String = "",
    val titulo: String = "",
    val descripcion: String = "",
    val ubicacion: String = "",
    val tipo: String = "PERDIDO",
    val imagenUrl: String = "",
    val userId: String = "",
    val fecha: Long = System.currentTimeMillis()
)

data class Mensaje(
    val texto: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val fecha: Long = System.currentTimeMillis()
)

data class UsuarioPerfil(
    val uid: String = "",
    val email: String = "",
    val username: String = ""
)