package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ai.AiThoughtParser
import com.example.data.ai.WebSearchImageData
import com.example.data.ai.WebSearchImageParser
import com.example.data.curriculum.LocalizedUiStrings
import com.example.data.curriculum.VisualBlueprintParser
import com.example.data.local.ChatMessageEntity
import com.example.ui.theme.AppTheme
import com.example.ui.theme.luminousGlow
import com.example.ui.theme.rememberGlowPulse
import java.io.File

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun UserMessageBubble(
    message: ChatMessageEntity,
    strings: LocalizedUiStrings,
    onImageClick: (String) -> Unit,
    onCopyClick: (String) -> Unit,
    onEditClick: (ChatMessageEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var showContextMenu by remember { mutableStateOf(false) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Box {
            val bubbleShape = RoundedCornerShape(
                topStart = 22.dp,
                topEnd = 6.dp,
                bottomStart = 22.dp,
                bottomEnd = 22.dp
            )
            Surface(
                color = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = bubbleShape,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .widthIn(max = 340.dp)
                    .luminousGlow(
                        glowColor = AppTheme.colors.glowPrimary,
                        elevation = 10.dp,
                        shape = bubbleShape,
                        alpha = 0.34f
                    )
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                AppTheme.colors.glowPrimary.copy(alpha = 0.92f)
                            )
                        ),
                        shape = bubbleShape
                    )
                    .clip(bubbleShape)
                    .combinedClickable(
                        onClick = {},
                        onLongClick = { showContextMenu = true }
                    )
                    .testTag("user_message_bubble_${message.id}")
            ) {
                Column(
                    modifier = Modifier.padding(13.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val path = message.attachmentPath
                    val mime = message.attachmentMimeType
                    if (!path.isNullOrBlank() && File(path).exists()) {
                        if (mime?.startsWith("image/") == true) {
                            AsyncImage(
                                model = File(path),
                                contentDescription = message.attachmentName ?: "Uploaded problem photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 120.dp, max = 220.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onImageClick(path) }
                            )
                        } else {
                            Surface(
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Description,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = message.attachmentName ?: "Document",
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }

                    if (message.text.isNotBlank()) {
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            DropdownMenu(
                expanded = showContextMenu,
                onDismissRequest = { showContextMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text(strings.copySolution) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = null
                        )
                    },
                    onClick = {
                        showContextMenu = false
                        onCopyClick(message.text)
                    },
                    modifier = Modifier.testTag("user_message_copy_${message.id}")
                )
                DropdownMenuItem(
                    text = { Text(strings.editMessageLabel) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null
                        )
                    },
                    onClick = {
                        showContextMenu = false
                        onEditClick(message)
                    },
                    modifier = Modifier.testTag("user_message_edit_${message.id}")
                )
            }
        }
    }
}

@Composable
fun AssistantMessageBubble(
    text: String,
    curriculumBadge: String?,
    isError: Boolean,
    isStreaming: Boolean,
    strings: LocalizedUiStrings,
    isThisMessageSpeaking: Boolean = false,
    onToggleSpeakClick: () -> Unit = {},
    onImageClick: (String) -> Unit = {},
    onCopyClick: (String) -> Unit,
    onFollowUpClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val thoughtParsed = remember(text) { AiThoughtParser.parse(text) }
    val webParsed = remember(thoughtParsed.answerText) {
        WebSearchImageParser.parse(thoughtParsed.answerText)
    }
    val parsed = remember(webParsed.textWithoutCard) {
        VisualBlueprintParser.parse(webParsed.textWithoutCard)
    }
    val isThoughtStreaming = isStreaming && thoughtParsed.thoughtText.isNotBlank() && thoughtParsed.answerText.isBlank()

    val bubbleShape = RoundedCornerShape(
        topStart = 6.dp,
        topEnd = 22.dp,
        bottomStart = 22.dp,
        bottomEnd = 22.dp
    )
    val containerColor = if (isError) {
        MaterialTheme.colorScheme.errorContainer
    } else if (!AppTheme.colors.isDark) {
        Color.White
    } else {
        MaterialTheme.colorScheme.surface
    }
    val borderColor = if (isError) {
        MaterialTheme.colorScheme.error.copy(alpha = 0.55f)
    } else {
        AppTheme.colors.glowPrimary.copy(alpha = if (isStreaming) 0.48f else 0.24f)
    }
    val pulse = if (isStreaming) rememberGlowPulse(durationMillis = 1600, minValue = 0.24f, maxValue = 0.52f) else 0.18f

    Surface(
        color = containerColor,
        shape = bubbleShape,
        border = BorderStroke(if (isStreaming) 1.25.dp else 1.dp, borderColor),
        tonalElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (!isError) {
                    Modifier.luminousGlow(
                        glowColor = AppTheme.colors.glowPrimary,
                        elevation = if (isStreaming) 12.dp else 7.dp,
                        shape = bubbleShape,
                        alpha = pulse
                    )
                } else {
                    Modifier
                }
            )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(
                                if (isError) {
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
                                            MaterialTheme.colorScheme.error.copy(alpha = 0.24f)
                                        )
                                    )
                                } else {
                                    Brush.linearGradient(
                                        listOf(
                                            AppTheme.colors.glowPrimary.copy(alpha = 0.16f),
                                            AppTheme.colors.glowAccent.copy(alpha = 0.28f)
                                        )
                                    )
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isError) Icons.Rounded.ErrorOutline else Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = if (isError) MaterialTheme.colorScheme.error else AppTheme.colors.glowPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    if (!curriculumBadge.isNullOrBlank() && !isError) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.School,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = curriculumBadge,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (!isStreaming && !isError && thoughtParsed.answerText.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(
                            onClick = onToggleSpeakClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("assistant_jarvis_speak_button")
                        ) {
                            Icon(
                                imageVector = if (isThisMessageSpeaking) {
                                    Icons.Rounded.StopCircle
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                },
                                contentDescription = if (isThisMessageSpeaking) {
                                    strings.jarvisStopButton
                                } else {
                                    strings.jarvisListenButton
                                },
                                tint = if (isThisMessageSpeaking) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                onCopyClick(parsed.textWithoutBlueprint.ifBlank { thoughtParsed.answerText })
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = strings.copySolution,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (isError) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            } else if (text.isBlank() && isStreaming) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(AppTheme.colors.glowAccent.copy(alpha = pulse.coerceIn(0.4f, 1f)))
                    )
                    Text(
                        text = strings.solvingNow,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                if (thoughtParsed.thoughtText.isNotBlank()) {
                    AiThoughtAccordionCard(
                        thoughtText = thoughtParsed.thoughtText,
                        isStreamingThought = isThoughtStreaming
                    )
                }
                webParsed.imageCard?.let { card ->
                    WebSearchReferenceCard(
                        imageCard = card,
                        strings = strings,
                        onImageClick = onImageClick
                    )
                }
                parsed.blueprint?.let { blueprint ->
                    VisualBlueprintCard(
                        blueprint = blueprint,
                        strings = strings
                    )
                }
                if (parsed.textWithoutBlueprint.isNotBlank()) {
                    FormattedSolutionText(rawText = parsed.textWithoutBlueprint)
                }
            }

            if (!isStreaming && !isError && thoughtParsed.answerText.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AssistChip(
                        onClick = { onFollowUpClick(strings.explainSimpler) },
                        label = {
                            Text(
                                text = strings.explainSimpler,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        border = BorderStroke(1.dp, AppTheme.colors.glowPrimary.copy(alpha = 0.25f)),
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        )
                    )
                    AssistChip(
                        onClick = { onFollowUpClick(strings.similarPractice) },
                        label = {
                            Text(
                                text = strings.similarPractice,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        border = BorderStroke(1.dp, AppTheme.colors.glowPrimary.copy(alpha = 0.25f)),
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun AiThoughtAccordionCard(
    thoughtText: String,
    isStreamingThought: Boolean
) {
    var expanded by remember(isStreamingThought) { mutableStateOf(isStreamingThought) }
    LaunchedEffect(isStreamingThought) {
        if (isStreamingThought) {
            expanded = true
        }
    }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "ai_thought_chevron_rotation"
    )
    val glowPulse = rememberGlowPulse(durationMillis = 1500, minValue = 0.35f, maxValue = 0.95f)
    val cardShape = RoundedCornerShape(14.dp)

    Surface(
        shape = cardShape,
        color = if (!AppTheme.colors.isDark) {
            Color(0xFFF3F8FF)
        } else {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = AppTheme.colors.glowPrimary.copy(
                alpha = if (isStreamingThought) glowPulse * 0.65f else 0.28f
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isStreamingThought) {
                    Modifier.luminousGlow(
                        glowColor = AppTheme.colors.glowAccent,
                        elevation = 8.dp,
                        shape = cardShape,
                        alpha = glowPulse * 0.38f
                    )
                } else {
                    Modifier
                }
            )
            .testTag("ai_thought_accordion_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    AppTheme.colors.glowPrimary.copy(alpha = 0.20f),
                                    AppTheme.colors.glowAccent.copy(alpha = 0.32f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Psychology,
                        contentDescription = "AI Thought",
                        tint = AppTheme.colors.glowPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isStreamingThought) "ការគិតរបស់ AI • កំពុងគិត..." else "ការគិតរបស់ AI (AI Thought)",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = AppTheme.colors.glowPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isStreamingThought) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(AppTheme.colors.glowAccent.copy(alpha = glowPulse))
                            )
                        }
                    }
                    if (!expanded) {
                        Text(
                            text = thoughtText.replace('\n', ' ').trim(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse thought" else "Expand thought",
                    tint = AppTheme.colors.glowPrimary,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(chevronRotation)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(220)) + expandVertically(tween(240)),
                exit = fadeOut(tween(180)) + shrinkVertically(tween(200))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (!AppTheme.colors.isDark) Color.White.copy(alpha = 0.85f)
                            else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                        )
                        .padding(10.dp)
                ) {
                    Text(
                        text = thoughtText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun WebSearchReferenceCard(
    imageCard: WebSearchImageData,
    strings: LocalizedUiStrings,
    onImageClick: (String) -> Unit
) {
    val localFile = remember(imageCard.localPath) {
        imageCard.localPath.takeIf { it.isNotBlank() }?.let { File(it) }
    }
    val hasLocalFile = localFile != null && localFile.exists()
    val previewTarget = if (hasLocalFile) imageCard.localPath else imageCard.imageUrl
    val modelAny: Any = if (hasLocalFile && localFile != null) localFile else imageCard.imageUrl

    val difficultyColor = when (imageCard.difficultyId) {
        "easy" -> MaterialTheme.colorScheme.tertiaryContainer
        "hard" -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val difficultyOnColor = when (imageCard.difficultyId) {
        "easy" -> MaterialTheme.colorScheme.onTertiaryContainer
        "hard" -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("websearch_reference_card")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.webSearchReferenceTitle,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = difficultyColor
                ) {
                    Text(
                        text = imageCard.difficultyLabel.ifBlank { strings.webSearchAutoBadge },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = difficultyOnColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            AsyncImage(
                model = modelAny,
                contentDescription = "${strings.webSearchReferenceTitle}: ${imageCard.query}",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp, max = 300.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable(enabled = previewTarget.isNotBlank()) {
                        onImageClick(previewTarget)
                    }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Brush,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = strings.webSearchDrawHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "${strings.webSearchSourceLabel}: ${imageCard.sourceLabel}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
            }
        }
    }
}

