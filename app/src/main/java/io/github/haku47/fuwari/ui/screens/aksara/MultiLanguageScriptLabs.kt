package io.github.haku47.fuwari.ui.screens.aksara

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LibraryAdd
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.haku47.fuwari.ui.theme.FuwariTheme
import kotlinx.coroutines.launch

private data class ScriptEntry(val glyph: String, val reading: String, val note: String)

private val HANACARAKA_20 = listOf(
    ScriptEntry("ꦲ", "Ha", "Aksara 1 • Ha / A"),
    ScriptEntry("ꦤ", "Na", "Aksara 2 • Na"),
    ScriptEntry("ꦕ", "Ca", "Aksara 3 • Ca"),
    ScriptEntry("ꦫ", "Ra", "Aksara 4 • Ra"),
    ScriptEntry("ꦏ", "Ka", "Aksara 5 • Ka"),
    ScriptEntry("ꦢ", "Da", "Aksara 6 • Da"),
    ScriptEntry("ꦠ", "Ta", "Aksara 7 • Ta"),
    ScriptEntry("ꦱ", "Sa", "Aksara 8 • Sa"),
    ScriptEntry("ꦮ", "Wa", "Aksara 9 • Wa"),
    ScriptEntry("ꦭ", "La", "Aksara 10 • La"),
    ScriptEntry("ꦥ", "Pa", "Aksara 11 • Pa"),
    ScriptEntry("ꦝ", "Dha", "Aksara 12 • Dha"),
    ScriptEntry("ꦗ", "Ja", "Aksara 13 • Ja"),
    ScriptEntry("ꦪ", "Ya", "Aksara 14 • Ya"),
    ScriptEntry("ꦚ", "Nya", "Aksara 15 • Nya"),
    ScriptEntry("ꦩ", "Ma", "Aksara 16 • Ma"),
    ScriptEntry("ꦒ", "Ga", "Aksara 17 • Ga"),
    ScriptEntry("ꦧ", "Ba", "Aksara 18 • Ba"),
    ScriptEntry("ꦛ", "Tha", "Aksara 19 • Tha"),
    ScriptEntry("ꦔ", "Nga", "Aksara 20 • Nga")
)

private val SANDHANGAN_LIST = listOf(
    ScriptEntry("ꦶ", "Wulu (i)", "Vokal 'i' • contoh: ꦱꦶ (si)"),
    ScriptEntry("ꦸ", "Suku (u)", "Vokal 'u' • contoh: ꦧꦸ (bu)"),
    ScriptEntry("ꦺ", "Taling (é)", "Vokal 'é' • contoh: ꦭꦺ (lé)"),
    ScriptEntry("ꦼ", "Pepet (ê)", "Vokal 'ê' • contoh: ꦱꦼ (sê)"),
    ScriptEntry("ꦺꦴ", "Taling Tarung (o)", "Vokal 'o' • contoh: ꦱꦺꦴ (so)"),
    ScriptEntry("꧀", "Pangkon", "Mematikan vokal akhir aksara")
)

private val ANGKA_JAWA = listOf(
    ScriptEntry("꧐", "0", "Nol"),
    ScriptEntry("꧑", "1", "Siji / Setunggal"),
    ScriptEntry("꧒", "2", "Loro / Kalih"),
    ScriptEntry("꧓", "3", "Telu / Tiga"),
    ScriptEntry("꧔", "4", "Papat / Sekawan"),
    ScriptEntry("꧕", "5", "Lima / Gangsal"),
    ScriptEntry("꧖", "6", "Enem"),
    ScriptEntry("꧗", "7", "Pitu"),
    ScriptEntry("꧘", "8", "Wolu"),
    ScriptEntry("꧙", "9", "Sanga")
)

private data class EnLabEntry(val phrase: String, val ipa: String, val meaningId: String, val example: String)

