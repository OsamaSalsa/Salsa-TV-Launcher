package ps.salsa.tvlauncher.ui.news

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ps.salsa.tvlauncher.data.news.NewsArticleItem
import ps.salsa.tvlauncher.data.news.NewsRepository
import ps.salsa.tvlauncher.ui.theme.CairoFontFamily

internal data class NewsReaderStrings(
    val backLabel: String,
    val scrollHint: String,
    val loadingMoreDetails: String,
    val prevStoryLabel: String,
    val nextStoryLabel: String,
    val voiceOnShort: String,
    val voiceOffShort: String
)

internal fun getNewsReaderStrings(effectiveLang: String): NewsReaderStrings {
    return when (effectiveLang) {
        "ar" -> NewsReaderStrings(
            backLabel = "رجوع",
            scrollHint = "استخدم الأسهم ▲ ▼ للتمرير داخل الخبر",
            loadingMoreDetails = "جاري تحميل كامل التفاصيل…",
            prevStoryLabel = "السابق",
            nextStoryLabel = "التالي",
            voiceOnShort = "الصوت: يعمل",
            voiceOffShort = "الصوت: متوقف"
        )
        "fa" -> NewsReaderStrings(
            backLabel = "بازگشت",
            scrollHint = "برای پیمایش متن از ▲ ▼ استفاده کنید",
            loadingMoreDetails = "در حال بارگذاری جزئیات کامل…",
            prevStoryLabel = "قبلی",
            nextStoryLabel = "بعدی",
            voiceOnShort = "صدا: روشن",
            voiceOffShort = "صدا: خاموش"
        )
        "ur" -> NewsReaderStrings(
            backLabel = "واپس",
            scrollHint = "اسکرول کرنے کے لیے ▲ ▼ استعمال کریں",
            loadingMoreDetails = "مکمل تفصیلات لوڈ ہو رہی ہیں…",
            prevStoryLabel = "پچھلی",
            nextStoryLabel = "اگلی",
            voiceOnShort = "آواز: آن",
            voiceOffShort = "آواز: آف"
        )
        "fr" -> NewsReaderStrings(
            backLabel = "Retour",
            scrollHint = "Utilisez ▲ ▼ pour faire défiler",
            loadingMoreDetails = "Chargement de l'article complet…",
            prevStoryLabel = "Précédent",
            nextStoryLabel = "Suivant",
            voiceOnShort = "Voix : Activée",
            voiceOffShort = "Voix : Coupée"
        )
        "es" -> NewsReaderStrings(
            backLabel = "Volver",
            scrollHint = "Usa ▲ ▼ para desplazarte",
            loadingMoreDetails = "Cargando detalles completos…",
            prevStoryLabel = "Anterior",
            nextStoryLabel = "Siguiente",
            voiceOnShort = "Voz: Activa",
            voiceOffShort = "Voz: Apagada"
        )
        else -> NewsReaderStrings(
            backLabel = "Back",
            scrollHint = "Use ▲ ▼ to scroll the full article",
            loadingMoreDetails = "Loading full article details…",
            prevStoryLabel = "Prev",
            nextStoryLabel = "Next",
            voiceOnShort = "Voice: On",
            voiceOffShort = "Voice: Off"
        )
    }
}

