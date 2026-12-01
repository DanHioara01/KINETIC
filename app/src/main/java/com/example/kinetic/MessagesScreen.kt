@file:Suppress("NewApi")

package com.example.kinetic

import android.content.Context
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.kinetic.ui.components.AppGlassCard
import com.example.kinetic.ui.components.AppSectionLabel
import com.example.kinetic.ui.theme.AppPalette
import com.example.kinetic.ui.theme.appPalette
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale

/**
 * Animațiile Compose din această pagină rulează la viteză normală chiar dacă sistemul are
 * „Elimină animațiile" activ (animator_duration_scale = 0). Este aceeași decizie ca în
 * MainActivity (obiectul FullSpeedMotion), dar locală, ca să nu atingem alte ecrane.
 */
private object MsgFullSpeedMotion : androidx.compose.ui.MotionDurationScale {
    override val scaleFactor: Float get() = 1f
}

/** Easing „fast-out" pentru micro-interacțiuni (echivalent cu FastOutMediumEasing). */
private val MsgEase = CubicBezierEasing(0.2f, 0f, 0f, 1f)

enum class MessageFilter { ALL, UNREAD, READ }

/** Acțiunea contextuală oferită de un mesaj, dedusă din tip + titlu (fără coloane noi în DB). */
private enum class MsgAction { VIEW_STATS, RETRY_SYNC, START_WORKOUT, CHECK_UPDATE }

private fun msgActionFor(msg: MessageEntity): MsgAction? = when (msg.type) {
    "SUCCESS" -> MsgAction.VIEW_STATS
    "WARNING" -> MsgAction.RETRY_SYNC
    "REMINDER" -> MsgAction.START_WORKOUT
    "INFO" -> if (msg.title.contains("update", ignoreCase = true)) MsgAction.CHECK_UPDATE else null
    else -> null
}

private data class MsgSection(val label: String, val items: List<MessageEntity>)

/** Formatare sigură: o traducere greșită nu ar trebui să arunce excepție în UI. */
private fun fmt(template: String, value: Int): String =
    try { String.format(template, value) } catch (e: Exception) { template }

private fun fmtRelativeTime(ts: Long, strings: Strings): String {
    val diff = System.currentTimeMillis() - ts
    val minutes = diff / 60_000L
    return when {
        minutes < 1L -> strings.msgJustNow
        minutes < 60L -> fmt(strings.msgMinutesAgo, minutes.toInt())
        diff < 86_400_000L -> fmt(strings.msgHoursAgo, (diff / 3_600_000L).toInt())
        diff < 7L * 86_400_000L -> fmt(strings.msgDaysAgo, (diff / 86_400_000L).toInt())
        else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(ts))
    }
}

