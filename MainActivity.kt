package com.example.classschedule

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image as ImageIcon
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime

private val LocalGlassStrength = compositionLocalOf { 2 }

private data class ThemePalette(
    val id: String,
    val name: String,
    val darkBackground: String,
    val lightBackground: String,
    val darkSurface: String,
    val lightSurface: String,
    val accent: String,
    val darkText: String = "#F4F3FC",
    val lightText: String = "#191B27",
    val darkSecondary: String = "#B9C1D5",
    val lightSecondary: String = "#606A80"
)

private val PresetPalettes = listOf(
    ThemePalette("ocean", "Ocean", "#0A1928", "#EDF7FB", "#18364A", "#FFFFFF", "#63C8E8", darkSecondary = "#B5D9E7", lightSecondary = "#587485"),
    ThemePalette("purple", "Purple", "#171126", "#F3F0FB", "#2A2041", "#FFFFFF", "#B7A9FF", darkSecondary = "#C9C0E8", lightSecondary = "#6E668A"),
    ThemePalette("midnight", "Midnight", "#090D18", "#EEF2FA", "#172136", "#FFFFFF", "#8DA6FF", darkSecondary = "#B9C1D5", lightSecondary = "#606A80"),
    ThemePalette("sunset", "Sunset", "#21141B", "#FFF1E9", "#3B2430", "#FFFFFF", "#FF9B75", darkSecondary = "#E6C7BD", lightSecondary = "#85685F")
)

private fun normalizeHex(value: String, fallback: String): String {
    val candidate = value.trim().let { if (it.startsWith("#")) it else "#$it" }
    return if (candidate.matches(Regex("^#[0-9a-fA-F]{6}$"))) candidate.uppercase() else fallback
}

private fun colorOf(hex: String): Color = Color(android.graphics.Color.parseColor(normalizeHex(hex, "#000000")))

private fun loadCustomPalette(prefs: android.content.SharedPreferences): ThemePalette = ThemePalette(
    id = "custom",
    name = prefs.getString("custom_theme_name", "Моя тема") ?: "Моя тема",
    darkBackground = normalizeHex(prefs.getString("custom_dark_background", "#111827") ?: "#111827", "#111827"),
    lightBackground = normalizeHex(prefs.getString("custom_light_background", "#EEF2FA") ?: "#EEF2FA", "#EEF2FA"),
    darkSurface = normalizeHex(prefs.getString("custom_dark_surface", "#202C42") ?: "#202C42", "#202C42"),
    lightSurface = normalizeHex(prefs.getString("custom_light_surface", "#FFFFFF") ?: "#FFFFFF", "#FFFFFF"),
    accent = normalizeHex(prefs.getString("custom_accent", "#83B8FF") ?: "#83B8FF", "#83B8FF"),
    darkText = normalizeHex(prefs.getString("custom_dark_text", "#F4F3FC") ?: "#F4F3FC", "#F4F3FC"),
    lightText = normalizeHex(prefs.getString("custom_light_text", "#191B27") ?: "#191B27", "#191B27"),
    darkSecondary = normalizeHex(prefs.getString("custom_dark_secondary", "#B9C1D5") ?: "#B9C1D5", "#B9C1D5"),
    lightSecondary = normalizeHex(prefs.getString("custom_light_secondary", "#606A80") ?: "#606A80", "#606A80")
)

private fun saveCustomPalette(prefs: android.content.SharedPreferences, palette: ThemePalette) {
    prefs.edit()
        .putString("custom_theme_name", palette.name)
        .putString("custom_dark_background", palette.darkBackground)
        .putString("custom_light_background", palette.lightBackground)
        .putString("custom_dark_surface", palette.darkSurface)
        .putString("custom_light_surface", palette.lightSurface)
        .putString("custom_accent", palette.accent)
        .putString("custom_dark_text", palette.darkText)
        .putString("custom_light_text", palette.lightText)
        .putString("custom_dark_secondary", palette.darkSecondary)
        .putString("custom_light_secondary", palette.lightSecondary)
        .apply()
}

private fun paletteToJson(palette: ThemePalette): String = JSONObject().apply {
    put("format", "class-schedule-theme")
    put("version", 1)
    put("name", palette.name)
    put("darkBackground", palette.darkBackground)
    put("lightBackground", palette.lightBackground)
    put("darkSurface", palette.darkSurface)
    put("lightSurface", palette.lightSurface)
    put("accent", palette.accent)
    put("darkText", palette.darkText)
    put("lightText", palette.lightText)
    put("darkSecondary", palette.darkSecondary)
    put("lightSecondary", palette.lightSecondary)
}.toString(2)

