package com.sunokya.reader.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsAccessibility
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sunokya.reader.R
import com.sunokya.reader.ReaderPreferences
import com.sunokya.reader.ReadingLanguage
import com.sunokya.reader.ReadingSpeedPreset
import com.sunokya.reader.VoiceSettings
import com.sunokya.reader.ui.theme.LocalSunoStatusColors
import kotlin.math.abs

@Composable
fun MainScreen(
    uiState: MainUiState,
    onRequestTurnOn: () -> Unit,
    onOpenSettingsDirect: () -> Unit,
    onDeclineDisclosure: () -> Unit,
    onAcceptDisclosure: () -> Unit,
    onGoToChat: () -> Unit,
    onSelectLanguage: (ReadingLanguage) -> Unit,
    onSelectSpeedRate: (Float) -> Unit,
    onTestVoice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val statusColors = LocalSunoStatusColors.current
    val glowColor = if (uiState.isServiceRunning) {
        statusColors.activeContainer.copy(alpha = 0.6f)
    } else {
        colorScheme.primaryContainer.copy(alpha = 0.55f)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(color = colorScheme.background)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glowColor, colorScheme.background.copy(alpha = 0f)),
                            center = Offset(size.width * 0.5f, 0f),
                            radius = size.width * 0.95f
                        ),
                        center = Offset(size.width * 0.5f, 0f),
                        radius = size.width * 0.95f
                    )
                },
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colorScheme.background.copy(alpha = 0.94f)),
                    contentAlignment = Alignment.Center
                ) {
                    BottomActionBar(
                        isServiceRunning = uiState.isServiceRunning,
                        onTurnOn = onRequestTurnOn,
                        onOpenSettingsDirect = onOpenSettingsDirect,
                        onGoToChat = onGoToChat,
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    BrandHeader(isServiceRunning = uiState.isServiceRunning)

                    AnimatedContent(
                        targetState = uiState.isServiceRunning,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(260)) togetherWith
                                fadeOut(animationSpec = tween(180))
                        },
                        label = "service_state_content"
                    ) { isRunning ->
                        if (isRunning) {
                            ActiveServiceContent()
                        } else {
                            InactiveSetupContent()
                        }
                    }

                    VoiceSettingsCard(
                        voiceSettings = uiState.voiceSettings,
                        onSelectLanguage = onSelectLanguage,
                        onSelectSpeedRate = onSelectSpeedRate,
                        onTestVoice = onTestVoice
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }

        if (!uiState.isSplashVisible && uiState.showDisclosureDialog) {
            AccessibilityDisclosureDialog(
                onDecline = onDeclineDisclosure,
                onAccept = onAcceptDisclosure
            )
        }

        AnimatedVisibility(
            visible = uiState.isSplashVisible,
            enter = fadeIn(),
            exit = fadeOut(animationSpec = tween(280))
        ) {
            SplashOverlay()
        }
    }
}

@Composable
private fun BrandHeader(isServiceRunning: Boolean) {
    val statusColors = LocalSunoStatusColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_suno_reader_art_1798824046181),
                contentDescription = stringResource(R.string.cd_app_logo),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Surface(
            shape = CircleShape,
            color = if (isServiceRunning) {
                statusColors.activeContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            },
            border = BorderStroke(
                width = 1.dp,
                color = if (isServiceRunning) {
                    statusColors.activeAccent.copy(alpha = 0.25f)
                } else {
                    MaterialTheme.colorScheme.outline
                }
            ),
            modifier = Modifier.testTag("service_status_pill")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (isServiceRunning) {
                                statusColors.activeAccent
                            } else {
                                statusColors.tipAccent
                            }
                        )
                )
                Text(
                    text = stringResource(
                        if (isServiceRunning) R.string.status_active_pill else R.string.status_inactive_pill
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isServiceRunning) {
                        statusColors.activeOnContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ActiveServiceContent() {
    val statusColors = LocalSunoStatusColors.current
    val pulseTransition = rememberInfiniteTransition(label = "lens_pulse")
    val ringScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_scale"
    )

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = statusColors.activeContainer),
            border = BorderStroke(1.dp, statusColors.activeAccent.copy(alpha = 0.2f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("active_status_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(80.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .scale(ringScale)
                            .clip(CircleShape)
                            .background(statusColors.activeAccent.copy(alpha = 0.16f))
                    )
                    Surface(
                        shape = CircleShape,
                        color = statusColors.activeAccent,
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = stringResource(R.string.cd_status_active),
                                tint = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = stringResource(R.string.status_active_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = statusColors.activeOnContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.status_active_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = statusColors.activeOnContainer.copy(alpha = 0.85f)
                )
            }
        }

        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                UsageRow(
                    icon = Icons.Rounded.Search,
                    iconContentDescription = stringResource(R.string.cd_read_gesture),
                    iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.primary,
                    title = stringResource(R.string.usage_read_title),
                    description = stringResource(R.string.usage_read_desc)
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 14.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                )
                UsageRow(
                    icon = Icons.Rounded.Close,
                    iconContentDescription = stringResource(R.string.cd_hide_gesture),
                    iconContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                    title = stringResource(R.string.usage_hide_title),
                    description = stringResource(R.string.usage_hide_desc)
                )
            }
        }
    }
}

