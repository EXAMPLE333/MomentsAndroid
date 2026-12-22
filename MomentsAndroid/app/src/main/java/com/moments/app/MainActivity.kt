package com.moments.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.time.Duration
import java.time.Instant
import java.time.Period
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

private data class MomentEvent(
    val id: String,
    val title: String,
    val note: String,
    val createdAt: Long
)

private enum class Screen { HOME, SETTINGS, EVENTS, CREATE }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = MomentStore(this)
        setContent { MomentsApp(store) }
    }
}

private class MomentStore(context: Context) {
    private val prefs = context.getSharedPreferences("moments_storage", Context.MODE_PRIVATE)

    fun loadEvents(): List<MomentEvent> {
        return try {
            val array = JSONArray(prefs.getString("events", "[]") ?: "[]")
            (0 until array.length()).map { i ->
                val item = array.getJSONObject(i)
                MomentEvent(
                    id = item.getString("id"),
                    title = item.getString("title"),
                    note = item.optString("note", ""),
                    createdAt = item.getLong("createdAt")
                )
            }
        } catch (_: Exception) { emptyList() }
    }

    fun saveEvents(events: List<MomentEvent>) {
        val array = JSONArray()
        events.forEach { event ->
            array.put(JSONObject().apply {
                put("id", event.id)
                put("title", event.title)
                put("note", event.note)
                put("createdAt", event.createdAt)
            })
        }
        prefs.edit().putString("events", array.toString()).apply()
    }

    var isEnglish: Boolean
        get() = prefs.getBoolean("english", false)
        set(value) { prefs.edit().putBoolean("english", value).apply() }

    var isDark: Boolean
        get() = prefs.getBoolean("dark", false)
        set(value) { prefs.edit().putBoolean("dark", value).apply() }
}

private data class Words(
    val app: String, val settings: String, val events: String, val create: String,
    val settingsTitle: String, val savedEvents: String, val createTitle: String,
    val language: String, val theme: String, val russian: String, val english: String,
    val light: String, val dark: String, val noEvents: String, val addFirst: String,
    val eventName: String, val note: String, val nameHint: String, val noteHint: String,
    val createEvent: String, val save: String, val cancel: String, val edit: String,
    val delete: String, val deleteQuestion: String, val deleteBody: String,
    val elapsed: String, val created: String, val required: String, val homeSubtitle: String,
    val back: String, val years: String, val months: String, val days: String, val hours: String,
    val editEvent: String, val emptyName: String
)

private fun words(english: Boolean) = if (english) Words(
    "Moments", "Settings", "Events", "Create", "Settings", "Saved events", "New event",
    "Language", "Theme", "Русский", "English", "Light", "Dark", "No events yet",
    "Create your first moment to start tracking time.", "Event name", "Note", "For example: Our wedding",
    "Add a note about this moment...", "Create event", "Save", "Cancel", "Edit", "Delete",
    "Delete event?", "This action cannot be undone.", "Time since this moment", "Started",
    "Required", "Keep track of the moments that matter.", "Back", "years", "months", "days", "hours",
    "Edit event", "Please enter an event name"
) else Words(
    "Моменты", "Настройки", "События", "Создать", "Настройки", "Сохранённые события", "Новое событие",
    "Язык", "Тема", "Русский", "English", "Светлая", "Тёмная", "Пока нет событий",
    "Создайте первый момент, чтобы начать отсчёт времени.", "Название события", "Заметка", "Например: Наша свадьба",
    "Добавьте заметку об этом событии...", "Создать событие", "Сохранить", "Отмена", "Изменить", "Удалить",
    "Удалить событие?", "Это действие нельзя отменить.", "Прошло с этого момента", "Начало отсчёта",
    "Обязательно", "Сохраняйте воспоминания о важных моментах.", "Назад", "лет", "мес.", "дн.", "ч.",
    "Редактирование события", "Введите название события"
)