private fun groupMessagesByDay(messages: List<MessageEntity>, strings: Strings): List<MsgSection> {
    if (messages.isEmpty()) return emptyList()
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    val yesterday = today.minusDays(1)
    val oldestInThisWeek = today.minusDays(7)
    val buckets = LinkedHashMap<String, MutableList<MessageEntity>>()
    messages.forEach { msg ->
        val day = Instant.ofEpochMilli(msg.timestamp).atZone(zone).toLocalDate()
        val label = when {
            day == today -> strings.today
            day == yesterday -> strings.msgYesterday
            day.isAfter(oldestInThisWeek) -> strings.thisWeek
            else -> strings.msgEarlier
        }
        buckets.getOrPut(label) { mutableListOf() }.add(msg)
    }
    return buckets.map { (label, items) -> MsgSection(label, items) }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MessagesScreen(
    messageDao: MessageDao,
    isDark: Boolean,
    strings: Strings = LanguageManager.getStrings(LocalContext.current),
    onOpenStats: () -> Unit = {},
    onOpenTodayWorkout: () -> Unit = {},
    onRetrySync: suspend () -> Unit = {},
    onCheckUpdate: suspend () -> Unit = {},
    clearAllTrigger: Int = 0,
    modifier: Modifier = Modifier
) {
    val p = appPalette(isDark)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var filter by remember { mutableStateOf(MessageFilter.ALL) }
    var expandedId by remember { mutableStateOf<Long?>(null) }
    var showClearAllDialog by remember { mutableStateOf(false) }

    val allMessages by messageDao.observeAll().collectAsState(initial = emptyList())
    val unreadMessages by messageDao.observeUnread().collectAsState(initial = emptyList())
    val readMessages by messageDao.observeRead().collectAsState(initial = emptyList())
    val unreadCount by messageDao.observeUnreadCount().collectAsState(initial = 0)
    val messages = when (filter) {
        MessageFilter.ALL -> allMessages
        MessageFilter.UNREAD -> unreadMessages
        MessageFilter.READ -> readMessages
    }

    LaunchedEffect(Unit) { messageDao.deleteOlderThan(System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000) }

    // Butonul „Șterge tot" tră în bara paginii (MainActivity): crește triggerul, ecranul cere confirmare.
    LaunchedEffect(clearAllTrigger) { if (clearAllTrigger > 0) showClearAllDialog = true }

    // Badge-ul de necitite: puls scurt când ajunge la 0 (totul marcat citit).
    val badgeScale = remember { Animatable(1f) }
    LaunchedEffect(unreadCount) {
        if (unreadCount == 0) {
            withContext(MsgFullSpeedMotion) {
                badgeScale.snapTo(1f)
                badgeScale.animateTo(1.25f, tween(150, easing = FastOutSlowInEasing))
                badgeScale.animateTo(1f, tween(150, easing = FastOutSlowInEasing))
            }
        }
    }

    // Mesaje sosite cât ecranul e deschis: highlights unice, fără reluare la recreare.
    var seenIds by remember { mutableStateOf<Set<Long>?>(null) }
    val freshIds: Set<Long> = remember(allMessages, seenIds) {
        val seen = seenIds
        if (seen == null) emptySet()
        else allMessages.map { it.id }.filter { it !in seen }.toSet()
    }
    LaunchedEffect(allMessages) {
        val seen = seenIds
        val ids = allMessages.map { it.id }.toSet()
        seenIds = if (seen == null) ids else seen + ids
    }

    fun deleteWithUndo(msg: MessageEntity) {
        scope.launch {
            messageDao.deleteById(msg.id)
            if (expandedId == msg.id) expandedId = null
            val result = snackbarHostState.showSnackbar(
                message = strings.notificationDeleted,
                actionLabel = strings.undo,
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) {
                messageDao.insert(msg.copy(id = 0))
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // ── Titlu + contor necitite ──
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.messages, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = p.tp)
                if (unreadCount > 0) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(p.ac)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                            .graphicsLayer {
                                val s = badgeScale.value
                                scaleX = s
                                scaleY = s
                            }
                    ) {
                        Text(
                            fmt(strings.msgUnreadCount, unreadCount),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            // ── Filtre ──
            androidx.compose.foundation.lazy.LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    MessageFilter.values().toList(),
                    key = { it.name }
                ) { f ->
                    val selected = filter == f
                    val container by animateColorAsState(
                        targetValue = if (selected) p.ac else p.cr,
                        animationSpec = tween(180, easing = FastOutSlowInEasing),
                        label = "chipBg"
                    )
                    val label = when (f) {
                        MessageFilter.ALL -> strings.msgFilterAll
                        MessageFilter.UNREAD -> strings.msgFilterUnread
                        MessageFilter.READ -> strings.msgFilterRead
                    }
                    val count = when (f) {
                        MessageFilter.ALL -> allMessages.size
                        MessageFilter.UNREAD -> unreadMessages.size
                        MessageFilter.READ -> readMessages.size
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { filter = f },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(label, fontSize = 13.sp)
                                Spacer(Modifier.width(4.dp))
                                AnimatedContent(
                                    targetState = count,
                                    transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(120)) },
                                    label = "chipCount"
                                ) { c ->
                                    Text("($c)", fontSize = 13.sp, color = p.tt)
                                }
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = container,
                            selectedContainerColor = p.ac,
                            labelColor = p.ts,
                            selectedLabelColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = p.bd,
                            selectedBorderColor = p.ac
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            // ── Conținut: listă pe zile sau empty state ──
            AnimatedContent(
                targetState = filter,
                transitionSpec = {
                    (slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { it / 8 } + fadeIn(tween(200)))
                        .togetherWith(fadeOut(tween(150)))
                },
                label = "msgFilterContent"
            ) { currentFilter ->
                val visible = when (currentFilter) {
                    MessageFilter.ALL -> allMessages
                    MessageFilter.UNREAD -> unreadMessages
                    MessageFilter.READ -> readMessages
                }
                val sections = remember(visible) { groupMessagesByDay(visible, strings) }

                if (visible.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.94f, animationSpec = tween(220))
                        ) {
                            EmptyState(
                                icon = Icons.Default.MailOutline,
                                title = when (currentFilter) {
                                    MessageFilter.ALL -> strings.noMessagesYet
                                    MessageFilter.UNREAD -> strings.noUnreadMessages
                                    MessageFilter.READ -> strings.noReadMessages
                                },
                                subtitle = strings.msgEmptySubtitle,
                                textPrimary = p.tp,
                                textSecondary = p.ts,
                                accent = p.ac,
                                actionLabel = if (unreadCount > 0) strings.markAllRead else null,
                                onAction = if (unreadCount > 0) {
                                    { scope.launch { messageDao.markAllAsRead() } }
                                } else null,
                                isDark = isDark
                            )
                        }
                    }
                } else {
                    val listState = rememberLazyListState()
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        sections.forEach { section ->
                            stickyHeader(key = "hdr_${section.label}") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(p.bg)
                                        .padding(top = 10.dp, bottom = 6.dp)
                                ) {
                                    AppSectionLabel(section.label, p)
                                }
                            }
                            items(section.items, key = { it.id }) { msg ->
                                    MsgCard(
                                        modifier = Modifier.animateItem(),
                                        msg = msg,
                                        p = p,
                                        strings = strings,
                                        expanded = expandedId == msg.id,
                                        isFresh = msg.id in freshIds,
                                        onToggle = {
                                            if (expandedId == msg.id) expandedId = null else expandedId = msg.id
                                            if (!msg.isRead) scope.launch { messageDao.markAsRead(msg.id) }
                                        },
                                        onDelete = { deleteWithUndo(msg) },
                                        onOpenStats = onOpenStats,
                                        onOpenTodayWorkout = onOpenTodayWorkout,
                                        onRetrySync = onRetrySync,
                                        onCheckUpdate = onCheckUpdate
                                    )
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 20.dp)
        )

        // ── Confirmare la „Șterge tot" ──
        AnimatedVisibility(
            visible = showClearAllDialog,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.92f, animationSpec = tween(200)),
            exit = fadeOut(tween(140))
        ) {
            AlertDialog(
                onDismissRequest = { showClearAllDialog = false },
                containerColor = p.card,
                titleContentColor = p.tp,
                textContentColor = p.ts,
                shape = RoundedCornerShape(8.dp),
                title = { Text(strings.clearAll, fontWeight = FontWeight.Bold) },
                text = { Text(strings.msgClearAllConfirm, fontSize = 14.sp) },
                confirmButton = {
                    TextButton(onClick = {
                        showClearAllDialog = false
                        scope.launch { messageDao.deleteAll() }
                    }) {
                        Text(strings.confirm, color = p.rs, fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearAllDialog = false }) {
                        Text(strings.cancel, color = p.ts)
                    }
                }
            )
        }
    }
}

