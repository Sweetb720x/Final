package com.example.lostandfoundboard.presentation

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.lostandfoundboard.data.LostFoundRepositoryImpl
import com.example.lostandfoundboard.domain.*
import java.io.ByteArrayOutputStream

class LostFoundViewModel(private val repository: LostFoundRepository) : ViewModel() {

    private val _items = mutableStateListOf<ItemObjeto>()
    val items: List<ItemObjeto> get() = _items

    private val _mensajes = mutableStateListOf<Mensaje>()
    val mensajes: List<Mensaje> get() = _mensajes

    var currentUser by mutableStateOf(repository.getCurrentUser())
        private set
    var currentUsername by mutableStateOf("")
        private set

    private var chatCancellable: Cancellable? = null
    private var feedCancellable: Cancellable? = null

    init {
        if (repository.getCurrentUserId() != null) {
            iniciarSesionUsuario()
        }
    }

    private fun iniciarSesionUsuario() {
        currentUser = repository.getCurrentUser()
        repository.obtenerPerfilUsuario { nombre -> currentUsername = nombre }
        escucharFeed()
    }

    private fun escucharFeed() {
        feedCancellable?.cancel()
        feedCancellable = repository.escucharPublicaciones { nuevosItems ->
            _items.clear()
            _items.addAll(nuevosItems)
        }
    }

    fun borrarPublicacion(itemId: String) {
        repository.borrarPublicacion(itemId)
    }

    fun cargarChatDelObjeto(itemId: String) {
        chatCancellable?.cancel()
        _mensajes.clear()
        chatCancellable = repository.escucharChat(itemId) { nuevosMensajes ->
            _mensajes.clear()
            _mensajes.addAll(nuevosMensajes)
        }
    }

    fun enviarMensaje(itemId: String, texto: String) {
        val msg = Mensaje(texto = texto, senderName = currentUsername.ifEmpty { "Anónimo" })
        repository.enviarMensaje(itemId, msg)
    }

    fun login(email: String, pass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.login(email, pass, onSuccess = {
            iniciarSesionUsuario()
            onSuccess()
        }, onError)
    }

    fun intentarRegistrar(email: String, username: String, pass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.registrar(email, username, pass, onSuccess = {
            iniciarSesionUsuario()
            onSuccess()
        }, onError)
    }

    fun logout() {
        repository.logout()
        currentUser = null
        currentUsername = ""
        _items.clear()
        _mensajes.clear()
        feedCancellable?.cancel()
        chatCancellable?.cancel()
    }

    fun actualizarNombreUsuario(nuevoNombre: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.actualizarUsername(nuevoNombre, onSuccess = {
            currentUsername = nuevoNombre
            onSuccess()
        }, onError)
    }

    fun subirYPublicar(context: Context, titulo: String, desc: String, ubicacion: String, tipo: String, uri: Uri?, bitmap: Bitmap?, onResult: (Boolean) -> Unit) {
        val base64 = when {
            bitmap != null -> bitmapToBase64(bitmap)
            uri != null -> uriToBase64(context, uri)
            else -> ""
        }
        val item = ItemObjeto(titulo = titulo, descripcion = desc, ubicacion = ubicacion, tipo = tipo)
        repository.subirPublicacion(item, base64, onResult)
    }

    private fun uriToBase64(context: Context, uri: Uri): String {
        return try {
            context.contentResolver.openInputStream(uri)?.use {
                val bmp = BitmapFactory.decodeStream(it)
                bitmapToBase64(bmp)
            } ?: ""
        } catch (e: Exception) { "" }
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        return try {
            val scaled = Bitmap.createScaledBitmap(bitmap, 600, 600 * bitmap.height / bitmap.width, true)
            val stream = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 60, stream)
            "data:image/jpeg;base64," + Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
        } catch (e: Exception) { "" }
    }
}

class LostFoundViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LostFoundViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LostFoundViewModel(LostFoundRepositoryImpl()) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}