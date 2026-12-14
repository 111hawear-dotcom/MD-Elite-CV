package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.export.ExportHelper
import com.example.i18n.AppStrings
import com.example.model.AppLanguage
import com.example.model.CvProfile
import com.example.model.CvTemplateLibrary
import com.example.ui.components.CvDocumentPreviewCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyMidnight
import java.io.File

@Composable
fun CvPreviewExportScreen(
    strings: AppStrings,
    uiLanguage: AppLanguage,
    draft: CvProfile,
    isPremiumUser: Boolean,
    monetizationEnabled: Boolean,
    isBusy: Boolean,
    lastExportedFile: Pair<File, String>?,
    onChangeCvLanguage: (AppLanguage) -> Unit,
    onSelectTemplate: (String) -> Unit,
    onEditCv: () -> Unit,
    onExportPdf: (atsClean: Boolean, onReady: (File, String) -> Unit) -> Unit,
    onExportDocx: (onReady: (File, String) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var atsCleanMode by remember { mutableStateOf(false) }
    var pendingSaveFile by remember { mutableStateOf<File?>(null) }
    var savedDownloadUri by remember { mutableStateOf<Uri?>(null) }
    var savedDisplayLocation by remember { mutableStateOf<String?>(null) }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(ExportHelper.MIME_PDF)
    ) { uri ->
        val src = pendingSaveFile
        if (uri != null && src != null) {
            val ok = ExportHelper.copyFileToUri(context, src, uri)
            if (ok) {
                savedDownloadUri = uri
                savedDisplayLocation = src.name
            }
            Toast.makeText(
                context,
                if (ok) "${strings.exportSuccessPrefix}${src.name}" else strings.exportErrorPrefix,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val saveDocxLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(ExportHelper.MIME_DOCX)
    ) { uri ->
        val src = pendingSaveFile
        if (uri != null && src != null) {
            val ok = ExportHelper.copyFileToUri(context, src, uri)
            if (ok) {
                savedDownloadUri = uri
                savedDisplayLocation = src.name
            }
            Toast.makeText(
                context,
                if (ok) "${strings.exportSuccessPrefix}${src.name}" else strings.exportErrorPrefix,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun handleDirectSave(file: File, mime: String) {
        val saved = ExportHelper.saveToDownloads(context, file, mime)
        if (saved != null) {
            savedDownloadUri = saved.uri
            savedDisplayLocation = saved.displayLocation
            Toast.makeText(
                context,
                "${strings.savedToDownloadsPrefix}${saved.displayLocation}",
                Toast.LENGTH_LONG
            ).show()
        } else {
            pendingSaveFile = file
            if (mime == ExportHelper.MIME_PDF) {
                savePdfLauncher.launch(file.name)
            } else {
                saveDocxLauncher.launch(file.name)
            }
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Controls Bar
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.cvLanguageLabel, style = MaterialTheme.typography.titleSmall, color = GoldBright)
                            OutlinedButton(onClick = onEditCv, modifier = Modifier.height(48.dp)) {
                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(4.dp))
                                Text(strings.editCv)
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = draft.cvLanguage == lang,
                                    onClick = { onChangeCvLanguage(lang) },
                                    label = { Text(lang.shortBadge) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GoldPrimary,
                                        selectedLabelColor = NavyMidnight
                                    )
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(strings.atsModeToggle, style = MaterialTheme.typography.labelSmall)
                                Switch(checked = atsCleanMode, onCheckedChange = { atsCleanMode = it })
                            }
                        }

                        // Quick Template Switcher
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(CvTemplateLibrary.allTemplates, key = { it.id }) { tmpl ->
                                val locked = monetizationEnabled && tmpl.isPremium && !isPremiumUser
                                FilterChip(
                                    selected = draft.templateId == tmpl.id,
                                    onClick = { onSelectTemplate(tmpl.id) },
                                    label = {
                                        Text(
                                            text = if (locked) "${tmpl.localizedName(uiLanguage)} ★" else tmpl.localizedName(uiLanguage),
                                            maxLines = 1
                                        )
                                    },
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

            // Live A4 Preview Card
            item {
                CvDocumentPreviewCard(
                    profile = draft,
                    atsCleanMode = atsCleanMode,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Two Direct Save Options Card (PDF or Word Doc)
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth(), borderColor = GoldPrimary) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = strings.downloadCv,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = GoldBright
                        )

                        if (isBusy) {
                            Box(Modifier.fillMaxWidth().padding(14.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = GoldPrimary)
                            }
                        } else {
                            // Option 1: Direct PDF Save
                            GoldPrimaryButton(
                                text = strings.savePdfDirectly,
                                onClick = {
                                    onExportPdf(atsCleanMode) { file, mime ->
                                        handleDirectSave(file, mime)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                icon = Icons.Filled.PictureAsPdf,
                                testTag = "export_pdf_button"
                            )

                            // Option 2: Direct Word (.docx) Save
                            OutlinedButton(
                                onClick = {
                                    onExportDocx { file, mime ->
                                        handleDirectSave(file, mime)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("export_docx_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.5.dp, GoldPrimary),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright)
                            ) {
                                Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.size(8.dp))
                                Text(
                                    text = strings.saveDocDirectly,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (lastExportedFile != null) {
                            val (file, mime) = lastExportedFile
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = EmeraldSuccess.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth().testTag("exported_file_status_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(20.dp))
                                        Text(
                                            text = savedDisplayLocation?.let { "${strings.savedToDownloadsPrefix}$it" }
                                                ?: "${strings.exportSuccessPrefix}${file.name}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                val uri = savedDownloadUri
                                                val opened = if (uri != null) {
                                                    ExportHelper.openUri(context, uri, mime)
                                                } else {
                                                    ExportHelper.openFile(context, file, mime)
                                                }
                                                if (!opened) {
                                                    ExportHelper.shareFile(context, file, mime)
                                                }
                                            },
                                            modifier = Modifier.weight(1f).height(48.dp)
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = strings.openFileLabel, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.size(4.dp))
                                            Text(strings.openFileLabel, maxLines = 1)
                                        }
                                        OutlinedButton(
                                            onClick = { ExportHelper.shareFile(context, file, mime) },
                                            modifier = Modifier.weight(1f).height(48.dp)
                                        ) {
                                            Icon(Icons.Filled.Share, contentDescription = strings.shareDocument, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.size(4.dp))
                                            Text(strings.shareDocument, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                pendingSaveFile = file
                                                if (mime == ExportHelper.MIME_PDF) {
                                                    savePdfLauncher.launch(file.name)
                                                } else {
                                                    saveDocxLauncher.launch(file.name)
                                                }
                                            },
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Filled.SaveAlt, contentDescription = strings.saveToDevice, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
