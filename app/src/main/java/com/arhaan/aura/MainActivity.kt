package com.arhaan.aura

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Night = Color(0xFF090E1B)
private val Panel = Color(0xFF121B2D)
private val PanelLight = Color(0xFF1A2740)
private val Blue = Color(0xFF69A7FF)
private val Purple = Color(0xFF9B8CFF)
private val Muted = Color(0xFF9AA9C2)
private val White = Color(0xFFF4F7FF)
private val Green = Color(0xFF66D6B0)

enum class AuraSection(val title: String, val icon: ImageVector) {
    HOME("Home", Icons.Rounded.Home), TALK("Talk", Icons.Rounded.GraphicEq),
    STUDY("Study", Icons.Rounded.School), FOCUS("Focus", Icons.Rounded.Timer),
    MUSIC("Music", Icons.Rounded.MusicNote), CONNECT("Connect", Icons.Rounded.Hub)
}

class MainActivity : ComponentActivity() {
    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        setContent { AuraApp() }
    }
}

@Composable
private fun AuraApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("aura_local_settings", Context.MODE_PRIVATE) }
    var section by rememberSaveable { mutableStateOf(AuraSection.HOME.name) }
    var member by rememberSaveable { mutableStateOf(prefs.getString("member", "Arhaan") ?: "Arhaan") }
    var sounds by rememberSaveable { mutableStateOf(prefs.getBoolean("sounds", true)) }
    var reminder by rememberSaveable { mutableStateOf(prefs.getBoolean("privacy_reminder", true)) }
    var online by remember { mutableStateOf(hasValidatedNetwork(context)) }
    var settings by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(member, sounds, reminder) {
        prefs.edit().putString("member", member).putBoolean("sounds", sounds)
            .putBoolean("privacy_reminder", reminder).apply()
    }
    DisposableEffect(context) {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { online = hasValidatedNetwork(context) }
            override fun onLost(network: Network) { online = hasValidatedNetwork(context) }
            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                online = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            }
        }
        online = hasValidatedNetwork(context)
        manager.registerDefaultNetworkCallback(callback)
        onDispose { manager.unregisterNetworkCallback(callback) }
    }
    MaterialTheme(colorScheme = darkColorScheme(primary = Blue, secondary = Purple,
        background = Night, surface = Panel, onBackground = White, onSurface = White)) {
        Row(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF101B31), Night, Color(0xFF17132B)))).padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            SideNavigation(section, { section = it.name }) { settings = true }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                TopBar(member, online) { member = if (member == "Arhaan") "Guest" else "Arhaan" }
                Spacer(Modifier.height(14.dp))
                AnimatedContent(targetState = section, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "section") { current ->
                    when (AuraSection.valueOf(current)) {
                        AuraSection.HOME -> HomeScreen(member, online) { section = it.name }
                        AuraSection.TALK -> TalkScreen(online)
                        AuraSection.STUDY -> StudyScreen()
                        AuraSection.FOCUS -> FocusScreen()
                        AuraSection.MUSIC -> MusicScreen()
                        AuraSection.CONNECT -> ConnectScreen()
                    }
                }
            }
        }
        if (settings) SettingsDialog(online, sounds, { sounds = it }, reminder, { reminder = it }) { settings = false }
    }
}

private fun hasValidatedNetwork(context: Context): Boolean {
    val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = manager.activeNetwork ?: return false
    val capabilities = manager.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}

@Composable
private fun SideNavigation(selected: String, onSelect: (AuraSection) -> Unit, onSettings: () -> Unit) {
    Column(Modifier.width(184.dp).fillMaxHeight().clip(RoundedCornerShape(26.dp))
        .background(Color(0xCC101A2C)).border(1.dp, Color.White.copy(alpha = .07f), RoundedCornerShape(26.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(Blue, Purple))), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.AutoAwesome, null, tint = Night)
            }
            Column { Text("AURA", fontSize = 19.sp, fontWeight = FontWeight.Bold); Text("OPERATING SYSTEM", fontSize = 8.sp, color = Muted, letterSpacing = 1.sp) }
        }
        Spacer(Modifier.height(14.dp))
        AuraSection.entries.forEach { item ->
            val active = selected == item.name
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(if (active) Color(0xFF263B60) else Color.Transparent)
                .clickable { onSelect(item) }.padding(horizontal = 11.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(item.icon, null, tint = if (active) Blue else Muted, modifier = Modifier.size(20.dp))
                Text(item.title, color = if (active) White else Muted, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
            }
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onSettings).padding(11.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Rounded.Settings, null, tint = Muted); Text("Settings", color = Muted)
        }
        Text("AURA OS  •  v0.1.0", color = Muted.copy(alpha = .7f), fontSize = 10.sp)
    }
}