@Composable
private fun MsgCard(
    modifier: Modifier = Modifier,
    msg: MessageEntity,
    p: AppPalette,
    strings: Strings,
    expanded: Boolean,
    isFresh: Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenTodayWorkout: () -> Unit,
    onRetrySync: suspend () -> Unit,
    onCheckUpdate: suspend () -> Unit
) {
    val scope = rememberCoroutineScope()
    val (icon, iconBg) = when (msg.type) {
        "SUCCESS" -> Icons.Default.CheckCircle to p.gn
        "WARNING" -> Icons.Default.Warning to p.am
        "REMINDER" -> Icons.Default.Alarm to p.bl
        else -> Icons.Default.Info to p.ac
    }
    val iconBgSoft = when (msg.type) {
        "SUCCESS" -> p.gns
        "WARNING" -> p.ams
        "REMINDER" -> p.bls
        else -> p.acs
    }
    val action = msgActionFor(msg)

    // Unread → citit: culorile se decolorează în cascadă (delay per item din lista vecină).
    val pulse = remember { Animatable(1f) }
    LaunchedEffect(isFresh) {
        if (isFresh) {
            withContext(MsgFullSpeedMotion) { pulse.animateTo(0f, tween(420, easing = FastOutSlowInEasing)) }
        }
    }
    val baseContainer = if (msg.isRead) p.cr else lerp(p.cr, p.ac, 0.07f)
    val containerTarget = lerp(baseContainer, Color.Transparent, pulse.value * 0.75f)
    val containerColor by animateColorAsState(
        targetValue = containerTarget,
        animationSpec = tween(220, delayMillis = 24, easing = FastOutSlowInEasing),
        label = "msgContainer"
    )
    // Punctul de „necitit" se stinge lin când mesajul e marcat citit.
    val dotScale by animateFloatAsState(
        targetValue = if (msg.isRead) 0f else 1f,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "msgUnreadDot"
    )

    var busy by remember { mutableStateOf(false) }

    AppGlassCard(
        modifier = modifier.fillMaxWidth(),
        p = p,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(14.dp),
        containerColor = containerColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(tween(220, easing = MsgEase))
                .clickable { onToggle() },
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape).background(iconBgSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = iconBg, modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        msg.title,
                        fontWeight = if (msg.isRead) FontWeight.Normal else FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (msg.isRead) p.ts else p.tp,
                        maxLines = if (expanded) Int.MAX_VALUE else 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        fmtRelativeTime(msg.timestamp, strings),
                        fontSize = 12.sp,
                        color = p.tt,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!msg.isRead) {
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .size(8.dp)
                                .graphicsLayer {
                                    scaleX = dotScale
                                    scaleY = dotScale
                                }
                                .clip(CircleShape)
                                .background(p.ac)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    msg.body,
                    fontSize = 13.sp,
                    color = p.ts,
                    maxLines = if (expanded) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis,
                    softWrap = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(180)) + expandVertically(tween(220, easing = MsgEase)),
            exit = shrinkVertically(tween(160)) + fadeOut(tween(120))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (action != null) {
                    val label = when (action) {
                        MsgAction.VIEW_STATS -> strings.msgViewStats
                        MsgAction.RETRY_SYNC -> strings.retry
                        MsgAction.START_WORKOUT -> strings.msgStartWorkout
                        MsgAction.CHECK_UPDATE -> strings.updateDownload
                    }
                    TextButton(
                        enabled = !busy,
                        onClick = {
                            when (action) {
                                MsgAction.VIEW_STATS -> {
                                    onToggle()
                                    onOpenStats()
                                }
                                MsgAction.START_WORKOUT -> {
                                    onToggle()
                                    onOpenTodayWorkout()
                                }
                                MsgAction.RETRY_SYNC -> scope.launch {
                                    busy = true
                                    try { onRetrySync() } finally { busy = false }
                                }
                                MsgAction.CHECK_UPDATE -> scope.launch {
                                    busy = true
                                    try { onCheckUpdate() } finally { busy = false }
                                }
                            }
                        }
                    ) {
                        if (busy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = p.ac
                            )
                        } else {
                            Text(label, fontSize = 12.sp, color = p.ac, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                if (!msg.isRead) {
                    TextButton(onClick = onToggle) {
                        Icon(Icons.Default.MarkEmailRead, null, modifier = Modifier.size(15.dp), tint = p.ts)
                        Spacer(Modifier.width(4.dp))
                        Text(strings.msgMarkRead, fontSize = 12.sp, color = p.ts)
                    }
                }
                TextButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, null, modifier = Modifier.size(15.dp), tint = p.rs)
                    Spacer(Modifier.width(4.dp))
                    Text(strings.delete, fontSize = 12.sp, color = p.rs)
                }
            }
        }
    }
}


