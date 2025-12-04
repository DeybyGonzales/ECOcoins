package com.gonzales.ecocoins

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class QuickAction(
    val title: String,
    val icon: ImageVector,
    val color: Color,
    val points: Int,
    val emoji: String
)

data class RecentActivity(
    val action: String,
    val points: Int,
    val time: String,
    val icon: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardContent(
    userName: String = "Estudiante",
    userBalance: Int = 1250,
    onNavigateToScan: () -> Unit = {},
    onNavigateToStore: () -> Unit = {},
    onNavigateToRecycle: () -> Unit = {},
    onNavigateToShare: () -> Unit = {},
    onNavigateToRecycleAI: () -> Unit = {} // 🤖 NUEVO: Callback para Clasificador IA
) {
    var ecoCoins by remember { mutableStateOf(0) }
    val targetCoins = userBalance
    val coroutineScope = rememberCoroutineScope()

    // Animación del contador de monedas
    LaunchedEffect(Unit) {
        coroutineScope.launch {
            for (i in 0..targetCoins step 25) {
                ecoCoins = i
                delay(20)
            }
            ecoCoins = targetCoins
        }
    }

    // Animación de pulsación para las monedas
    val infiniteTransition = rememberInfiniteTransition(label = "coin")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    // 🤖 ACTUALIZADO: Acciones rápidas con IA destacada
    val quickActions = listOf(
        QuickAction("Reciclar con IA", Icons.Default.Recycling, Color(0xFF4CAF50), 50, "🤖"),
        QuickAction("Escanear QR", Icons.Default.CameraAlt, Color(0xFF2196F3), 100, "📷"),
        QuickAction("Tienda", Icons.Default.ShoppingCart, Color(0xFFE91E63), 0, "🛒"),
        QuickAction("Compartir", Icons.Default.Share, Color(0xFF9C27B0), 20, "📢")
    )

    val recentActivities = listOf(
        RecentActivity("Reciclaste 5 botellas plásticas", 50, "Hace 2h", "♻️"),
        RecentActivity("Escaneaste punto verde", 100, "Hace 5h", "📷"),
        RecentActivity("Reportaste contenedor lleno", 30, "Ayer", "🚮"),
        RecentActivity("Compartiste en redes", 20, "Hace 2 días", "📢")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "EcoCoins Campus",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF43A047),
                    titleContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = { }) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = "Notificaciones",
                            tint = Color.White
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
                .padding(paddingValues)
        ) {
            item {
                // Header con saludo
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF43A047),
                                    Color(0xFF66BB6A)
                                )
                            )
                        )
                        .padding(24.dp)
                ) {
                    Column {
                        Text(
                            text = "¡Hola, $userName! 👋",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Sigues haciendo la diferencia",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            item {
                // Tarjeta de EcoCoins principal
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {
                        Text(
                            text = "Tu Balance",
                            fontSize = 16.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "🪙",
                                fontSize = 40.sp,
                                modifier = Modifier.scale(scale)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = ecoCoins.toString(),
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF43A047)
                            )
                        }

                        Text(
                            text = "EcoCoins",
                            fontSize = 18.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Barra de progreso
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Próximo nivel: 1500 EcoCoins",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = ecoCoins / 1500f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = Color(0xFF43A047),
                                trackColor = Color(0xFFE0E0E0)
                            )
                        }
                    }
                }
            }

            // 🤖 NUEVA: Banner destacado de IA
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clickable { onNavigateToRecycleAI() },
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF4CAF50)
                    ),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🤖", fontSize = 32.sp)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Clasificador IA",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Identifica materiales con inteligencia artificial",
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            item {
                // Sección de acciones rápidas
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "Acciones Rápidas",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(quickActions) { action ->
                            QuickActionCard(
                                action = action,
                                onClick = {
                                    // 🤖 ACTUALIZADO: Routing a pantallas correspondientes
                                    when (action.title) {
                                        "Reciclar con IA" -> onNavigateToRecycleAI()
                                        "Escanear QR" -> onNavigateToScan()
                                        "Tienda" -> onNavigateToStore()
                                        "Compartir" -> onNavigateToShare()
                                    }
                                }
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))

                // Estadísticas rápidas
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Esta Semana",
                        value = "350",
                        icon = "📅",
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Este Mes",
                        value = "1,250",
                        icon = "📊",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                // Actividad reciente
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Actividad Reciente",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    recentActivities.forEach { activity ->
                        ActivityItem(activity)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            item {
                // Banner motivacional
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🌍",
                            fontSize = 40.sp
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "¡Sigue así!",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Has salvado 25kg de CO₂ este mes",
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun QuickActionCard(action: QuickAction, onClick: () -> Unit) {
    // 🤖 ACTUALIZADO: Card con diseño especial para IA
    val isAI = action.title.contains("IA")

    Card(
        modifier = Modifier
            .width(140.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isAI) Color(0xFFE8F5E9) else Color.White
        ),
        elevation = CardDefaults.cardElevation(if (isAI) 6.dp else 4.dp),
        border = if (isAI) androidx.compose.foundation.BorderStroke(
            2.dp,
            Color(0xFF4CAF50)
        ) else null
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(action.color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = action.emoji,
                    fontSize = 30.sp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = action.title,
                fontSize = 14.sp,
                fontWeight = if (isAI) FontWeight.Bold else FontWeight.Medium,
                textAlign = TextAlign.Center,
                color = if (isAI) Color(0xFF2E7D32) else Color(0xFF2E7D32)
            )
            if (action.points > 0) {
                Text(
                    text = "+${action.points} 🪙",
                    fontSize = 12.sp,
                    color = Color(0xFF43A047),
                    fontWeight = FontWeight.Bold
                )
            } else {
                Text(
                    text = "Canjea",
                    fontSize = 12.sp,
                    color = Color(0xFFE91E63),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, icon: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(text = icon, fontSize = 32.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF43A047)
            )
            Text(
                text = title,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun ActivityItem(activity: RecentActivity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE8F5E9)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = activity.icon, fontSize = 24.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activity.action,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF2E7D32)
                )
                Text(
                    text = activity.time,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            Text(
                text = "+${activity.points}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF43A047)
            )
        }
    }
}