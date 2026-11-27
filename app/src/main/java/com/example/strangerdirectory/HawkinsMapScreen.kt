package com.example.strangerdirectory

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * ОФИЦИАЛЬНАЯ ВЫСОКОДЕТАЛИЗИРОВАННАЯ КАРТА ХОУКИНСА (KYLE LAMBERT x NETFLIX):
 * - Настоящая художественная карта города со всеми зданиями (ТЦ Старкорт, Лаборатория,
 *   Школа, Дом Крилов, Свалка, Хижина Хоппера, Камчатка и др.)
 * - Переключение в режим «Изнанки» с багровым разломом, грозой и Истязателем Разума
 * - Интерактивные сенсорные значки с пульсацией, подсветкой и открытием досье персонажей
 * - Свободное масштабирование (pinch-to-zoom) от 1.0x до 3.5x и панорамирование
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HawkinsMapScreen(onEntityClick: (Int) -> Unit) {
    var selectedLocation by remember { mutableStateOf<HawkinsLocation?>(null) }
    var isUpsideDown by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("Все") }
    var showFullDossierList by remember { mutableStateOf(false) }

    // Зум и панорамирование
    var userZoom by remember { mutableFloatStateOf(1.0f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val locations = remember { DataRepository.locations }
    val categories = listOf("Все", "База героев", "Город", "Аномалия", "Секретно")

    val filteredLocations = remember(selectedCategory) {
        if (selectedCategory == "Все") locations
        else locations.filter { it.category == selectedCategory }
    }

    // Если открыт подробный список досье локации
    if (showFullDossierList && selectedLocation != null) {
        val loc = selectedLocation!!
        val entitiesAtLoc = DataRepository.allEntities.filter { it.id in loc.entityIds }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(if (isUpsideDown) Color(0xFF09020D) else Color.Black)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF16161E)),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(loc.accentColor.toInt()))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${loc.emoji} ${loc.name}",
                            color = Color(loc.accentColor.toInt()),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                        IconButton(onClick = { showFullDossierList = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isUpsideDown && loc.upsideDownTitle.isNotEmpty()) loc.upsideDownTitle else loc.description,
                        color = Color(0xFFCCCCCC),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { showFullDossierList = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(loc.accentColor.toInt())),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Вернуться к интерактивной карте", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text(
                text = "Досье персонажей локации (${entitiesAtLoc.size}):",
                color = Color.Gray,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                style = MaterialTheme.typography.titleMedium
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                items(entitiesAtLoc) { entity ->
                    EntityCard(
                        entity = entity,
                        isUpsideDown = isUpsideDown,
                        accentColor = Color(loc.accentColor.toInt()),
                        onClick = { onEntityClick(entity.id) }
                    )
                }
            }
        }
        return
    }

    // --- ОСНОВНОЙ ЭКРАН ХУДОЖЕСТВЕННОЙ КАРТЫ ХОУКИНСА ---
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        val screenW = constraints.maxWidth.toFloat()
        val screenH = constraints.maxHeight.toFloat()

        // Размеры официальной художественной карты Хоукинса (1432 x 1811)
        // Карта занимает 100% ширины экрана без боковых черных пустот
        val mapAspect = 1811f / 1432f
        val mapVirtualW = screenW
        val mapVirtualH = screenW * mapAspect

        val density = LocalDensity.current
        val mapWidthDp = with(density) { mapVirtualW.toDp() }
        val mapHeightDp = with(density) { mapVirtualH.toDp() }

        // Центрирование карты по вертикали в зоне просмотра
        val initialCenterOffsetX = 0f
        val initialCenterOffsetY = ((screenH - mapVirtualH) / 2f).coerceAtLeast(0f)

        val totalOffsetX = initialCenterOffsetX + panOffset.x
        val totalOffsetY = initialCenterOffsetY + panOffset.y

        // Область интерактивного взаимодействия
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        userZoom = (userZoom * zoom).coerceIn(1.0f, 3.5f)
                        val maxPanX = (mapVirtualW * userZoom - screenW).coerceAtLeast(0f) * 0.5f + 80f
                        val maxPanY = (mapVirtualH * userZoom - screenH).coerceAtLeast(0f) * 0.5f + 200f
                        panOffset = Offset(
                            x = (panOffset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                            y = (panOffset.y + pan.y).coerceIn(-maxPanY, maxPanY)
                        )
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { tapOffset ->
                        val worldX = (tapOffset.x - totalOffsetX) / userZoom
                        val worldY = (tapOffset.y - totalOffsetY) / userZoom

                        var clickedLoc: HawkinsLocation? = null
                        var minDistance = Float.MAX_VALUE

                        // Радиус попадания по значку (50px в координатах карты)
                        for (loc in filteredLocations) {
                            val locPxX = loc.xNorm * mapVirtualW
                            val locPxY = loc.yNorm * mapVirtualH
                            val d = hypot(worldX - locPxX, worldY - locPxY)
                            if (d < 50f && d < minDistance) {
                                minDistance = d
                                clickedLoc = loc
                            }
                        }

                        if (clickedLoc != null) {
                            selectedLocation = clickedLoc
                            // Плавное центрирование на выбранном объекте
                            val targetPanX = screenW / 2f - clickedLoc.xNorm * mapVirtualW * userZoom
                            val targetPanY = screenH / 2f - clickedLoc.yNorm * mapVirtualH * userZoom - initialCenterOffsetY
                            panOffset = Offset(targetPanX * 0.7f, targetPanY * 0.7f)
                        } else {
                            selectedLocation = null
                        }
                    }
                }
        ) {
            Box(
                modifier = Modifier
                    .size(mapWidthDp, mapHeightDp)
                    .graphicsLayer {
                        translationX = totalOffsetX
                        translationY = totalOffsetY
                        scaleX = userZoom
                        scaleY = userZoom
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0f)
                    }
            ) {
                // 1. ОФИЦИАЛЬНАЯ ХУДОЖЕСТВЕННАЯ ИЛЛЮСТРАЦИЯ ХОУКИНСА (КРАЙ В КРАЙ)
                Image(
                    painter = painterResource(
                        id = if (isUpsideDown) R.drawable.hawkins_official_map_upside_down
                        else R.drawable.hawkins_official_map
                    ),
                    contentDescription = "Официальная карта Хоукинса",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )

                // 2. ДИНАМИЧЕСКИЕ ЭФФЕКТЫ ИЗНАНКИ (ПУЛЬСИРУЮЩИЕ РАЗЛОМЫ)
                if (isUpsideDown) {
                    UpsideDownRiftOverlay(
                        modifier = Modifier.fillMaxSize(),
                        mapW = mapVirtualW,
                        mapH = mapVirtualH
                    )
                }

                // 3. ИНТЕРАКТИВНЫЕ ЗНАЧКИ ЛОКАЦИЙ НА ТОЧНЫХ ОБЪЕКТАХ КАРТЫ
                filteredLocations.forEach { loc ->
                    val isSelected = selectedLocation?.id == loc.id
                    val pinLeft = loc.xNorm * mapVirtualW
                    val pinTop = loc.yNorm * mapVirtualH

                    Box(
                        modifier = Modifier
                            .layout { measurable, constraints ->
                                val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
                                layout(0, 0) {
                                    val badgeRadiusPx = 27.dp.roundToPx()
                                    val x = (pinLeft - placeable.width / 2f).roundToInt()
                                    val y = if (loc.labelOnTop) {
                                        (pinTop - placeable.height + badgeRadiusPx).roundToInt()
                                    } else {
                                        (pinTop - badgeRadiusPx).roundToInt()
                                    }
                                    placeable.placeRelative(x, y)
                                }
                            }
                            .zIndex(if (isSelected) 10f else 2f)
                    ) {
                        InteractiveMapPin(
                            location = loc,
                            isSelected = isSelected,
                            isUpsideDown = isUpsideDown,
                            onClick = {
                                selectedLocation = loc
                                val targetPanX = screenW / 2f - loc.xNorm * mapVirtualW * userZoom
                                val targetPanY = screenH / 2f - loc.yNorm * mapVirtualH * userZoom - initialCenterOffsetY
                                panOffset = Offset(targetPanX * 0.7f, targetPanY * 0.7f)
                            }
                        )
                    }
                }
            }
        }

        // --- ВЕРХНЯЯ ШТАТНАЯ ПАНЕЛЬ И ФИЛЬТРЫ ---
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.95f),
                            Color.Black.copy(alpha = 0.75f),
                            Color.Transparent
                        )
                    )
                )
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = null,
                            tint = if (isUpsideDown) Color(0xFFFF1744) else Color(0xFF00E5FF),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isUpsideDown) "КАРТА ИЗНАНКИ • 1983" else "ХОУКИНС, ИНДИАНА • 1983",
                            color = if (isUpsideDown) Color(0xFFFF1744) else Color.White,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp
                        )
                    }
                    Text(
                        text = if (isUpsideDown) "ГНЕЗДА МОНСТРОВ И АНОМАЛИИ ВЕКНЫ" else "ОФИЦИАЛЬНЫЙ АТЛАС ГОРОДА ХОУКИНС",
                        color = Color.Gray,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Кнопка переключения Изнанки
                Button(
                    onClick = { isUpsideDown = !isUpsideDown },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isUpsideDown) Color(0xFF260410) else Color(0xFF102033)
                    ),
                    shape = RoundedCornerShape(18.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.5.dp,
                        if (isUpsideDown) Color(0xFFFF1744) else Color(0xFF00E5FF)
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isUpsideDown) "⚡ ИЗНАНКА" else "🌲 1983 ГОД",
                        color = if (isUpsideDown) Color(0xFFFF5252) else Color(0xFF00E5FF),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Чипы фильтрации категорий
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(categories) { cat ->
                    val isCatSelected = selectedCategory == cat
                    val chipAccent = if (isUpsideDown) Color(0xFFFF1744) else Color(0xFFE50914)

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isCatSelected) chipAccent.copy(alpha = 0.28f) else Color(0xFF141720)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isCatSelected) chipAccent else Color(0xFF2A3142),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = cat,
                            color = if (isCatSelected) Color.White else Color(0xFF9AA4B2),
                            fontSize = 11.sp,
                            fontWeight = if (isCatSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        // --- ПЛАВАЮЩИЕ КНОПКИ ЗУМА И ОБЗОРА ---
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = if (selectedLocation != null) 245.dp else 24.dp)
                .zIndex(8f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FloatingMapButton(icon = Icons.Default.Add, contentDescription = "Приблизить") {
                userZoom = (userZoom * 1.35f).coerceAtMost(3.5f)
            }
            FloatingMapButton(icon = Icons.Default.Remove, contentDescription = "Отдалить") {
                userZoom = (userZoom * 0.75f).coerceAtLeast(1.0f)
            }
            FloatingMapButton(icon = Icons.Default.MyLocation, contentDescription = "Общий вид") {
                userZoom = 1.0f
                panOffset = Offset.Zero
            }
        }

        // --- ВСПЛЫВАЮЩЕЕ ДОСЬЕ ЛОКАЦИИ (С АВАТАРАМИ ГЕРОЕВ) ---
        AnimatedVisibility(
            visible = selectedLocation != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            if (selectedLocation != null) {
                LocationPreviewSheet(
                    location = selectedLocation!!,
                    isUpsideDown = isUpsideDown,
                    onClose = { selectedLocation = null },
                    onOpenFullList = { showFullDossierList = true },
                    onEntityClick = onEntityClick
                )
            }
        }
    }
}

