package com.gonzales.ecocoins

import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

data class ShareOption(
    val id: Int,
    val title: String,
    val description: String,
    val icon: String,
    val points: Int,
    val color: Color,
    val action: String
)

data class ShareTemplate(
    val id: Int,
    val title: String,
    val message: String,
    val emoji: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareScreen(
    userName: String = "Estudiante",
    userCoins: Int = 1250,
    onBack: () -> Unit = {}
) {
    var showSuccessDialog by remember { mutableStateOf(false) }
    var selectedOption by remember { mutableStateOf<ShareOption?>(null) }
    var earnedPoints by remember { mutableStateOf(0) }

    val shareOptions = listOf(
        ShareOption(
            1,
            "Compartir en WhatsApp",
            "Comparte con tus contactos",
            "💬",
            20,
            Color(0xFF25D366),
            "whatsapp"
        ),
        ShareOption(
            2,
            "Compartir en Facebook",
            "Publica en tu muro",
            "📘",
            20,
            Color(0xFF1877F2),
            "facebook"
        ),
        ShareOption(
            3,
            "Compartir en Instagram",
            "Historia o publicación",
            "📸",
            20,
            Color(0xFFE4405F),
            "instagram"
        ),
        ShareOption(
            4,
            "Compartir en Twitter",
            "Tweet sobre EcoCoins",
            "🐦",
            20,
            Color(0xFF1DA1F2),
            "twitter"
        ),
        ShareOption(
            5,
            "Invitar Amigos",
            "Código de referido",
            "👥",
            50,
            Color(0xFF9C27B0),
            "referral"
        ),
        ShareOption(
            6,
            "Enviar por Email",
            "Comparte por correo",
            "📧",
            15,
            Color(0xFFFF5722),
            "email"
        )
    )

    val templates = listOf(
        ShareTemplate(
            1,
            "Mi Progreso",
            "¡He ganado $userCoins EcoCoins reciclando en mi campus! 🌱 Únete a EcoCoins y ayuda al planeta mientras ganas recompensas. #EcoCoins #Sostenibilidad",
            "🌱"
        ),
        ShareTemplate(
            2,
            "Motivacional",
            "¡Cada botella cuenta! 🌍 Reciclando en mi campus con EcoCoins. Juntos podemos hacer la diferencia. ¿Te unes? #ReciclajeInteligente",
            "🌍"
        ),
        ShareTemplate(
            3,
            "Impacto Ambiental",
            "He salvado 25kg de CO₂ este mes con EcoCoins 🌳 ¡El cambio empieza con pequeñas acciones! #CuidaElPlaneta",
            "🌳"
        ),
        ShareTemplate(
            4,
            "Logros",
            "¡Nuevo logro desbloqueado en EcoCoins! 🏆 Sigo sumando puntos por reciclar. ¿Quién se anima a competir? #EcoWarrior",
            "🏆"
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Compartir EcoCoins",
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
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                // Banner informativo
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF43A047)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "📢", fontSize = 50.sp)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "¡Comparte y Gana!",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Gana hasta 50 EcoCoins por compartir",
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Opciones para Compartir",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
            }

            items(shareOptions) { option ->
                ShareOptionCard(
                    option = option,
                    onClick = {
                        selectedOption = option
                        earnedPoints = option.points
                        showSuccessDialog = true
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Plantillas de Mensajes",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
            }

            items(templates) { template ->
                TemplateCard(
                    template = template,
                    userName = userName
                )
            }

            item {
                // Estadísticas de compartir
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE8F5E9)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "📊 Tus Estadísticas",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatItem("15", "Compartidos", "📤")
                            StatItem("8", "Referidos", "👥")
                            StatItem("280", "EcoCoins ganados", "🪙")
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showSuccessDialog && selectedOption != null) {
        ShareSuccessDialog(
            option = selectedOption!!,
            points = earnedPoints,
            onDismiss = {
                showSuccessDialog = false
                selectedOption = null
            }
        )
    }
}

@Composable
fun ShareOptionCard(
    option: ShareOption,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(
                        option.color.copy(alpha = 0.2f),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option.icon,
                    fontSize = 32.sp
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = option.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
                Text(
                    text = option.description,
                    fontSize = 13.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "+${option.points} 🪙",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF43A047)
                )
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color.Gray
            )
        }
    }
}

@Composable
fun TemplateCard(
    template: ShareTemplate,
    userName: String
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded },
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = template.emoji, fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = template.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                }
                Icon(
                    if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = Color.Gray
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    Text(
                        text = template.message,
                        fontSize = 14.sp,
                        color = Color(0xFF424242),
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { /* Copiar al portapapeles */ },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF43A047)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Copiar Mensaje")
                    }
                }
            }
        }
    }
}

@Composable
fun StatItem(value: String, label: String, emoji: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = emoji, fontSize = 24.sp)
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2E7D32)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ShareSuccessDialog(
    option: ShareOption,
    points: Int,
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
                    text = "¡Gracias por Compartir!",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = option.icon,
                    fontSize = 50.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = option.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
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
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Has ganado",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "+$points",
                                fontSize = 44.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF43A047)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "🪙",
                                fontSize = 36.sp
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
                    text = "¡Sigue compartiendo para ganar más puntos! 🌍",
                    fontSize = 13.sp,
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