private val EN_LAB_TABS = listOf(
    "A1 Core" to listOf(
        EnLabEntry("Good morning", "/gʊd ˈmɔːrnɪŋ/", "Selamat pagi", "Good morning, everyone!"),
        EnLabEntry("Excuse me", "/ɪkˈskjuːz miː/", "Permisi", "Excuse me, where is the exit?"),
        EnLabEntry("How much is this?", "/haʊ mʌtʃ ɪz ðɪs/", "Berapa harga ini?", "How much is this shirt?"),
        EnLabEntry("Nice to meet you", "/naɪs tuː miːt juː/", "Senang bertemu denganmu", "Hello, nice to meet you!"),
        EnLabEntry("Thank you very much", "/θæŋk juː ˈveri mʌtʃ/", "Terima kasih banyak", "Thank you very much for helping.")
    ),
    "A2 Travel" to listOf(
        EnLabEntry("Boarding pass", "/ˈbɔːrdɪŋ pæs/", "Kartu naik pesawat", "Please show your boarding pass."),
        EnLabEntry("Go straight", "/ɡoʊ streɪt/", "Jalan lurus", "Go straight for two blocks."),
        EnLabEntry("Reservation", "/ˌrezərˈveɪʃən/", "Reservasi / Pemesanan", "I have a reservation under Rani."),
        EnLabEntry("Looking forward to", "/ˈlʊkɪŋ ˈfɔːrwərd tuː/", "Menantikan", "I am looking forward to our trip!"),
        EnLabEntry("Weather forecast", "/ˈweðər ˈfɔːrkæst/", "Prakiraan cuaca", "Check the weather forecast first.")
    ),
    "B1 Work" to listOf(
        EnLabEntry("Figure out", "/ˈfɪɡjər aʊt/", "Menemukan solusi / Memahami", "We will figure out the bug together."),
        EnLabEntry("In my opinion", "/ɪn maɪ əˈpɪnjən/", "Menurut pendapat saya", "In my opinion, offline-first is faster."),
        EnLabEntry("Collaborate", "/kəˈlæbəreɪt/", "Berkolaborasi", "Open-source teams collaborate globally."),
        EnLabEntry("Deadline", "/ˈdedlaɪn/", "Tenggat waktu", "Our release deadline is Friday."),
        EnLabEntry("Nevertheless", "/ˌnevərðəˈles/", "Meskipun demikian", "It was hard; nevertheless, we finished.")
    )
)

