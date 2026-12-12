package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CelestialObject
import com.example.model.CelestialStat
import com.example.ui.AiTextUiState
import com.example.ui.theme.CrimsonSupernova
import com.example.ui.theme.CyanDeep
import com.example.ui.theme.DeepViolet
import com.example.ui.theme.DimOutline
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NebulaPanel
import com.example.ui.theme.ObservatoryCard
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.SubtleGlassBorder
import com.example.ui.theme.WormholeViolet

@Composable
fun ObjectDetailDrawer(
    celestialObject: CelestialObject?,
    aiQuestion: String,
    aiAnswerState: AiTextUiState,
    onQuestionChange: (String) -> Unit,
    onAskAi: (String?) -> Unit,
    onWormholeJump: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    if (celestialObject != null) {
        BackHandler(onBack = onDismiss)
    }

    AnimatedVisibility(
        visible = celestialObject != null,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        ),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = spring(stiffness = Spring.StiffnessMedium)
        ),
        modifier = modifier
    ) {
        if (celestialObject != null) {
            Surface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = NebulaPanel.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, SubtleGlassBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .imePadding()
                    .navigationBarsPadding()
                    .testTag("object_detail_drawer")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 560.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    // Drag handle visual indicator
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(40.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f))
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Header Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = celestialObject.type.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = celestialObject.name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = StarlightWhite,
                                modifier = Modifier.testTag("drawer_object_name")
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("close_drawer_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_close_drawer),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = celestialObject.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Wormhole Warp Jump Action
                    if (celestialObject.isWormhole) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(DeepViolet, WormholeViolet, CyanDeep)
                                    )
                                )
                                .clickable(onClick = onWormholeJump)
                                .padding(vertical = 13.dp, horizontal = 16.dp)
                                .testTag("wormhole_warp_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RocketLaunch,
                                    contentDescription = null,
                                    tint = StarlightWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.wormhole_jump_cta),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = StarlightWhite
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 2x2 Telemetry Stats Grid
                    StatsGrid(stats = celestialObject.stats)

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = DimOutline)
                    Spacer(modifier = Modifier.height(14.dp))

                    // AI Astrophysicist Header
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.ai_section_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = ElectricCyan
                        )
                        Surface(
                            shape = CircleShape,
                            color = ElectricCyan.copy(alpha = 0.14f),
                            border = BorderStroke(0.75.dp, ElectricCyan.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = stringResource(R.string.ai_section_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // Quick Suggested Questions
                    if (celestialObject.suggestedQuestions.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(end = 4.dp)
                        ) {
                            items(celestialObject.suggestedQuestions) { suggestion ->
                                Surface(
                                    shape = CircleShape,
                                    color = ObservatoryCard,
                                    border = BorderStroke(1.dp, SubtleGlassBorder),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable {
                                            focusManager.clearFocus()
                                            onAskAi(suggestion)
                                        }
                                        .testTag("ai_suggestion_chip")
                                ) {
                                    Text(
                                        text = suggestion,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Input Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = aiQuestion,
                            onValueChange = onQuestionChange,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.ai_input_placeholder),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = StarlightWhite),
                            shape = CircleShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = ObservatoryCard,
                                unfocusedContainerColor = ObservatoryCard,
                                focusedBorderColor = ElectricCyan,
                                unfocusedBorderColor = SubtleGlassBorder,
                                cursorColor = ElectricCyan
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    focusManager.clearFocus()
                                    onAskAi(null)
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_question_input")
                        )

                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (aiQuestion.isNotBlank() && aiAnswerState !is AiTextUiState.Loading) {
                                        ElectricCyan
                                    } else {
                                        ElectricCyan.copy(alpha = 0.25f)
                                    }
                                )
                                .clickable(
                                    enabled = aiQuestion.isNotBlank() && aiAnswerState !is AiTextUiState.Loading
                                ) {
                                    focusManager.clearFocus()
                                    onAskAi(null)
                                }
                                .testTag("ask_ai_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = stringResource(R.string.cd_ask_ai_button),
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Streaming / Result / Error Card
                    AiResponsePanel(
                        state = aiAnswerState,
                        onRetry = { onAskAi(null) }
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun StatsGrid(stats: List<CelestialStat>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        stats.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEach { stat ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObservatoryCard.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, DimOutline),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = stat.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stat.value,
                                style = MaterialTheme.typography.labelLarge,
                                color = StarlightWhite
                            )
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun AiResponsePanel(
    state: AiTextUiState,
    onRetry: () -> Unit
) {
    when (state) {
        AiTextUiState.Idle -> Unit
        AiTextUiState.Loading -> {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ElectricCyan.copy(alpha = 0.08f))
                    .border(1.dp, ElectricCyan.copy(alpha = 0.24f), RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(
                    color = ElectricCyan,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.ai_loading_status),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ElectricCyan
                )
            }
        }
        is AiTextUiState.Streaming -> {
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ElectricCyan.copy(alpha = 0.08f))
                    .border(1.dp, ElectricCyan.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                    .padding(14.dp)
                    .testTag("ai_response_box")
            ) {
                Text(
                    text = state.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = StarlightWhite
                )
            }
        }
        is AiTextUiState.Success -> {
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ElectricCyan.copy(alpha = 0.10f))
                    .border(1.dp, ElectricCyan.copy(alpha = 0.32f), RoundedCornerShape(14.dp))
                    .padding(14.dp)
                    .testTag("ai_response_box")
            ) {
                Text(
                    text = state.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = StarlightWhite
                )
            }
        }
        is AiTextUiState.Error -> {
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CrimsonSupernova.copy(alpha = 0.10f))
                    .border(1.dp, CrimsonSupernova.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(14.dp)
                    .testTag("ai_error_box")
            ) {
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = StarlightWhite
                )
                TextButton(
                    onClick = onRetry,
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.ai_retry_button),
                        color = ElectricCyan
                    )
                }
            }
        }
    }
}