@Composable
private fun MomentsApp(store: MomentStore) {
    var english by remember { mutableStateOf(store.isEnglish) }
    var dark by remember { mutableStateOf(store.isDark) }
    var screen by remember { mutableStateOf(Screen.HOME) }
    var events by remember { mutableStateOf(store.loadEvents()) }
    var editing by remember { mutableStateOf<MomentEvent?>(null) }
    var deleting by remember { mutableStateOf<MomentEvent?>(null) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val w = words(english)

    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1_000)
        }
    }

    BackHandler(enabled = screen != Screen.HOME) {
        screen = when (screen) {
            Screen.SETTINGS, Screen.EVENTS, Screen.CREATE -> Screen.HOME
            else -> Screen.HOME
        }
    }

    val palette = if (dark) darkColorScheme(
        primary = Color(0xFFD8BFA0), onPrimary = Color(0xFF28231E),
        background = Color(0xFF171717), surface = Color(0xFF242424),
        onBackground = Color(0xFFF2EEE8), onSurface = Color(0xFFF2EEE8),
        secondary = Color(0xFFB7A58F)
    ) else lightColorScheme(
        primary = Color(0xFF806B55), onPrimary = Color.White,
        background = Color(0xFFFAF8F3), surface = Color(0xFFFFFFFF),
        onBackground = Color(0xFF292722), onSurface = Color(0xFF292722),
        secondary = Color(0xFFB6A38B)
    )

    MaterialTheme(colorScheme = palette) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
                if (screen != Screen.HOME) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { screen = Screen.HOME }) { Text("‹  ${w.back}") }
                        Spacer(Modifier.weight(1f))
                        Text(w.app, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
                    }
                }
                when (screen) {
                    Screen.HOME -> HomeScreen(w, onSettings = { screen = Screen.SETTINGS },
                        onEvents = { screen = Screen.EVENTS }, onCreate = { screen = Screen.CREATE })
                    Screen.SETTINGS -> SettingsScreen(w, english, dark,
                        onLanguage = { english = !english; store.isEnglish = english },
                        onTheme = { dark = !dark; store.isDark = dark })
                    Screen.EVENTS -> EventsScreen(w, events, now,
                        onEdit = { editing = it }, onDelete = { deleting = it })
                    Screen.CREATE -> CreateScreen(w, onCreate = { title, note ->
                        val created = MomentEvent(UUID.randomUUID().toString(), title.trim(), note.trim(), System.currentTimeMillis())
                        events = listOf(created) + events
                        store.saveEvents(events)
                        screen = Screen.EVENTS
                    })
                }
            }
        }

        editing?.let { event ->
            EditDialog(w, event, onDismiss = { editing = null }, onSave = { title, note ->
                events = events.map { if (it.id == event.id) it.copy(title = title.trim(), note = note.trim()) else it }
                store.saveEvents(events)
                editing = null
            })
        }
        deleting?.let { event ->
            AlertDialog(
                onDismissRequest = { deleting = null },
                title = { Text(w.deleteQuestion) },
                text = { Text("${w.deleteBody}\n\n${event.title}") },
                confirmButton = {
                    TextButton(onClick = {
                        events = events.filterNot { it.id == event.id }
                        store.saveEvents(events)
                        deleting = null
                    }) { Text(w.delete, color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = { TextButton(onClick = { deleting = null }) { Text(w.cancel) } }
            )
        }
    }
}

@Composable
private fun HomeScreen(w: Words, onSettings: () -> Unit, onEvents: () -> Unit, onCreate: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("✦", fontSize = 42.sp, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(12.dp))
        Text(w.app, fontSize = 34.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))
        Text(w.homeSubtitle, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f))
        Spacer(Modifier.height(42.dp))
        MenuButton("⚙", w.settings, onSettings)
        Spacer(Modifier.height(14.dp))
        MenuButton("◷", w.events, onEvents)
        Spacer(Modifier.height(14.dp))
        MenuButton("＋", w.create, onCreate, filled = true)
    }
}