private fun paletteFromJson(raw: String): ThemePalette {
    val json = JSONObject(raw)
    require(json.optString("format") == "class-schedule-theme") { "Это не файл темы Расписания 9А" }
    fun field(key: String, fallback: String) = normalizeHex(json.optString(key, fallback), fallback)
    return ThemePalette(
        id = "custom",
        name = json.optString("name", "Импортированная тема").take(32),
        darkBackground = field("darkBackground", "#111827"),
        lightBackground = field("lightBackground", "#EEF2FA"),
        darkSurface = field("darkSurface", "#202C42"),
        lightSurface = field("lightSurface", "#FFFFFF"),
        accent = field("accent", "#83B8FF"),
        darkText = field("darkText", "#F4F3FC"),
        lightText = field("lightText", "#191B27"),
        darkSecondary = field("darkSecondary", "#B9C1D5"),
        lightSecondary = field("lightSecondary", "#606A80")
    )
}

private fun buildColorScheme(palette: ThemePalette, dark: Boolean) = if (dark) {
    darkColorScheme(
        primary = colorOf(palette.accent),
        onPrimary = Color(0xFF101522),
        background = colorOf(palette.darkBackground),
        onBackground = colorOf(palette.darkText),
        surface = colorOf(palette.darkSurface),
        onSurface = colorOf(palette.darkText),
        surfaceVariant = colorOf(palette.darkSurface).copy(alpha = 0.78f),
        onSurfaceVariant = colorOf(palette.darkSecondary)
    )
} else {
    lightColorScheme(
        primary = colorOf(palette.accent),
        onPrimary = Color.White,
        background = colorOf(palette.lightBackground),
        onBackground = colorOf(palette.lightText),
        surface = colorOf(palette.lightSurface),
        onSurface = colorOf(palette.lightText),
        surfaceVariant = colorOf(palette.lightSurface).copy(alpha = 0.82f),
        onSurfaceVariant = colorOf(palette.lightSecondary)
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ScheduleWidgetUpdater.updateAll(this)
        setContent { ScheduleApp() }
    }
}

