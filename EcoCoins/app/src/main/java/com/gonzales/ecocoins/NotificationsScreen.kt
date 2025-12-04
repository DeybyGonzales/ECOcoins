package com.gonzales.ecocoins

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay // 👉 agregado para el delay

data class NotificationItem(
    val id: Int,
    val title: String,
    val message: String,
    val time: String,
    val isRead: Boolean = false,
    val actionTag: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    onBack: () -> Unit = {},
    onNavigateToStore: () -> Unit = {}
) {
    var notifications by remember {
        mutableStateOf(
            listOf(
                NotificationItem(1, "¡Nueva Recompensa Disponible!", "Botella Reutilizable ahora con 25% de descuento", "Hace 5 min", false, "reward_8"),
                NotificationItem(2, "🔥 Oferta Flash", "Café Gratis por 80 EcoCoins - ¡Solo hoy!", "Hace 15 min", false, "reward_1"),
                NotificationItem(3, "¡Ganaste EcoCoins!", "Recibiste 100 EcoCoins por escanear un punto verde", "Hace 1 hora", true),
                NotificationItem(4, "¡Subiste de Nivel!", "Ahora eres Nivel 5 - Desbloquea nuevas recompensas", "Hace 2 horas", true),
                NotificationItem(5, "Nuevo Logro Desbloqueado", "Eco Warrior - Reciclaste 50 items. +100 EcoCoins", "Hace 3 horas", true)
            )
        )
    }

    var showClearDialog by remember { mutableStateOf(false) }
    val unreadCount = notifications.count { !it.isRead }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Notificaciones", fontWeight = FontWeight.Bold)
                        if (unreadCount > 0) {
                            Text("$unreadCount sin leer", fontSize = 12.sp, color = Color.White.copy(alpha = 0.9f))
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Notifications, contentDescription = "Volver", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF43A047),
                    titleContentColor = Color.White
                ),
                actions = {
                    if (notifications.isNotEmpty()) {
                        IconButton(onClick = { showClearDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Limpiar todo", tint = Color.White)
                        }
                    }
                    IconButton(onClick = { notifications = notifications.map { it.copy(isRead = true) } }) {
                        Icon(Icons.Default.DoneAll, contentDescription = "Marcar todo como leído", tint = Color.White)
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
                .padding(paddingValues)
        ) {
            if (notifications.isEmpty()) {
                EmptyNotificationsView()
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Nuevas (no leídas)
                    val unread = notifications.filter { !it.isRead }
                    if (unread.isNotEmpty()) {
                        item {
                            Text("Nuevas", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        }
                        items(unread, key = { it.id }) { notif ->
                            NotificationCard(
                                notification = notif,
                                onClick = {
                                    notifications = notifications.map { if (it.id == notif.id) it.copy(isRead = true) else it }
                                    if (notif.actionTag != null) onNavigateToStore()
                                },
                                onDelete = {
                                    notifications = notifications.filter { it.id != notif.id }
                                }
                            )
                        }
                    }

                    // Leídas / anteriores
                    val read = notifications.filter { it.isRead }
                    if (read.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Anteriores", fontWeight = FontWeight.Bold, color = Color.Gray)
                        }
                        items(read, key = { it.id }) { notif ->
                            NotificationCard(
                                notification = notif,
                                onClick = {
                                    if (notif.actionTag != null) onNavigateToStore()
                                },
                                onDelete = {
                                    notifications = notifications.filter { it.id != notif.id }
                                }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(20.dp)) }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Limpiar notificaciones") },
            text = { Text("¿Deseas eliminar todas las notificaciones?") },
            confirmButton = {
                TextButton(onClick = {
                    notifications = emptyList()
                    showClearDialog = false
                }) {
                    Text("Eliminar", color = Color(0xFFD32F2F))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun NotificationCard(
    notification: NotificationItem,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    var visible by remember { mutableStateOf(true) }
    var startDelete by remember { mutableStateOf(false) } // 👉 NUEVA línea

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() },
            colors = CardDefaults.cardColors(
                containerColor = if (notification.isRead) Color.White else Color(0xFFF1F8E9)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = if (notification.isRead) 2.dp else 4.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE8F5E9)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(notificationIconForTitle(notification.title), fontSize = 20.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(notification.title, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        Spacer(modifier = Modifier.width(8.dp))
                        if (!notification.isRead) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4CAF50))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(notification.message, color = Color(0xFF666666), fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(notification.time, color = Color.Gray, fontSize = 12.sp)
                        Spacer(modifier = Modifier.weight(1f))

                        IconButton(onClick = {
                            visible = false
                            startDelete = true // 👉 cambia a esta forma
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color(0xFFD32F2F))
                        }
                    }
                }
            }
        }
    }

    // 👉 NUEVO bloque seguro fuera del onClick
    if (startDelete) {
        LaunchedEffect(Unit) {
            delay(300)
            onDelete()
            startDelete = false
        }
    }
}

@Composable
fun EmptyNotificationsView() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🔔", fontSize = 72.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text("No hay notificaciones", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32), fontSize = 18.sp, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Te notificaremos sobre nuevas recompensas y logros",
                color = Color.Gray,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
    }
}

@Composable
private fun notificationIconForTitle(title: String): String {
    return when {
        title.contains("Recompensa", ignoreCase = true) -> "🎁"
        title.contains("EcoCoins", ignoreCase = true) -> "🪙"
        title.contains("Nivel", ignoreCase = true) -> "⭐"
        title.contains("Logro", ignoreCase = true) -> "🏆"
        title.contains("Oferta", ignoreCase = true) -> "🔥"
        else -> "🔔"
    }
}
