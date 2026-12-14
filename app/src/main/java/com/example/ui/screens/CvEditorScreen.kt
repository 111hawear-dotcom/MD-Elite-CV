package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.i18n.AppStrings
import com.example.model.AchievementItem
import com.example.model.AppLanguage
import com.example.model.CertificateItem
import com.example.model.CvProfile
import com.example.model.EducationItem
import com.example.model.ExperienceItem
import com.example.model.LanguageProficiency
import com.example.model.PhotoShape
import com.example.model.ProjectItem
import com.example.model.ReferenceItem
import com.example.model.SkillItem
import com.example.model.VolunteerItem
import com.example.ui.components.AiFirebaseNoticeBanner
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyMidnight
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CvEditorScreen(
    strings: AppStrings,
    draft: CvProfile,
    suggestedSkills: List<String>,
    isBusy: Boolean,
    onUpdateDraft: ((CvProfile) -> CvProfile) -> Unit,
    onPickPhoto: (Uri) -> Unit,
    onAiPolishSummary: () -> Unit,
    onAiFixGrammar: () -> Unit,
    onAiImproveExperience: (ExperienceItem) -> Unit,
    onAiSuggestSkills: () -> Unit,
    onAddSuggestedSkill: (String) -> Unit,
    onSaveOnly: () -> Unit,
    onPreviewOnly: () -> Unit,
    onGenerateMyCv: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeStep by remember { mutableIntStateOf(0) }
    val stepTitles = listOf(
        strings.personalInfoSection,
        strings.summaryAndTargetSection,
        strings.experienceSection,
        strings.educationSection,
        strings.skillsAndLanguagesSection,
        strings.extrasSection
    )

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickPhoto(uri)
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
            // Step Tabs
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(stepTitles) { idx, title ->
                    FilterChip(
                        selected = activeStep == idx,
                        onClick = { activeStep = idx },
                        label = { Text(title, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary,
                            selectedLabelColor = NavyMidnight
                        )
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeStep) {
                    0 -> {
                        // CV Language Independent Picker
                        item {
                            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(strings.cvLanguageLabel, style = MaterialTheme.typography.titleSmall, color = GoldBright)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        AppLanguage.entries.forEach { lang ->
                                            FilterChip(
                                                selected = draft.cvLanguage == lang,
                                                onClick = { onUpdateDraft { it.copy(cvLanguage = lang) } },
                                                label = { Text(lang.nativeLabel) },
                                                modifier = Modifier.weight(1f),
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = GoldPrimary,
                                                    selectedLabelColor = NavyMidnight
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Optional Personal Photo Card
                        item {
                            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(strings.personalPhotoLabel, style = MaterialTheme.typography.titleSmall, color = GoldBright)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        val photoFile = draft.photoPath?.let(::File)?.takeIf { it.exists() }
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .clip(CircleShape)
                                                .border(1.5.dp, GoldPrimary, CircleShape)
                                                .clickable {
                                                    photoPickerLauncher.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (photoFile != null) {
                                                AsyncImage(
                                                    model = photoFile,
                                                    contentDescription = strings.personalPhotoLabel,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            } else {
                                                Icon(Icons.Filled.Person, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(34.dp))
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedButton(
                                                    onClick = {
                                                        photoPickerLauncher.launch(
                                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                        )
                                                    },
                                                    modifier = Modifier.testTag("upload_photo_button")
                                                ) {
                                                    Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.size(6.dp))
                                                    Text(if (photoFile == null) strings.uploadPhoto else strings.changePhoto)
                                                }
                                                if (photoFile != null) {
                                                    IconButton(onClick = { onUpdateDraft { it.copy(photoPath = null) } }) {
                                                        Icon(Icons.Filled.DeleteOutline, contentDescription = strings.removePhoto, tint = CrimsonError)
                                                    }
                                                }
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                                Text(strings.showPhotoOnCv, style = MaterialTheme.typography.bodySmall)
                                                Switch(
                                                    checked = draft.showPhoto,
                                                    onCheckedChange = { checked -> onUpdateDraft { it.copy(showPhoto = checked) } }
                                                )
                                            }
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(
                                            PhotoShape.CIRCLE to strings.photoCircle,
                                            PhotoShape.ROUNDED to strings.photoRounded,
                                            PhotoShape.CLASSIC_SQUARE to strings.photoSquare
                                        ).forEach { (shape, label) ->
                                            FilterChip(
                                                selected = draft.photoShape == shape,
                                                onClick = { onUpdateDraft { it.copy(photoShape = shape) } },
                                                label = { Text(label) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Core Personal Info Fields
                        item {
                            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = draft.fullName,
                                        onValueChange = { v -> onUpdateDraft { it.copy(fullName = v) } },
                                        label = { Text(strings.fullNameLabel) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("input_full_name")
                                    )
                                    OutlinedTextField(
                                        value = draft.professionalTitle,
                                        onValueChange = { v -> onUpdateDraft { it.copy(professionalTitle = v) } },
                                        label = { Text(strings.professionalTitleLabel) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("input_professional_title")
                                    )
                                    OutlinedTextField(
                                        value = draft.phone,
                                        onValueChange = { v -> onUpdateDraft { it.copy(phone = v) } },
                                        label = { Text(strings.phoneLabel) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.email,
                                        onValueChange = { v -> onUpdateDraft { it.copy(email = v) } },
                                        label = { Text(strings.emailLabel) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.location,
                                        onValueChange = { v -> onUpdateDraft { it.copy(location = v) } },
                                        label = { Text(strings.locationLabel) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        item {
                            AiFirebaseNoticeBanner(title = strings.aiNoticeTitle, body = strings.aiNoticeBody)
                        }
                        item {
                            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = draft.summary,
                                        onValueChange = { v -> onUpdateDraft { it.copy(summary = v) } },
                                        label = { Text(strings.summaryLabel) },
                                        minLines = 4,
                                        modifier = Modifier.fillMaxWidth().testTag("input_summary")
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = onAiPolishSummary, enabled = !isBusy, modifier = Modifier.weight(1f)) {
                                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.size(4.dp))
                                            Text(strings.aiImproveSummary, maxLines = 1)
                                        }
                                        OutlinedButton(onClick = onAiFixGrammar, enabled = !isBusy, modifier = Modifier.weight(1f)) {
                                            Text(strings.aiFixGrammar, maxLines = 1)
                                        }
                                    }
                                    OutlinedTextField(
                                        value = draft.targetJobDescription,
                                        onValueChange = { v -> onUpdateDraft { it.copy(targetJobDescription = v) } },
                                        label = { Text(strings.targetJobLabel) },
                                        minLines = 3,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    2 -> {
                        item {
                            OutlinedButton(
                                onClick = {
                                    onUpdateDraft { it.copy(experience = it.experience + ExperienceItem()) }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("add_experience_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(Modifier.size(6.dp))
                                Text(strings.addExperience)
                            }
                        }
                        itemsIndexed(draft.experience, key = { _, item -> item.id }) { idx, item ->
                            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("${strings.experienceSection} #${idx + 1}", style = MaterialTheme.typography.titleSmall, color = GoldBright)
                                        IconButton(onClick = {
                                            onUpdateDraft { it.copy(experience = it.experience.filterNot { e -> e.id == item.id }) }
                                        }) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = strings.remove, tint = CrimsonError)
                                        }
                                    }
                                    OutlinedTextField(
                                        value = item.jobTitle,
                                        onValueChange = { v ->
                                            onUpdateDraft { d -> d.copy(experience = d.experience.map { if (it.id == item.id) it.copy(jobTitle = v) else it }) }
                                        },
                                        label = { Text(strings.jobTitleLabel) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = item.company,
                                        onValueChange = { v ->
                                            onUpdateDraft { d -> d.copy(experience = d.experience.map { if (it.id == item.id) it.copy(company = v) else it }) }
                                        },
                                        label = { Text(strings.companyLabel) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = item.location,
                                            onValueChange = { v ->
                                                onUpdateDraft { d -> d.copy(experience = d.experience.map { if (it.id == item.id) it.copy(location = v) else it }) }
                                            },
                                            label = { Text(strings.locationLabel) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = item.period,
                                            onValueChange = { v ->
                                                onUpdateDraft { d -> d.copy(experience = d.experience.map { if (it.id == item.id) it.copy(period = v) else it }) }
                                            },
                                            label = { Text(strings.periodLabel) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(
                                            checked = item.isCurrent,
                                            onCheckedChange = { chk ->
                                                onUpdateDraft { d -> d.copy(experience = d.experience.map { if (it.id == item.id) it.copy(isCurrent = chk) else it }) }
                                            }
                                        )
                                        Text(strings.currentlyWorking, style = MaterialTheme.typography.bodySmall)
                                    }
                                    OutlinedTextField(
                                        value = item.description,
                                        onValueChange = { v ->
                                            onUpdateDraft { d -> d.copy(experience = d.experience.map { if (it.id == item.id) it.copy(description = v) else it }) }
                                        },
                                        label = { Text(strings.descriptionLabel) },
                                        minLines = 3,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedButton(onClick = { onAiImproveExperience(item) }, enabled = !isBusy) {
                                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.size(6.dp))
                                        Text(strings.aiImproveExperience)
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        item {
                            OutlinedButton(
                                onClick = {
                                    onUpdateDraft { it.copy(education = it.education + EducationItem()) }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("add_education_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(Modifier.size(6.dp))
                                Text(strings.addEducation)
                            }
                        }
                        itemsIndexed(draft.education, key = { _, item -> item.id }) { idx, item ->
                            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("${strings.educationSection} #${idx + 1}", style = MaterialTheme.typography.titleSmall, color = GoldBright)
                                        IconButton(onClick = {
                                            onUpdateDraft { it.copy(education = it.education.filterNot { e -> e.id == item.id }) }
                                        }) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = strings.remove, tint = CrimsonError)
                                        }
                                    }
                                    OutlinedTextField(
                                        value = item.degree,
                                        onValueChange = { v ->
                                            onUpdateDraft { d -> d.copy(education = d.education.map { if (it.id == item.id) it.copy(degree = v) else it }) }
                                        },
                                        label = { Text(strings.degreeLabel) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = item.institution,
                                        onValueChange = { v ->
                                            onUpdateDraft { d -> d.copy(education = d.education.map { if (it.id == item.id) it.copy(institution = v) else it }) }
                                        },
                                        label = { Text(strings.institutionLabel) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = item.fieldOfStudy,
                                            onValueChange = { v ->
                                                onUpdateDraft { d -> d.copy(education = d.education.map { if (it.id == item.id) it.copy(fieldOfStudy = v) else it }) }
                                            },
                                            label = { Text(strings.fieldOfStudyLabel) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = item.period,
                                            onValueChange = { v ->
                                                onUpdateDraft { d -> d.copy(education = d.education.map { if (it.id == item.id) it.copy(period = v) else it }) }
                                            },
                                            label = { Text(strings.periodLabel) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    OutlinedTextField(
                                        value = item.details,
                                        onValueChange = { v ->
                                            onUpdateDraft { d -> d.copy(education = d.education.map { if (it.id == item.id) it.copy(details = v) else it }) }
                                        },
                                        label = { Text(strings.detailsLabel) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    4 -> {
                        item {
                            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(strings.skillNameLabel, style = MaterialTheme.typography.titleSmall, color = GoldBright)
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            OutlinedButton(onClick = onAiSuggestSkills, enabled = !isBusy) {
                                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.size(4.dp))
                                                Text(strings.aiSuggestSkills)
                                            }
                                            OutlinedButton(onClick = { onUpdateDraft { it.copy(skills = it.skills + SkillItem()) } }) {
                                                Icon(Icons.Filled.Add, contentDescription = strings.addSkill)
                                            }
                                        }
                                    }
                                    if (suggestedSkills.isNotEmpty()) {
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            suggestedSkills.forEach { s ->
                                                FilterChip(
                                                    selected = false,
                                                    onClick = { onAddSuggestedSkill(s) },
                                                    label = { Text("+ $s") }
                                                )
                                            }
                                        }
                                    }
                                    draft.skills.forEach { skill ->
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedTextField(
                                                value = skill.name,
                                                onValueChange = { v ->
                                                    onUpdateDraft { d -> d.copy(skills = d.skills.map { if (it.id == skill.id) it.copy(name = v) else it }) }
                                                },
                                                label = { Text(strings.skillNameLabel) },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Column(Modifier.weight(0.6f)) {
                                                Text("${skill.level}/5", style = MaterialTheme.typography.labelSmall)
                                                Slider(
                                                    value = skill.level.toFloat(),
                                                    onValueChange = { lvl ->
                                                        onUpdateDraft { d -> d.copy(skills = d.skills.map { if (it.id == skill.id) it.copy(level = lvl.toInt().coerceIn(1, 5)) else it }) }
                                                    },
                                                    valueRange = 1f..5f,
                                                    steps = 3
                                                )
                                            }
                                            IconButton(onClick = {
                                                onUpdateDraft { d -> d.copy(skills = d.skills.filterNot { it.id == skill.id }) }
                                            }) {
                                                Icon(Icons.Filled.DeleteOutline, contentDescription = strings.remove, tint = CrimsonError)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(strings.languageNameLabel, style = MaterialTheme.typography.titleSmall, color = GoldBright)
                                        OutlinedButton(onClick = {
                                            onUpdateDraft { it.copy(languages = it.languages + LanguageProficiency()) }
                                        }) {
                                            Icon(Icons.Filled.Add, contentDescription = null)
                                            Spacer(Modifier.size(4.dp))
                                            Text(strings.addLanguage)
                                        }
                                    }
                                    draft.languages.forEach { lp ->
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedTextField(
                                                value = lp.language,
                                                onValueChange = { v ->
                                                    onUpdateDraft { d -> d.copy(languages = d.languages.map { if (it.id == lp.id) it.copy(language = v) else it }) }
                                                },
                                                label = { Text(strings.languageNameLabel) },
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedTextField(
                                                value = lp.proficiency,
                                                onValueChange = { v ->
                                                    onUpdateDraft { d -> d.copy(languages = d.languages.map { if (it.id == lp.id) it.copy(proficiency = v) else it }) }
                                                },
                                                label = { Text(strings.proficiencyLabel) },
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(onClick = {
                                                onUpdateDraft { d -> d.copy(languages = d.languages.filterNot { it.id == lp.id }) }
                                            }) {
                                                Icon(Icons.Filled.DeleteOutline, contentDescription = strings.remove, tint = CrimsonError)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // Certificates, Projects, Achievements, Volunteer, References, Additional Info
                        item {
                            ExtraSectionListCard(
                                title = strings.addCertificate,
                                onAdd = { onUpdateDraft { it.copy(certificates = it.certificates + CertificateItem()) } }
                            ) {
                                draft.certificates.forEach { cert ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedTextField(
                                            value = cert.title,
                                            onValueChange = { v -> onUpdateDraft { d -> d.copy(certificates = d.certificates.map { if (it.id == cert.id) it.copy(title = v) else it }) } },
                                            label = { Text(strings.certificateTitleLabel) },
                                            modifier = Modifier.weight(1.2f)
                                        )
                                        OutlinedTextField(
                                            value = cert.issuer,
                                            onValueChange = { v -> onUpdateDraft { d -> d.copy(certificates = d.certificates.map { if (it.id == cert.id) it.copy(issuer = v) else it }) } },
                                            label = { Text(strings.issuerLabel) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = cert.year,
                                            onValueChange = { v -> onUpdateDraft { d -> d.copy(certificates = d.certificates.map { if (it.id == cert.id) it.copy(year = v) else it }) } },
                                            label = { Text(strings.yearLabel) },
                                            modifier = Modifier.weight(0.6f)
                                        )
                                        IconButton(onClick = { onUpdateDraft { d -> d.copy(certificates = d.certificates.filterNot { it.id == cert.id }) } }) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = strings.remove, tint = CrimsonError)
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            ExtraSectionListCard(
                                title = strings.addProject,
                                onAdd = { onUpdateDraft { it.copy(projects = it.projects + ProjectItem()) } }
                            ) {
                                draft.projects.forEach { proj ->
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            OutlinedTextField(
                                                value = proj.title,
                                                onValueChange = { v -> onUpdateDraft { d -> d.copy(projects = d.projects.map { if (it.id == proj.id) it.copy(title = v) else it }) } },
                                                label = { Text(strings.projectTitleLabel) },
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(onClick = { onUpdateDraft { d -> d.copy(projects = d.projects.filterNot { it.id == proj.id }) } }) {
                                                Icon(Icons.Filled.DeleteOutline, contentDescription = strings.remove, tint = CrimsonError)
                                            }
                                        }
                                        OutlinedTextField(
                                            value = proj.roleOrTech,
                                            onValueChange = { v -> onUpdateDraft { d -> d.copy(projects = d.projects.map { if (it.id == proj.id) it.copy(roleOrTech = v) else it }) } },
                                            label = { Text(strings.roleOrTechLabel) },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedTextField(
                                            value = proj.description,
                                            onValueChange = { v -> onUpdateDraft { d -> d.copy(projects = d.projects.map { if (it.id == proj.id) it.copy(description = v) else it }) } },
                                            label = { Text(strings.descriptionLabel) },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            ExtraSectionListCard(
                                title = strings.addAchievement,
                                onAdd = { onUpdateDraft { it.copy(achievements = it.achievements + AchievementItem()) } }
                            ) {
                                draft.achievements.forEach { ach ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedTextField(
                                            value = ach.title,
                                            onValueChange = { v -> onUpdateDraft { d -> d.copy(achievements = d.achievements.map { if (it.id == ach.id) it.copy(title = v) else it }) } },
                                            label = { Text(strings.achievementTitleLabel) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = ach.description,
                                            onValueChange = { v -> onUpdateDraft { d -> d.copy(achievements = d.achievements.map { if (it.id == ach.id) it.copy(description = v) else it }) } },
                                            label = { Text(strings.detailsLabel) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(onClick = { onUpdateDraft { d -> d.copy(achievements = d.achievements.filterNot { it.id == ach.id }) } }) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = strings.remove, tint = CrimsonError)
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            ExtraSectionListCard(
                                title = strings.addVolunteer,
                                onAdd = { onUpdateDraft { it.copy(volunteer = it.volunteer + VolunteerItem()) } }
                            ) {
                                draft.volunteer.forEach { vol ->
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            OutlinedTextField(
                                                value = vol.role,
                                                onValueChange = { v -> onUpdateDraft { d -> d.copy(volunteer = d.volunteer.map { if (it.id == vol.id) it.copy(role = v) else it }) } },
                                                label = { Text(strings.volunteerRoleLabel) },
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedTextField(
                                                value = vol.organization,
                                                onValueChange = { v -> onUpdateDraft { d -> d.copy(volunteer = d.volunteer.map { if (it.id == vol.id) it.copy(organization = v) else it }) } },
                                                label = { Text(strings.organizationLabel) },
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(onClick = { onUpdateDraft { d -> d.copy(volunteer = d.volunteer.filterNot { it.id == vol.id }) } }) {
                                                Icon(Icons.Filled.DeleteOutline, contentDescription = strings.remove, tint = CrimsonError)
                                            }
                                        }
                                        OutlinedTextField(
                                            value = vol.period,
                                            onValueChange = { v -> onUpdateDraft { d -> d.copy(volunteer = d.volunteer.map { if (it.id == vol.id) it.copy(period = v) else it }) } },
                                            label = { Text(strings.periodLabel) },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            ExtraSectionListCard(
                                title = strings.addReference,
                                onAdd = { onUpdateDraft { it.copy(references = it.references + ReferenceItem()) } }
                            ) {
                                draft.references.forEach { ref ->
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            OutlinedTextField(
                                                value = ref.name,
                                                onValueChange = { v -> onUpdateDraft { d -> d.copy(references = d.references.map { if (it.id == ref.id) it.copy(name = v) else it }) } },
                                                label = { Text(strings.referenceNameLabel) },
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedTextField(
                                                value = ref.contact,
                                                onValueChange = { v -> onUpdateDraft { d -> d.copy(references = d.references.map { if (it.id == ref.id) it.copy(contact = v) else it }) } },
                                                label = { Text(strings.referenceContactLabel) },
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(onClick = { onUpdateDraft { d -> d.copy(references = d.references.filterNot { it.id == ref.id }) } }) {
                                                Icon(Icons.Filled.DeleteOutline, contentDescription = strings.remove, tint = CrimsonError)
                                            }
                                        }
                                        OutlinedTextField(
                                            value = ref.titleAndOrg,
                                            onValueChange = { v -> onUpdateDraft { d -> d.copy(references = d.references.map { if (it.id == ref.id) it.copy(titleAndOrg = v) else it }) } },
                                            label = { Text(strings.referenceTitleOrgLabel) },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = draft.additionalInfo,
                                        onValueChange = { v -> onUpdateDraft { it.copy(additionalInfo = v) } },
                                        label = { Text(strings.additionalInfoLabel) },
                                        minLines = 3,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }

            // Bottom Action Bar: Save, Preview, Generate My CV
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.3f)),
                shadowElevation = 10.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = onSaveOnly, modifier = Modifier.height(48.dp)) {
                        Text(strings.save, maxLines = 1)
                    }
                    OutlinedButton(onClick = onPreviewOnly, modifier = Modifier.height(48.dp)) {
                        Icon(Icons.Filled.Visibility, contentDescription = strings.previewAndExport, modifier = Modifier.size(18.dp))
                    }
                    if (isBusy) {
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = GoldPrimary, modifier = Modifier.size(28.dp))
                        }
                    } else {
                        GoldPrimaryButton(
                            text = strings.generateMyCv,
                            onClick = onGenerateMyCv,
                            modifier = Modifier.weight(1f),
                            testTag = "generate_my_cv_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExtraSectionListCard(
    title: String,
    onAdd: () -> Unit,
    content: @Composable () -> Unit
) {
    LuxuryCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = GoldBright)
                OutlinedButton(onClick = onAdd) {
                    Icon(Icons.Filled.Add, contentDescription = title)
                }
            }
            content()
        }
    }
}
