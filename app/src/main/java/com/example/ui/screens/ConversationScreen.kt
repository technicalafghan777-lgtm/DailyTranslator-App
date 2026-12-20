package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.audio.SpeechState
import com.example.data.local.ThemeMode
import com.example.data.local.UserSettings
import com.example.data.model.LanguageCatalog
import com.example.data.model.LanguageInfo
import com.example.ui.components.AudioWaveformVisualizer
import com.example.ui.components.LanguageSelectorPill
import com.example.ui.components.PulsingMicOrb
import com.example.ui.theme.BrandGradients
import com.example.ui.theme.SuccessMint
import com.example.ui.viewmodel.ConversationBubble
import com.example.ui.viewmodel.SpeakerSide

@Composable
fun ConversationScreen(
    settings: UserSettings,
    messages: List<ConversationBubble>,
    speechState: SpeechState,
    rmsAmplitude: Float,
    speakingItemId: String?,
    onBack: () -> Unit,
    onSourceLangClick: () -> Unit,
    onTargetLangClick: () -> Unit,
    onSwapLanguages: () -> Unit,
    onMicClick: (SpeakerSide) -> Unit,
    onSendTypedTurn: (SpeakerSide, String) -> Unit,
    onSpeakClick: (String, LanguageInfo, String) -> Unit,
    onClearConversation: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val clipboard = LocalClipboardManager.current
    val darkTheme = when (settings.themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val langA = remember(settings.sourceLangCode) { LanguageCatalog.findByCode(settings.sourceLangCode) }
    val langB = remember(settings.targetLangCode) { LanguageCatalog.findByCode(settings.targetLangCode) }
    var targetSwapDegrees by remember { mutableFloatStateOf(0f) }
    val swapRotation by animateFloatAsState(
        targetValue = targetSwapDegrees,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 260f),
        label = "conv_swap_rot"
    )
    val listState = rememberLazyListState()
    var showTypeBarFor by remember { mutableStateOf<SpeakerSide?>(null) }
    var draftText by remember { mutableStateOf("") }

    val listeningSide = when (speechState) {
        is SpeechState.Listening -> when (speechState.targetTag) {
            "conv_a" -> SpeakerSide.A
            "conv_b" -> SpeakerSide.B
            else -> null
        }
        is SpeechState.Partial -> when (speechState.targetTag) {
            "conv_a" -> SpeakerSide.A
            "conv_b" -> SpeakerSide.B
            else -> null
        }
        else -> null
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Gradient Top Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(if (darkTheme) BrandGradients.heroHeaderDark else BrandGradients.heroHeader)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .align(Alignment.Center)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Live Conversation",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tap either mic to speak face-to-face",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }

                    Row {
                        IconButton(
                            onClick = {
                                showTypeBarFor = if (showTypeBarFor == null) SpeakerSide.A else null
                            },
                            modifier = Modifier.testTag("conv_toggle_keyboard")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Keyboard,
                                contentDescription = "Type message",
                                tint = Color.White
                            )
                        }
                        if (messages.isNotEmpty()) {
                            IconButton(
                                onClick = onClearConversation,
                                modifier = Modifier.testTag("conv_clear_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteSweep,
                                    contentDescription = "Clear conversation",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LanguageSelectorPill(
                    sourceLang = langA,
                    targetLang = langB,
                    swapRotation = swapRotation,
                    onSourceClick = onSourceLangClick,
                    onTargetClick = onTargetLangClick,
                    onSwapClick = {
                        targetSwapDegrees += 180f
                        onSwapLanguages()
                    }
                )
            }
        }

        // Scrollable Transcript
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 640.dp)
        ) {
            if (messages.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_empty_history),
                        contentDescription = "Start a live voice conversation",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(160.dp)
                            .clip(RoundedCornerShape(28.dp))
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "Ready to Talk",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap ${langA.name} or ${langB.name} below to translate voice turns live with automatic ${settings.voiceGender.label.lowercase()} speech.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(messages, key = { it.id }) { bubble ->
                        ConversationBubbleCard(
                            bubble = bubble,
                            isSpeaking = speakingItemId == bubble.id,
                            onSpeak = {
                                if (bubble.translatedText.isNotBlank()) {
                                    onSpeakClick(bubble.translatedText, bubble.targetLang, bubble.id)
                                }
                            },
                            onCopy = {
                                if (bubble.translatedText.isNotBlank()) {
                                    clipboard.setText(AnnotatedString(bubble.translatedText))
                                    onNotify("Translation copied")
                                }
                            }
                        )
                    }
                }
            }
        }

        // Live Listening Indicator Banner
        AnimatedVisibility(visible = listeningSide != null) {
            if (listeningSide != null) {
                val activeLang = if (listeningSide == SpeakerSide.A) langA else langB
                val partialText = (speechState as? SpeechState.Partial)?.text.orEmpty()
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .background(BrandGradients.speakerABubble)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (partialText.isNotBlank()) partialText else "Listening to ${activeLang.flag} ${activeLang.name}...",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        AudioWaveformVisualizer(
                            amplitude = rmsAmplitude,
                            isActive = true,
                            barColor = Color.White
                        )
                    }
                }
            }
        }

        // Optional Quick Text Input Bar
        AnimatedVisibility(visible = showTypeBarFor != null) {
            val side = showTypeBarFor ?: SpeakerSide.A
            val activeLang = if (side == SpeakerSide.A) langA else langB
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .clickable {
                                showTypeBarFor = if (side == SpeakerSide.A) SpeakerSide.B else SpeakerSide.A
                            }
                            .padding(2.dp)
                    ) {
                        Text(
                            text = activeLang.flag,
                            fontSize = 20.sp,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        placeholder = { Text("Type in ${activeLang.name}...") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("conv_type_input")
                    )
                    IconButton(
                        onClick = {
                            if (draftText.isNotBlank()) {
                                onSendTypedTurn(side, draftText)
                                draftText = ""
                            }
                        },
                        modifier = Modifier.testTag("conv_send_typed_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send turn",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Dual Face-to-Face Microphone Dock
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    PulsingMicOrb(
                        isListening = listeningSide == SpeakerSide.A,
                        amplitude = rmsAmplitude,
                        label = "Speak ${langA.name}",
                        onClick = { onMicClick(SpeakerSide.A) },
                        orbSize = 62.dp,
                        accentBrush = BrandGradients.speakerABubble,
                        modifier = Modifier.testTag("conv_mic_a")
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${langA.flag} ${langA.name.substringBefore(" (")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    PulsingMicOrb(
                        isListening = listeningSide == SpeakerSide.B,
                        amplitude = rmsAmplitude,
                        label = "Speak ${langB.name}",
                        onClick = { onMicClick(SpeakerSide.B) },
                        orbSize = 62.dp,
                        accentBrush = androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(Color(0xFF0097B2), Color(0xFF00C2FF))
                        ),
                        modifier = Modifier.testTag("conv_mic_b")
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${langB.flag} ${langB.name.substringBefore(" (")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ConversationBubbleCard(
    bubble: ConversationBubble,
    isSpeaking: Boolean,
    onSpeak: () -> Unit,
    onCopy: () -> Unit
) {
    val isSpeakerA = bubble.speaker == SpeakerSide.A
    val alignment = if (isSpeakerA) Alignment.End else Alignment.Start
    val bubbleShape = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 20.dp,
        bottomStart = if (isSpeakerA) 20.dp else 4.dp,
        bottomEnd = if (isSpeakerA) 4.dp else 20.dp
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Text(
            text = "${bubble.sourceLang.flag} ${bubble.sourceLang.name} → ${bubble.targetLang.flag} ${bubble.targetLang.name}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )

        Box(
            modifier = Modifier
                .widthIn(max = 310.dp)
                .clip(bubbleShape)
                .then(
                    if (isSpeakerA) {
                        Modifier.background(BrandGradients.speakerABubble)
                    } else {
                        Modifier.background(MaterialTheme.colorScheme.surface)
                    }
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            val primaryColor = if (isSpeakerA) Color.White else MaterialTheme.colorScheme.onSurface
            val mutedColor = if (isSpeakerA) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
            val srcDir = if (bubble.sourceLang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            val dstDir = if (bubble.targetLang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

            Column {
                CompositionLocalProvider(LocalLayoutDirection provides srcDir) {
                    Text(
                        text = bubble.sourceText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = mutedColor
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                when {
                    bubble.isTranslating -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = primaryColor
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Translating...",
                                style = MaterialTheme.typography.bodySmall,
                                color = mutedColor
                            )
                        }
                    }
                    bubble.errorMessage != null -> {
                        Text(
                            text = bubble.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSpeakerA) Color(0xFFFFD6D6) else MaterialTheme.colorScheme.error
                        )
                    }
                    else -> {
                        CompositionLocalProvider(LocalLayoutDirection provides dstDir) {
                            Text(
                                text = bubble.translatedText,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = primaryColor
                            )
                        }
                        if (bubble.pronunciation.isNotBlank()) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = bubble.pronunciation,
                                style = MaterialTheme.typography.bodySmall,
                                color = mutedColor
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            if (bubble.isOffline) {
                                Icon(
                                    imageVector = Icons.Rounded.OfflineBolt,
                                    contentDescription = "Offline translation",
                                    tint = if (isSpeakerA) Color(0xFFB5FFEB) else SuccessMint,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            IconButton(onClick = onSpeak) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Play audio",
                                    tint = primaryColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(onClick = onCopy) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "Copy text",
                                    tint = mutedColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
