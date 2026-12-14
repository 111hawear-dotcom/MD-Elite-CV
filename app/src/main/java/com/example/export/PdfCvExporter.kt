package com.example.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.i18n.CvDocumentStrings
import com.example.i18n.Localization
import com.example.model.CvProfile
import com.example.model.CvTemplate
import com.example.model.CvTemplateLibrary
import com.example.model.PhotoShape
import com.example.model.TemplateLayoutStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class PdfCvExporter(private val context: Context) {

    companion object {
        private const val A4_WIDTH = 595
        private const val A4_HEIGHT = 842
        private const val MARGIN = 34f
    }

    suspend fun exportToPdf(
        profile: CvProfile,
        atsCleanMode: Boolean = false
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val template = CvTemplateLibrary.findById(profile.templateId)
            val labels = Localization.getCvDocumentStrings(profile.cvLanguage)
            val isRtl = profile.cvLanguage.isRtl

            val arabicTf = runCatching { ResourcesCompat.getFont(context, R.font.noto_sans_arabic) }.getOrNull() ?: Typeface.DEFAULT
            val serifTf = runCatching { ResourcesCompat.getFont(context, R.font.playfair_display) }.getOrNull() ?: Typeface.SERIF
            val sansTf = runCatching { ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) }.getOrNull() ?: Typeface.SANS_SERIF

            val headerTf = if (isRtl) arabicTf else if (template.useSerifHeader && !atsCleanMode) serifTf else sansTf
            val bodyTf = if (isRtl) arabicTf else sansTf

            val pdf = PdfDocument()
            var pageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, pageNumber).create()
            var page = pdf.startPage(pageInfo)
            var canvas = page.canvas

            val primaryColor = if (atsCleanMode) Color.parseColor("#0F172A") else template.primaryHex.toInt()
            val accentColor = if (atsCleanMode) Color.parseColor("#334155") else template.accentHex.toInt()
            val paperColor = if (atsCleanMode) Color.WHITE else template.paperBgHex.toInt()
            val bodyColor = Color.parseColor("#1E293B")
            val mutedColor = Color.parseColor("#64748B")

            // Header & Layout Architecture
            val isLeftStripe = !atsCleanMode && template.layoutStyle == TemplateLayoutStyle.LEFT_ACCENT_STRIPE
            val isSplitDuo = !atsCleanMode && template.layoutStyle == TemplateLayoutStyle.SPLIT_HEADER_DUO
            val isClassicDouble = !atsCleanMode && (
                template.layoutStyle == TemplateLayoutStyle.CLASSIC_ACADEMIC ||
                    template.accentStyle == com.example.model.HeaderAccentStyle.DOUBLE_BORDER
                )
            val hasBanner = !atsCleanMode && (
                template.layoutStyle == TemplateLayoutStyle.BANNER_EXECUTIVE ||
                    template.layoutStyle == TemplateLayoutStyle.SIDEBAR_LEFT ||
                    template.layoutStyle == TemplateLayoutStyle.SIDEBAR_RIGHT ||
                    isSplitDuo
                )

            fun drawPageDecorations(targetCanvas: Canvas) {
                targetCanvas.drawColor(paperColor)
                if (isLeftStripe) {
                    val stripeX = if (isRtl) A4_WIDTH - 14f else 0f
                    val accentStripeX = if (isRtl) A4_WIDTH - 17f else 11f
                    targetCanvas.drawRect(stripeX, 0f, stripeX + 14f, A4_HEIGHT.toFloat(), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryColor })
                    targetCanvas.drawRect(accentStripeX, 0f, accentStripeX + 3f, A4_HEIGHT.toFloat(), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor })
                }
            }

            drawPageDecorations(canvas)

            var y = MARGIN
            val contentLeftMargin = if (isLeftStripe && !isRtl) MARGIN + 12f else MARGIN
            val contentRightMargin = if (isLeftStripe && isRtl) MARGIN + 12f else MARGIN
            val contentWidth = A4_WIDTH - contentLeftMargin - contentRightMargin

            val photoBitmap: Bitmap? = if (!atsCleanMode && profile.showPhoto && !profile.photoPath.isNullOrBlank()) {
                runCatching { BitmapFactory.decodeFile(profile.photoPath) }.getOrNull()
            } else null

            if (hasBanner) {
                val bannerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryColor }
                canvas.drawRect(0f, 0f, A4_WIDTH.toFloat(), 132f, bannerPaint)
                if (isSplitDuo) {
                    val splitColor = template.sidebarBgHex.toInt()
                    val splitX = if (isRtl) 0f else A4_WIDTH * 0.62f
                    val splitEnd = if (isRtl) A4_WIDTH * 0.38f else A4_WIDTH.toFloat()
                    canvas.drawRect(splitX, 0f, splitEnd, 128f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = splitColor })
                }
                val accentLine = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
                canvas.drawRect(0f, 128f, A4_WIDTH.toFloat(), 132f, accentLine)
                y = 24f
            }

            val photoSize = 76f
            val textWidth = if (photoBitmap != null) contentWidth - photoSize - 16f else contentWidth
            val headerStartX = if (isRtl) contentLeftMargin else if (photoBitmap != null) contentLeftMargin + photoSize + 16f else contentLeftMargin

            if (photoBitmap != null) {
                val px = if (isRtl) A4_WIDTH - contentRightMargin - photoSize else contentLeftMargin
                val py = y
                drawClippedPhoto(canvas, photoBitmap, px, py, photoSize, profile.photoShape, accentColor)
            }

            val titleColor = if (hasBanner) Color.WHITE else primaryColor
            val subColor = if (hasBanner) Color.parseColor("#E2E8F0") else accentColor

            val nameHeight = drawTextBlock(
                canvas = canvas,
                text = profile.fullName.ifBlank { labels.untitledCandidate },
                x = if (photoBitmap != null && isRtl) contentLeftMargin else headerStartX,
                y = y,
                width = textWidth,
                textSize = 21f,
                color = titleColor,
                typeface = Typeface.create(headerTf, Typeface.BOLD),
                isRtl = isRtl
            )
            var headerY = y + nameHeight + 4f

            if (profile.professionalTitle.isNotBlank()) {
                val roleHeight = drawTextBlock(
                    canvas = canvas,
                    text = profile.professionalTitle,
                    x = if (photoBitmap != null && isRtl) contentLeftMargin else headerStartX,
                    y = headerY,
                    width = textWidth,
                    textSize = 12.5f,
                    color = subColor,
                    typeface = Typeface.create(bodyTf, Typeface.BOLD),
                    isRtl = isRtl
                )
                headerY += roleHeight + 6f
            }

            val contactLine = listOf(profile.phone, profile.email, profile.location)
                .filter { it.isNotBlank() }
                .joinToString("  •  ")
            if (contactLine.isNotBlank()) {
                val contactHeight = drawTextBlock(
                    canvas = canvas,
                    text = contactLine,
                    x = if (photoBitmap != null && isRtl) contentLeftMargin else headerStartX,
                    y = headerY,
                    width = textWidth,
                    textSize = 9.5f,
                    color = if (hasBanner) Color.parseColor("#CBD5E1") else mutedColor,
                    typeface = bodyTf,
                    isRtl = isRtl
                )
                headerY += contactHeight
            }

            y = if (hasBanner) 148f else maxOf(headerY, if (photoBitmap != null) y + photoSize else y) + 16f

            if (!hasBanner) {
                val rulePaint = Paint().apply {
                    color = if (isClassicDouble) primaryColor else accentColor
                    strokeWidth = 1.8f
                }
                canvas.drawLine(contentLeftMargin, y - 6f, A4_WIDTH - contentRightMargin, y - 6f, rulePaint)
                if (isClassicDouble) {
                    val secondRule = Paint().apply {
                        color = accentColor
                        strokeWidth = 0.9f
                    }
                    canvas.drawLine(contentLeftMargin, y - 2.5f, A4_WIDTH - contentRightMargin, y - 2.5f, secondRule)
                }
            }

            fun ensureSpace(neededHeight: Float) {
                if (y + neededHeight > A4_HEIGHT - MARGIN) {
                    pdf.finishPage(page)
                    pageNumber += 1
                    pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, pageNumber).create()
                    page = pdf.startPage(pageInfo)
                    canvas = page.canvas
                    drawPageDecorations(canvas)
                    y = MARGIN
                }
            }

            val effectiveAccentStyle = if (atsCleanMode) com.example.model.HeaderAccentStyle.GOLD_RULE else template.accentStyle

            fun drawSectionHeader(title: String) {
                ensureSpace(34f)
                val h = drawTextBlock(
                    canvas = canvas,
                    text = title,
                    x = contentLeftMargin + if (effectiveAccentStyle == com.example.model.HeaderAccentStyle.SIDE_STRIPE && !isRtl) 8f else 0f,
                    y = y,
                    width = contentWidth - if (effectiveAccentStyle == com.example.model.HeaderAccentStyle.SIDE_STRIPE) 8f else 0f,
                    textSize = 11.5f,
                    color = primaryColor,
                    typeface = Typeface.create(headerTf, Typeface.BOLD),
                    isRtl = isRtl
                )
                when (effectiveAccentStyle) {
                    com.example.model.HeaderAccentStyle.SIDE_STRIPE -> {
                        val barX = if (isRtl) A4_WIDTH - contentRightMargin - 3.5f else contentLeftMargin
                        canvas.drawRect(barX, y + 1f, barX + 3.5f, y + h, Paint().apply { color = accentColor })
                        y += h + 6f
                    }
                    com.example.model.HeaderAccentStyle.DOUBLE_BORDER -> {
                        y += h + 3f
                        canvas.drawLine(contentLeftMargin, y, A4_WIDTH - contentRightMargin, y, Paint().apply { color = primaryColor; strokeWidth = 1.3f })
                        canvas.drawLine(contentLeftMargin, y + 2.5f, A4_WIDTH - contentRightMargin, y + 2.5f, Paint().apply { color = accentColor; strokeWidth = 0.7f })
                        y += 8f
                    }
                    com.example.model.HeaderAccentStyle.PILL_BADGE -> {
                        val pillRect = RectF(contentLeftMargin, y - 2f, A4_WIDTH - contentRightMargin, y + h + 3f)
                        canvas.drawRoundRect(pillRect, 4f, 4f, Paint().apply { color = Color.argb(18, Color.red(primaryColor), Color.green(primaryColor), Color.blue(primaryColor)) })
                        y += h + 7f
                    }
                    com.example.model.HeaderAccentStyle.CREST_DIVIDER -> {
                        y += h + 3f
                        canvas.drawLine(contentLeftMargin, y, A4_WIDTH - contentRightMargin, y, Paint().apply { color = accentColor; strokeWidth = 1.1f })
                        val dotX = if (isRtl) contentLeftMargin + 3f else A4_WIDTH - contentRightMargin - 3f
                        canvas.drawCircle(dotX, y, 2.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryColor })
                        y += 7f
                    }
                    com.example.model.HeaderAccentStyle.GOLD_RULE -> {
                        y += h + 3f
                        canvas.drawLine(contentLeftMargin, y, A4_WIDTH - contentRightMargin, y, Paint().apply { color = accentColor; strokeWidth = 1.2f })
                        y += 7f
                    }
                }
            }

            fun drawBodyParagraph(text: String, size: Float = 10f, color: Int = bodyColor, bold: Boolean = false, bottomGap: Float = 6f) {
                if (text.isBlank()) return
                val tf = if (bold) Typeface.create(bodyTf, Typeface.BOLD) else bodyTf
                val layout = buildStaticLayout(text, contentWidth, size, color, tf, isRtl)
                ensureSpace(layout.height.toFloat() + bottomGap)
                canvas.save()
                canvas.translate(contentLeftMargin, y)
                layout.draw(canvas)
                canvas.restore()
                y += layout.height + bottomGap
            }

            if (profile.summary.isNotBlank()) {
                drawSectionHeader(labels.profileHeading)
                drawBodyParagraph(profile.summary, bottomGap = 10f)
            }

            if (profile.experience.isNotEmpty()) {
                drawSectionHeader(labels.experienceHeading)
                profile.experience.forEach { exp ->
                    val periodStr = if (exp.isCurrent) "${exp.period} (${labels.presentLabel})".trim() else exp.period
                    val heading = listOf(exp.jobTitle, exp.company, exp.location, periodStr)
                        .filter { it.isNotBlank() }
                        .joinToString("  —  ")
                    drawBodyParagraph(heading, size = 10.5f, color = primaryColor, bold = true, bottomGap = 3f)
                    if (exp.description.isNotBlank()) {
                        drawBodyParagraph(exp.description, size = 9.8f, color = bodyColor, bold = false, bottomGap = 8f)
                    }
                }
            }

            if (profile.education.isNotEmpty()) {
                drawSectionHeader(labels.educationHeading)
                profile.education.forEach { edu ->
                    val line = listOf(edu.degree, edu.fieldOfStudy, edu.institution, edu.period)
                        .filter { it.isNotBlank() }
                        .joinToString("  •  ")
                    drawBodyParagraph(line, size = 10.2f, color = primaryColor, bold = true, bottomGap = 2f)
                    if (edu.details.isNotBlank()) {
                        drawBodyParagraph(edu.details, size = 9.5f, color = mutedColor, bold = false, bottomGap = 7f)
                    }
                }
            }

            if (profile.skills.isNotEmpty()) {
                drawSectionHeader(labels.skillsHeading)
                val skillsLine = profile.skills.filter { it.name.isNotBlank() }.joinToString("   •   ") { it.name }
                drawBodyParagraph(skillsLine, size = 10f, bottomGap = 10f)
            }

            if (profile.languages.isNotEmpty()) {
                drawSectionHeader(labels.languagesHeading)
                val langsLine = profile.languages.filter { it.language.isNotBlank() }
                    .joinToString("   •   ") { item ->
                        if (item.proficiency.isNotBlank()) "${item.language} (${item.proficiency})" else item.language
                    }
                drawBodyParagraph(langsLine, size = 10f, bottomGap = 10f)
            }

            if (profile.certificates.isNotEmpty()) {
                drawSectionHeader(labels.certificatesHeading)
                profile.certificates.forEach { cert ->
                    val line = listOf(cert.title, cert.issuer, cert.year).filter { it.isNotBlank() }.joinToString(" — ")
                    drawBodyParagraph("• $line", size = 9.8f, bottomGap = 4f)
                }
                y += 4f
            }

            if (profile.projects.isNotEmpty()) {
                drawSectionHeader(labels.projectsHeading)
                profile.projects.forEach { proj ->
                    val header = if (proj.roleOrTech.isNotBlank()) "${proj.title} — ${proj.roleOrTech}" else proj.title
                    drawBodyParagraph(header, size = 10f, color = primaryColor, bold = true, bottomGap = 2f)
                    if (proj.description.isNotBlank()) {
                        drawBodyParagraph(proj.description, size = 9.6f, bottomGap = 6f)
                    }
                }
            }

            if (profile.achievements.isNotEmpty()) {
                drawSectionHeader(labels.achievementsHeading)
                profile.achievements.forEach { ach ->
                    val line = listOf(ach.title, ach.description).filter { it.isNotBlank() }.joinToString(": ")
                    drawBodyParagraph("• $line", size = 9.8f, bottomGap = 4f)
                }
                y += 4f
            }

            if (profile.volunteer.isNotEmpty()) {
                drawSectionHeader(labels.volunteerHeading)
                profile.volunteer.forEach { vol ->
                    val head = listOf(vol.role, vol.organization, vol.period).filter { it.isNotBlank() }.joinToString(" — ")
                    drawBodyParagraph(head, size = 10f, color = primaryColor, bold = true, bottomGap = 2f)
                    if (vol.description.isNotBlank()) {
                        drawBodyParagraph(vol.description, size = 9.6f, bottomGap = 6f)
                    }
                }
            }

            if (profile.references.isNotEmpty()) {
                drawSectionHeader(labels.referencesHeading)
                profile.references.forEach { ref ->
                    val line = listOf(ref.name, ref.titleAndOrg, ref.contact).filter { it.isNotBlank() }.joinToString("  •  ")
                    drawBodyParagraph("• $line", size = 9.8f, bottomGap = 4f)
                }
                y += 4f
            }

            if (profile.additionalInfo.isNotBlank()) {
                drawSectionHeader(labels.additionalInfoHeading)
                drawBodyParagraph(profile.additionalInfo, size = 9.8f, bottomGap = 8f)
            }

            pdf.finishPage(page)

            val exportsDir = File(context.filesDir, "exports").apply { mkdirs() }
            val safeName = profile.fullName
                .trim()
                .replace(Regex("[^\\p{L}\\p{N}_-]+"), "_")
                .trim('_')
                .take(40)
                .ifBlank { "MD_Elite_CV" }
            val suffix = if (atsCleanMode) "ATS_A4" else "CV_A4"
            val outFile = File(exportsDir, "${safeName}_${suffix}_${System.currentTimeMillis()}.pdf")
            FileOutputStream(outFile).use { pdf.writeTo(it) }
            pdf.close()
            outFile
        }
    }

    private fun drawClippedPhoto(
        canvas: Canvas,
        bitmap: Bitmap,
        x: Float,
        y: Float,
        size: Float,
        shape: PhotoShape,
        borderColor: Int
    ) {
        val rect = RectF(x, y, x + size, y + size)
        val path = Path().apply {
            when (shape) {
                PhotoShape.CIRCLE -> addOval(rect, Path.Direction.CW)
                PhotoShape.ROUNDED -> addRoundRect(rect, 14f, 14f, Path.Direction.CW)
                PhotoShape.CLASSIC_SQUARE -> addRoundRect(rect, 4f, 4f, Path.Direction.CW)
            }
        }
        canvas.save()
        canvas.clipPath(path)
        canvas.drawBitmap(bitmap, null, rect, Paint(Paint.FILTER_BITMAP_FLAG))
        canvas.restore()

        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = borderColor
        }
        canvas.drawPath(path, strokePaint)
    }

    private fun buildStaticLayout(
        text: String,
        width: Float,
        textSize: Float,
        color: Int,
        typeface: Typeface,
        isRtl: Boolean
    ): StaticLayout {
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.textSize = textSize
            this.color = color
            this.typeface = typeface
        }
        val dir = if (isRtl) TextDirectionHeuristics.RTL else TextDirectionHeuristics.LTR
        return StaticLayout.Builder.obtain(text, 0, text.length, tp, width.toInt().coerceAtLeast(50))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setTextDirection(dir)
            .setLineSpacing(2f, 1.15f)
            .build()
    }

    private fun drawTextBlock(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        width: Float,
        textSize: Float,
        color: Int,
        typeface: Typeface,
        isRtl: Boolean
    ): Float {
        val layout = buildStaticLayout(text, width, textSize, color, typeface, isRtl)
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return layout.height.toFloat()
    }
}
