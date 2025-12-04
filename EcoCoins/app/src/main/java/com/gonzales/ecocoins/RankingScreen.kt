package com.gonzales.ecocoins

import androidx.compose.ui.unit.Dp
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

data class RankingUser(
    val position: Int,
    val name: String,
    val ecoCoins: Int,
    val itemsRecycled: Int,
    val level: Int,
    val avatar: String,
    val isCurrentUser: Boolean = false
)

enum class RankingPeriod(val displayName: String) {
    TODAY("Hoy"),
    WEEK("Semana"),
    MONTH("Mes"),
    ALL_TIME("Todo el tiempo")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankingScreen(
    currentUserName: String = "Estudiante",
    onBack: () -> Unit = {}
) {
    var selectedPeriod by remember { mutableStateOf(RankingPeriod.MONTH) }
    var showAnimation by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(300)
        showAnimation = true
    }

    // Datos de ejemplo del ranking
    val rankingUsers = listOf(
        RankingUser(1, "María González", 3450, 187, 8, "👩"),
        RankingUser(2, "Carlos Ruiz", 3120, 165, 7, "👨"),
        RankingUser(3, "Ana Martínez", 2890, 142, 7, "👩"),
        RankingUser(4, "Juan Pérez", 2650, 128, 6, "👨"),
        RankingUser(5, "Lucía Torres", 2420, 119, 6, "👩"),
        RankingUser(6, currentUserName, 2250, 114, 5, "👤", true),
        RankingUser(7, "Diego López", 2180, 109, 5, "👨"),
        RankingUser(8, "Sofia Ramírez", 2050, 98, 5, "👩"),
        RankingUser(9, "Miguel Ángel", 1920, 91, 5, "👨"),
        RankingUser(10, "Valentina Cruz", 1780, 84, 4, "👩"),
        RankingUser(11, "Roberto Silva", 1650, 79, 4, "👨"),
        RankingUser(12, "Camila Flores", 1520, 73, 4, "👩"),
        RankingUser(13, "Andrés Vega", 1390, 67, 4, "👨"),
        RankingUser(14, "Isabella Morales", 1280, 62, 3, "👩"),
        RankingUser(15, "Gabriel Soto", 1150, 56, 3, "👨")
    )

    val currentUser = rankingUsers.find { it.isCurrentUser }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Ranking Global",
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
                    IconButton(onClick = { }) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = "Información",
                            tint = Color.White
                        )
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
            // Banner motivacional
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF43A047)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🏆", fontSize = 40.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "¡Compite y Gana!",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Los mejores recicladores del campus",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            // Filtros de período
            ScrollableTabRow(
                selectedTabIndex = RankingPeriod.values().indexOf(selectedPeriod),
                containerColor = Color.White,
                contentColor = Color(0xFF43A047),
                edgePadding = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                RankingPeriod.values().forEach { period ->
                    Tab(
                        selected = selectedPeriod == period,
                        onClick = { selectedPeriod = period },
                        text = {
                            Text(
                                text = period.displayName,
                                fontWeight = if (selectedPeriod == period) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Podio Top 3
                item {
                    AnimatedVisibility(
                        visible = showAnimation,
                        enter = fadeIn() + slideInVertically()
                    ) {
                        PodiumSection(
                            first = rankingUsers[0],
                            second = rankingUsers[1],
                            third = rankingUsers[2]
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Clasificación General",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                // Tu posición destacada
                currentUser?.let { user ->
                    item {
                        AnimatedVisibility(
                            visible = showAnimation,
                            enter = fadeIn() + expandVertically()
                        ) {
                            CurrentUserCard(user)
                        }
                    }
                }

                item {
                    Divider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = Color(0xFFE0E0E0)
                    )
                }

                // Lista de usuarios del 4 en adelante
                itemsIndexed(rankingUsers.drop(3)) { index, user ->
                    AnimatedVisibility(
                        visible = showAnimation,
                        enter = fadeIn(
                            animationSpec = tween(
                                durationMillis = 300,
                                delayMillis = 50 * index
                            )
                        ) + slideInVertically(
                            animationSpec = tween(
                                durationMillis = 300,
                                delayMillis = 50 * index
                            )
                        )
                    ) {
                        if (!user.isCurrentUser) {
                            RankingUserCard(user)
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
fun PodiumSection(
    first: RankingUser,
    second: RankingUser,
    third: RankingUser
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "🏆 Podio de Campeones",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                // Segundo lugar
                PodiumPlace(
                    user = second,
                    medal = "🥈",
                    color = Color(0xFFC0C0C0),
                    height = 100.dp
                )

                // Primer lugar
                PodiumPlace(
                    user = first,
                    medal = "🥇",
                    color = Color(0xFFFFD700),
                    height = 130.dp
                )

                // Tercer lugar
                PodiumPlace(
                    user = third,
                    medal = "🥉",
                    color = Color(0xFFCD7F32),
                    height = 80.dp
                )
            }
        }
    }
}

@Composable
fun PodiumPlace(
    user: RankingUser,
    medal: String,
    color: Color,
    height: Dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "podium")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(100.dp)
    ) {
        // Avatar con medalla
        Box(
            contentAlignment = Alignment.TopEnd
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .scale(if (user.position == 1) scale else 1f)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                color.copy(alpha = 0.3f),
                                color.copy(alpha = 0.1f)
                            )
                        )
                    )
                    .border(3.dp, color, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = user.avatar,
                    fontSize = 30.sp
                )
            }
            Text(
                text = medal,
                fontSize = 24.sp,
                modifier = Modifier.offset(x = 8.dp, y = (-8).dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = user.name,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2E7D32),
            textAlign = TextAlign.Center,
            maxLines = 2
        )

        Text(
            text = "${user.ecoCoins} 🪙",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF43A047)
        )

        // Podio
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .background(
                    color.copy(alpha = 0.3f),
                    RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                )
                .border(
                    2.dp,
                    color,
                    RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "#${user.position}",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
fun CurrentUserCard(user: RankingUser) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE8F5E9)
        ),
        elevation = CardDefaults.cardElevation(6.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Posición
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF43A047),
                                Color(0xFF2E7D32)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#${user.position}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Avatar
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(2.dp, Color(0xFF43A047), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = user.avatar, fontSize = 26.sp)
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "¡Eres tú!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "⭐", fontSize = 16.sp)
                }
                Text(
                    text = "${user.ecoCoins} EcoCoins",
                    fontSize = 14.sp,
                    color = Color(0xFF43A047),
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${user.itemsRecycled} items reciclados",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            // Nivel
            Badge(
                containerColor = Color(0xFF43A047)
            ) {
                Text(
                    text = "Nv. ${user.level}",
                    fontSize = 12.sp,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun RankingUserCard(user: RankingUser) {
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
            // Posición
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF5F5F5)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#${user.position}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Avatar
            Box(
                modifier = Modifier
                    .size(45.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE8F5E9)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = user.avatar, fontSize = 24.sp)
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF2E7D32)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${user.ecoCoins}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF43A047)
                    )
                    Text(
                        text = " 🪙",
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "• ${user.itemsRecycled} items",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            // Nivel
            Text(
                text = "Nv. ${user.level}",
                fontSize = 13.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
        }
    }
}