/**
 * Анимированные кровавые разломы поверх карты Изнанки
 */
@Composable
private fun UpsideDownRiftOverlay(
    modifier: Modifier = Modifier,
    mapW: Float,
    mapH: Float
) {
    val infiniteTransition = rememberInfiniteTransition(label = "riftBlink")
    val riftAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "riftAlpha"
    )

    Canvas(modifier = modifier) {
        val riftRed = Color(0xFFFF1744).copy(alpha = riftAlpha)
        val riftCore = Color.White.copy(alpha = riftAlpha)

        val w = size.width
        val h = size.height

        // Координаты эпицентров ворот 4-го сезона
        val creelCenter = Offset(0.5489f * w, 0.5500f * h)
        val labCenter = Offset(0.2556f * w, 0.4285f * h)
        val starcourtCenter = Offset(0.7444f * w, 0.5389f * h)
        val schoolCenter = Offset(0.7165f * w, 0.3457f * h)
        val cemeteryCenter = Offset(0.8450f * w, 0.4750f * h)

        // Разломы сходятся к логову Векны (Дому Крилов)
        val r1 = Path().apply {
            moveTo(labCenter.x, labCenter.y)
            lineTo(0.40f * w, 0.51f * h)
            lineTo(creelCenter.x, creelCenter.y)
        }
        val r2 = Path().apply {
            moveTo(starcourtCenter.x, starcourtCenter.y)
            lineTo(0.66f * w, 0.54f * h)
            lineTo(creelCenter.x, creelCenter.y)
        }
        val r3 = Path().apply {
            moveTo(schoolCenter.x, schoolCenter.y)
            lineTo(0.63f * w, 0.44f * h)
            lineTo(creelCenter.x, creelCenter.y)
        }
        val r4 = Path().apply {
            moveTo(cemeteryCenter.x, cemeteryCenter.y)
            lineTo(0.70f * w, 0.52f * h)
            lineTo(creelCenter.x, creelCenter.y)
        }

        listOf(r1, r2, r3, r4).forEach { p ->
            drawPath(p, Color(0xFFFF1744).copy(alpha = riftAlpha * 0.35f), style = Stroke(12f))
            drawPath(p, riftRed, style = Stroke(4.5f))
            drawPath(p, riftCore, style = Stroke(1.5f))
        }

        // Эпицентр в Доме Крилов (логово Векны)
        drawCircle(Color(0xFFFF1744).copy(alpha = 0.4f), radius = 26f, center = creelCenter)
        drawCircle(Color.White, radius = 6f, center = creelCenter)
    }
}

