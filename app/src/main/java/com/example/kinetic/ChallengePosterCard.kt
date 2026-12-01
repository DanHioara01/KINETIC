package com.example.kinetic

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.kinetic.shared.MonthlyChallengeEntity
import com.example.kinetic.shared.MonthlyChallengeMemberEntity
import com.example.kinetic.shared.MonthlyChallengeProgressEntity
import com.example.kinetic.ui.theme.appPalette

private val PosterBg = Color(0xFF0B0B0C)
private val PosterMuted = Color(0xFFB8B6B2)
private val PosterHair = Color(0xFF2A2A2C)

/** Imagine hero cu etalon cinematic: saturație redusă + gradient spre negru. */
@Composable
fun CinematicHero(
    imageRes: Int,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    content: @Composable BoxScope.() -> Unit = {}
) {
    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = contentDescription,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        content()
    }
}

@Composable
fun ChallengePosterCard(
    challenge: MonthlyChallengeEntity,
    progress: MonthlyChallengeProgressEntity?,
    members: List<MonthlyChallengeMemberEntity>,
    strings: Strings,
    isDark: Boolean,
    onClick: () -> Unit,
    onJoin: () -> Unit
) {
    val p = appPalette(isDark)
    val accent = p.ac
    val joined = progress != null
    val total = progress?.totalValue ?: 0
    val frac = if (challenge.targetValue > 0) {
        (total.toFloat() / challenge.targetValue).coerceIn(0f, 1f)
    } else 0f
    val features = MonthlyChallengeGenerator.localizedFeatures(challenge.slug, strings)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = PosterBg)
    ) {
        Column {
            // ── Hero cinematic ──
            CinematicHero(
                imageRes = MonthlyChallengeGenerator.imageRes(challenge.slug),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1080f / 620f)
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp)
                ) {
                    Text(
                        strings.challengeLabel,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 4.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .height(2.dp)
                            .background(accent)
                    )
                }
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(
                    MonthlyChallengeGenerator.localizedTagline(challenge.slug, strings).uppercase(),
                    color = accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    MonthlyChallengeGenerator.localizedDesc(challenge.slug, strings),
                    color = Color.White,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(16.dp))

                // 01 / 02 / 03
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    features.forEachIndexed { i, f ->
                        Column(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(PosterHair)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "0${i + 1}",
                                color = PosterMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                f.uppercase(),
                                color = Color.White,
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(PosterHair)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    MonthlyChallengeGenerator.localizedFooter(challenge.slug, strings),
                    color = PosterMuted,
                    fontSize = 13.sp
                )

                if (joined) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "$total / ${challenge.targetValue} ${MonthlyChallengeGenerator.localizedUnit(challenge.unit, strings)}",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            "${(frac * 100).toInt()}%",
                            color = accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { frac },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = accent,
                        trackColor = Color.White.copy(alpha = 0.15f)
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Membri
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarRow(members = members, accent = accent)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        if (members.isNotEmpty()) {
                            Text(
                                "${members.size} ${strings.challengeMembersIn}",
                                color = PosterMuted,
                                fontSize = 12.sp
                            )
                        } else {
                            Text(
                                strings.challengeCommunity,
                                color = PosterMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Button(
                    onClick = { if (joined) onClick() else onJoin() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (joined) Color(0xFF1DB954) else accent
                    )
                ) {
                    Text(
                        if (joined) "${strings.challengeJoined}  ✓" else strings.challengeJoin,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun AvatarRow(members: List<MonthlyChallengeMemberEntity>, accent: Color) {
    val shown = members.take(5)
    val size = 30.dp
    val step = 20.dp
    Box(
        modifier = Modifier
            .height(size)
            .width(if (shown.isEmpty()) 0.dp else size + step * (shown.size - 1))
    ) {
        shown.forEachIndexed { i, m ->
            Box(
                modifier = Modifier
                    .offset(x = step * i)
                    .size(size)
                    .clip(CircleShape)
                    .background(Color(0xFF232326))
                    .border(2.dp, PosterBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    m.displayName.take(1).ifBlank { "?" }.uppercase(),
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                if (m.avatarUrl.isNotBlank()) {
                    AsyncImage(
                        model = m.avatarUrl,
                        contentDescription = m.displayName,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }
}
