package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.VoiceGender
import com.example.data.model.LanguageInfo
import com.example.ui.theme.BrandGradients
import com.example.ui.theme.ElectricCyan
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun LanguageSelectorPill(
    sourceLang: LanguageInfo,
    targetLang: LanguageInfo,
    swapRotation: Float,
    onSourceClick: () -> Unit,
    onTargetClick: () -> Unit,
    onSwapClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(28.dp), ambientColor = ElectricCyan.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LanguageChipButton(
                language = sourceLang,
                onClick = onSourceClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("source_lang_button")
            )

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable(onClick = onSwapClick)
                    .testTag("swap_languages_button")
                    .semantics { contentDescription = "Swap languages" },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(22.dp)
                        .rotate(swapRotation)
                )
            }

            LanguageChipButton(
                language = targetLang,
                onClick = onTargetClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("target_lang_button")
            )
        }
    }
}

@Composable
private fun LanguageChipButton(
    language: LanguageInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = language.flag,
            fontSize = 20.sp
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = language.name.substringBefore(" ("),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun VoiceGenderSegmentedToggle(
    selectedGender: VoiceGender,
    onSelect: (VoiceGender) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            VoiceGender.entries.forEach { gender ->
                val isSelected = selectedGender == gender
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                    label = "gender_bg"
                )
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    label = "gender_text"
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .clickable { onSelect(gender) }
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                        .testTag("voice_gender_${gender.name.lowercase()}"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (gender == VoiceGender.FEMALE) Icons.Rounded.Female else Icons.Rounded.Male,
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = gender.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = textColor,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun PulsingMicOrb(
    isListening: Boolean,
    amplitude: Float,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    orbSize: Dp = 76.dp,
    accentBrush: Brush = if (isListening) BrandGradients.micOrbListening else BrandGradients.micOrbIdle
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val smoothAmp by animateFloatAsState(
        targetValue = if (isListening) amplitude.coerceIn(0.15f, 1f) else 0f,
        animationSpec = spring(),
        label = "rms_smooth"
    )

    Box(
        modifier = modifier.semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        if (isListening) {
            Box(
                modifier = Modifier
                    .size(orbSize + 24.dp)
                    .scale(pulse + (smoothAmp * 0.2f))
                    .clip(CircleShape)
                    .background(ElectricCyan.copy(alpha = 0.20f))
            )
            Box(
                modifier = Modifier
                    .size(orbSize + 12.dp)
                    .scale(1f + (smoothAmp * 0.16f))
                    .clip(CircleShape)
                    .background(ElectricCyan.copy(alpha = 0.32f))
            )
        }

        Box(
            modifier = Modifier
                .size(orbSize)
                .shadow(
                    elevation = if (isListening) 16.dp else 10.dp,
                    shape = CircleShape,
                    ambientColor = ElectricCyan,
                    spotColor = Color(0xFF0A66FF)
                )
                .clip(CircleShape)
                .background(accentBrush)
                .border(
                    width = 2.dp,
                    color = Color.White.copy(alpha = if (isListening) 0.85f else 0.35f),
                    shape = CircleShape
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(orbSize * 0.44f)
            )
        }
    }
}

@Composable
fun AudioWaveformVisualizer(
    amplitude: Float,
    isActive: Boolean,
    barColor: Color = Color.White,
    barCount: Int = 20,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
    ) {
        val totalW = size.width
        val totalH = size.height
        val step = totalW / barCount
        val barWidth = (step * 0.52f).coerceAtLeast(3f)
        val centerIdx = barCount / 2f

        for (i in 0 until barCount) {
            val distFromCenter = abs(i - centerIdx) / centerIdx
            val envelope = (1f - distFromCenter * 0.65f).coerceIn(0.2f, 1f)
            val dynamic = if (isActive) {
                val wave = (sin(phase + i * 0.65f) * 0.5f + 0.5f).toFloat()
                (0.22f + wave * 0.55f * (0.45f + amplitude * 0.9f)) * envelope
            } else {
                0.16f * envelope
            }
            val barH = (totalH * dynamic).coerceIn(5f, totalH)
            val x = i * step + (step - barWidth) / 2f
            val y = (totalH - barH) / 2f
            drawRoundRect(
                color = barColor.copy(alpha = if (isActive) 0.92f else 0.45f),
                topLeft = Offset(x, y),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
fun SpeakIconAction(
    isSpeaking: Boolean,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Icon(
            imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}