@Composable
private fun ScheduleApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("schedule_preferences", Context.MODE_PRIVATE) }
    var themeMode by remember { mutableIntStateOf(prefs.getInt("theme_mode", 2)) }
    var paletteId by remember { mutableStateOf(prefs.getString("palette_id", "midnight") ?: "midnight") }
    var customPalette by remember { mutableStateOf(loadCustomPalette(prefs)) }
    var animationsEnabled by remember { mutableStateOf(prefs.getBoolean("animations_enabled", true)) }
    var glassStrength by remember { mutableIntStateOf(prefs.getInt("glass_strength", 2).coerceIn(0, 2)) }
    var compactWidgetTheme by remember { mutableStateOf(prefs.getString("widget_compact_theme", "app") ?: "app") }
    var expandedWidgetTheme by remember { mutableStateOf(prefs.getString("widget_expanded_theme", "app") ?: "app") }
    var wallpaperUri by remember { mutableStateOf(prefs.getString("wallpaper_uri", null)) }
    var wallpaperBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedDay by rememberSaveable {
        mutableIntStateOf(prefs.getInt("selected_day", ScheduleData.weekdayIndex() ?: 0).coerceIn(ScheduleData.schoolDays.indices))
    }
    var currentTime by remember { mutableStateOf(LocalTime.now()) }
    val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
    val isDark = when (themeMode) { 1 -> false; 2 -> true; else -> systemDark }
    val palette = remember(paletteId, customPalette) {
        if (paletteId == "custom") customPalette else PresetPalettes.firstOrNull { it.id == paletteId } ?: PresetPalettes[2]
    }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = LocalTime.now()
            delay(15_000)
        }
    }
    LaunchedEffect(isDark) {
        prefs.edit().putBoolean("dark_theme", isDark).apply()
        ScheduleWidgetUpdater.updateAll(context)
    }
    LaunchedEffect(wallpaperUri) {
        wallpaperBitmap = if (wallpaperUri.isNullOrBlank()) null else withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(wallpaperUri!!))?.use { stream ->
                    val options = BitmapFactory.Options().apply { inSampleSize = 3 }
                    BitmapFactory.decodeStream(stream, null, options)
                }
            }.getOrNull()
        }
    }

    val importThemeLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("Не удалось прочитать файл")
                val imported = paletteFromJson(raw)
                customPalette = imported
                saveCustomPalette(prefs, imported)
                paletteId = "custom"
                prefs.edit().putString("palette_id", "custom").apply()
                ScheduleWidgetUpdater.updateAll(context)
                Toast.makeText(context, "Тема «${imported.name}» загружена", Toast.LENGTH_SHORT).show()
            }.onFailure { Toast.makeText(context, it.message ?: "Не удалось загрузить тему", Toast.LENGTH_LONG).show() }
        }
    }
    val exportThemeLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(paletteToJson(customPalette)) }
                    ?: error("Не удалось сохранить файл")
                Toast.makeText(context, "Тема экспортирована", Toast.LENGTH_SHORT).show()
            }.onFailure { Toast.makeText(context, it.message ?: "Не удалось экспортировать тему", Toast.LENGTH_LONG).show() }
        }
    }
    val wallpaperLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            wallpaperUri = uri.toString()
            prefs.edit().putString("wallpaper_uri", wallpaperUri).apply()
        }
    }

    MaterialTheme(colorScheme = buildColorScheme(palette, isDark)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            CompositionLocalProvider(LocalGlassStrength provides glassStrength) {
                MainShell(
                    currentTime = currentTime,
                    selectedDay = selectedDay,
                    onDaySelected = { newDay ->
                        selectedDay = newDay.coerceIn(ScheduleData.schoolDays.indices)
                        prefs.edit().putInt("selected_day", selectedDay).apply()
                    },
                    isDark = isDark,
                    themeMode = themeMode,
                    onThemeModeChange = { mode ->
                        themeMode = mode.coerceIn(0, 2)
                        prefs.edit().putInt("theme_mode", themeMode).putBoolean("dark_theme", themeMode == 2 || (themeMode == 0 && systemDark)).apply()
                        ScheduleWidgetUpdater.updateAll(context)
                    },
                    palette = palette,
                    paletteId = paletteId,
                    onPaletteSelected = { id ->
                        paletteId = id
                        prefs.edit().putString("palette_id", id).apply()
                        ScheduleWidgetUpdater.updateAll(context)
                    },
                    customPalette = customPalette,
                    onCustomPaletteChange = { updated ->
                        customPalette = updated
                        saveCustomPalette(prefs, updated)
                        ScheduleWidgetUpdater.updateAll(context)
                    },
                    onApplyCustomPalette = {
                        paletteId = "custom"
                        prefs.edit().putString("palette_id", "custom").apply()
                        ScheduleWidgetUpdater.updateAll(context)
                    },
                    onImportTheme = { importThemeLauncher.launch(arrayOf("application/json", "text/*", "*/*")) },
                    onExportTheme = { exportThemeLauncher.launch("${customPalette.name.replace(Regex("[^A-Za-zА-Яа-я0-9_-]"), "_")}.json") },
                    onPickWallpaper = { wallpaperLauncher.launch(arrayOf("image/*")) },
                    onClearWallpaper = {
                        wallpaperUri = null
                        prefs.edit().remove("wallpaper_uri").apply()
                    },
                    hasWallpaper = wallpaperUri != null,
                    wallpaperBitmap = wallpaperBitmap,
                    animationsEnabled = animationsEnabled,
                    onAnimationsEnabledChange = {
                        animationsEnabled = it
                        prefs.edit().putBoolean("animations_enabled", it).apply()
                    },
                    glassStrength = glassStrength,
                    onGlassStrengthChange = {
                        glassStrength = it.coerceIn(0, 2)
                        prefs.edit().putInt("glass_strength", glassStrength).apply()
                    },
                    compactWidgetTheme = compactWidgetTheme,
                    expandedWidgetTheme = expandedWidgetTheme,
                    onCompactWidgetThemeChange = {
                        compactWidgetTheme = it
                        prefs.edit().putString("widget_compact_theme", it).apply()
                        ScheduleWidgetUpdater.updateAll(context)
                    },
                    onExpandedWidgetThemeChange = {
                        expandedWidgetTheme = it
                        prefs.edit().putString("widget_expanded_theme", it).apply()
                        ScheduleWidgetUpdater.updateAll(context)
                    }
                )
            }
        }
    }
}

