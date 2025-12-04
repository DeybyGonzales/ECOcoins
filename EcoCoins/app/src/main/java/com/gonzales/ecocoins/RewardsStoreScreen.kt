package com.gonzales.ecocoins

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class Reward(
    val id: Int,
    val name: String,
    val description: String,
    val price: Int,
    val emoji: String,
    val category: String,
    val stock: Int,
    val discount: Int? = null
)

enum class RewardCategory(val displayName: String) {
    ALL("Todos"),
    FOOD("Comida"),
    EDUCATION("Educación"),
    MERCHANDISE("Merchandising"),
    EXPERIENCES("Experiencias")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardsStoreScreen(
    userBalance: Int = 1250,
    onBack: () -> Unit = {}
) {
    var selectedCategory by remember { mutableStateOf(RewardCategory.ALL) }
    var showPurchaseDialog by remember { mutableStateOf(false) }
    var selectedReward by remember { mutableStateOf<Reward?>(null) }
    var currentBalance by remember { mutableStateOf(userBalance) }

    val rewards = listOf(
        Reward(1, "Café Gratis", "Un café en la cafetería del campus", 100, "☕", "FOOD", 15, 20),
        Reward(2, "Almuerzo Saludable", "Menú del día en el comedor", 250, "🥗", "FOOD", 10),
        Reward(3, "Snack Ecológico", "Barra de granola orgánica", 50, "🍫", "FOOD", 25, 10),
        Reward(4, "Libro Digital", "E-book de sostenibilidad", 300, "📚", "EDUCATION", 50),
        Reward(5, "Curso Online", "Curso de energías renovables", 800, "🎓", "EDUCATION", 20, 15),
        Reward(6, "Taller Práctico", "Taller de compostaje", 400, "🌱", "EDUCATION", 8),
        Reward(7, "Camiseta EcoCampus", "Camiseta 100% algodón orgánico", 500, "👕", "MERCHANDISE", 12),
        Reward(8, "Botella Reutilizable", "Botella térmica de acero", 350, "🍶", "MERCHANDISE", 18, 25),
        Reward(9, "Mochila Ecológica", "Mochila de materiales reciclados", 600, "🎒", "MERCHANDISE", 10),
        Reward(10, "Tour Campus Verde", "Visita guiada áreas sostenibles", 200, "🚶", "EXPERIENCES", 15),
        Reward(11, "Cine Gratis", "Entrada para cine campus", 150, "🎬", "EXPERIENCES", 20, 30),
        Reward(12, "Evento Musical", "Entrada a concierto ecológico", 450, "🎵", "EXPERIENCES", 12)
    )

    val filteredRewards = if (selectedCategory == RewardCategory.ALL) {
        rewards
    } else {
        rewards.filter { it.category == selectedCategory.name }
    }

    // Animación para el balance
    val infiniteTransition = rememberInfiniteTransition(label = "balance")
    val balanceScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Tienda de Recompensas",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF43A047),
                    titleContentColor = Color.White
                ),
                actions = {
                    // Balance en el top bar
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White.copy(alpha = 0.2f)
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "🪙",
                                fontSize = 20.sp,
                                modifier = Modifier.scale(balanceScale)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = currentBalance.toString(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
                .padding(paddingValues)
        ) {
            // Banner promocional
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
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🎁", fontSize = 40.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "¡Ofertas Especiales!",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Hasta 30% de descuento",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Text(
                        text = "🔥",
                        fontSize = 30.sp
                    )
                }
            }