@Composable
private fun TopBar(member: String, online: Boolean, onMember: () -> Unit) {
    var clock by remember { mutableStateOf(timeNow()) }
    LaunchedEffect(Unit) { while (true) { clock = timeNow(); delay(30_000) } }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(clock, color = White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
            Text("Your space. Your intelligence.", color = Muted, fontSize = 12.sp)
        }
        Row(Modifier.clip(CircleShape).background(Panel).padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(if (online) Green else Color(0xFFFFC36B)))
            Spacer(Modifier.width(7.dp)); Text(if (online) "INTERNET AVAILABLE" else "OFFLINE MODE", color = Muted, fontSize = 9.sp)
        }
        Spacer(Modifier.width(10.dp))
        Row(Modifier.clip(RoundedCornerShape(16.dp)).background(Panel).clickable(onClick = onMember).padding(11.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.AccountCircle, null, tint = Purple); Spacer(Modifier.width(7.dp)); Text(member, color = White, fontSize = 12.sp)
        }
    }
}
private fun timeNow() = SimpleDateFormat("h:mm a  •  EEEE, d MMM", Locale.getDefault()).format(Date())

@Composable
private fun HomeScreen(member: String, online: Boolean, open: (AuraSection) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 10.dp)) {
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF203C68), Color(0xFF29234F), Color(0xFF17243B)))).padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("BEYOND INTELLIGENCE. INTO PRESENCE.", color = Blue, fontSize = 9.sp, letterSpacing = 1.4.sp)
                Text("Good to have you here, $member.", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("A calmer space for thinking, learning and getting things done.", color = Muted, fontSize = 12.sp)
                Text(if (online) "Internet detected • Cloud services not configured" else "Offline ready • Local features remain available", color = White, fontSize = 10.sp)
            }
        }
        item { Text("YOUR AURA", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.SemiBold) }
        items(AuraSection.entries.filter { it != AuraSection.HOME }) { item -> ModuleCard(item) { open(item) } }
    }
}
@Composable
private fun ModuleCard(section: AuraSection, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel)
        .border(1.dp, Color.White.copy(alpha = .05f), RoundedCornerShape(18.dp)).clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF263B60)), contentAlignment = Alignment.Center) {
            Icon(section.icon, null, tint = Blue, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text("AURA " + section.title, color = White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(description(section), color = Muted, fontSize = 11.sp)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = Muted)
    }
}
private fun description(s: AuraSection) = when (s) {
    AuraSection.TALK -> "Conversations and voice assistant"
    AuraSection.STUDY -> "Learn, explore and revise"
    AuraSection.FOCUS -> "Timers and intentional work sessions"
    AuraSection.MUSIC -> "Your audio experience"
    AuraSection.CONNECT -> "Connected services and integrations"
    AuraSection.HOME -> "Personal dashboard"
}

@Composable
private fun Frame(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().clip(RoundedCornerShape(24.dp)).background(Panel.copy(alpha = .94f)).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Text(title, color = White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 12.sp)
        content()
    }
}
@Composable
private fun TalkScreen(online: Boolean) {
    var draft by rememberSaveable { mutableStateOf("") }
    var messages by rememberSaveable { mutableStateOf(listOf<String>()) }
    Frame("AURA Talk", "A place for questions, ideas and conversations.") {
        Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Night).padding(16.dp)) {
            if (messages.isEmpty()) Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.GraphicEq, null, tint = Purple, modifier = Modifier.size(38.dp))
                Text("Hello. I'm AURA.", color = White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text("The AI service is not connected yet.", color = Muted, fontSize = 12.sp)
                Text("Messages here are local prototype input only.", color = Muted, fontSize = 10.sp)
            } else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(messages) { message -> Text(message, color = White, modifier = Modifier.fillMaxWidth().wrapContentWidth(Alignment.End).clip(RoundedCornerShape(12.dp)).background(PanelLight).padding(12.dp)) }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = draft, onValueChange = { draft = it }, modifier = Modifier.weight(1f),
                placeholder = { Text("Write a local test message…") }, singleLine = true)
            Button(onClick = { if (draft.isNotBlank()) { messages = messages + draft.trim(); draft = "" } }) {
                Icon(Icons.Rounded.Send, contentDescription = "Add local message")
            }
        }
        Text(if (online) "Internet detected; AI service is not connected." else "Offline mode • No AI endpoint configured.", color = Muted, fontSize = 10.sp)
    }
}
@Composable
private fun StudyScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("aura_study", Context.MODE_PRIVATE) }
    var notes by remember { mutableStateOf(loadStudyNotes(prefs)) }
    var draft by rememberSaveable { mutableStateOf("") }

    Frame("AURA Study", "Your offline revision desk. Notes stay on this device.") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("QUICK NOTES", color = Blue, fontSize = 10.sp, letterSpacing = 1.4.sp,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text("${notes.size} saved", color = Muted, fontSize = 10.sp)
        }
        OutlinedTextField(
            value = draft, onValueChange = { draft = it },
            modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 3,
            placeholder = { Text("Write a concept, formula or revision point…") }
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Button(
                onClick = {
                    val clean = draft.trim()
                    if (clean.isNotEmpty()) {
                        notes = listOf(clean) + notes
                        saveStudyNotes(prefs, notes)
                        draft = ""
                    }
                },
                enabled = draft.isNotBlank()
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Save note")
            }
        }
        Divider(color = Muted.copy(alpha = .25f))
        if (notes.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.MenuBook, null, tint = Purple, modifier = Modifier.size(38.dp))
                    Text("Your study desk is clear.", color = White, fontWeight = FontWeight.SemiBold)
                    Text("Add your first revision note above.", color = Muted, fontSize = 11.sp)
                }
            }
        } else {
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(notes) { note ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .background(Night).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(note, color = White, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            notes = notes.filterNot { it == note }
                            saveStudyNotes(prefs, notes)
                        }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete note", tint = Muted)
                        }
                    }
                }
            }
        }
        Text("Offline storage • Notes are local to this device and are not synced or backed up.", color = Muted, fontSize = 10.sp)
    }
}