@Composable
private fun MainShell(
    currentTime: LocalTime,
    selectedDay: Int,
    onDaySelected: (Int) -> Unit,
    isDark: Boolean,
    themeMode: Int,
    onThemeModeChange: (Int) -> Unit,
    palette: ThemePalette,
    paletteId: String,
    onPaletteSelected: (String) -> Unit,
    customPalette: ThemePalette,
    onCustomPaletteChange: (ThemePalette) -> Unit,
    onApplyCustomPalette: () -> Unit,
    onImportTheme: () -> Unit,
    onExportTheme: () -> Unit,
    onPickWallpaper: () -> Unit,
    onClearWallpaper: () -> Unit,
    hasWallpaper: Boolean,
    wallpaperBitmap: Bitmap?,
    animationsEnabled: Boolean,
    onAnimationsEnabledChange: (Boolean) -> Unit,
    glassStrength: Int,
    onGlassStrengthChange: (Int) -> Unit,
    compactWidgetTheme: String,
    expandedWidgetTheme: String,
    onCompactWidgetThemeChange: (String) -> Unit,
    onExpandedWidgetThemeChange: (String) -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    Box(Modifier.fillMaxSize()) {
        // Контент занимает всё пространство над нижней панелью. Нижняя панель
        // отдельно закреплена у нижнего края, поэтому не может уехать наверх.
        AnimatedContent(
            targetState = selectedTab,
            modifier = Modifier.fillMaxSize().padding(bottom = 92.dp),
            transitionSpec = {
                (fadeIn(tween(if (animationsEnabled) 230 else 0)) + scaleIn(initialScale = if (animationsEnabled) 0.992f else 1f, animationSpec = tween(if (animationsEnabled) 260 else 0))) togetherWith
                    fadeOut(tween(if (animationsEnabled) 150 else 0))
            },
            label = "main-tab-transition"
        ) { tab ->
            if (tab == 0) {
                ScheduleHome(
                    selectedDay = selectedDay,
                    onDaySelected = onDaySelected,
                    isDark = isDark,
                    currentTime = currentTime,
                    animationsEnabled = animationsEnabled,
                    wallpaperBitmap = wallpaperBitmap
                )
            } else {
                SettingsScreen(
                    isDark = isDark,
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    palette = palette,
                    paletteId = paletteId,
                    onPaletteSelected = onPaletteSelected,
                    customPalette = customPalette,
                    onCustomPaletteChange = onCustomPaletteChange,
                    onApplyCustomPalette = onApplyCustomPalette,
                    onImportTheme = onImportTheme,
                    onExportTheme = onExportTheme,
                    onPickWallpaper = onPickWallpaper,
                    onClearWallpaper = onClearWallpaper,
                    hasWallpaper = hasWallpaper,
                    animationsEnabled = animationsEnabled,
                    onAnimationsEnabledChange = onAnimationsEnabledChange,
                    glassStrength = glassStrength,
                    onGlassStrengthChange = onGlassStrengthChange,
                    compactWidgetTheme = compactWidgetTheme,
                    expandedWidgetTheme = expandedWidgetTheme,
                    onCompactWidgetThemeChange = onCompactWidgetThemeChange,
                    onExpandedWidgetThemeChange = onExpandedWidgetThemeChange
                )
            }
        }

        GlassPanel(
            modifier = Modifier.align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 7.dp)
                .navigationBarsPadding(),
            isDark = isDark,
            shape = RoundedCornerShape(28.dp)
        ) {
            Row(Modifier.fillMaxWidth().padding(6.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                BottomNavItem(
                    modifier = Modifier.weight(1f),
                    selected = selectedTab == 0,
                    label = "Расписание",
                    icon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null) },
                    onClick = { selectedTab = 0 },
                    animationsEnabled = animationsEnabled
                )
                BottomNavItem(
                    modifier = Modifier.weight(1f),
                    selected = selectedTab == 1,
                    label = "Настройки",
                    icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                    onClick = { selectedTab = 1 },
                    animationsEnabled = animationsEnabled
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    modifier: Modifier,
    selected: Boolean,
    label: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    animationsEnabled: Boolean
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when { pressed -> 0.965f; selected -> 1f; else -> 0.985f },
        animationSpec = spring(dampingRatio = 0.82f, stiffness = if (animationsEnabled) 420f else 1000f),
        label = "navigation-item-scale"
    )
    Column(
        modifier = modifier.graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(21.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else Color.Transparent)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) {
            icon()
            Text(label, fontSize = 11.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium)
        }
    }
}