@Composable
internal fun JavaneseScriptLabScreen(
    isIndonesian: Boolean,
    onSaveQuickCard: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    var selectedTab by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val tabs = listOf("Carakan (20)", "Sandhangan", "Angka Jawa")
    val entries = when (selectedTab) {
        0 -> HANACARAKA_20
        1 -> SANDHANGAN_LIST
        else -> ANGKA_JAWA
    }

    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(color = colors.background, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                        Text(
                            text = if (isIndonesian) "Lab Aksara Jawa" else "Javanese Script Lab",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Hanacaraka (ꦲꦤꦕꦫꦏ) • ${entries.size} ${if (isIndonesian) "karakter" else "items"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                    HorizontalDivider(color = colors.cardBorder)
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceCard, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    val selected = selectedTab == idx
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = if (selected) colors.goldPrimary else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedTab = idx }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (selected) Color(0xFF1A1D2B) else colors.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(if (selectedTab == 1) 2 else 4),
                contentPadding = PaddingValues(bottom = 90.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(entries, key = { "${selectedTab}_${it.reading}" }) { entry ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceCard,
                        border = BorderStroke(1.dp, colors.cardBorder),
                        modifier = Modifier.clickable {
                            onSaveQuickCard(entry.glyph, entry.reading, entry.note)
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    if (isIndonesian) "${entry.glyph} (${entry.reading}) disimpan ke Dek!" else "Saved ${entry.glyph} (${entry.reading}) to Deck!"
                                )
                            }
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = entry.glyph,
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.goldPrimary
                            )
                            Text(
                                text = entry.reading,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center
                            )
                            if (selectedTab == 1) {
                                Text(
                                    text = entry.note,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun EnglishPhraseLabScreen(
    isIndonesian: Boolean,
    onSaveQuickCard: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    var selectedTab by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val entries = EN_LAB_TABS[selectedTab].second

    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(color = colors.background, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                        Text(
                            text = if (isIndonesian) "Lab Fonetik & Frasa Inggris" else "English Phonetics & Phrase Lab",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "CEFR A1–B1 • IPA Pronunciation & Indonesian Meaning",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                    HorizontalDivider(color = colors.cardBorder)
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceCard, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                EN_LAB_TABS.forEachIndexed { idx, (label, _) ->
                    val selected = selectedTab == idx
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = if (selected) colors.skyPrimary else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedTab = idx }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (selected) Color.White else colors.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            LazyColumn(
                contentPadding = PaddingValues(bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(entries, key = { it.phrase }) { item ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceCard,
                        border = BorderStroke(1.dp, colors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(item.phrase, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = colors.textPrimary)
                                Text(item.ipa, style = MaterialTheme.typography.labelSmall, color = colors.skyPrimary, fontWeight = FontWeight.Bold)
                                Text(item.meaningId, style = MaterialTheme.typography.bodyMedium, color = colors.matchaPrimary, fontWeight = FontWeight.SemiBold)
                                Text("“${item.example}”", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                            }
                            IconButton(
                                onClick = {
                                    onSaveQuickCard(item.phrase, item.ipa, item.meaningId)
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (isIndonesian) "${item.phrase} disimpan ke Dek!" else "Saved ${item.phrase} to Deck!"
                                        )
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.LibraryAdd, contentDescription = "Save to Deck", tint = colors.matchaPrimary, modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}


private val HANGUL_CONSONANTS = listOf(
    ScriptEntry("ㄱ", "g / k", "Giyeok (기역)"),
    ScriptEntry("ㄴ", "n", "Nieun (니은)"),
    ScriptEntry("ㄷ", "d / t", "Digeut (디귿)"),
    ScriptEntry("ㄹ", "r / l", "Rieul (리을)"),
    ScriptEntry("ㅁ", "m", "Mieum (미음)"),
    ScriptEntry("ㅂ", "b / p", "Bieup (비읍)"),
    ScriptEntry("ㅅ", "s", "Siot (시옷)"),
    ScriptEntry("ㅇ", "- / ng", "Ieung (이응)"),
    ScriptEntry("ㅈ", "j", "Jieut (지읒)"),
    ScriptEntry("ㅊ", "ch", "Chieut (치읓)"),
    ScriptEntry("ㅋ", "k", "Kieuk (키읔)"),
    ScriptEntry("ㅌ", "t", "Tieut (티읕)"),
    ScriptEntry("ㅍ", "p", "Pieup (피읖)"),
    ScriptEntry("ㅎ", "h", "Hieut (히읗)"),
    ScriptEntry("ㄲ", "kk", "Ssang-giyeok"),
    ScriptEntry("ㄸ", "tt", "Ssang-digeut"),
    ScriptEntry("ㅃ", "pp", "Ssang-bieup"),
    ScriptEntry("ㅆ", "ss", "Ssang-siot"),
    ScriptEntry("ㅉ", "jj", "Ssang-jieut")
)

private val HANGUL_VOWELS = listOf(
    ScriptEntry("ㅏ", "a", "a seperti 'apa'"),
    ScriptEntry("ㅑ", "ya", "ya"),
    ScriptEntry("ㅓ", "eo", "o terbuka"),
    ScriptEntry("ㅕ", "yeo", "yeo"),
    ScriptEntry("ㅗ", "o", "o bulat"),
    ScriptEntry("ㅛ", "yo", "yo"),
    ScriptEntry("ㅜ", "u", "u"),
    ScriptEntry("ㅠ", "yu", "yu"),
    ScriptEntry("ㅡ", "eu", "e pepet datar"),
    ScriptEntry("ㅣ", "i", "i"),
    ScriptEntry("ㅐ", "ae", "e / ae"),
    ScriptEntry("ㅔ", "e", "e"),
    ScriptEntry("ㅘ", "wa", "ㅗ + ㅏ"),
    ScriptEntry("ㅝ", "wo", "ㅜ + ㅓ"),
    ScriptEntry("ㅢ", "ui", "ㅡ + ㅣ")
)

private val KOREAN_CORE_PHRASES = listOf(
    EnLabEntry("안녕하세요", "annyeonghaseyo", "Halo / Apa kabar (sopan)", "안녕하세요, 만나서 반갑습니다!"),
    EnLabEntry("감사합니다", "gamsahamnida", "Terima kasih (formal)", "도와주셔서 정말 감사합니다."),
    EnLabEntry("죄송합니다", "joesonghamnida", "Mohon maaf (formal)", "늦어서 정말 죄송합니다."),
    EnLabEntry("괜찮아요", "gwaenchanayo", "Tidak apa-apa", "네, 괜찮아요. 천천히 하세요."),
    EnLabEntry("이거 얼마예요?", "igeo eolmayeyo?", "Ini berapa harganya?", "사과 한 개 얼마예요?"),
    EnLabEntry("물 좀 주세요", "mul jom juseyo", "Tolong minta air", "따뜻한 물 좀 주세요."),
    EnLabEntry("화장실이 어디예요?", "hwajangsiri eodiyeyo?", "Toiletnya di mana?", "실례합니다, 화장실이 어디예요?"),
    EnLabEntry("한국어를 공부해요", "hangugeoreul gongbuhaeyo", "Saya belajar bahasa Korea", "매일 후와리로 한국어를 공부해요.")
)

@Composable
internal fun KoreanHangulLabScreen(
    isIndonesian: Boolean,
    onSaveQuickCard: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    var selectedTab by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val tabs = listOf("Konsonan (19)", "Vokal (15)", "Frasa TOPIK")

    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(color = colors.background, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                        Text(
                            text = if (isIndonesian) "Lab Hangul & Frasa Korea" else "Korean Hangul & Phrase Lab",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "한글 (Hangul) • Revised Romanization & TOPIK Core",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                    HorizontalDivider(color = colors.cardBorder)
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceCard, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    val selected = selectedTab == idx
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = if (selected) Color(0xFFE11D48) else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedTab = idx }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (selected) Color.White else colors.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            if (selectedTab < 2) {
                val entries = if (selectedTab == 0) HANGUL_CONSONANTS else HANGUL_VOWELS
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 96.dp),
                    contentPadding = PaddingValues(bottom = 90.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(entries, key = { it.glyph }) { entry ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.surfaceCard,
                            border = BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSaveQuickCard(entry.glyph, entry.reading, entry.note)
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            "${entry.glyph} (${entry.reading}) disimpan ke Dek!"
                                        )
                                    }
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = entry.glyph,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFFB7185)
                                )
                                Text(
                                    text = entry.reading,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = entry.note,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 90.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(KOREAN_CORE_PHRASES, key = { it.phrase }) { item ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.surfaceCard,
                            border = BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(item.phrase, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = colors.textPrimary)
                                    Text(item.ipa, style = MaterialTheme.typography.labelSmall, color = Color(0xFFFB7185), fontWeight = FontWeight.Bold)
                                    Text(item.meaningId, style = MaterialTheme.typography.bodyMedium, color = colors.matchaPrimary, fontWeight = FontWeight.SemiBold)
                                    Text("“${item.example}”", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                                }
                                IconButton(
                                    onClick = {
                                        onSaveQuickCard(item.phrase, item.ipa, item.meaningId)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("${item.phrase} disimpan ke Dek!")
                                        }
                                    }
                                ) {
                                    Icon(Icons.Rounded.LibraryAdd, contentDescription = "Save to Deck", tint = colors.matchaPrimary, modifier = Modifier.size(22.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
