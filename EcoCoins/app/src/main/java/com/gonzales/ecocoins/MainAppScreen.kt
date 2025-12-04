package com.gonzales.ecocoins

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gonzales.ecocoins.ui.theme.ChatbotScreen
import com.gonzales.ecocoins.ui.theme.RecycleScreenWithAI

sealed class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
) {
    object Home : BottomNavItem("home", Icons.Default.Home, "Inicio")
    object Scan : BottomNavItem("scan", Icons.Default.CameraAlt, "Escanear")
    object Store : BottomNavItem("store", Icons.Default.ShoppingCart, "Tienda")
    object Profile : BottomNavItem("profile", Icons.Default.Person, "Perfil")
    object More : BottomNavItem("more", Icons.Default.MoreHoriz, "Más")
}

@Composable
fun MainAppScreen(userName: String = "Estudiante") {
    var selectedItem by remember { mutableStateOf<BottomNavItem>(BottomNavItem.Home) }
    var showScanner by remember { mutableStateOf(false) }
    var showRecycle by remember { mutableStateOf(false) }
    var showShare by remember { mutableStateOf(false) }

    // 🤖 NUEVO: Estados para IA
    var showChatbot by remember { mutableStateOf(false) }
    var showRecycleAI by remember { mutableStateOf(false) }

    val userBalance = remember { mutableStateOf(1250) }

    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Scan,
        BottomNavItem.Store,
        BottomNavItem.Profile,
        BottomNavItem.More
    )

    // 🤖 Pantalla de Chatbot IA
    if (showChatbot) {
        ChatbotScreen(
            onNavigateBack = {
                showChatbot = false
                selectedItem = BottomNavItem.More
            }
        )
    }
    // 🤖 Pantalla de Clasificador IA
    else if (showRecycleAI) {
        RecycleScreenWithAI(
            onNavigateBack = {
                showRecycleAI = false
                selectedItem = BottomNavItem.Home
            }
        )
    }
    // Pantalla de QR Scanner
    else if (showScanner) {
        QRScannerScreen(
            onBack = {
                showScanner = false
                selectedItem = BottomNavItem.Home
            }
        )
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = Color.White,
                    contentColor = Color(0xFF43A047),
                    tonalElevation = 8.dp
                ) {
                    items.forEach { item ->
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (selectedItem == item) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            selected = selectedItem == item,
                            onClick = {
                                if (item == BottomNavItem.Scan) {
                                    showScanner = true
                                } else {
                                    selectedItem = item
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF43A047),
                                selectedTextColor = Color(0xFF43A047),
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray,
                                indicatorColor = Color(0xFFE8F5E9)
                            )
                        )
                    }
                }
            }
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)) {
                when (selectedItem) {
                    is BottomNavItem.Home -> {
                        DashboardContent(
                            userName = userName,
                            userBalance = userBalance.value,
                            onNavigateToScan = { showScanner = true },
                            onNavigateToStore = { selectedItem = BottomNavItem.Store },
                            // 🤖 NUEVO: Agregar callback para Clasificador IA
                            onNavigateToRecycleAI = { showRecycleAI = true }
                        )
                    }
                    is BottomNavItem.Scan -> {
                        // Ya se maneja con showScanner
                    }
                    is BottomNavItem.Store -> {
                        RewardsStoreScreen(
                            userBalance = userBalance.value,
                            onBack = { selectedItem = BottomNavItem.Home }
                        )
                    }
                    is BottomNavItem.Profile -> {
                        ProfileScreen(
                            userName = userName,
                            userEmail = "$userName@tecsup.edu.pe",
                            onBack = { selectedItem = BottomNavItem.Home }
                        )
                    }
                    is BottomNavItem.More -> {
                        MoreScreen(
                            onBack = { selectedItem = BottomNavItem.Home },
                            // 🤖 NUEVO: Agregar callback para Chatbot
                            onNavigateToChatbot = { showChatbot = true }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreScreen(
    onBack: () -> Unit,
    onNavigateToChatbot: () -> Unit = {} // 🤖 NUEVO parámetro
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Más Opciones",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF43A047),
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 🤖 NUEVA SECCIÓN: IA Features (Destacada)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF4CAF50)),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text(text = "🤖", fontSize = 32.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Inteligencia Artificial",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Asistente inteligente de reciclaje",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Botón Chatbot
                    Button(
                        onClick = onNavigateToChatbot,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF4CAF50)
                        )
                    ) {
                        Icon(Icons.Default.SmartToy, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Asistente IA - Pregúntame sobre reciclaje", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Próximamente",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    MoreMenuItem(
                        icon = "🏆",
                        title = "Ranking Global",
                        description = "Compite con otros usuarios"
                    )

                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    MoreMenuItem(
                        icon = "📜",
                        title = "Historial",
                        description = "Ver todas tus transacciones"
                    )

                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    MoreMenuItem(
                        icon = "👥",
                        title = "Referir Amigos",
                        description = "Invita y gana EcoCoins"
                    )

                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    MoreMenuItem(
                        icon = "🌍",
                        title = "Mapa de Puntos Verdes",
                        description = "Encuentra lugares de reciclaje"
                    )

                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    MoreMenuItem(
                        icon = "ℹ️",
                        title = "Acerca de EcoCoins",
                        description = "Conoce más sobre nosotros"
                    )

                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    MoreMenuItem(
                        icon = "⚙️",
                        title = "Configuración",
                        description = "Ajusta tu cuenta"
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(text = "💡", fontSize = 30.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "¿Tienes sugerencias?",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                        Text(
                            text = "Ayúdanos a mejorar EcoCoins",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            Button(
                onClick = { /* Cerrar sesión */ },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFD32F2F)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cerrar Sesión")
            }
        }
    }
}

@Composable
fun MoreMenuItem(icon: String, title: String, description: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Text(text = icon, fontSize = 30.sp)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF2E7D32)
            )
            Text(
                text = description,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
        Icon(
            Icons.Default.ChevronRight,
            contentDescription = null,
            tint = Color.Gray
        )
    }
}