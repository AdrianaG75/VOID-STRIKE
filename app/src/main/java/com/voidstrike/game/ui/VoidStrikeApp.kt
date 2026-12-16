package com.voidstrike.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val VoidBlack = Color(0xFF08090B)
private val VoidPanel = Color(0xFF15171C)
private val VoidYellow = Color(0xFFFFD21F)
private val VoidRed = Color(0xFFE53935)

@Composable
fun VoidStrikeApp() {
    var unlocked by remember { mutableIntStateOf(1) }
    var selected by remember { mutableIntStateOf(1) }
    var playing by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize(), color = VoidBlack) {
        Box {
            Starfield()
            if (playing) {
                GameLevelScreen(
                    level = selected,
                    onComplete = {
                        unlocked = maxOf(unlocked, (selected + 1).coerceAtMost(50))
                        playing = false
                    },
                    onExit = { playing = false }
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.height(24.dp))
                    Text("VOID", color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Black, letterSpacing = 7.sp)
                    Text("STRIKE", color = VoidYellow, fontSize = 42.sp, fontWeight = FontWeight.Black, letterSpacing = 7.sp)
                    Text("DEFENDE EL SECTOR", color = Color.LightGray, letterSpacing = 3.sp)
                    Spacer(Modifier.height(24.dp))
                    Text("SELECCIONA UN NIVEL", color = VoidYellow, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(5),
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        items((1..50).toList()) { level ->
                            val available = level <= unlocked
                            Surface(
                                color = if (level == selected) VoidYellow else VoidPanel,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.aspectRatio(1f).clickable(enabled = available) { selected = level }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        if (available) level.toString() else "🔒",
                                        color = if (level == selected) Color.Black else if (available) Color.White else Color.Gray,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    Button(
                        onClick = { playing = true },
                        enabled = selected <= unlocked,
                        colors = ButtonDefaults.buttonColors(containerColor = VoidYellow, contentColor = Color.Black),
                        modifier = Modifier.fillMaxWidth().height(54.dp)
                    ) { Text("JUGAR NIVEL $selected", fontWeight = FontWeight.Black) }
                    Text("PROGRESO: $unlocked / 50", color = Color.LightGray, modifier = Modifier.padding(top = 12.dp))
                }
            }
        }
    }
}

@Composable
private fun Starfield() {
    Canvas(Modifier.fillMaxSize()) {
        val random = Random(41)
        repeat(115) {
            val x = random.nextFloat() * size.width
            val y = random.nextFloat() * size.height
            val radius = random.nextFloat() * 1.8f + 0.4f
            drawCircle(if (it % 9 == 0) VoidYellow.copy(alpha = .7f) else Color.White.copy(alpha = .55f), radius, Offset(x, y))
        }
    }
}

@Composable
private fun GameLevelScreen(level: Int, onComplete: () -> Unit, onExit: () -> Unit) {
    var hits by remember(level) { mutableIntStateOf(0) }
    Box(Modifier.fillMaxSize().background(Color.Transparent).padding(20.dp)) {
        Column(Modifier.align(Alignment.TopCenter), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("NIVEL $level / 50", color = VoidYellow, fontSize = 24.sp, fontWeight = FontWeight.Black)
            Text("SECTOR HOSTIL", color = Color.LightGray)
        }
        Canvas(Modifier.fillMaxWidth().height(360.dp).align(Alignment.Center)) {
            val cx = size.width / 2f
            drawPolygonShip(Offset(cx, size.height * .78f), VoidYellow)
            repeat((3 + level / 5).coerceAtMost(12)) { index ->
                val x = size.width * (0.12f + index * (0.76f / ((3 + level / 5).coerceAtMost(12))))
                val y = size.height * (.16f + (index % 2) * .13f)
                drawCircle(if (index % 3 == 0) VoidRed else VoidYellow, 13f + (level.coerceAtMost(20)), Offset(x, y))
                drawCircle(VoidBlack, 5f, Offset(x, y))
            }
        }
        Column(Modifier.align(Alignment.BottomCenter), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("OBJETIVOS: $hits / 10", color = Color.White)
            Button(
                onClick = { hits++; if (hits >= 10) onComplete() },
                colors = ButtonDefaults.buttonColors(containerColor = VoidYellow, contentColor = Color.Black),
                modifier = Modifier.fillMaxWidth()
            ) { Text("DISPARAR", fontWeight = FontWeight.Black) }
            TextButton(onClick = onExit) { Text("VOLVER A NIVELES", color = VoidRed) }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPolygonShip(center: Offset, color: Color) {
    val path = androidx.compose.ui.graphics.Path().apply {
        moveTo(center.x, center.y - 42f)
        lineTo(center.x - 30f, center.y + 30f)
        lineTo(center.x, center.y + 15f)
        lineTo(center.x + 30f, center.y + 30f)
        close()
    }
    drawPath(path, color)
    drawCircle(Color.White, 5f, Offset(center.x, center.y + 2f))
}
