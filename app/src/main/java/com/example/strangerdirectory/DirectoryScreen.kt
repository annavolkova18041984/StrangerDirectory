package com.example.strangerdirectory

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

private val archiveRed = Color(0xFFFF8589)
private val archiveText = Color(0xFFF4EFF1)
private val archiveSecondaryText = Color(0xFFC0B4BA)

private enum class DirectoryFilter(val title: String) {
    All("Все"),
    Men("Мужчины"),
    Women("Женщины"),
    Monsters("Монстры");

    fun matches(entity: StrangerEntity): Boolean = when (this) {
        All -> true
        Men -> !entity.isMonster && entity.gender == "Мужчина"
        Women -> !entity.isMonster && entity.gender == "Женщина"
        Monsters -> entity.isMonster
    }
}

@Composable
fun EntityCard(
    entity: StrangerEntity,
    isUpsideDown: Boolean = false,
    accentColor: Color = archiveRed,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    val portraitShape = RoundedCornerShape(8.dp)
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = if (isUpsideDown) Color(0xFF1A202D) else Color(0xFF1B171B)
        ),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(portraitShape)
                    .background(Color(0xFF30272E))
                    .border(1.dp, accentColor.copy(alpha = 0.45f), portraitShape),
                contentAlignment = Alignment.Center
            ) {
                val image = entity.imageModel
                if (image != null) {
                    AsyncImage(
                        model = image,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = if (entity.isMonster) Icons.Default.Warning else Icons.Default.Person,
                        contentDescription = null,
                        tint = archiveSecondaryText
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = entity.name,
                    color = archiveText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = entity.role,
                    color = archiveSecondaryText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun MainDirectoryScreen(onSettingsClick: () -> Unit, onEntityClick: (Int) -> Unit) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf(DirectoryFilter.All) }
    var titleTapCount by rememberSaveable { mutableIntStateOf(0) }
    var isUpsideDown by rememberSaveable { mutableStateOf(false) }

    val filteredList = remember(searchQuery, selectedFilter) {
        searchDirectory(DataRepository.allEntities, searchQuery).filter(selectedFilter::matches)
    }
    val background by animateColorAsState(
        targetValue = if (isUpsideDown) Color(0xFF0B111C) else Color(0xFF100D10),
        label = "archive background"
    )
    val accentColor by animateColorAsState(
        targetValue = if (isUpsideDown) Color(0xFF8CE5EA) else archiveRed,
        label = "archive accent"
    )
    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier.fillMaxSize().background(background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 16.dp)
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isUpsideDown) "Изнанка" else "Архив Хоукинса",
                        color = accentColor,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                            .clickable {
                                titleTapCount++
                                if (titleTapCount == 11) {
                                    isUpsideDown = !isUpsideDown
                                    titleTapCount = 0
                                }
                            }
                    )
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = "Настройки", tint = archiveText)
                    }
                }
            }

            item(key = "search") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Имя или роль") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Очистить поиск")
                            }
                        }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = archiveText,
                        unfocusedTextColor = archiveText,
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = Color(0xFF83747C),
                        focusedLabelColor = accentColor,
                        unfocusedLabelColor = archiveSecondaryText,
                        focusedLeadingIconColor = accentColor,
                        unfocusedLeadingIconColor = archiveSecondaryText,
                        focusedTrailingIconColor = archiveSecondaryText,
                        unfocusedTrailingIconColor = archiveSecondaryText,
                        cursorColor = accentColor
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            item(key = "filters") {
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(DirectoryFilter.entries, key = { it.name }) { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = {
                                selectedFilter = filter
                                focusManager.clearFocus()
                            },
                            label = { Text(filter.title) },
                            colors = FilterChipDefaults.filterChipColors(
                                labelColor = archiveSecondaryText,
                                selectedContainerColor = accentColor,
                                selectedLabelColor = Color(0xFF201519)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedFilter == filter,
                                borderColor = Color(0xFF83747C)
                            )
                        )
                    }
                }
            }

            if (filteredList.isEmpty()) {
                item(key = "empty") {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Досье не найдены",
                            style = MaterialTheme.typography.titleLarge,
                            color = archiveText
                        )
                        Text(
                            text = "Измените запрос или выберите другую категорию.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = archiveSecondaryText
                        )
                        TextButton(onClick = {
                            searchQuery = ""
                            selectedFilter = DirectoryFilter.All
                            focusManager.clearFocus()
                        }) {
                            Text("Сбросить поиск и фильтр", color = accentColor)
                        }
                    }
                }
            } else {
                item(key = "result_count") {
                    Text(
                        text = "Найдено: ${filteredList.size}",
                        color = archiveSecondaryText,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(top = 8.dp, bottom = 6.dp)
                    )
                }
                items(filteredList, key = { it.id }) { entity ->
                    EntityCard(
                        entity = entity,
                        isUpsideDown = isUpsideDown,
                        accentColor = accentColor,
                        onClick = { onEntityClick(entity.id) }
                    )
                }
            }
        }
    }
}
