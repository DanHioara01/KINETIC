package com.example.kinetic

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kinetic.ui.components.AppGlassCard
import com.example.kinetic.ui.components.InPageTopActions
import com.example.kinetic.ui.components.KineticAppBar
import com.example.kinetic.ui.components.KineticPageAppBar
import com.example.kinetic.ui.theme.*
import com.example.kinetic.ui.theme.appPalette
import com.example.kinetic.ui.theme.AppPalette
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.text.SimpleDateFormat
import java.util.Date

private fun makeChatTitle(text: String, newChatLabel: String): String {
    val line = text.lineSequence().firstOrNull()?.trim().orEmpty()
    return if (line.isEmpty()) newChatLabel
    else if (line.length > 40) line.take(40).trimEnd() + "…"
    else line
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiTrainerScreen(
    isDark: Boolean,
    strings: Strings,
    aiManager: AiTrainerManager,
    userId: String,
    preferencesManager: PreferencesManager,
    onBack: () -> Unit,
    onMenuClick: () -> Unit = {},
    onOpenMenu: () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val p = appPalette(isDark)
    val surfaceBg = p.bg
    val textPrimary = p.tp
    val textSecondary = p.ts
    val cardBg = p.cr
    val accent = p.ac
    val userBubbleBg = if (isDark) AccentPurple else AccentPurple.copy(alpha = 0.8f)
    val aiBubbleBg = if (isDark) p.cr else LightCard

    var messages by remember { mutableStateOf(listOf<Pair<String, String>>()) }
    var inputText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    // Snapshot-ul de azi pentru răspunsurile locale instant (apă, calorii, pași, recuperare, mâine).
    var todaySnapshot by remember { mutableStateOf<AiTodaySnapshot?>(null) }
    LaunchedEffect(userId) {
        todaySnapshot = AiContextBuilder.build(context, userId, preferencesManager, AppDatabase.getDatabase(context))
    }
    val translateGroup: (String) -> String = remember(strings) {
        { LanguageManager.translateMuscleGroup(it, strings) }
    }
    val answerLocale = remember { Locale(LanguageManager.getLanguage()) }

    // Auto-scroll to the latest message when a new one arrives
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }
    var showHistoryDrawer by remember { mutableStateOf(false) }
    var currentSessionId by remember { mutableStateOf(System.currentTimeMillis()) }
    val historySessions = remember { mutableStateListOf<Long>() }

    // Memoria trainerului: la deschidere continuăm ultima conversație (istoricul e deja
    // persistat per utilizator în Room), ca să nu pară că a uitat tot la fiecare intrare.
    // „New chat" rămâne explicit gol.
    LaunchedEffect(userId) {
        if (messages.isNotEmpty()) return@LaunchedEffect
        val db = AppDatabase.getDatabase(context)
        val latest = withContext(Dispatchers.IO) {
            runCatching { db.aiChatHistoryDao().getSessionIds(userId).firstOrNull() }.getOrNull()
        } ?: return@LaunchedEffect
        val restored = withContext(Dispatchers.IO) {
            runCatching { db.aiChatHistoryDao().getForSession(userId, latest) }.getOrNull()
        }.orEmpty()
        if (restored.isNotEmpty() && messages.isEmpty()) {
            currentSessionId = latest
            messages = restored.map { it.role to it.message }
        }
    }

    val historyOffsetX = animateFloatAsState(
        targetValue = if (showHistoryDrawer) 0f else 1f,
        animationSpec = tween(durationMillis = 300)
    )

    LaunchedEffect(showHistoryDrawer) {
        if (showHistoryDrawer) {
            scope.launch(Dispatchers.IO) {
                val db = AppDatabase.getDatabase(context)
                val sessions = db.aiChatHistoryDao().getSessionIds(userId)
                historySessions.clear()
                historySessions.addAll(sessions)
            }
        }
    }

    fun saveMessage(role: String, message: String) {
        val sid = currentSessionId
        scope.launch(Dispatchers.IO) {
            val db = AppDatabase.getDatabase(context)
            db.aiChatHistoryDao().insert(
                AiChatHistoryEntity(
                    userId = userId,
                    sessionId = sid,
                    role = role,
                    message = message,
                    timestamp = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    /** Răspunde local, instant, dacă întrebarea e numerică. true = răspuns dat.
     *  Răspunsul e în limba în care a scris utilizatorul (poate diferi de limba UI). */
    fun tryLocalAnswer(msg: String): Boolean {
        val snap = todaySnapshot ?: return false
        val intent = LocalAnswers.detectIntent(msg) ?: return false
        val lang = LocalAnswers.detectMessageLanguage(msg, LanguageManager.getLanguage())
        val langStrings = if (lang == LanguageManager.getLanguage()) strings
            else com.example.kinetic.shared.stringsFor(lang)
        val langTranslator: (String) -> String = { LanguageManager.translateMuscleGroup(it, langStrings) }
        val reply = LocalAnswers.answer(intent, snap, langStrings, langTranslator, Locale(lang))
        messages = messages + ("ai" to reply)
        saveMessage("ai", reply)
        return true
    }

    fun loadSession(sessionId: Long) {
        currentSessionId = sessionId
        showHistoryDrawer = false
        scope.launch(Dispatchers.IO) {
            val db = AppDatabase.getDatabase(context)
            val msgs = db.aiChatHistoryDao().getForSession(userId, sessionId)
            messages = msgs.map { it.role to it.message }
        }
    }
    fun deleteSession(sessionId: Long) {
        historySessions.remove(sessionId)
        if (sessionId == currentSessionId) {
            currentSessionId = System.currentTimeMillis()
            messages = emptyList()
        }
        scope.launch(Dispatchers.IO) {
            AppDatabase.getDatabase(context).aiChatHistoryDao().deleteSession(userId, sessionId)
        }
    }
    fun startNewChat() {
        currentSessionId = System.currentTimeMillis()
        messages = emptyList()
    }
    fun sendMessage() {
        if (inputText.isNotBlank() && !isLoading) {
            val msg = inputText.trim()
            messages = messages + ("user" to msg)
            saveMessage("user", msg)
            inputText = ""
            // Întrebări numerice (apă, calorii, pași...) → răspuns local instant, fără server.
            if (tryLocalAnswer(msg)) return
            isLoading = true
            keyboardController?.hide()
            scope.launch {
                val response = aiManager.chat(userId, msg, messages, preferencesManager, context)
                messages = messages + ("ai" to response)
                saveMessage("ai", response)
                isLoading = false
            }
        }
    }

    val screenWidthDp = LocalConfiguration.current.screenWidthDp

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent)
                    .padding(innerPadding)
                    .padding(bottom = 80.dp)
            ) {
                InPageTopActions(
                    onBack = onBack,
                    onMenuClick = onMenuClick,
                    extraActions = {
                        IconButton(onClick = { startNewChat() }) {
                            Icon(
                                painterResource(R.drawable.ic_ai_new_chat),
                                contentDescription = strings.newChat,
                                tint = p.tp,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        IconButton(onClick = { showHistoryDrawer = true }) {
                            Icon(
                                painterResource(R.drawable.ic_ai_history),
                                contentDescription = strings.history,
                                tint = p.tp,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                )
                if (messages.isEmpty()) {
                    val suggestions = remember(strings) {
                        listOf(
                            strings.aiSuggestion1,
                            strings.aiSuggestion2,
                            strings.aiSuggestion3,
                            strings.aiSuggestion4
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures { _, dragAmount ->
                                    when {
                                        dragAmount < -30f -> showHistoryDrawer = true
                                        dragAmount > 30f -> onOpenMenu()
                                    }
                                }
                            }
                            .padding(horizontal = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            // Logo-ul din butonul flotant AI Trainer din Home — aceeași identitate.
                            Image(
                                painter = painterResource(R.drawable.ic_ai_trainer_bubble),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(accent),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                strings.aiTrainerWelcome,
                                color = textPrimary,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                strings.aiTrainerHint,
                                color = textSecondary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            suggestions.forEach { suggestion ->
                                OutlinedButton(
                                    onClick = {
                                        inputText = suggestion
                                        scope.launch {
                                            messages = messages + ("user" to suggestion)
                                            saveMessage("user", suggestion)
                                            isLoading = true
                                            val response = aiManager.chat(userId, suggestion, messages, preferencesManager, context)
                                            messages = messages + ("ai" to response)
                                            saveMessage("ai", response)
                                            isLoading = false
                                            inputText = ""
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = accent)
                                ) {
                                    Text(suggestion, style = MaterialTheme.typography.bodySmall)
                                }
                            }

                            // ── Chips-uri cu răspuns LOCALE instant (fără server) ──
                            Spacer(modifier = Modifier.height(12.dp))
                            val localChips = remember(strings) {
                                listOf(
                                    AiIntent.WATER to strings.aiChipWater,
                                    AiIntent.CALORIES to strings.aiChipCalories,
                                    AiIntent.STEPS to strings.aiChipSteps,
                                    AiIntent.RECOVERY to strings.aiChipRecovery,
                                    AiIntent.TOMORROW to strings.aiChipTomorrow
                                )
                            }
                            localChips.forEach { (intent, chip) ->
                                OutlinedButton(
                                    onClick = {
                                        val snap = todaySnapshot
                                        if (snap != null && !isLoading) {
                                            messages = messages + ("user" to chip)
                                            saveMessage("user", chip)
                                            val reply = LocalAnswers.answer(intent, snap, strings, translateGroup, answerLocale)
                                            messages = messages + ("ai" to reply)
                                            saveMessage("ai", reply)
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = accent)
                                ) {
                                    Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(chip, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures { _, dragAmount ->
                                    when {
                                        dragAmount < -30f -> showHistoryDrawer = true
                                        dragAmount > 30f -> onOpenMenu()
                                    }
                                }
                            }
                            .padding(horizontal = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
                    ) {
                        items(messages) { (role, text) ->
                            val isUser = role == "user"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                            ) {
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = 300.dp)
                                        .clip(
                                            RoundedCornerShape(
                                                topStart = 16.dp,
                                                topEnd = 16.dp,
                                                bottomStart = if (isUser) 16.dp else 4.dp,
                                                bottomEnd = if (isUser) 4.dp else 16.dp
                                            )
                                        )
                                        .background(if (isUser) userBubbleBg else aiBubbleBg)
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text,
                                        color = if (isUser) Color.White else textPrimary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        lineHeight = 22.sp
                                    )
                                }
                            }
                        }
                        if (isLoading) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    Box(
                                        modifier = Modifier
                                                                                        .background(aiBubbleBg, RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp))
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            "...",
                                            color = textSecondary,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text(strings.askAiTrainer, color = textSecondary.copy(alpha = 0.5f)) },
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accent,
                            unfocusedBorderColor = textSecondary.copy(alpha = 0.3f),
                            cursorColor = accent,
                            focusedTextColor = textPrimary,
                            unfocusedTextColor = textPrimary
                        ),
                        maxLines = 3,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { sendMessage() })
                    )
                    IconButton(
                        onClick = { sendMessage() },
                        enabled = inputText.isNotBlank() && !isLoading
                    ) {
                        Icon(
                            Icons.Default.Send,
                            contentDescription = null,
                            tint = if (inputText.isNotBlank() && !isLoading) accent else textSecondary
                        )
                    }
                }
            }
        }

        // Scrim history
        if (showHistoryDrawer) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable { showHistoryDrawer = false }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { _, dragAmount ->
                            if (dragAmount > 30f) showHistoryDrawer = false
                        }
                    }
            )
        }

        // History drawer (right)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxWidth(0.82f)
                .fillMaxHeight()
                .offset {
                    val drawerWidthPx = with(density) { (screenWidthDp * 0.82f).dp.toPx() }
                    val offset = historyOffsetX.value * drawerWidthPx
                    IntOffset(offset.roundToInt(), 0)
                }
                .background(p.card)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        if (dragAmount > 30f) showHistoryDrawer = false
                    }
                }
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.aiTrainerHistory, fontWeight = FontWeight.Bold, color = textPrimary)
                    IconButton(onClick = { showHistoryDrawer = false }) {
                        Icon(Icons.Default.Close, contentDescription = strings.close, tint = textPrimary)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                if (historySessions.isEmpty()) {
                    Text(strings.noHistoryYet, color = textSecondary, fontSize = 13.sp)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(historySessions.toList()) { sessionId ->
                            var preview by remember { mutableStateOf("") }
                            var dateStr by remember { mutableStateOf("") }
                            LaunchedEffect(sessionId) {
                                withContext(Dispatchers.IO) {
                                    val db = AppDatabase.getDatabase(context)
                                    val firstMsg = db.aiChatHistoryDao().getFirstUserMessage(userId, sessionId)
                                    preview = firstMsg?.message ?: ""
                                    if (firstMsg != null) {
                                        dateStr = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
                                            .format(Date(firstMsg.timestamp))
                                    }
                                }
                            }
                            AppGlassCard(
                                p = p,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { loadSession(sessionId) },
                                cornerRadius = 12.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = 6.dp)
                                            .clickable { loadSession(sessionId) }
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                makeChatTitle(preview, strings.newChat),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (sessionId == currentSessionId) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(4.dp),
                                                    color = accent.copy(alpha = 0.15f)
                                                ) {
                                                    Text(
                                                        strings.current,
                                                        fontSize = 12.sp,
                                                        color = accent,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(dateStr, fontSize = 12.sp, color = textSecondary)
                                    }
                                    IconButton(onClick = { deleteSession(sessionId) }) {
                                        Icon(
                                            Icons.Default.DeleteOutline,
                                            contentDescription = strings.deleteChat,
                                            tint = textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { showHistoryDrawer = false; startNewChat() }) {
                        Text(strings.newChat, color = accent)
                    }
                }
            }
        }
    }
}
