package com.gonzales.ecocoins

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class RecycleItem(
    val id: Int,
    val name: String,
    val emoji: String,
    val points: Int,
    val category: String,
    val description: String
)

data class RecycleCategory(
    val name: String,
    val emoji: String,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecycleScreen(onBack: () -> Unit = {}) {
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedItems by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var totalPoints by remember { mutableStateOf(0) }

    val categories = listOf(
        RecycleCategory("Plástico", "🧴", Color(0xFF2196F3)),
        RecycleCategory("Papel", "📄", Color(0xFFFF9800)),
        RecycleCategory("Vidrio", "🍾", Color(0xFF4CAF50)),
        RecycleCategory("Metal", "🥫", Color(0xFF9E9E9E)),
        RecycleCategory("Orgánico", "🍎", Color(0xFF8BC34A)),
        RecycleCategory("Electrónico", "🔌", Color(0xFF9C27B0))
    )

    val recycleItems = listOf(
        RecycleItem(1, "Botella PET", "🧴", 10, "Plástico", "Botellas de plástico PET"),
        RecycleItem(2, "Bolsa plástica", "🛍️", 5, "Plástico", "Bolsas de supermercado"),
        RecycleItem(3, "Envase plástico", "🥤", 8, "Plástico", "Vasos y envases desechables"),
        RecycleItem(4, "Papel A4", "📄", 5, "Papel", "Hojas de papel blanco"),
        RecycleItem(5, "Cartón", "📦", 15, "Papel", "Cajas de cartón"),
        RecycleItem(6, "Periódico", "📰", 8, "Papel", "Periódicos y revistas"),
        RecycleItem(7, "Botella vidrio", "🍾", 20, "Vidrio", "Botellas de vidrio"),
        RecycleItem(8, "Frasco vidrio", "🫙", 15, "Vidrio", "Frascos de conservas"),
        RecycleItem(9, "Lata aluminio", "🥫", 12, "Metal", "Latas de bebidas"),
        RecycleItem(10, "Lata conserva", "🥫", 10, "Metal", "Latas de conservas"),
        RecycleItem(11, "Restos comida", "🍎", 5, "Orgánico", "Restos de frutas y verduras"),
        RecycleItem(12, "Hojas secas", "🍂", 3, "Orgánico", "Hojas y ramas"),
        RecycleItem(13, "Pilas", "🔋", 25, "Electrónico", "Pilas y baterías"),
        RecycleItem(14, "Cable", "🔌", 15, "Electrónico", "Cables electrónicos")
    )

    val filteredItems = if (selectedCategory != null) {
        recycleItems.filter { it.category == selectedCategory }
    } else {
        recycleItems
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Registrar Reciclaje",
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
                )
            )
        },
        bottomBar = {
            if (selectedItems.isNotEmpty()) {
                BottomAppBar(
                    containerColor = Color(0xFF43A047),
                    contentColor = Color.White
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${selectedItems.values.sum()} items",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Total: ${selectedItems.entries.sumOf {
                                    val item = recycleItems.find { item -> item.id == it.key }
                                    (item?.points ?: 0) * it.value
                                }} 🪙",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Button(
                            onClick = {
                                totalPoints = selectedItems.entries.sumOf {
                                    val item = recycleItems.find { item -> item.id == it.key }
                                    (item?.points ?: 0) * it.value
                                }
                                showSuccessDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White
                            )
                        ) {
                            Text(
                                "Confirmar",
                                color = Color(0xFF43A047),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
                .padding(paddingValues)
        ) {
            // Banner informativo
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE8F5E9)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "♻️", fontSize = 40.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Registra tus reciclajes",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                        Text(
                            text = "Selecciona los items que reciclaste y gana EcoCoins",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            // Filtros de categorías
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(120.dp)
            ) {
                items(categories) { category ->
                    CategoryChip(
                        category = category,
                        isSelected = selectedCategory == category.name,
                        onClick = {
                            selectedCategory = if (selectedCategory == category.name) {
                                null
                            } else {
                                category.name
                            }
                        }
                    )
                }
            }

            // Grid de items reciclables
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredItems) { item ->
                    RecycleItemCard(
                        item = item,
                        quantity = selectedItems[item.id] ?: 0,
                        onQuantityChange = { newQuantity ->
                            selectedItems = if (newQuantity > 0) {
                                selectedItems + (item.id to newQuantity)
                            } else {
                                selectedItems - item.id
                            }
                        }
                    )
                }
            }
        }
    }

    if (showSuccessDialog) {
        RecycleSuccessDialog(
            totalPoints = totalPoints,
            totalItems = selectedItems.values.sum(),
            onDismiss = {
                showSuccessDialog = false
                selectedItems = emptyMap()
                onBack()
            }
        )
    }
}

@Composable
fun CategoryChip(
    category: RecycleCategory,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) category.color else Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 6.dp else 2.dp
        )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = category.emoji,
                fontSize = 28.sp
            )
            Text(
                text = category.name,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) Color.White else Color(0xFF2E7D32),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun RecycleItemCard(
    item: RecycleItem,
    quantity: Int,
    onQuantityChange: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (quantity > 0) Color(0xFFE8F5E9) else Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (quantity > 0) 6.dp else 2.dp
        )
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
                    .background(Color(0xFFF5F5F5)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.emoji,
                    fontSize = 32.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF2E7D32),
                textAlign = TextAlign.Center,
                maxLines = 2
            )

            Text(
                text = "+${item.points} 🪙",
                fontSize = 12.sp,
                color = Color(0xFF43A047),
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (quantity > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    IconButton(
                        onClick = { onQuantityChange(quantity - 1) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Remove,
                            contentDescription = "Disminuir",
                            tint = Color(0xFF43A047)
                        )
                    }

                    Text(
                        text = quantity.toString(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF43A047),
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    IconButton(
                        onClick = { onQuantityChange(quantity + 1) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Aumentar",
                            tint = Color(0xFF43A047)
                        )
                    }
                }
            } else {
                Button(
                    onClick = { onQuantityChange(1) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF43A047)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Agregar", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun RecycleSuccessDialog(
    totalPoints: Int,
    totalItems: Int,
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
                    text = "¡Registro Exitoso!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE8F5E9)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Has reciclado",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = "$totalItems items",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Has ganado",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "+$totalPoints",
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF43A047)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "🪙",
                                fontSize = 40.sp
                            )
                        }
                        Text(
                            text = "EcoCoins",
                            fontSize = 16.sp,
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "¡Gracias por cuidar el planeta! 🌍",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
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