private fun loadStudyNotes(prefs: android.content.SharedPreferences): List<String> {
    val stored = prefs.getString("notes", null) ?: return emptyList()
    return try {
        val json = org.json.JSONArray(stored)
        List(json.length()) { index -> json.getString(index) }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun saveStudyNotes(prefs: android.content.SharedPreferences, notes: List<String>) {
    val json = org.json.JSONArray()
    notes.forEach { json.put(it) }
    prefs.edit().putString("notes", json.toString()).apply()
}
@Composable
private fun FocusScreen() {
    var seconds by rememberSaveable { mutableIntStateOf(25 * 60) }
    var running by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(running) {
        while (running && seconds > 0) { delay(1000); seconds -= 1 }
        if (seconds == 0) running = false
    }
    Frame("AURA Focus", "Protect a little time for what matters.") {
        Spacer(Modifier.weight(1f))
        Text(String.format(Locale.getDefault(), "%02d:%02d", seconds / 60, seconds % 60),
            color = White, fontSize = 64.sp, fontWeight = FontWeight.Light, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Text(if (running) "FOCUS SESSION RUNNING" else "READY WHEN YOU ARE", color = Muted, fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Button(onClick = { running = !running }, enabled = seconds > 0) { Text(if (running) "Pause" else "Start") }
            Spacer(Modifier.width(10.dp))
            OutlinedButton(onClick = { running = false; seconds = 25 * 60 }) { Text("Reset") }
        }
        Spacer(Modifier.weight(1f))
        Text("Local timer • Works without internet.", color = Green, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}
@Composable
private fun MusicScreen() {
    Frame("AURA Music", "A simple home for your listening experience.") {
        Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Night), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.Album, null, tint = Purple, modifier = Modifier.size(64.dp))
                Text("Your sound space", color = White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Text("No music provider is connected.", color = Muted, fontSize = 12.sp)
            }
        }
        Text("Streaming integrations require provider authorization.", color = Muted, fontSize = 10.sp)
    }
}
@Composable
private fun ConnectScreen() {
    Frame("AURA Connect", "Manage the services AURA may connect to.") {
        listOf("Web search", "Weather and news", "Calendar", "Email", "Music services", "Smart home").forEach { name ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(Night).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Extension, null, tint = Blue); Spacer(Modifier.width(12.dp))
                Text(name, color = White, modifier = Modifier.weight(1f)); Text("Not connected", color = Muted, fontSize = 10.sp)
            }
        }
        Text("No external accounts are linked. Connection manager is not implemented.", color = Muted, fontSize = 10.sp)
    }
}
@Composable
private fun SettingsDialog(online: Boolean, sounds: Boolean, onSoundsChange: (Boolean) -> Unit,
    reminder: Boolean, onReminderChange: (Boolean) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, containerColor = Panel,
        title = { Text("AURA Settings", color = White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Device status", color = Muted, fontSize = 11.sp)
                Text(if (online) "A validated internet connection is available." else "No validated internet connection. Offline mode is active.", color = White, fontSize = 12.sp)
                Divider(color = Muted.copy(alpha = .25f))
                Text("Saved on this device", color = Muted, fontSize = 11.sp)
                ToggleRow("Interface sounds preference", sounds, onSoundsChange)
                ToggleRow("Privacy reminder", reminder, onReminderChange)
                Text("Preferences are stored locally. The profile switch is a demo selector, not secure household sign-in. AI, voice and account security are not connected.", color = Muted, fontSize = 10.sp)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } })
}
@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = White, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