            // Filtros de categorías
            ScrollableTabRow(
                selectedTabIndex = RewardCategory.values().indexOf(selectedCategory),
                containerColor = Color.White,
                contentColor = Color(0xFF43A047),
                edgePadding = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                RewardCategory.values().forEach { category ->
                    Tab(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        text = {
                            Text(
                                text = category.displayName,
                                fontWeight = if (selectedCategory == category) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            // Lista de recompensas
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredRewards) { reward ->
                    RewardCard(
                        reward = reward,
                        userBalance = currentBalance,
                        onClick = {
                            selectedReward = reward
                            showPurchaseDialog = true
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }

    // Diálogo de compra
    if (showPurchaseDialog && selectedReward != null) {
        PurchaseDialog(
            reward = selectedReward!!,
            userBalance = currentBalance,
            onDismiss = { showPurchaseDialog = false },
            onConfirm = {
                val finalPrice = selectedReward!!.discount?.let { discount ->
                    selectedReward!!.price * (100 - discount) / 100
                } ?: selectedReward!!.price

                currentBalance -= finalPrice
                showPurchaseDialog = false
            }
        )
    }
}

@Composable
fun RewardCard(
    reward: Reward,
    userBalance: Int,
    onClick: () -> Unit
) {
    val canAfford = userBalance >= reward.price
    val finalPrice = reward.discount?.let { discount ->
        reward.price * (100 - discount) / 100
    } ?: reward.price

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = canAfford && reward.stock > 0, onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (canAfford && reward.stock > 0) Color.White else Color.White.copy(alpha = 0.6f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (canAfford && reward.stock > 0) 4.dp else 1.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Emoji del producto
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFE8F5E9),
                                Color(0xFFC8E6C9)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = reward.emoji,
                    fontSize = 36.sp
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Info del producto
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reward.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (canAfford && reward.stock > 0) Color(0xFF2E7D32) else Color.Gray
                )
                Text(
                    text = reward.description,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (reward.discount != null) {
                        Text(
                            text = "${reward.price} 🪙",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textDecoration = TextDecoration.LineThrough
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Badge(
                            containerColor = Color(0xFFFF5722)
                        ) {
                            Text(
                                text = "-${reward.discount}%",
                                fontSize = 10.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$finalPrice",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (canAfford && reward.stock > 0) Color(0xFF43A047) else Color.Gray
                    )
                    Text(
                        text = " 🪙",
                        fontSize = 18.sp
                    )
                }

                if (reward.stock < 5) {
                    Text(
                        text = "¡Solo ${reward.stock} disponibles!",
                        fontSize = 11.sp,
                        color = Color(0xFFFF9800),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Indicador de disponibilidad
            if (!canAfford && reward.stock > 0) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = "Bloqueado",
                    tint = Color.Gray,
                    modifier = Modifier.size(24.dp)
                )
            } else if (reward.stock == 0) {
                Text(
                    text = "Agotado",
                    fontSize = 12.sp,
                    color = Color.Red,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Icon(
                    Icons.Default.ShoppingCart,
                    contentDescription = "Canjear",
                    tint = Color(0xFF43A047),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun PurchaseDialog(
    reward: Reward,
    userBalance: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    var showSuccess by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val finalPrice = reward.discount?.let { discount ->
        reward.price * (100 - discount) / 100
    } ?: reward.price

    if (showSuccess) {
        SuccessPurchaseDialog(
            reward = reward,
            onDismiss = onDismiss
        )
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp),
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = reward.emoji,
                        fontSize = 60.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Confirmar Canje",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                }
            },
            text = {
                Column {
                    Text(
                        text = reward.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = reward.description,
                        fontSize = 14.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )

                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Precio:",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (reward.discount != null) {
                                Text(
                                    text = "${reward.price}",
                                    fontSize = 14.sp,
                                    color = Color.Gray,
                                    textDecoration = TextDecoration.LineThrough
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = "$finalPrice 🪙",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF43A047)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Tu balance:",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = "$userBalance 🪙",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Balance después:",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = "${userBalance - finalPrice} 🪙",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1976D2)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            showSuccess = true
                            delay(2500)
                            onConfirm()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF43A047)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Confirmar Canje", fontSize = 16.sp)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancelar", color = Color.Gray)
                }
            }
        )
    }
}

@Composable
fun SuccessPurchaseDialog(
    reward: Reward,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "🎉",
                    fontSize = 80.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "¡Canje Exitoso!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = reward.emoji,
                    fontSize = 50.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = reward.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF43A047),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE8F5E9)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Presenta este código en el punto de canje",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, start = 16.dp, end = 16.dp)
                    )
                    Text(
                        text = "ECO-${reward.id}${System.currentTimeMillis() % 10000}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF43A047)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("¡Genial!", fontSize = 16.sp)
            }
        }
    )
}