package com.example.lostandfoundboard.presentation

import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.lostandfoundboard.domain.ItemObjeto
import com.example.lostandfoundboard.domain.Mensaje
import android.graphics.BitmapFactory
import android.util.Base64

val ColorPrimario = Color(0xFF00695C)
val ColorSecundario = Color(0xFFFF7043)
val ColorFondoChatMio = Color(0xFFDCF8C6)
val ColorFondoChatOtro = Color(0xFFFFFFFF)

@Composable
fun LoginScreen(navController: NavController, viewModel: LostFoundViewModel) {
    var isRegistering by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.VolunteerActivism, null, modifier = Modifier.size(90.dp), tint = ColorPrimario)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Lost & Found", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = ColorPrimario)
            Spacer(modifier = Modifier.height(32.dp))

            Card(colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(4.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

                    if (isRegistering) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Usuario") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Contraseña") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation(), singleLine = true)

                    if (isRegistering) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = confirmPassword, onValueChange = { confirmPassword = it }, label = { Text("Confirmar") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation(), singleLine = true)
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    if (isLoading) {
                        Box(Modifier.fillMaxWidth(), Alignment.Center) { CircularProgressIndicator(color = ColorPrimario) }
                    } else {
                        Button(
                            onClick = {
                                if (isRegistering) {
                                    if (email.isEmpty() || username.isEmpty() || password.isEmpty()) {
                                        Toast.makeText(context, "Campos vacíos", Toast.LENGTH_SHORT).show()
                                    } else if (password != confirmPassword) {
                                        Toast.makeText(context, "Contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                                    } else {
                                        isLoading = true
                                        viewModel.intentarRegistrar(
                                            email,
                                            username,
                                            password,
                                            onSuccess = {
                                                isLoading = false
                                                navController.navigate("feed") { popUpTo("login") { inclusive = true } }
                                            },
                                            onError = { errorMsg ->
                                                isLoading = false
                                                Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                                            }
                                        )
                                    }
                                } else {
                                    if (email.isNotEmpty() && password.isNotEmpty()) {
                                        isLoading = true
                                        viewModel.login(
                                            email,
                                            password,
                                            onSuccess = {
                                                isLoading = false
                                                navController.navigate("feed") { popUpTo("login") { inclusive = true } }
                                            },
                                            onError = { errorMsg ->
                                                isLoading = false
                                                Toast.makeText(context, "Error: $errorMsg", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = ColorPrimario)
                        ) {
                            Text(if (isRegistering) "REGISTRARME" else "ENTRAR")
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = { isRegistering = !isRegistering; confirmPassword = "" }) {
                Text(if (isRegistering) "¿Ya tienes cuenta? Inicia Sesión" else "¿Nuevo aquí? Regístrate", color = ColorPrimario)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(navController: NavController, viewModel: LostFoundViewModel) {
    var tabIndex by remember { mutableIntStateOf(0) }
    var busqueda by remember { mutableStateOf("") }
    val currentUserId = viewModel.currentUser?.uid
    var showEditDialog by remember { mutableStateOf(false) }
    var newUsername by remember { mutableStateOf("") }
    val context = LocalContext.current

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Cambiar Nombre de Usuario") },
            text = { Column { Text("Introduce tu nuevo nombre:"); Spacer(Modifier.height(8.dp)); OutlinedTextField(value = newUsername, onValueChange = { newUsername = it }, singleLine = true) } },
            confirmButton = { Button(onClick = { viewModel.actualizarNombreUsuario(newUsername, { showEditDialog = false; Toast.makeText(context, "Nombre actualizado!", Toast.LENGTH_SHORT).show() }, { error -> Toast.makeText(context, error, Toast.LENGTH_SHORT).show() }) }) { Text("Guardar") } },
            dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text("Cancelar") } }
        )
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { newUsername = viewModel.currentUsername; showEditDialog = true }) {
                            Text("Hola, ${viewModel.currentUsername}"); Spacer(Modifier.width(8.dp)); Icon(Icons.Default.Edit, "Editar", modifier = Modifier.size(18.dp))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = ColorPrimario, titleContentColor = Color.White, actionIconContentColor = Color.White),
                    actions = { IconButton(onClick = { viewModel.logout(); navController.navigate("login") { popUpTo("feed") { inclusive = true } } }) { Icon(Icons.Default.ExitToApp, "Salir") } }
                )
                OutlinedTextField(value = busqueda, onValueChange = { busqueda = it }, modifier = Modifier.fillMaxWidth().padding(8.dp), placeholder = { Text("Buscar objeto...") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true)
                TabRow(selectedTabIndex = tabIndex, containerColor = ColorPrimario, contentColor = Color.White) {
                    listOf("Perdidos", "Encontrados").forEachIndexed { index, title -> Tab(text = { Text(title, color = if (tabIndex==index) Color.White else Color.White.copy(0.7f)) }, selected = tabIndex == index, onClick = { tabIndex = index }) }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("publicar") }, containerColor = ColorSecundario, contentColor = Color.White) { Icon(Icons.Default.Add, "Publicar") }
        }
    ) { padding ->
        val tipo = if (tabIndex == 0) "PERDIDO" else "ENCONTRADO"
        val list = viewModel.items.filter { it.tipo == tipo && (it.titulo.contains(busqueda, true) || it.descripcion.contains(busqueda, true)) }
        LazyColumn(Modifier.padding(padding)) {
            items(list) { item -> ItemCard(item, currentUserId == item.userId, onClick = { navController.navigate("chat/${item.id}") }, onDelete = { viewModel.borrarPublicacion(item.id) }) }
        }
    }
}

fun base64ToBitmap(base64String: String): Bitmap? {
    return try {
        val clean = if (base64String.contains(",")) base64String.substringAfter(",") else base64String
        val bytes = Base64.decode(clean, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (e: Exception) { null }
}

@Composable
fun ItemCard(item: ItemObjeto, esMio: Boolean, onClick: () -> Unit, onDelete: () -> Unit) {
    val bmp = remember(item.imagenUrl) { if (item.imagenUrl.isNotEmpty()) base64ToBitmap(item.imagenUrl) else null }

    Card(Modifier.fillMaxWidth().padding(8.dp).clickable { onClick() }, elevation = CardDefaults.cardElevation(4.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column {
            Row(Modifier.padding(16.dp)) {
                Box(Modifier.size(90.dp).clip(RoundedCornerShape(8.dp)).background(Color.LightGray), contentAlignment = Alignment.Center) {
                    if (bmp != null) Image(bitmap = bmp.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    else Icon(Icons.Default.Image, null, tint = Color.Gray)
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(item.titulo, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ColorPrimario)
                    Text(item.ubicacion, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Spacer(Modifier.height(4.dp))
                    Text(item.descripcion, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Button(onClick, Modifier.height(35.dp), colors = ButtonDefaults.buttonColors(containerColor = ColorPrimario)) {
                    Icon(Icons.Default.ChatBubble, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(8.dp)); Text("Chat", fontSize = 12.sp)
                }
                if (esMio) IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Borrar", tint = Color.Red) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicarScreen(navController: NavController, viewModel: LostFoundViewModel) {
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var ubicacion by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("PERDIDO") }
    var imagenUri by remember { mutableStateOf<Uri?>(null) }
    var imagenBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var subiendo by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> imagenUri = uri; imagenBitmap = null }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap -> imagenBitmap = bitmap; imagenUri = null }

    Scaffold(topBar = { TopAppBar(title = { Text("Nueva Publicación") }, navigationIcon = { IconButton({ navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } }) }) { p ->
        if (subiendo) Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        else Column(Modifier.padding(p).padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly) {
                FilterChip(selected = tipo == "PERDIDO", onClick = { tipo = "PERDIDO" }, label = { Text("Perdí algo") })
                FilterChip(selected = tipo == "ENCONTRADO", onClick = { tipo = "ENCONTRADO" }, label = { Text("Encontré algo") })
            }
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(titulo, { titulo = it }, label = { Text("¿Qué es?") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(ubicacion, { ubicacion = it }, label = { Text("¿Dónde?") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(descripcion, { descripcion = it }, label = { Text("Descripción") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button({ cameraLauncher.launch() }, Modifier.weight(1f), colors = ButtonDefaults.buttonColors(Color.DarkGray)) { Icon(Icons.Default.CameraAlt, null); Spacer(Modifier.width(8.dp)); Text("Tomar Foto") }
                OutlinedButton({ galleryLauncher.launch("image/*") }, Modifier.weight(1f)) { Icon(Icons.Default.Image, null); Spacer(Modifier.width(8.dp)); Text("Galería") }
            }
            if (imagenBitmap != null || imagenUri != null) {
                Spacer(Modifier.height(8.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.CheckCircle, null, tint = ColorPrimario); Spacer(Modifier.width(4.dp)); Text("Imagen seleccionada", color = ColorPrimario) }
            }
            Spacer(Modifier.weight(1f))
            Button({
                if (titulo.isNotEmpty()) {
                    subiendo = true
                    viewModel.subirYPublicar(context, titulo, descripcion, ubicacion, tipo, imagenUri, imagenBitmap) {
                        subiendo = false
                        if (it) { Toast.makeText(context, "Publicado", Toast.LENGTH_SHORT).show(); navController.popBackStack() }
                        else Toast.makeText(context, "Error", Toast.LENGTH_SHORT).show()
                    }
                }
            }, Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = ColorPrimario)) { Text("PUBLICAR AVISO") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(navController: NavController, viewModel: LostFoundViewModel, itemId: String) {
    var texto by remember { mutableStateOf("") }
    val currentUserId = viewModel.currentUser?.uid
    LaunchedEffect(itemId) { viewModel.cargarChatDelObjeto(itemId) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Chat del Objeto") }, navigationIcon = { IconButton({ navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } }) },
        bottomBar = {
            Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(texto, { texto = it }, Modifier.weight(1f), placeholder = { Text("Mensaje...") }, shape = RoundedCornerShape(24.dp))
                IconButton({ if (texto.isNotEmpty()) { viewModel.enviarMensaje(itemId, texto); texto = "" } }) { Icon(Icons.Default.Send, null, tint = ColorPrimario) }
            }
        }
    ) { p ->
        Box(modifier = Modifier.fillMaxSize().padding(p).background(Color(0xFFECE5DD))) {
            LazyColumn(Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
                items(viewModel.mensajes) { BurbujaChat(it, it.senderId == currentUserId) }
            }
        }
    }
}

@Composable
fun BurbujaChat(msg: Mensaje, esMio: Boolean) {
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalAlignment = if (esMio) Alignment.End else Alignment.Start) {
        Text(
            text = if (esMio) "Tú (${msg.senderName})" else msg.senderName,
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )

        Surface(color = if (esMio) ColorFondoChatMio else ColorFondoChatOtro, shape = RoundedCornerShape(8.dp), shadowElevation = 2.dp) {
            Column(Modifier.padding(8.dp)) {
                Text(msg.texto, color = Color.Black)
            }
        }
    }
}