@Composable
private fun ScheduleHome(
    selectedDay: Int,
    onDaySelected: (Int) -> Unit,
    isDark: Boolean,
    currentTime: LocalTime,
    animationsEnabled: Boolean,
    wallpaperBitmap: Bitmap?
) {
    val safeDayIndex = selectedDay.coerceIn(ScheduleData.schoolDays.indices)
    val day = ScheduleData.schoolDays.getOrNull(safeDayIndex) ?: ScheduleData.schoolDays.first()
    val todayIndex = ScheduleData.weekdayIndex() ?: -1
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        BackgroundGlow(isDark = isDark)
        if (wallpaperBitmap != null) {
            Image(
                bitmap = wallpaperBitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                alpha = 0.24f
            )
        }
        Column(
            Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp).padding(top = 16.dp, bottom = 10.dp)
        ) {
            Text("РАСПИСАНИЕ", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("9А класс", color = MaterialTheme.colorScheme.onBackground, fontSize = 31.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(20.dp))
            Text("Учебная неделя", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(11.dp))
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                ScheduleData.schoolDays.forEachIndexed { index, schoolDay ->
                    DayChip(
                        name = schoolDay.shortName,
                        selected = safeDayIndex == index,
                        isToday = todayIndex == index,
                        onClick = { onDaySelected(index) },
                        animationsEnabled = animationsEnabled
                    )
                }
            }
            Spacer(Modifier.height(21.dp))
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text(day.fullName, color = MaterialTheme.colorScheme.onBackground, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text("${day.lessons.size} уроков", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
                if (todayIndex == safeDayIndex) {
                    Text("СЕГОДНЯ", color = Color(0xFF45C486), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                }
            }
            Spacer(Modifier.height(13.dp))
            AnimatedContent(
                targetState = safeDayIndex,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                transitionSpec = {
                    if (animationsEnabled) {
                        (fadeIn(tween(190)) + scaleIn(initialScale = 0.993f, animationSpec = tween(220))) togetherWith fadeOut(tween(130))
                    } else fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                },
                label = "day-list-transition"
            ) { dayIndex ->
                DayScheduleList(
                    dayIndex = dayIndex,
                    isToday = dayIndex == todayIndex,
                    currentTime = currentTime,
                    onSwipeNext = { onDaySelected((dayIndex + 1).coerceAtMost(ScheduleData.schoolDays.lastIndex)) },
                    onSwipePrevious = { onDaySelected((dayIndex - 1).coerceAtLeast(0)) }
                )
            }
        }
    }
}

@Composable
private fun BackgroundGlow(isDark: Boolean) {
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier.align(Alignment.TopEnd).offset(x = 100.dp, y = (-95).dp).size(280.dp)
                .blur(60.dp)
                .background(
                    Brush.radialGradient(listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.25f else 0.19f),
                        Color.Transparent
                    )), CircleShape
                )
        )
        Box(
            Modifier.align(Alignment.BottomStart).offset(x = (-110).dp, y = 95.dp).size(300.dp)
                .blur(65.dp)
                .background(
                    Brush.radialGradient(listOf(
                        Color(0xFF46B8D5).copy(alpha = if (isDark) 0.16f else 0.12f),
                        Color.Transparent
                    )), CircleShape
                )
        )
    }
}

