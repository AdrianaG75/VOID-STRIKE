package com.voidstrike.game.ui

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import com.voidstrike.game.data.ProgressStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.random.Random

private val VoidBlack = Color(0xFF08090B)
private val VoidPanel = Color(0xFF15171C)
private val VoidYellow = Color(0xFFFFD21F)
private val VoidRed = Color(0xFFE53935)
private val VoidCyan = Color(0xFF46D9FF)

@Composable
fun VoidStrikeApp() {
    val context = LocalContext.current
    val store = remember { ProgressStore(context) }
    val unlocked by store.unlockedLevel.collectAsState(initial = 1)
    val scope = rememberCoroutineScope()
    var selected by remember { mutableIntStateOf(1) }
    var playing by remember { mutableStateOf(false) }

    LaunchedEffect(unlocked) { if (selected > unlocked) selected = unlocked }

    Surface(Modifier.fillMaxSize(), color = VoidBlack) {
        Box {
            Starfield()
            if (playing) {
                GameLevelScreen(
                    level = selected,
                    onComplete = {
                        scope.launch { store.completeLevel(selected) }
                        playing = false
                    },
                    onExit = { playing = false }
                )
            } else {
                Column(
                    Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.height(18.dp))
                    Text("VOID", color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Black, letterSpacing = 7.sp)
                    Text("STRIKE", color = VoidYellow, fontSize = 42.sp, fontWeight = FontWeight.Black, letterSpacing = 7.sp)
                    Text("DEFENDE EL SECTOR", color = Color.LightGray, letterSpacing = 3.sp, fontSize = 11.sp)
                    Spacer(Modifier.height(20.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("SELECCIONA UN NIVEL", color = VoidYellow, fontWeight = FontWeight.Bold)
                        Text("$unlocked / 50", color = Color.LightGray)
                    }
                    Spacer(Modifier.height(10.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(5),
                        modifier = Modifier.weight(1f).fillMaxWidth(),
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
                                        if (available) level.toString() else "×",
                                        color = if (level == selected) Color.Black else if (available) Color.White else Color.DarkGray,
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
                    Text("NIVELES DESBLOQUEADOS: $unlocked / 50", color = Color.LightGray, modifier = Modifier.padding(top = 10.dp), fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun Starfield() {
    val transition = rememberInfiniteTransition(label = "starfield")
    val scroll by transition.animateFloat(initialValue = 0f, targetValue = 1f, animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart), label = "star-scroll")
    Canvas(Modifier.fillMaxSize()) {
        val random = Random(41)
        repeat(130) {
            val x = random.nextFloat() * size.width
            val y = (random.nextFloat() * size.height + scroll * size.height) % size.height
            val r = random.nextFloat() * 1.7f + .35f
            drawCircle(if (it % 11 == 0) VoidYellow.copy(alpha = .75f) else Color.White.copy(alpha = .5f), r, Offset(x, y))
        }
    }
}

private data class Enemy(val id: Int, val x: Float, val y: Float, val hp: Int, val boss: Boolean)
private data class Shot(val x: Float, val y: Float)
private data class EnemyShot(val x: Float, val y: Float, val dx: Float = 0f)

@Composable
private fun GameLevelScreen(level: Int, onComplete: () -> Unit, onExit: () -> Unit) {
    val context = LocalContext.current
    val audio = remember { GameAudio(context) }
    val enemies = remember(level) { mutableStateListOf<Enemy>() }
    val shots = remember(level) { mutableStateListOf<Shot>() }
    val hostileShots = remember(level) { mutableStateListOf<EnemyShot>() }
    var shipX by remember(level) { mutableFloatStateOf(.5f) }
    var kills by remember(level) { mutableIntStateOf(0) }
    var lives by remember(level) { mutableIntStateOf(3) }
    var gameOver by remember { mutableStateOf(false) }
    var won by remember { mutableStateOf(false) }
    var nextId by remember { mutableIntStateOf(0) }
    var elapsed by remember { mutableIntStateOf(0) }
    val target = 12 + level * 2
    val isBossLevel = level % 5 == 0
    val bossRequired = if (isBossLevel) 1 else 0

    DisposableEffect(Unit) { onDispose { audio.release() } }
    LaunchedEffect(level, gameOver, won) {
        if (gameOver || won) return@LaunchedEffect
        var note = 0
        while (!gameOver && !won) { audio.musicTick(note++); delay(720) }
    }

    LaunchedEffect(level, gameOver, won) {
        if (gameOver || won) return@LaunchedEffect
        var spawnClock = 0
        var fireClock = 0
        var hostileClock = 0
        var secondClock = 0
        while (!gameOver && !won) {
            delay(16)
            spawnClock += 16
            fireClock += 16
            hostileClock += 16
            secondClock += 16
            if (secondClock >= 1000) { elapsed++; secondClock = 0 }
            if (fireClock >= 300) {
                shots.add(Shot(shipX, .80f))
                fireClock = 0
                audio.shot()
            }
            if (hostileClock >= (1500 - level * 15).coerceAtLeast(650)) {
                enemies.filter { it.y > 0f }.randomOrNull()?.let { shooter ->
                    if (shooter.boss) {
                        val spread = if (shooter.hp <= (12 + level) / 2) .0025f else .0015f
                        hostileShots.add(EnemyShot(shooter.x, shooter.y, -spread))
                        hostileShots.add(EnemyShot(shooter.x, shooter.y))
                        hostileShots.add(EnemyShot(shooter.x, shooter.y, spread))
                    } else hostileShots.add(EnemyShot(shooter.x, shooter.y))
                }
                hostileClock = 0
            }
            val maxEnemies = if (isBossLevel) 1 else 4
            val spawnDelay = (1150 - level * 12).coerceAtLeast(420)
            if (spawnClock >= spawnDelay && kills + enemies.size < target + bossRequired && enemies.size < maxEnemies) {
                val boss = isBossLevel && kills >= target
                enemies.add(Enemy(nextId++, Random.nextFloat() * .78f + .11f, -.08f, if (boss) 12 + level else if (nextId % 3 == 0) 2 else 1, boss))
                spawnClock = 0
            }

            val movedEnemies = enemies.map { enemy ->
                val speed = if (enemy.boss) .0022f + level * .000025f else .0032f + level * .000035f + (enemy.id % 3) * .00045f
                enemy.copy(x = (enemy.x + kotlin.math.sin(enemy.y * 18f + enemy.id) * (if (enemy.boss) .0007f else .0018f)).coerceIn(.08f, .92f), y = enemy.y + speed)
            }
            enemies.clear()
            enemies.addAll(movedEnemies)
            val movedShots = shots.map { it.copy(y = it.y - .025f) }.filter { it.y > -.08f }
            shots.clear(); shots.addAll(movedShots)
            val movedHostile = hostileShots.map { it.copy(x = (it.x + it.dx).coerceIn(.02f, .98f), y = it.y + .009f) }.filter { it.y < 1.08f }
            hostileShots.clear(); hostileShots.addAll(movedHostile)

            val remainingEnemies = enemies.toMutableList()
            val remainingShots = shots.toMutableList()
            for (enemy in enemies) {
                val hit = shots.firstOrNull { abs(it.x - enemy.x) < (if (enemy.boss) .12f else .075f) && abs(it.y - enemy.y) < .075f }
                if (hit != null) {
                    remainingShots.remove(hit)
                    val hp = enemy.hp - 1
                    remainingEnemies.remove(enemy)
                    if (hp > 0) remainingEnemies.add(enemy.copy(hp = hp))
                    else { kills++; audio.explosion() }
                }
                if (enemy.y > .91f) {
                    remainingEnemies.remove(enemy)
                    if (abs(enemy.x - shipX) < .16f) { lives--; audio.damage() }
                }
            }
            shots.clear(); shots.addAll(remainingShots)
            enemies.clear(); enemies.addAll(remainingEnemies)
            if (hostileShots.any { it.y > .78f && abs(it.x - shipX) < .07f }) {
                hostileShots.removeAll { it.y > .78f && abs(it.x - shipX) < .07f }
                lives--
                audio.damage()
            }
            if (lives <= 0) gameOver = true
            if (kills >= target + bossRequired && enemies.isEmpty()) {
                won = true
                audio.victory()
            }
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("NIVEL $level / 50", color = VoidYellow, fontWeight = FontWeight.Black, fontSize = 20.sp)
            Text("♥ ".repeat(lives.coerceAtLeast(0)), color = VoidRed, fontWeight = FontWeight.Bold)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("OBJETIVOS  $kills / ${target + bossRequired}", color = Color.White, fontSize = 12.sp)
            Text("TIEMPO  ${elapsed}s", color = Color.LightGray, fontSize = 12.sp)
        }
        Spacer(Modifier.height(8.dp))
        Box(Modifier.weight(1f).fillMaxWidth()) {
            Canvas(
                Modifier.fillMaxSize()
                    .pointerInput(gameOver, won) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            shipX = (shipX + drag.x / size.width).coerceIn(.06f, .94f)
                        }
                    }
                    .pointerInput(gameOver, won) {
                        detectTapGestures { shipX = (it.x / size.width).coerceIn(.06f, .94f) }
                    }
            ) {
                val w = size.width; val h = size.height
                enemies.forEach { enemy ->
                    val p = Offset(enemy.x * w, enemy.y * h)
                    if (enemy.boss) {
                        drawCircle(VoidRed, 32f, p)
                        drawCircle(VoidYellow, 20f, p)
                        drawCircle(VoidBlack, 9f, p)
                        drawRect(VoidRed, Offset(p.x - 38f, p.y - 45f), androidx.compose.ui.geometry.Size(76f, 5f))
                        drawRect(VoidYellow, Offset(p.x - 38f, p.y - 45f), androidx.compose.ui.geometry.Size(76f * enemy.hp / (12f + level), 5f))
                    } else {
                        val path = Path().apply {
                            when (enemy.id % 3) {
                                0 -> { moveTo(p.x, p.y + 17f); lineTo(p.x - 17f, p.y - 13f); lineTo(p.x, p.y - 5f); lineTo(p.x + 17f, p.y - 13f) }
                                1 -> { moveTo(p.x, p.y - 18f); lineTo(p.x + 18f, p.y); lineTo(p.x, p.y + 18f); lineTo(p.x - 18f, p.y) }
                                else -> { moveTo(p.x - 20f, p.y - 10f); lineTo(p.x, p.y + 15f); lineTo(p.x + 20f, p.y - 10f); lineTo(p.x + 8f, p.y - 4f); lineTo(p.x, p.y - 15f); lineTo(p.x - 8f, p.y - 4f) }
                            }
                            close()
                        }
                        drawPath(path, when (enemy.id % 3) { 0 -> VoidRed; 1 -> VoidCyan; else -> Color(0xFFB56CFF) })
                        drawCircle(VoidBlack, 4f, p)
                    }
                }
                shots.forEach { drawRoundRect(VoidYellow, Offset(it.x * w - 2.5f, it.y * h), androidx.compose.ui.geometry.Size(5f, 18f), androidx.compose.ui.geometry.CornerRadius(4f)) }
                hostileShots.forEach { drawCircle(VoidRed, 5f, Offset(it.x * w, it.y * h)) }
                val center = Offset(shipX * w, h * .88f)
                val ship = Path().apply {
                    moveTo(center.x, center.y - 28f); lineTo(center.x - 22f, center.y + 22f)
                    lineTo(center.x, center.y + 12f); lineTo(center.x + 22f, center.y + 22f); close()
                }
                drawPath(ship, VoidYellow)
                drawCircle(VoidCyan, 5f, Offset(center.x, center.y + 2f))
                drawCircle(VoidRed.copy(alpha = .7f), 5f, Offset(center.x - 8f, center.y + 25f))
                drawCircle(VoidRed.copy(alpha = .7f), 5f, Offset(center.x + 8f, center.y + 25f))
            }
            if (gameOver || won) {
                Surface(
                    Modifier.align(Alignment.Center).fillMaxWidth(.86f),
                    color = VoidPanel, shape = RoundedCornerShape(18.dp), tonalElevation = 8.dp
                ) {
                    Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (won) "SECTOR LIBERADO" else "NAVE DESTRUIDA", color = if (won) VoidYellow else VoidRed, fontWeight = FontWeight.Black, fontSize = 22.sp)
                        Text(if (won) "Nivel $level completado" else "Alcanzaste $kills objetivos", color = Color.White)
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { if (won) { audio.unlock(); onComplete() } else { onExit() } },
                            colors = ButtonDefaults.buttonColors(containerColor = VoidYellow, contentColor = Color.Black)
                        ) { Text(if (won) "CONTINUAR" else "VOLVER A NIVELES") }
                        if (gameOver) TextButton(onClick = onExit) { Text("SALIR", color = VoidRed) }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { shipX = (shipX - .12f).coerceAtLeast(.06f) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = VoidPanel)) { Text("◀", color = VoidYellow, fontSize = 20.sp) }
            Button(onClick = { shots.add(Shot(shipX, .80f)); audio.shot() }, modifier = Modifier.weight(1.4f), colors = ButtonDefaults.buttonColors(containerColor = VoidYellow, contentColor = Color.Black), enabled = !gameOver && !won) { Text("DISPARAR", fontWeight = FontWeight.Black) }
            Button(onClick = { shipX = (shipX + .12f).coerceAtMost(.94f) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = VoidPanel)) { Text("▶", color = VoidYellow, fontSize = 20.sp) }
        }
        TextButton(onClick = onExit, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("PAUSAR / VOLVER", color = VoidRed) }
    }
}

private class GameAudio(context: Context) {
    private val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
    fun shot() { tone.startTone(ToneGenerator.TONE_PROP_BEEP, 55) }
    fun explosion() { tone.startTone(ToneGenerator.TONE_PROP_NACK, 130) }
    fun damage() { tone.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 180) }
    fun victory() { tone.startTone(ToneGenerator.TONE_PROP_ACK, 350) }
    fun unlock() { tone.startTone(ToneGenerator.TONE_PROP_ACK, 220) }
    fun musicTick(step: Int) { tone.startTone(intArrayOf(ToneGenerator.TONE_DTMF_1, ToneGenerator.TONE_DTMF_3, ToneGenerator.TONE_DTMF_5, ToneGenerator.TONE_DTMF_3)[step % 4], 90) }
    fun release() { tone.release() }
}