/**
 * Интерактивный значок локации (с неоновым свечением, эмодзи и счетчиком досье)
 */
@Composable
private fun InteractiveMapPin(
    location: HawkinsLocation,
    isSelected: Boolean,
    isUpsideDown: Boolean,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pinPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 2.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    val pinColor = if (isUpsideDown) Color(0xFFFF1744) else Color(location.accentColor.toInt())

    val labelComposable = @Composable {
        Box(
            modifier = Modifier
                .background(Color(0xFF0C1019).copy(alpha = 0.94f), RoundedCornerShape(6.dp))
                .border(
                    width = 1.dp,
                    color = if (isSelected) Color(0xFFFFEB3B) else Color(0xFF2B3648),
                    shape = RoundedCornerShape(6.dp)
                )
                .padding(horizontal = 6.dp, vertical = 1.5.dp)
        ) {
            Text(
                text = location.name,
                color = if (isSelected) Color(0xFFFFEB3B) else Color.White,
                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    val badgeComposable = @Composable {
        Box(
            modifier = Modifier.size(54.dp),
            contentAlignment = Alignment.Center
        ) {
            // Волна сонара
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .graphicsLayer {
                        scaleX = pulseScale
                        scaleY = pulseScale
                        alpha = pulseAlpha
                    }
                    .background(pinColor, CircleShape)
            )

            // Основной значок
            Box(
                modifier = Modifier
                    .size(if (isSelected) 42.dp else 36.dp)
                    .shadow(if (isSelected) 14.dp else 6.dp, CircleShape, spotColor = pinColor)
                    .background(Color(0xFF0F121C), CircleShape)
                    .border(
                        width = if (isSelected) 3.dp else 2.dp,
                        color = if (isSelected) Color(0xFFFFEB3B) else pinColor,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = location.emoji,
                    fontSize = if (isSelected) 18.sp else 15.sp
                )
            }

            // Счетчик персонажей
            if (location.entityIds.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(16.dp)
                        .background(Color(0xFFE50914), CircleShape)
                        .border(1.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${location.entityIds.size}",
                        color = Color.White,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        if (location.labelOnTop) {
            labelComposable()
            Spacer(modifier = Modifier.height(2.dp))
            badgeComposable()
        } else {
            badgeComposable()
            Spacer(modifier = Modifier.height(2.dp))
            labelComposable()
        }
    }
}

/**
 * Всплывающее досье выбранной локации со скроллом аватаров персонажей
 */
@Composable
private fun LocationPreviewSheet(
    location: HawkinsLocation,
    isUpsideDown: Boolean,
    onClose: () -> Unit,
    onOpenFullList: () -> Unit,
    onEntityClick: (Int) -> Unit
) {
    val entities = remember(location) {
        DataRepository.allEntities.filter { it.id in location.entityIds }
    }
    val accent = if (isUpsideDown) Color(0xFFFF1744) else Color(location.accentColor.toInt())

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF10131B)),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, accent),
        elevation = CardDefaults.cardElevation(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = location.emoji, fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = location.name,
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "СЕКТОР: ${location.category.uppercase()}",
                                color = accent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ОПАСНОСТЬ: ${"★".repeat(location.dangerStars)}",
                                color = Color(0xFFFF9100),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isUpsideDown && location.upsideDownTitle.isNotEmpty()) {
                    "⚠ АНОМАЛИЯ ИЗНАНКИ: ${location.upsideDownTitle}\n${location.description}"
                } else {
                    location.description
                },
                color = Color(0xFFBAC3D2),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (entities.isNotEmpty()) {
                Text(
                    text = "ОБИТАТЕЛИ И ГЕРОИ СЕКТОРА (${entities.size}):",
                    color = Color.Gray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(entities) { entity ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable { onEntityClick(entity.id) }
                                .width(68.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, accent, CircleShape)
                            ) {
                                if (entity.imageRes != null) {
                                    Image(
                                        painter = painterResource(id = entity.imageRes),
                                        contentDescription = entity.name,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    coil.compose.AsyncImage(
                                        model = entity.imageModel,
                                        contentDescription = entity.name,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = entity.name.split(" ").firstOrNull() ?: entity.name,
                                color = Color.White,
                                fontSize = 9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onOpenFullList,
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                Icon(Icons.Default.FolderOpen, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ИССЛЕДОВАТЬ ВСЕ ДОСЬЕ (${entities.size})",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

/**
 * Плавающая круглая кнопка управления картой
 */
@Composable
private fun FloatingMapButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .shadow(8.dp, CircleShape)
            .background(Color(0xFF141824).copy(alpha = 0.94f), CircleShape)
            .border(1.dp, Color(0xFF2C354A), CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color(0xFF00E5FF),
            modifier = Modifier.size(20.dp)
        )
    }
}