@Composable
private fun DayChip(name: String, selected: Boolean, isToday: Boolean, onClick: () -> Unit, animationsEnabled: Boolean) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else if (selected) 1.035f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = if (animationsEnabled) 460f else 1000f),
        label = "day-chip"
    )
    Column(
        Modifier.width(58.dp).height(62.dp).graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (selected) Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary.copy(alpha = 0.76f)))
                else Brush.linearGradient(listOf(MaterialTheme.colorScheme.surface.copy(alpha = 0.82f), MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f)))
            )
            .border(BorderStroke(1.dp, if (selected) Color.White.copy(alpha = 0.36f) else Color.White.copy(alpha = 0.12f)), RoundedCornerShape(18.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(name, color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Spacer(Modifier.height(5.dp))
        Box(Modifier.size(4.dp).clip(CircleShape).background(if (isToday) (if (selected) MaterialTheme.colorScheme.onPrimary else Color(0xFF45C486)) else Color.Transparent))
    }
}

@Composable
private fun DayScheduleList(
    dayIndex: Int,
    isToday: Boolean,
    currentTime: LocalTime,
    onSwipeNext: () -> Unit,
    onSwipePrevious: () -> Unit
) {
    val lessons = remember(dayIndex) { ScheduleData.lessonsForDay(dayIndex) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().pointerInput(dayIndex) {
            var dragDistance = 0f
            detectHorizontalDragGestures(
                onHorizontalDrag = { _, amount -> dragDistance += amount },
                onDragEnd = {
                    when {
                        dragDistance < -75f -> onSwipeNext()
                        dragDistance > 75f -> onSwipePrevious()
                    }
                    dragDistance = 0f
                },
                onDragCancel = { dragDistance = 0f }
            )
        },
        contentPadding = PaddingValues(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (lessons.isEmpty()) {
            item { Text("На этот день уроков нет", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(16.dp)) }
        }
        items(lessons, key = { lesson -> "${dayIndex}-${lesson.number}" }) { lesson ->
            LessonCard(lesson = lesson, isCurrent = isToday && currentTime >= LocalTime.parse(lesson.start) && currentTime < LocalTime.parse(lesson.end))
        }
        item {
            Text("Листай список влево или вправо, чтобы сменить день", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f), fontSize = 11.sp, modifier = Modifier.fillMaxWidth().padding(top = 5.dp, bottom = 12.dp))
        }
    }
}

@Composable
private fun LessonCard(lesson: Lesson, isCurrent: Boolean) {
    val accent = subjectColor(lesson.subject)
    val borderAlpha by animateFloatAsState(
        targetValue = if (isCurrent) 0.82f else 0.25f,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 330f),
        label = "lesson-current-border"
    )
    GlassPanel(
        modifier = Modifier.fillMaxWidth().then(
            if (isCurrent) Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = borderAlpha), RoundedCornerShape(21.dp)) else Modifier
        ),
        isDark = MaterialTheme.colorScheme.background.luminanceCompat() < 0.5f,
        shape = RoundedCornerShape(21.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(4.dp).height(43.dp).clip(RoundedCornerShape(4.dp)).background(accent))
            Spacer(Modifier.width(13.dp))
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(13.dp)).background(accent.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                Text(lesson.number.toString(), color = accent, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(lesson.subject, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text("${lesson.start} — ${lesson.end}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
            if (isCurrent) {
                Column(horizontalAlignment = Alignment.End) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp))
                    Text("СЕЙЧАС", color = MaterialTheme.colorScheme.primary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun Color.luminanceCompat(): Float = (red * 0.2126f) + (green * 0.7152f) + (blue * 0.0722f)

private fun subjectColor(subject: String): Color = when {
    subject.contains("математ", ignoreCase = true) -> Color(0xFF9B8CFF)
    subject.contains("рус", ignoreCase = true) || subject.contains("литератур", ignoreCase = true) -> Color(0xFFFF8C9D)
    subject.contains("физ", ignoreCase = true) -> Color(0xFF59B8E8)
    subject.contains("англ", ignoreCase = true) -> Color(0xFF63C9A5)
    subject.contains("хим", ignoreCase = true) -> Color(0xFFFFB45E)
    subject.contains("биолог", ignoreCase = true) -> Color(0xFF83C96B)
    subject.contains("истор", ignoreCase = true) || subject.contains("обществ", ignoreCase = true) -> Color(0xFFD69AE8)
    else -> Color(0xFF7EA6FF)
}

@Composable
private fun SettingsScreen(
    isDark: Boolean,
    themeMode: Int,
    onThemeModeChange: (Int) -> Unit,
    palette: ThemePalette,
    paletteId: String,
    onPaletteSelected: (String) -> Unit,
    customPalette: ThemePalette,
    onCustomPaletteChange: (ThemePalette) -> Unit,
    onApplyCustomPalette: () -> Unit,
    onImportTheme: () -> Unit,
    onExportTheme: () -> Unit,
    onPickWallpaper: () -> Unit,
    onClearWallpaper: () -> Unit,
    hasWallpaper: Boolean,
    animationsEnabled: Boolean,
    onAnimationsEnabledChange: (Boolean) -> Unit,
    glassStrength: Int,
    onGlassStrengthChange: (Int) -> Unit,
    compactWidgetTheme: String,
    expandedWidgetTheme: String,
    onCompactWidgetThemeChange: (String) -> Unit,
    onExpandedWidgetThemeChange: (String) -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()).statusBarsPadding()
            .padding(horizontal = 20.dp).padding(top = 16.dp, bottom = 24.dp)
    ) {
        Text("НАСТРОЙКИ", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Text("Оформление", color = MaterialTheme.colorScheme.onBackground, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text("Сейчас: ${palette.name}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        SettingsSectionTitle("Режим приложения")
        GlassPanel(Modifier.fillMaxWidth(), isDark, RoundedCornerShape(23.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Системная", "Светлая", "Тёмная").forEachIndexed { index, title ->
                    SettingChoice(title = title, selected = themeMode == index, onClick = { onThemeModeChange(index) })
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        SettingsSectionTitle("Готовые темы")
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            PresetPalettes.chunked(2).forEach { rowPalettes ->
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                    rowPalettes.forEach { preset ->
                        ThemePresetCard(
                            palette = preset,
                            selected = paletteId == preset.id,
                            modifier = Modifier.weight(1f),
                            onClick = { onPaletteSelected(preset.id) }
                        )
                    }
                    if (rowPalettes.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        SettingsSectionTitle("Своя тема")
        GlassPanel(Modifier.fillMaxWidth(), isDark, RoundedCornerShape(23.dp)) {
            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = customPalette.name,
                    onValueChange = { onCustomPaletteChange(customPalette.copy(name = it.take(32))) },
                    label = { Text("Название темы") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                ColorField("Акцент", customPalette.accent) { onCustomPaletteChange(customPalette.copy(accent = normalizeHex(it, customPalette.accent))) }
                ColorField("Фон тёмной темы", customPalette.darkBackground) { onCustomPaletteChange(customPalette.copy(darkBackground = normalizeHex(it, customPalette.darkBackground))) }
                ColorField("Фон светлой темы", customPalette.lightBackground) { onCustomPaletteChange(customPalette.copy(lightBackground = normalizeHex(it, customPalette.lightBackground))) }
                ColorField("Поверхность тёмной темы", customPalette.darkSurface) { onCustomPaletteChange(customPalette.copy(darkSurface = normalizeHex(it, customPalette.darkSurface))) }
                ColorField("Поверхность светлой темы", customPalette.lightSurface) { onCustomPaletteChange(customPalette.copy(lightSurface = normalizeHex(it, customPalette.lightSurface))) }
                ColorField("Текст тёмной темы", customPalette.darkText) { onCustomPaletteChange(customPalette.copy(darkText = normalizeHex(it, customPalette.darkText))) }
                ColorField("Текст светлой темы", customPalette.lightText) { onCustomPaletteChange(customPalette.copy(lightText = normalizeHex(it, customPalette.lightText))) }
                ColorField("Вторичный текст тёмной темы", customPalette.darkSecondary) { onCustomPaletteChange(customPalette.copy(darkSecondary = normalizeHex(it, customPalette.darkSecondary))) }
                ColorField("Вторичный текст светлой темы", customPalette.lightSecondary) { onCustomPaletteChange(customPalette.copy(lightSecondary = normalizeHex(it, customPalette.lightSecondary))) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = onApplyCustomPalette, modifier = Modifier.weight(1f)) { Text("Применить") }
                    TextButton(onClick = onImportTheme) { Icon(Icons.Filled.Upload, contentDescription = null); Text("Импорт") }
                    TextButton(onClick = onExportTheme) { Icon(Icons.Filled.Download, contentDescription = null); Text("Экспорт") }
                }
                Text("Темы можно передавать друзьям JSON-файлом и загружать сюда.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
        }

        Spacer(Modifier.height(18.dp))
        SettingsSectionTitle("Фон приложения")
        GlassPanel(Modifier.fillMaxWidth(), isDark, RoundedCornerShape(23.dp)) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(if (hasWallpaper) "Свой фон выбран" else "Добавить изображение", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                    Text("Картинка будет мягко просвечивать под стеклом.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                }
                TextButton(onClick = onPickWallpaper) { Icon(ImageIcon, contentDescription = null); Text("Выбрать") }
            }
            if (hasWallpaper) TextButton(onClick = onClearWallpaper, modifier = Modifier.padding(start = 8.dp)) { Text("Убрать изображение") }
        }

        Spacer(Modifier.height(18.dp))
        SettingsSectionTitle("Виджеты")
        GlassPanel(Modifier.fillMaxWidth(), isDark, RoundedCornerShape(23.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Компактный виджет", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                WidgetThemePicker(compactWidgetTheme, onCompactWidgetThemeChange)
                Spacer(Modifier.height(3.dp))
                Text("Большой виджет", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                WidgetThemePicker(expandedWidgetTheme, onExpandedWidgetThemeChange)
                Text("Виджеты обновляют оформление при изменении выбранной темы.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
        }

        Spacer(Modifier.height(18.dp))
        SettingsSectionTitle("Эффекты")
        GlassPanel(Modifier.fillMaxWidth(), isDark, RoundedCornerShape(23.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Плавные анимации", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                        Text("Мягкие переходы и отклик на касания", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    }
                    Switch(checked = animationsEnabled, onCheckedChange = onAnimationsEnabledChange)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Выраженность стекла", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text(listOf("Лёгкая", "Средняя", "Яркая")[glassStrength], color = MaterialTheme.colorScheme.primary, fontSize = 11.sp)
                }
                Slider(value = glassStrength.toFloat(), onValueChange = { onGlassStrengthChange(it.toInt()) }, valueRange = 0f..2f, steps = 1)
                Text("Все настройки сохраняются отдельно на этом телефоне.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun SettingsSectionTitle(value: String) {
    Text(value, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 9.dp))
}

@Composable
private fun SettingChoice(title: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent)
            .clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f), fontSize = 14.sp)
        if (selected) Text("✓", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ThemePresetCard(palette: ThemePalette, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier.clip(RoundedCornerShape(17.dp))
            .background(Brush.linearGradient(listOf(colorOf(palette.darkBackground), colorOf(palette.darkSurface))))
            .border(if (selected) 2.dp else 1.dp, if (selected) colorOf(palette.accent) else Color.White.copy(alpha = 0.20f), RoundedCornerShape(17.dp))
            .clickable(onClick = onClick).padding(11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(27.dp).clip(CircleShape).background(colorOf(palette.accent)))
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(palette.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text("Liquid Glass", color = Color.White.copy(alpha = 0.65f), fontSize = 9.sp)
        }
        if (selected) Text("✓", color = colorOf(palette.accent), fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ColorField(label: String, value: String, onChange: (String) -> Unit) {
    var input by remember(label, value) { mutableStateOf(value) }
    OutlinedTextField(
        value = input,
        onValueChange = { raw ->
            val trimmed = raw.trim().take(7)
            if (trimmed.matches(Regex("^#?[0-9a-fA-F]{0,6}$"))) {
                input = trimmed
                if (trimmed.matches(Regex("^#?[0-9a-fA-F]{6}$"))) onChange(trimmed)
            }
        },
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        supportingText = { Text("Формат: #RRGGBB") }
    )
}

@Composable
private fun WidgetThemePicker(selected: String, onSelect: (String) -> Unit) {
    val options = listOf("app" to "Как в приложении", "ocean" to "Ocean", "purple" to "Purple", "midnight" to "Midnight", "sunset" to "Sunset", "custom" to "Своя")
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        options.forEach { (id, label) ->
            val chosen = selected == id
            Text(
                label,
                modifier = Modifier.clip(RoundedCornerShape(18.dp))
                    .background(if (chosen) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .border(1.dp, if (chosen) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.10f), RoundedCornerShape(18.dp))
                    .clickable { onSelect(id) }.padding(horizontal = 12.dp, vertical = 9.dp),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 11.sp,
                fontWeight = if (chosen) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun GlassPanel(
    modifier: Modifier = Modifier,
    isDark: Boolean,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(20.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val surface = MaterialTheme.colorScheme.surface
    val variant = MaterialTheme.colorScheme.surfaceVariant
    val strength = LocalGlassStrength.current.coerceIn(0, 2)
    val factor = when (strength) { 0 -> 0.72f; 1 -> 0.88f; else -> 1f }
    Box(
        modifier = modifier.shadow(20.dp, shape, clip = false)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        surface.copy(alpha = (if (isDark) 0.72f else 0.68f) * factor),
                        variant.copy(alpha = (if (isDark) 0.52f else 0.46f) * factor),
                        surface.copy(alpha = (if (isDark) 0.64f else 0.72f) * factor)
                    )
                )
            )
            .border(
                BorderStroke(1.dp, Brush.linearGradient(listOf(
                    Color.White.copy(alpha = if (isDark) 0.34f else 0.74f),
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                    Color.White.copy(alpha = 0.06f)
                ))),
                shape
            )
    ) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(
            Color.White.copy(alpha = if (isDark) 0.10f else 0.23f),
            Color.Transparent,
            MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.045f else 0.035f)
        ))))
        Box(Modifier.fillMaxWidth().height(1.dp).align(Alignment.TopCenter).background(Brush.horizontalGradient(listOf(
            Color.Transparent, Color.White.copy(alpha = if (isDark) 0.75f else 0.95f), Color.Transparent
        ))))
        content()
    }
}