@Composable
private fun UsageRow(
    icon: ImageVector,
    iconContentDescription: String,
    iconContainerColor: Color,
    iconTint: Color,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = iconContainerColor,
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = iconContentDescription,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun InactiveSetupContent() {
    val statusColors = LocalSunoStatusColors.current

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("inactive_hero_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.SettingsAccessibility,
                            contentDescription = stringResource(R.string.cd_status_inactive),
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.status_inactive_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.status_inactive_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }
        }

        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                SetupStepRow(
                    number = "1",
                    title = stringResource(R.string.step_one_title),
                    description = stringResource(R.string.step_one_desc)
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 14.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                )
                SetupStepRow(
                    number = "2",
                    title = stringResource(R.string.step_two_title),
                    description = stringResource(R.string.step_two_desc)
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 14.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                )
                SetupStepRow(
                    number = "3",
                    title = stringResource(R.string.step_three_title),
                    description = stringResource(R.string.step_three_desc)
                )
            }
        }

        Surface(
            shape = MaterialTheme.shapes.medium,
            color = statusColors.tipContainer,
            border = BorderStroke(1.dp, statusColors.tipAccent.copy(alpha = 0.25f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("restricted_settings_tip_card")
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = stringResource(R.string.cd_restricted_info),
                    tint = statusColors.tipAccent,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(20.dp)
                )
                Column {
                    Text(
                        text = stringResource(R.string.restricted_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = statusColors.tipOnContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.restricted_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = statusColors.tipOnContainer.copy(alpha = 0.88f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SetupStepRow(
    number: String,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = number,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun VoiceSettingsCard(
    voiceSettings: VoiceSettings,
    onSelectLanguage: (ReadingLanguage) -> Unit,
    onSelectSpeedRate: (Float) -> Unit,
    onTestVoice: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("voice_settings_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.voice_section_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                TextButton(
                    onClick = onTestVoice,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("test_voice_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_test_voice),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.voice_language_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = voiceSettings.language == ReadingLanguage.HINDI,
                        onClick = { onSelectLanguage(ReadingLanguage.HINDI) },
                        label = { Text(stringResource(R.string.voice_lang_hindi)) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("lang_chip_hindi")
                    )
                    FilterChip(
                        selected = voiceSettings.language == ReadingLanguage.ENGLISH_INDIA,
                        onClick = { onSelectLanguage(ReadingLanguage.ENGLISH_INDIA) },
                        label = { Text(stringResource(R.string.voice_lang_en_in)) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("lang_chip_en_in")
                    )
                    FilterChip(
                        selected = voiceSettings.language == ReadingLanguage.ENGLISH_US,
                        onClick = { onSelectLanguage(ReadingLanguage.ENGLISH_US) },
                        label = { Text(stringResource(R.string.voice_lang_en_us)) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("lang_chip_en_us")
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.voice_speed_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = stringResource(R.string.voice_speed_value, voiceSettings.speedRate),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                .testTag("voice_speed_badge")
                        )
                    }
                }

                Slider(
                    value = voiceSettings.speedRate,
                    onValueChange = { raw -> onSelectSpeedRate(ReaderPreferences.normalizeSpeed(raw)) },
                    valueRange = ReaderPreferences.MIN_SPEED..ReaderPreferences.MAX_SPEED,
                    steps = 29,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("voice_speed_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.voice_speed_min),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.voice_speed_max),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = abs(voiceSettings.speedRate - ReadingSpeedPreset.SLOW.rate) < 0.03f,
                        onClick = { onSelectSpeedRate(ReadingSpeedPreset.SLOW.rate) },
                        label = { Text(stringResource(R.string.voice_speed_slow)) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("speed_chip_slow")
                    )
                    FilterChip(
                        selected = abs(voiceSettings.speedRate - ReadingSpeedPreset.NORMAL.rate) < 0.03f,
                        onClick = { onSelectSpeedRate(ReadingSpeedPreset.NORMAL.rate) },
                        label = { Text(stringResource(R.string.voice_speed_normal)) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("speed_chip_normal")
                    )
                    FilterChip(
                        selected = abs(voiceSettings.speedRate - ReadingSpeedPreset.FAST.rate) < 0.03f,
                        onClick = { onSelectSpeedRate(ReadingSpeedPreset.FAST.rate) },
                        label = { Text(stringResource(R.string.voice_speed_fast)) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("speed_chip_fast")
                    )
                }
            }

            Text(
                text = stringResource(R.string.voice_hint_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BottomActionBar(
    isServiceRunning: Boolean,
    onTurnOn: () -> Unit,
    onOpenSettingsDirect: () -> Unit,
    onGoToChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (isServiceRunning) {
            Button(
                onClick = onGoToChat,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("go_to_chat_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChatBubbleOutline,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.action_go_to_chat),
                    style = MaterialTheme.typography.labelLarge
                )
            }
            OutlinedButton(
                onClick = onOpenSettingsDirect,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("active_open_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_open_settings),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        } else {
            Button(
                onClick = onTurnOn,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("open_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.SettingsAccessibility,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.action_turn_on),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
