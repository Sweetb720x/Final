package com.example.lostandfoundboard.data

import com.example.lostandfoundboard.domain.*
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.toObject
import java.util.UUID

class LostFoundRepositoryImpl : LostFoundRepository {
    private val db: FirebaseFirestore = Firebase.firestore
    private val auth: FirebaseAuth = Firebase.auth

    override fun getCurrentUser(): UsuarioPerfil? {
        val user = auth.currentUser
        return if (user != null) UsuarioPerfil(uid = user.uid, email = user.email ?: "") else null
    }

    override fun getCurrentUserId(): String? = auth.currentUser?.uid

    override fun login(email: String, pass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        auth.signInWithEmailAndPassword(email, pass)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it.message ?: "Error de autenticación") }
    }

    override fun registrar(email: String, username: String, pass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        db.collection("users").whereEqualTo("username", username).get()
            .addOnSuccessListener { docs ->
                if (!docs.isEmpty) onError("El nombre de usuario ya está en uso")
                else {
                    auth.createUserWithEmailAndPassword(email, pass)
                        .addOnSuccessListener { res ->
                            val perfil = UsuarioPerfil(uid = res.user!!.uid, email = email, username = username)
                            db.collection("users").document(res.user!!.uid).set(perfil)
                                .addOnSuccessListener { onSuccess() }
                        }
                        .addOnFailureListener { onError(it.message ?: "Error al registrar") }
                }
            }
            .addOnFailureListener { onError("Error de conexión") }
    }

    override fun logout() {
        auth.signOut()
    }

    override fun actualizarUsername(nuevoNombre: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").whereEqualTo("username", nuevoNombre).get()
            .addOnSuccessListener { docs ->
                if (!docs.isEmpty) onError("Nombre ocupado")
                else {
                    db.collection("users").document(uid).update("username", nuevoNombre)
                        .addOnSuccessListener { onSuccess() }
                        .addOnFailureListener { onError("Error al actualizar") }
                }
            }
            .addOnFailureListener { onError("Error de conexión") }
    }

    override fun obtenerPerfilUsuario(onResult: (String) -> Unit) {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).get().addOnSuccessListener {
            if (it.exists()) onResult(it.getString("username") ?: "Usuario")
        }
    }

    override fun escucharPublicaciones(onUpdate: (List<ItemObjeto>) -> Unit): Cancellable {
        val listener = db.collection("objetos")
            .orderBy("fecha", Query.Direction.DESCENDING)
            .addSnapshotListener { value, _ ->
                val lista = value?.mapNotNull { it.toObject<ItemObjeto>().copy(id = it.id) } ?: emptyList()
                onUpdate(lista)
            }
        return object : Cancellable { override fun cancel() = listener.remove() }
    }

    override fun escucharChat(itemId: String, onUpdate: (List<Mensaje>) -> Unit): Cancellable {
        val listener = db.collection("objetos").document(itemId).collection("mensajes")
            .orderBy("fecha")
            .addSnapshotListener { value, _ ->
                val lista = value?.mapNotNull { it.toObject<Mensaje>() } ?: emptyList()
                onUpdate(lista)
            }
        return object : Cancellable { override fun cancel() = listener.remove() }
    }

    override fun subirPublicacion(item: ItemObjeto, imagenBase64: String, onResult: (Boolean) -> Unit) {
        val finalItem = item.copy(imagenUrl = imagenBase64, userId = auth.currentUser?.uid ?: "")
        db.collection("objetos").document(UUID.randomUUID().toString()).set(finalItem)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    override fun enviarMensaje(itemId: String, mensaje: Mensaje) {
        val finalMsg = mensaje.copy(senderId = auth.currentUser?.uid ?: "")
        db.collection("objetos").document(itemId).collection("mensajes").add(finalMsg)
    }

    override fun borrarPublicacion(itemId: String) {
        db.collection("objetos").document(itemId).delete()
    }
}