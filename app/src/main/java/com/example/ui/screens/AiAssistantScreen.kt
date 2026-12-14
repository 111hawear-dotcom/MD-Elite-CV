package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.i18n.AppStrings
import com.example.model.AiChatMessage
import com.example.model.CvProfile
import com.example.model.CvQualityReport
import com.example.ui.components.AiFirebaseNoticeBanner
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.ScoreGaugeRing
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyMidnight

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiAssistantScreen(
    strings: AppStrings,
    draft: CvProfile,
    savedCvs: List<CvProfile>,
    qualityReport: CvQualityReport?,
    suggestedSkills: List<String>,
    chatMessages: List<AiChatMessage>,
    isBusy: Boolean,
    onSelectActiveCv: (CvProfile) -> Unit,
    onAnalyzeQuality: () -> Unit,
    onPolishFullCv: () -> Unit,
    onImproveSummary: () -> Unit,
    onCustomizeForJob: (String) -> Unit,
    onSuggestSkills: () -> Unit,
    onAddSkill: (String) -> Unit,
    onSendChat: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var jobInput by remember(draft.id) { mutableStateOf(draft.targetJobDescription) }
    var chatInput by remember { mutableStateOf("") }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(strings.aiCvAssistant, style = MaterialTheme.typography.headlineMedium)
            }

            item {
                AiFirebaseNoticeBanner(
                    title = strings.aiNoticeTitle,
                    body = strings.aiNoticeBody
                )
            }

            if (savedCvs.isNotEmpty()) {
                item {
                    LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(strings.selectCvForAi, style = MaterialTheme.typography.labelLarge, color = GoldBright)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(savedCvs, key = { it.id }) { cv ->
                                    FilterChip(
                                        selected = cv.id == draft.id,
                                        onClick = { onSelectActiveCv(cv) },
                                        label = { Text(cv.fullName.ifBlank { strings.brandTitle }) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quality Score & ATS Analyzer Card
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(strings.aiAnalyzeQuality, style = MaterialTheme.typography.titleMedium, color = GoldBright)
                            OutlinedButton(onClick = onAnalyzeQuality, enabled = !isBusy, modifier = Modifier.testTag("ai_analyze_button")) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(4.dp))
                                Text(strings.aiAnalyzeQuality)
                            }
                        }
                        if (qualityReport != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                ScoreGaugeRing(qualityReport.overallScore, strings.aiScoreLabel)
                                ScoreGaugeRing(qualityReport.atsCompatibilityScore, strings.aiAtsScoreLabel)
                                ScoreGaugeRing(qualityReport.completenessScore, strings.aiCompletenessLabel)
                            }
                            if (qualityReport.strengthPoints.isNotEmpty()) {
                                Text(strings.aiStrengthsLabel, style = MaterialTheme.typography.labelLarge, color = EmeraldSuccess)
                                qualityReport.strengthPoints.forEach { pt ->
                                    Text("✓ $pt", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            if (qualityReport.improvementTips.isNotEmpty()) {
                                Text(strings.aiImprovementsLabel, style = MaterialTheme.typography.labelLarge, color = GoldBright)
                                qualityReport.improvementTips.forEach { tip ->
                                    Text("• $tip", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            if (qualityReport.missingKeywords.isNotEmpty()) {
                                Text(strings.aiKeywordsLabel, style = MaterialTheme.typography.labelLarge, color = GoldPrimary)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    qualityReport.missingKeywords.forEach { kw ->
                                        Surface(shape = RoundedCornerShape(50), color = GoldPrimary.copy(alpha = 0.16f)) {
                                            Text(kw, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // One-tap AI Polishing Actions
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        GoldPrimaryButton(
                            text = strings.aiGenerateFullCv,
                            onClick = onPolishFullCv,
                            enabled = !isBusy,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "ai_polish_full_button"
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = onImproveSummary, enabled = !isBusy, modifier = Modifier.weight(1f)) {
                                Text(strings.aiImproveSummary, maxLines = 1)
                            }
                            OutlinedButton(onClick = onSuggestSkills, enabled = !isBusy, modifier = Modifier.weight(1f)) {
                                Text(strings.aiSuggestSkills, maxLines = 1)
                            }
                        }
                        if (suggestedSkills.isNotEmpty()) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                suggestedSkills.forEach { skill ->
                                    FilterChip(
                                        selected = false,
                                        onClick = { onAddSkill(skill) },
                                        label = { Text("+ $skill") }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Job-Specific Customization
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(strings.aiCustomizeJob, style = MaterialTheme.typography.titleSmall, color = GoldBright)
                        OutlinedTextField(
                            value = jobInput,
                            onValueChange = { jobInput = it },
                            label = { Text(strings.targetJobLabel) },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(
                            onClick = { onCustomizeForJob(jobInput) },
                            enabled = !isBusy && jobInput.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(strings.aiOptimizeAts)
                        }
                    }
                }
            }

            // Interactive AI Chat Assistant
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(strings.aiCvAssistant, style = MaterialTheme.typography.titleSmall, color = GoldBright)
                        chatMessages.forEach { msg ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (msg.isUser) GoldPrimary else NavyCard,
                                border = if (msg.isUser) null else BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (msg.isUser) NavyMidnight else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        if (isBusy) {
                            CircularProgressIndicator(color = GoldPrimary, modifier = Modifier.size(24.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = chatInput,
                                onValueChange = { chatInput = it },
                                placeholder = { Text(strings.aiChatHint) },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("ai_chat_input")
                            )
                            IconButton(
                                onClick = {
                                    if (chatInput.isNotBlank()) {
                                        onSendChat(chatInput)
                                        chatInput = ""
                                    }
                                },
                                modifier = Modifier.testTag("ai_chat_send_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = strings.aiSend, tint = GoldPrimary)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
