package com.example.kinetic

import androidx.compose.animation.core.tween

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kinetic.shared.MonthlyChallengeEntity
import com.example.kinetic.ui.theme.appPalette

@Composable
fun MonthlyChallengeHomePager(
    userId: String,
    isDark: Boolean,
    strings: Strings,
    onChallengeClick: (String) -> Unit,
    onOpenAll: () -> Unit = {}
) {
    val context = LocalContext.current
    val p = appPalette(isDark)
    val repo = remember { MonthlyChallengeRepository(AppDatabase.getDatabase(context)) }
    val displayName = remember { runCatching { AuthManager(context).getDisplayName() }.getOrDefault("") }
    var challenges by remember { mutableStateOf<List<MonthlyChallengeEntity>>(emptyList()) }

    LaunchedEffect(userId) {
        repo.ensureCurrentMonth(userId, displayName)
        val loaded = repo.currentChallenges()
        // Nu reseta la gol dacă reîncărcarea nu a întors nimic (nu se ascunde).
        if (loaded.isNotEmpty()) challenges = loaded
    }

    // Static, ca celelalte carduri; ocupă mereu spațiul; nu dispare la swipe up/down.
    // Singura animație: swipe left/right (horizontal pager). Fără auto-advance.
    val pageCount = challenges.size
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            strings.monthlyChallengesTitle,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = p.tp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        if (pageCount == 0) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator(color = p.ac) }
        } else {
            val pagerState = rememberPagerState(initialPage = (Int.MAX_VALUE / 2) - ((Int.MAX_VALUE / 2) % pageCount), pageCount = { Int.MAX_VALUE })
    LaunchedEffect(pageCount) {
        if (pageCount > 1) {
            while (true) {
                kotlinx.coroutines.delay(3500L)
                pagerState.animateScrollToPage(pagerState.currentPage + 1, animationSpec = androidx.compose.animation.core.tween(500))
            }
        }
    }
            HorizontalPager(
                state = pagerState,
                key = { page -> safeMod(page, pageCount) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            ) { page ->
                val ch = challenges[safeMod(page, pageCount)]
                Card(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                        .clickable { onChallengeClick(ch.id) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = p.card)
                ) {
                    CinematicHero(
                        imageRes = MonthlyChallengeGenerator.homeImageRes(ch.slug),
                        modifier = Modifier.fillMaxSize(),
                        contentDescription = MonthlyChallengeGenerator.localizedTitle(ch.slug, strings)
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(pageCount) { i ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .size(if (i == safeMod(pagerState.currentPage, pageCount)) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (i == safeMod(pagerState.currentPage, pageCount)) p.ac else p.ts.copy(alpha = 0.3f))
                    )
                }
            }
        }
        TextButton(onClick = onOpenAll, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(strings.viewAllChallenges, color = p.ac, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}


private fun safeMod(value: Int, count: Int): Int {
    if (count <= 0) return 0
    return ((value % count) + count) % count
}
