package io.github.haku47.fuwari.ui.screens.path

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.MoreTime
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.haku47.fuwari.R
import io.github.haku47.fuwari.ui.theme.FuwariTheme
import kotlinx.coroutines.launch
import java.time.LocalTime

@Composable
fun DojoShopDialog(
    totalXp: Int,
    streakDays: Int,
    zenMode: Boolean,
    isIndonesian: Boolean,
    onOpenFreezeInfo: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = FuwariTheme.colors
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val nowHour = remember { LocalTime.now().hour }
    val isMorningWindow = nowHour in 6..11
    val isNightWindow = nowHour in 18..23
    val hoursToMorning = remember(nowHour) {
        if (nowHour < 6) 6 - nowHour else (24 - nowHour) + 6
    }
    val hoursToNight = remember(nowHour) {
        if (nowHour < 18) 18 - nowHour else 0
    }

    var morningClaimed by remember { mutableStateOf(false) }
    var nightClaimed by remember { mutableStateOf(false) }
    var showPromoDialog by remember { mutableStateOf(false) }
    var promoInput by remember { mutableStateOf("") }

    val shieldCount = (streakDays / 5).coerceIn(0, 3)

    BackHandler(onBack = onDismiss)

    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Surface(color = colors.background, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.statusBarsPadding()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onDismiss) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close Shop",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Text(
                                text = if (isIndonesian) "Toko Dojo" else "Dojo Shop",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(end = 12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Diamond,
                                    contentDescription = null,
                                    tint = colors.skyPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "$totalXp",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.skyPrimary
                                )
                            }
                        }
                        HorizontalDivider(color = colors.cardBorder, thickness = 1.dp)
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Open-Source Hero Card (Zero Paywall Forever)
                item(key = "hero_open_source") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFF090D16),
                        border = BorderStroke(1.2.dp, colors.skyPrimary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color.Transparent,
                                        border = BorderStroke(1.8.dp, Color(0xFF2DD4BF))
                                    ) {
                                        Text(
                                            text = if (zenMode) "ZEN • FREE" else "OPEN SOURCE",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White,
                                            letterSpacing = 1.sp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(14.dp))
                                    Text(
                                        text = if (isIndonesian) {
                                            "Semua fitur Fuwari 100% gratis & offline selamanya!"
                                        } else {
                                            "All Fuwari features are 100% free & offline forever!"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        lineHeight = 24.sp
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Image(
                                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                                    contentDescription = "Fuwari Mascot",
                                    modifier = Modifier.size(76.dp)
                                )
                            }

                            Spacer(Modifier.height(18.dp))

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(Color(0xFF38BDF8), Color(0xFF2DD4BF))
                                        )
                                    )
                                    .clickable {
                                        onDismiss()
                                        onOpenFreezeInfo()
                                    }
                            ) {
                                Text(
                                    text = if (isIndonesian) "LIHAT PERISAI FREEZE" else "VIEW FREEZE SHIELD",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF090D16),
                                    letterSpacing = 0.8.sp
                                )
                            }
                        }
                    }
                }

                // 2. Daily Study Chests ("Penawaran Spesial" / "Daily Chests")
                item(key = "section_chests") {
                    Text(
                        text = if (isIndonesian) "Peti Harian" else "Daily Chests",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textPrimary
                    )
                }

                item(key = "morning_chest") {
                    ShopItemCard(
                        icon = Icons.Rounded.WbSunny,
                        iconBg = Color(0xFFF59E0B),
                        title = if (isIndonesian) "Peti Pelajar Pagi" else "Early Bird Chest",
                        description = if (isIndonesian) {
                            "Selesaikan satu pelajaran antara jam 6 pagi sampai 12 siang untuk membuka peti ini."
                        } else {
                            "Complete a lesson between 6 AM and 12 PM to unlock this morning study chest."
                        },
                        statusLabel = when {
                            morningClaimed -> if (isIndonesian) "DIKLAIM ✓" else "CLAIMED ✓"
                            isMorningWindow -> if (isIndonesian) "BUKA PETI (GRATIS)" else "OPEN CHEST (FREE)"
                            else -> if (isIndonesian) "TERKUNCI • $hoursToMorning JAM LAGI" else "LOCKED • IN ${hoursToMorning}H"
                        },
                        statusColor = when {
                            morningClaimed -> colors.matchaPrimary
                            isMorningWindow -> colors.skyPrimary
                            else -> colors.textSecondary
                        },
                        statusAsPill = morningClaimed,
                        onClick = {
                            if (isMorningWindow && !morningClaimed) {
                                morningClaimed = true
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (isIndonesian) "Peti Pagi dibuka! Semangat belajar pagi ini!" else "Early Bird Chest opened! Great morning focus!"
                                    )
                                }
                            } else if (!isMorningWindow) {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (isIndonesian) "Tersedia setiap jam 06:00–12:00." else "Available daily between 6:00 AM and 12:00 PM."
                                    )
                                }
                            }
                        }
                    )
                }

                item(key = "night_chest") {
                    ShopItemCard(
                        icon = Icons.Rounded.NightlightRound,
                        iconBg = Color(0xFF6366F1),
                        title = if (isIndonesian) "Peti Pelajar Malam" else "Night Owl Chest",
                        description = if (isIndonesian) {
                            "Belajar santai antara jam 6 sore sampai tengah malam untuk membuka peti malam."
                        } else {
                            "Review calmly between 6 PM and midnight to unlock this evening study chest."
                        },
                        statusLabel = when {
                            nightClaimed -> if (isIndonesian) "DIKLAIM ✓" else "CLAIMED ✓"
                            isNightWindow -> if (isIndonesian) "BUKA PETI (GRATIS)" else "OPEN CHEST (FREE)"
                            else -> if (isIndonesian) "TERBUKA DALAM $hoursToNight JAM" else "OPENS IN ${hoursToNight}H"
                        },
                        statusColor = when {
                            nightClaimed -> colors.matchaPrimary
                            isNightWindow -> colors.skyPrimary
                            else -> colors.skyPrimary
                        },
                        statusAsPill = nightClaimed,
                        onClick = {
                            if (isNightWindow && !nightClaimed) {
                                nightClaimed = true
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (isIndonesian) "Peti Malam dibuka! Semangat belajar malam ini!" else "Night Owl Chest opened! Great evening focus!"
                                    )
                                }
                            } else if (!isNightWindow) {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (isIndonesian) "Tersedia setiap jam 18:00–24:00." else "Available daily between 6:00 PM and midnight."
                                    )
                                }
                            }
                        }
                    )
                }

                // 3. Streak Protection ("Runtunan" / "Streaks")
                item(key = "section_streaks") {
                    Text(
                        text = if (isIndonesian) "Runtunan" else "Streaks",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textPrimary
                    )
                }

                item(key = "streak_freeze") {
                    ShopItemCard(
                        icon = Icons.Rounded.AcUnit,
                        iconBg = Color(0xFF38BDF8),
                        title = if (isIndonesian) "Pembeku Runtunan (Freeze)" else "Streak Freeze Shield",
                        description = if (isIndonesian) {
                            "Lindungi runtunanmu jika kamu melewatkan sehari latihan. Didapat otomatis gratis tiap 5 hari (maks 3)."
                        } else {
                            "Protects your streak if you miss a day. Earned automatically for free every 5 study days (up to 3)."
                        },
                        statusLabel = if (isIndonesian) "$shieldCount / 3 AKTIF" else "$shieldCount / 3 ACTIVE",
                        statusColor = if (shieldCount > 0) colors.matchaPrimary else colors.textSecondary,
                        statusAsPill = true,
                        onClick = {
                            onDismiss()
                            onOpenFreezeInfo()
                        }
                    )
                }

                // 4. Open-Source Power-ups (Always 0 XP / Free!)
                item(key = "section_powerups") {
                    Text(
                        text = "Power-ups",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textPrimary
                    )
                }

                item(key = "powerup_timer") {
                    ShopItemCard(
                        icon = Icons.Rounded.MoreTime,
                        iconBg = Color(0xFFA78BFA),
                        title = if (isIndonesian) "Mode Santai Tanpa Timer" else "Calm Untimed Practice",
                        description = if (isIndonesian) {
                            "Belajar tanpa tekanan waktu di semua pelajaran dan latihan menulis Kanji/Aksara."
                        } else {
                            "Learn at your own pace with zero countdown stress across all lessons and stroke drills."
                        },
                        statusLabel = if (isIndonesian) "0 💎 • SELALU AKTIF" else "0 💎 • ALWAYS ACTIVE",
                        statusColor = colors.matchaPrimary,
                        statusAsPill = true,
                        onClick = {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    if (isIndonesian) "Sudah aktif gratis untuk semua pengguna Fuwari!" else "Already unlocked free for all Fuwari learners!"
                                )
                            }
                        }
                    )
                }

                item(key = "powerup_hearts") {
                    ShopItemCard(
                        icon = Icons.Rounded.Favorite,
                        iconBg = Color(0xFFFB7185),
                        title = if (isIndonesian) "Hati Tanpa Batas" else "Unlimited Hearts",
                        description = if (isIndonesian) {
                            "Belajar dari kesalahan tanpa takut kehabisan nyawa — tanpa langganan berbayar."
                        } else {
                            "Learn from mistakes freely without running out of hearts — zero subscriptions."
                        },
                        statusLabel = if (isIndonesian) "0 💎 • GRATIS" else "0 💎 • FREE",
                        statusColor = colors.matchaPrimary,
                        statusAsPill = true,
                        onClick = {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    if (isIndonesian) "Fuwari tidak membatasi kesalahan belajarmu!" else "Fuwari never paywalls your mistakes!"
                                )
                            }
                        }
                    )
                }

                // 5. Community Gift Code ("Kode Promo" / "Gift Code")
                item(key = "section_promo") {
                    Text(
                        text = if (isIndonesian) "Kode Komunitas" else "Community Code",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textPrimary
                    )
                }

                item(key = "promo_card") {
                    ShopItemCard(
                        icon = Icons.Rounded.ConfirmationNumber,
                        iconBg = Color(0xFFEF4444),
                        title = if (isIndonesian) "Tukarkan kode komunitas" else "Redeem community code",
                        description = if (isIndonesian) {
                            "Masukkan kode open-source (mis. FUWARI atau HANACARAKA) untuk pesan kejutan."
                        } else {
                            "Enter an offline open-source code (e.g. FUWARI or HANACARAKA) for a surprise greeting."
                        },
                        statusLabel = if (isIndonesian) "TUKARKAN" else "REDEEM",
                        statusColor = colors.skyPrimary,
                        statusAsPill = false,
                        onClick = { showPromoDialog = true }
                    )
                }
            }
        }

    if (showPromoDialog) {
        AlertDialog(
            onDismissRequest = { showPromoDialog = false },
            containerColor = colors.surfaceCard,
            title = {
                Text(
                    text = if (isIndonesian) "Tukarkan Kode" else "Redeem Code",
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textPrimary
                )
            },
            text = {
                OutlinedTextField(
                    value = promoInput,
                    onValueChange = { promoInput = it },
                    singleLine = true,
                    placeholder = { Text("FUWARI / HANACARAKA") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val code = promoInput.trim().uppercase()
                        showPromoDialog = false
                        promoInput = ""
                        val message = when (code) {
                            "FUWARI", "FUWARI2026", "OPENSOURCE" -> if (isIndonesian) {
                                "☁️ Terima kasih sudah mendukung Fuwari Open Source!"
                            } else {
                                "☁️ Thank you for supporting Fuwari Open Source!"
                            }
                            "HANACARAKA", "JAWA" -> if (isIndonesian) {
                                "🏔️ Sugeng sinau Aksara Jawa! Rahayu!"
                            } else {
                                "🏔️ Happy learning Javanese Hanacaraka! Rahayu!"
                            }
                            else -> if (isIndonesian) {
                                "Kode tidak dikenal. Coba FUWARI atau HANACARAKA!"
                            } else {
                                "Unknown code. Try FUWARI or HANACARAKA!"
                            }
                        }
                        scope.launch { snackbarHostState.showSnackbar(message) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.skyPrimary)
                ) {
                    Text(if (isIndonesian) "Tukarkan" else "Redeem", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPromoDialog = false }) {
                    Text(if (isIndonesian) "Batal" else "Cancel", color = colors.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun ShopItemCard(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    description: String,
    statusLabel: String,
    statusColor: Color,
    statusAsPill: Boolean,
    onClick: () -> Unit
) {
    val colors = FuwariTheme.colors
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surfaceCard,
        border = BorderStroke(1.5.dp, colors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = iconBg,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    lineHeight = 19.sp
                )
                Spacer(Modifier.height(10.dp))
                if (statusAsPill) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = statusColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = statusColor,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusColor,
                        letterSpacing = 0.6.sp
                    )
                }
            }
        }
    }
}