@Composable
private fun MenuButton(symbol: String, label: String, onClick: () -> Unit, filled: Boolean = false) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(66.dp),
        shape = shape,
        color = if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        tonalElevation = if (filled) 2.dp else 1.dp,
        shadowElevation = 1.dp
    ) {
        Row(Modifier.padding(horizontal = 22.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(symbol, fontSize = 24.sp, color = if (filled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(18.dp))
            Text(label, fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                color = if (filled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.weight(1f))
            Text("›", fontSize = 26.sp, color = if (filled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun SettingsScreen(w: Words, english: Boolean, dark: Boolean, onLanguage: () -> Unit, onTheme: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(top = 28.dp)) {
        Text(w.settingsTitle, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(28.dp))
        SettingCard(w.language, if (english) w.english else w.russian, onLanguage)
        Spacer(Modifier.height(14.dp))
        SettingCard(w.theme, if (dark) w.dark else w.light, onTheme)
        Spacer(Modifier.height(18.dp))
        Text(if (english) "Tap a row to switch the setting." else "Нажмите на строку, чтобы переключить настройку.",
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f), fontSize = 13.sp)
    }
}

@Composable
private fun SettingCard(title: String, value: String, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth(), tonalElevation = 1.dp) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                Spacer(Modifier.height(5.dp))
                Text(value, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
            }
            Text("⇄", color = MaterialTheme.colorScheme.primary, fontSize = 22.sp)
        }
    }
}

@Composable
private fun EventsScreen(w: Words, events: List<MomentEvent>, now: Long,
                         onEdit: (MomentEvent) -> Unit, onDelete: (MomentEvent) -> Unit) {
    Column(Modifier.fillMaxSize().padding(top = 20.dp)) {
        Text(w.savedEvents, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        if (events.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("◷", fontSize = 46.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(12.dp))
                    Text(w.noEvents, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(w.addFirst, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                items(events, key = { it.id }) { event ->
                    EventCard(w, event, now, onEdit = { onEdit(event) }, onDelete = { onDelete(event) })
                }
            }
        }
    }
}

@Composable
private fun EventCard(w: Words, event: MomentEvent, now: Long, onEdit: () -> Unit, onDelete: () -> Unit) {
    val start = Instant.ofEpochMilli(event.createdAt).atZone(ZoneId.systemDefault()).toLocalDateTime()
    val end = Instant.ofEpochMilli(maxOf(now, event.createdAt)).atZone(ZoneId.systemDefault()).toLocalDateTime()
    val period = Period.between(start.toLocalDate(), end.toLocalDate())
    val safePeriod = if (period.isNegative) Period.ZERO else period
    val remainderStart = start.plusYears(safePeriod.years.toLong()).plusMonths(safePeriod.months.toLong()).plusDays(safePeriod.days.toLong())
    val hours = Duration.between(remainderStart, end).toHours().coerceAtLeast(0)
    val dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy  HH:mm", Locale.getDefault())
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(Modifier.fillMaxWidth().padding(17.dp)) {
            Text(event.title, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            if (event.note.isNotBlank()) {
                Spacer(Modifier.height(5.dp))
                Text(event.note, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f), fontSize = 14.sp)
            }
            Spacer(Modifier.height(14.dp))
            Text(w.elapsed, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Spacer(Modifier.height(9.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TimePart(safePeriod.years.toString(), w.years, Modifier.weight(1f))
                TimePart(safePeriod.months.toString(), w.months, Modifier.weight(1f))
                TimePart(safePeriod.days.toString(), w.days, Modifier.weight(1f))
                TimePart(hours.toString(), w.hours, Modifier.weight(1f))
            }
            Spacer(Modifier.height(13.dp))
            Text("${w.created}: ${start.format(dateFormat)}", fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onEdit) { Text(w.edit) }
                TextButton(onClick = onDelete) { Text(w.delete, color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

@Composable
private fun TimePart(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(color = MaterialTheme.colorScheme.background, shape = RoundedCornerShape(12.dp), modifier = modifier) {
        Column(Modifier.padding(vertical = 10.dp, horizontal = 3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f), maxLines = 1)
        }
    }
}

@Composable
private fun CreateScreen(w: Words, onCreate: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(top = 20.dp)) {
        Text(w.createTitle, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))
        Text(w.eventName, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = title, onValueChange = { title = it; error = false },
            modifier = Modifier.fillMaxWidth(), placeholder = { Text(w.nameHint) }, singleLine = true,
            shape = RoundedCornerShape(16.dp), isError = error)
        if (error) Text(w.emptyName, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        Spacer(Modifier.height(20.dp))
        Text(w.note, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = note, onValueChange = { note = it }, modifier = Modifier.fillMaxWidth().height(145.dp),
            placeholder = { Text(w.noteHint) }, shape = RoundedCornerShape(16.dp))
        Spacer(Modifier.height(26.dp))
        Button(onClick = { if (title.isBlank()) error = true else onCreate(title, note) },
            modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp)) {
            Text(w.createEvent, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun EditDialog(w: Words, event: MomentEvent, onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var title by remember(event.id) { mutableStateOf(event.title) }
    var note by remember(event.id) { mutableStateOf(event.note) }
    var error by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(w.editEvent) },
        text = {
            Column {
                OutlinedTextField(value = title, onValueChange = { title = it; error = false },
                    label = { Text(w.eventName) }, singleLine = true, isError = error)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text(w.note) }, minLines = 3)
                if (error) Text(w.emptyName, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }
        },
        confirmButton = { TextButton(onClick = { if (title.isBlank()) error = true else onSave(title, note) }) { Text(w.save) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(w.cancel) } }
    )
}