@Composable
internal fun NewsArticleReaderOverlay(
    story: NewsArticleItem,
    currentIndex: Int,
    totalCount: Int,
    effectiveLang: String,
    isArabicFont: Boolean,
    isVoiceReaderEnabled: Boolean,
    onToggleVoiceReader: () -> Unit,
    onPrevStory: () -> Unit,
    onNextStory: () -> Unit,
    onClose: () -> Unit
) {
    val readerStrings = remember(effectiveLang) { getNewsReaderStrings(effectiveLang) }
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val bodyFocusRequester = remember { FocusRequester() }

    val baseBodyText = remember(story.id, story.fullContent, story.summary) {
        story.fullContent.ifBlank { story.summary }.trim()
    }
    var extendedBodyText by remember(story.id, story.articleUrl) { mutableStateOf<String?>(null) }
    var isFetchingExtended by remember(story.id, story.articleUrl) { mutableStateOf(false) }

    // Scroll back to top whenever story changes and optionally fetch extended article body
    LaunchedEffect(story.id, story.articleUrl) {
        scrollState.scrollTo(0)
        if (story.articleUrl.startsWith("http") && baseBodyText.length < 420) {
            isFetchingExtended = true
            val fetched = NewsRepository.fetchFullArticleBody(story.articleUrl)
            if (!fetched.isNullOrBlank() && fetched.length > baseBodyText.length + 40) {
                extendedBodyText = fetched
            }
            isFetchingExtended = false
        }
    }

    // Focus the reading surface when opened
    LaunchedEffect(Unit) {
        delay(80)
        try {
            bodyFocusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    val displayedBodyText = extendedBodyText ?: baseBodyText
    val paragraphs = remember(displayedBodyText) {
        displayedBodyText
            .split(Regex("\\n{2,}"))
            .map { it.trim() }
            .filter { it.isNotBlank() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF071124).copy(alpha = 0.97f),
                        Color(0xFF0B1730).copy(alpha = 0.98f),
                        Color(0xFF060E1E).copy(alpha = 0.99f)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Toolbar
            NewsReaderTopBar(
                story = story,
                currentIndex = currentIndex,
                totalCount = totalCount,
                readerStrings = readerStrings,
                isArabicFont = isArabicFont,
                isVoiceReaderEnabled = isVoiceReaderEnabled,
                onClose = onClose,
                onToggleVoiceReader = onToggleVoiceReader,
                onPrevStory = onPrevStory,
                onNextStory = onNextStory
            )

            // Main Editorial Reader Content (Adaptive 2-column on TV/wide, vertical stack on narrow)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                val isWideLayout = maxWidth >= 680.dp
                if (isWideLayout) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(22.dp)
                    ) {
                        // Start/Left Pane: Clean High-Res Photo + Metadata (no zoom button)
                        NewsReaderMediaColumn(
                            story = story,
                            currentIndex = currentIndex,
                            readerStrings = readerStrings,
                            isArabicFont = isArabicFont,
                            modifier = Modifier
                                .weight(0.44f)
                                .fillMaxHeight()
                        )

                        // End/Right Pane: Full Untruncated Headline + Complete Scrollable Article Text
                        NewsReaderArticleCard(
                            story = story,
                            paragraphs = paragraphs,
                            isFetchingExtended = isFetchingExtended,
                            readerStrings = readerStrings,
                            isArabicFont = isArabicFont,
                            scrollState = scrollState,
                            bodyFocusRequester = bodyFocusRequester,
                            onScrollBy = { delta ->
                                coroutineScope.launch {
                                    val target = (scrollState.value + delta).coerceIn(0, scrollState.maxValue)
                                    scrollState.animateScrollTo(target)
                                }
                            },
                            modifier = Modifier
                                .weight(0.56f)
                                .fillMaxHeight()
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        NewsReaderMediaColumn(
                            story = story,
                            currentIndex = currentIndex,
                            readerStrings = readerStrings,
                            isArabicFont = isArabicFont,
                            compact = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 230.dp)
                        )
                        NewsReaderArticleCard(
                            story = story,
                            paragraphs = paragraphs,
                            isFetchingExtended = isFetchingExtended,
                            readerStrings = readerStrings,
                            isArabicFont = isArabicFont,
                            scrollState = scrollState,
                            bodyFocusRequester = bodyFocusRequester,
                            onScrollBy = { delta ->
                                coroutineScope.launch {
                                    val target = (scrollState.value + delta).coerceIn(0, scrollState.maxValue)
                                    scrollState.animateScrollTo(target)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NewsReaderTopBar(
    story: NewsArticleItem,
    currentIndex: Int,
    totalCount: Int,
    readerStrings: NewsReaderStrings,
    isArabicFont: Boolean,
    isVoiceReaderEnabled: Boolean,
    onClose: () -> Unit,
    onToggleVoiceReader: () -> Unit,
    onPrevStory: () -> Unit,
    onNextStory: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left Group: Back + Section Tag + Story Counter
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NewsReaderActionPill(
                label = readerStrings.backLabel,
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                isArabicFont = isArabicFont,
                accentColor = Color(0xFFF97316),
                onClick = onClose,
                modifier = Modifier.testTag("news_reader_close_btn")
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF97316).copy(alpha = 0.18f))
                    .border(1.dp, Color(0xFFF97316).copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text(
                    text = story.categoryLabel,
                    color = Color(0xFFFDBA74),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = if (isArabicFont) CairoFontFamily else null
                )
            }

            Text(
                text = "${currentIndex + 1} / $totalCount",
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Right Group: Voice Toggle + Prev/Next Story
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            NewsReaderActionPill(
                label = if (isVoiceReaderEnabled) readerStrings.voiceOnShort else readerStrings.voiceOffShort,
                icon = if (isVoiceReaderEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                isArabicFont = isArabicFont,
                accentColor = if (isVoiceReaderEnabled) Color(0xFFF97316) else Color.White,
                isHighlighted = isVoiceReaderEnabled,
                onClick = onToggleVoiceReader,
                modifier = Modifier.testTag("news_reader_voice_btn")
            )

            if (totalCount > 1) {
                NewsReaderIconCircleButton(
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = readerStrings.prevStoryLabel,
                    onClick = onPrevStory,
                    modifier = Modifier.testTag("news_reader_prev_btn")
                )
                NewsReaderIconCircleButton(
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = readerStrings.nextStoryLabel,
                    onClick = onNextStory,
                    modifier = Modifier.testTag("news_reader_next_btn")
                )
            }
        }
    }
}

@Composable
private fun NewsReaderMediaColumn(
    story: NewsArticleItem,
    currentIndex: Int,
    readerStrings: NewsReaderStrings,
    isArabicFont: Boolean,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val photoShape = RoundedCornerShape(18.dp)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Clean High-Resolution Editorial Photo Frame (no zoom/enlarge button)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(photoShape)
                .border(
                    width = 1.2.dp,
                    color = Color.White.copy(alpha = 0.22f),
                    shape = photoShape
                )
                .testTag("news_reader_photo_card")
        ) {
            NewsEditorialPhoto(
                storyId = story.id,
                imageUrl = story.imageUrl,
                section = story.section,
                fallbackIndex = currentIndex,
                contentDescription = story.headline,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (!compact) {
            // Source + Time + Scroll Tip Metadata Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF12213D).copy(alpha = 0.78f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = Color(0xFFF97316),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${story.sourceName}  •  ${story.timeAgo}",
                        color = Color.White.copy(alpha = 0.90f),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = if (isArabicFont) CairoFontFamily else null
                    )
                }
                Text(
                    text = readerStrings.scrollHint,
                    color = Color.White.copy(alpha = 0.62f),
                    fontSize = 12.sp,
                    fontFamily = if (isArabicFont) CairoFontFamily else null
                )
            }
        }
    }
}

@Composable
private fun NewsReaderArticleCard(
    story: NewsArticleItem,
    paragraphs: List<String>,
    isFetchingExtended: Boolean,
    readerStrings: NewsReaderStrings,
    isArabicFont: Boolean,
    scrollState: androidx.compose.foundation.ScrollState,
    bodyFocusRequester: FocusRequester,
    onScrollBy: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var bodyFocused by remember { mutableStateOf(false) }
    val cardShape = RoundedCornerShape(18.dp)
    val textDirection = if (isArabicFont) TextDirection.Rtl else TextDirection.Content

    Box(
        modifier = modifier
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF13223E).copy(alpha = 0.92f),
                        Color(0xFF0D1930).copy(alpha = 0.96f)
                    )
                )
            )
            .border(
                width = if (bodyFocused) 2.dp else 1.dp,
                color = if (bodyFocused) Color(0xFFF97316).copy(alpha = 0.85f) else Color.White.copy(alpha = 0.16f),
                shape = cardShape
            )
            .focusRequester(bodyFocusRequester)
            .onFocusChanged { bodyFocused = it.isFocused }
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        Key.DirectionDown -> {
                            if (scrollState.value < scrollState.maxValue) {
                                onScrollBy(145)
                                true
                            } else false
                        }
                        Key.DirectionUp -> {
                            if (scrollState.value > 0) {
                                onScrollBy(-145)
                                true
                            } else false
                        }
                        else -> false
                    }
                } else false
            }
            .focusable()
            .testTag("news_reader_article_body")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Full, untruncated headline
                Text(
                    text = story.headline,
                    color = Color.White,
                    style = TextStyle(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = if (isArabicFont) CairoFontFamily else null,
                        lineHeight = 35.sp,
                        textDirection = textDirection
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Editorial orange accent divider
                Box(
                    modifier = Modifier
                        .width(56.dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF97316))
                )

                // Complete untruncated article paragraphs
                paragraphs.forEach { paragraph ->
                    Text(
                        text = paragraph,
                        color = Color(0xFFEAF0FA),
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Normal,
                            fontFamily = if (isArabicFont) CairoFontFamily else null,
                            lineHeight = 31.sp,
                            textDirection = textDirection
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (isFetchingExtended) {
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFFF97316)
                        )
                        Text(
                            text = readerStrings.loadingMoreDetails,
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 13.sp,
                            fontFamily = if (isArabicFont) CairoFontFamily else null
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Sleek vertical scroll progress track when content overflows
            if (scrollState.maxValue > 0) {
                val progress = (scrollState.value.toFloat() / scrollState.maxValue.toFloat()).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(fraction = (0.22f + progress * 0.78f).coerceIn(0.22f, 1f))
                            .clip(CircleShape)
                            .background(Color(0xFFF97316).copy(alpha = 0.85f))
                    )
                }
            }
        }
    }
}

@Composable
private fun NewsReaderActionPill(
    label: String,
    icon: ImageVector,
    isArabicFont: Boolean,
    accentColor: Color,
    isHighlighted: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)

    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .widthIn(min = 48.dp)
            .clip(shape)
            .background(
                when {
                    focused -> accentColor.copy(alpha = 0.28f)
                    isHighlighted -> accentColor.copy(alpha = 0.16f)
                    else -> Color(0xFF162744).copy(alpha = 0.85f)
                }
            )
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = when {
                    focused -> Color(0xFFF97316)
                    isHighlighted -> accentColor.copy(alpha = 0.55f)
                    else -> Color.White.copy(alpha = 0.22f)
                },
                shape = shape
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (focused || isHighlighted) Color.White else Color.White.copy(alpha = 0.88f),
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = if (isArabicFont) CairoFontFamily else null,
            maxLines = 1
        )
    }
}

@Composable
private fun NewsReaderIconCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(
                if (focused) Color(0xFFF97316).copy(alpha = 0.30f)
                else Color(0xFF162744).copy(alpha = 0.85f)
            )
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) Color(0xFFF97316) else Color.White.copy(alpha = 0.22f),
                shape = CircleShape
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(22.dp)
        )
    }
}
