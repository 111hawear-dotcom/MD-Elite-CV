package com.example.export

import android.content.Context
import com.example.i18n.Localization
import com.example.model.CvProfile
import com.example.model.CvTemplateLibrary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Generates an editable Microsoft Word (.docx) OpenXML A4 document with proper
 * RTL (<w:bidi/> and <w:rtl/>) support for Kurdish Sorani and Arabic.
 */
class DocxCvExporter(private val context: Context) {

    suspend fun exportToDocx(profile: CvProfile): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val template = CvTemplateLibrary.findById(profile.templateId)
            val labels = Localization.getCvDocumentStrings(profile.cvLanguage)
            val isRtl = profile.cvLanguage.isRtl
            val primaryHex = String.format(java.util.Locale.US, "%06X", 0xFFFFFF and template.primaryHex.toInt())
            val accentHex = String.format(java.util.Locale.US, "%06X", 0xFFFFFF and template.accentHex.toInt())

            val photoFile = if (profile.showPhoto && !profile.photoPath.isNullOrBlank()) {
                File(profile.photoPath).takeIf { it.exists() && it.length() > 0L }
            } else null

            val exportsDir = File(context.filesDir, "exports").apply { mkdirs() }
            val safeName = profile.fullName
                .trim()
                .replace(Regex("[^\\p{L}\\p{N}_-]+"), "_")
                .trim('_')
                .take(40)
                .ifBlank { "MD_Elite_CV" }
            val outFile = File(exportsDir, "${safeName}_CV_${System.currentTimeMillis()}.docx")

            ZipOutputStream(FileOutputStream(outFile)).use { zip ->
                writeEntry(zip, "[Content_Types].xml", contentTypesXml(hasImage = photoFile != null))
                writeEntry(zip, "_rels/.rels", rootRelsXml())
                writeEntry(zip, "word/_rels/document.xml.rels", documentRelsXml(hasImage = photoFile != null))
                writeEntry(zip, "word/styles.xml", stylesXml(primaryHex, isRtl))
                writeEntry(
                    zip,
                    "word/document.xml",
                    buildDocumentXml(profile, labels, primaryHex, accentHex, isRtl, hasImage = photoFile != null)
                )
                if (photoFile != null) {
                    zip.putNextEntry(ZipEntry("word/media/photo.jpg"))
                    photoFile.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            }
            outFile
        }
    }

    private fun writeEntry(zip: ZipOutputStream, name: String, content: String) {
        zip.putNextEntry(ZipEntry(name))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    private fun esc(text: String): String {
        val xmlSafe = buildString(text.length) {
            for (ch in text) {
                val code = ch.code
                val valid = code == 0x9 || code == 0xA || code == 0xD || code >= 0x20
                if (valid) append(ch)
            }
        }
        return xmlSafe
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }

    private fun paragraph(
        text: String,
        isRtl: Boolean,
        sizeHalfPt: Int = 22,
        bold: Boolean = false,
        colorHex: String = "1E293B",
        spaceBefore: Int = 40,
        spaceAfter: Int = 80,
        bottomBorderHex: String? = null
    ): String {
        val bidiTag = if (isRtl) "<w:bidi/>" else ""
        val rtlRunTag = if (isRtl) "<w:rtl/>" else ""
        val alignTag = if (isRtl) "<w:jc w:val=\"right\"/>" else "<w:jc w:val=\"left\"/>"
        val borderTag = if (bottomBorderHex != null) {
            "<w:pBdr><w:bottom w:val=\"single\" w:sz=\"8\" w:space=\"4\" w:color=\"$bottomBorderHex\"/></w:pBdr>"
        } else ""
        val boldTag = if (bold) "<w:b/><w:bCs/>" else ""

        val lines = text.lines()
        val runs = lines.joinToString("<w:br/>") { line ->
            """<w:r><w:rPr>$rtlRunTag$boldTag<w:color w:val="$colorHex"/><w:sz w:val="$sizeHalfPt"/><w:szCs w:val="$sizeHalfPt"/></w:rPr><w:t xml:space="preserve">${esc(line)}</w:t></w:r>"""
        }

        return """
            <w:p>
              <w:pPr>
                $bidiTag
                $alignTag
                $borderTag
                <w:spacing w:before="$spaceBefore" w:after="$spaceAfter"/>
              </w:pPr>
              $runs
            </w:p>
        """.trimIndent()
    }

    private fun imageParagraph(isRtl: Boolean): String {
        val align = if (isRtl) "right" else "left"
        return """
            <w:p>
              <w:pPr><w:jc w:val="$align"/><w:spacing w:after="120"/></w:pPr>
              <w:r>
                <w:drawing>
                  <wp:inline distT="0" distB="0" distL="0" distR="0"
                    xmlns:wp="http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing">
                    <wp:extent cx="914400" cy="914400"/>
                    <wp:docPr id="1" name="CandidatePhoto"/>
                    <a:graphic xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main">
                      <a:graphicData uri="http://schemas.openxmlformats.org/drawingml/2006/picture">
                        <pic:pic xmlns:pic="http://schemas.openxmlformats.org/drawingml/2006/picture">
                          <pic:nvPicPr><pic:cNvPr id="0" name="photo.jpg"/><pic:cNvPicPr/></pic:nvPicPr>
                          <pic:blipFill>
                            <a:blip r:embed="rId2" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"/>
                            <a:stretch><a:fillRect/></a:stretch>
                          </pic:blipFill>
                          <pic:spPr>
                            <a:xfrm><a:off x="0" y="0"/><a:ext cx="914400" cy="914400"/></a:xfrm>
                            <a:prstGeom prst="rect"><a:avLst/></a:prstGeom>
                          </pic:spPr>
                        </pic:pic>
                      </a:graphicData>
                    </a:graphic>
                  </wp:inline>
                </w:drawing>
              </w:r>
            </w:p>
        """.trimIndent()
    }

    private fun buildDocumentXml(
        profile: CvProfile,
        labels: com.example.i18n.CvDocumentStrings,
        primaryHex: String,
        accentHex: String,
        isRtl: Boolean,
        hasImage: Boolean
    ): String {
        val body = StringBuilder()
        if (hasImage) {
            body.append(imageParagraph(isRtl))
        }
        body.append(paragraph(profile.fullName.ifBlank { labels.untitledCandidate }, isRtl, sizeHalfPt = 40, bold = true, colorHex = primaryHex, spaceBefore = 0, spaceAfter = 40))
        if (profile.professionalTitle.isNotBlank()) {
            body.append(paragraph(profile.professionalTitle, isRtl, sizeHalfPt = 26, bold = true, colorHex = accentHex, spaceBefore = 0, spaceAfter = 60))
        }
        val contact = listOf(profile.phone, profile.email, profile.location).filter { it.isNotBlank() }.joinToString("  •  ")
        if (contact.isNotBlank()) {
            body.append(paragraph(contact, isRtl, sizeHalfPt = 20, colorHex = "475569", spaceBefore = 0, spaceAfter = 180, bottomBorderHex = accentHex))
        }

        if (profile.summary.isNotBlank()) {
            body.append(paragraph(labels.profileHeading, isRtl, sizeHalfPt = 24, bold = true, colorHex = primaryHex, spaceBefore = 160, spaceAfter = 60, bottomBorderHex = accentHex))
            body.append(paragraph(profile.summary, isRtl, sizeHalfPt = 21))
        }
        if (profile.experience.isNotEmpty()) {
            body.append(paragraph(labels.experienceHeading, isRtl, sizeHalfPt = 24, bold = true, colorHex = primaryHex, spaceBefore = 180, spaceAfter = 60, bottomBorderHex = accentHex))
            profile.experience.forEach { exp ->
                val periodStr = if (exp.isCurrent) "${exp.period} (${labels.presentLabel})".trim() else exp.period
                val head = listOf(exp.jobTitle, exp.company, exp.location, periodStr).filter { it.isNotBlank() }.joinToString(" — ")
                body.append(paragraph(head, isRtl, sizeHalfPt = 22, bold = true, colorHex = primaryHex, spaceAfter = 30))
                if (exp.description.isNotBlank()) {
                    body.append(paragraph(exp.description, isRtl, sizeHalfPt = 20, spaceAfter = 100))
                }
            }
        }
        if (profile.education.isNotEmpty()) {
            body.append(paragraph(labels.educationHeading, isRtl, sizeHalfPt = 24, bold = true, colorHex = primaryHex, spaceBefore = 180, spaceAfter = 60, bottomBorderHex = accentHex))
            profile.education.forEach { edu ->
                val head = listOf(edu.degree, edu.fieldOfStudy, edu.institution, edu.period).filter { it.isNotBlank() }.joinToString(" • ")
                body.append(paragraph(head, isRtl, sizeHalfPt = 21, bold = true, colorHex = primaryHex, spaceAfter = 30))
                if (edu.details.isNotBlank()) {
                    body.append(paragraph(edu.details, isRtl, sizeHalfPt = 20, colorHex = "475569", spaceAfter = 80))
                }
            }
        }
        if (profile.skills.isNotEmpty()) {
            body.append(paragraph(labels.skillsHeading, isRtl, sizeHalfPt = 24, bold = true, colorHex = primaryHex, spaceBefore = 180, spaceAfter = 60, bottomBorderHex = accentHex))
            val text = profile.skills.filter { it.name.isNotBlank() }.joinToString("  •  ") { it.name }
            body.append(paragraph(text, isRtl, sizeHalfPt = 21))
        }
        if (profile.languages.isNotEmpty()) {
            body.append(paragraph(labels.languagesHeading, isRtl, sizeHalfPt = 24, bold = true, colorHex = primaryHex, spaceBefore = 180, spaceAfter = 60, bottomBorderHex = accentHex))
            val text = profile.languages.filter { it.language.isNotBlank() }
                .joinToString("  •  ") { if (it.proficiency.isNotBlank()) "${it.language} (${it.proficiency})" else it.language }
            body.append(paragraph(text, isRtl, sizeHalfPt = 21))
        }
        if (profile.certificates.isNotEmpty()) {
            body.append(paragraph(labels.certificatesHeading, isRtl, sizeHalfPt = 24, bold = true, colorHex = primaryHex, spaceBefore = 180, spaceAfter = 60, bottomBorderHex = accentHex))
            profile.certificates.forEach { cert ->
                val text = listOf(cert.title, cert.issuer, cert.year).filter { it.isNotBlank() }.joinToString(" — ")
                body.append(paragraph("• $text", isRtl, sizeHalfPt = 20, spaceAfter = 40))
            }
        }
        if (profile.projects.isNotEmpty()) {
            body.append(paragraph(labels.projectsHeading, isRtl, sizeHalfPt = 24, bold = true, colorHex = primaryHex, spaceBefore = 180, spaceAfter = 60, bottomBorderHex = accentHex))
            profile.projects.forEach { proj ->
                val head = listOf(proj.title, proj.roleOrTech).filter { it.isNotBlank() }.joinToString(" — ")
                body.append(paragraph(head, isRtl, sizeHalfPt = 21, bold = true, colorHex = primaryHex, spaceAfter = 30))
                if (proj.description.isNotBlank()) body.append(paragraph(proj.description, isRtl, sizeHalfPt = 20, spaceAfter = 80))
            }
        }
        if (profile.achievements.isNotEmpty()) {
            body.append(paragraph(labels.achievementsHeading, isRtl, sizeHalfPt = 24, bold = true, colorHex = primaryHex, spaceBefore = 180, spaceAfter = 60, bottomBorderHex = accentHex))
            profile.achievements.forEach { ach ->
                val text = listOf(ach.title, ach.description).filter { it.isNotBlank() }.joinToString(": ")
                body.append(paragraph("• $text", isRtl, sizeHalfPt = 20, spaceAfter = 40))
            }
        }
        if (profile.volunteer.isNotEmpty()) {
            body.append(paragraph(labels.volunteerHeading, isRtl, sizeHalfPt = 24, bold = true, colorHex = primaryHex, spaceBefore = 180, spaceAfter = 60, bottomBorderHex = accentHex))
            profile.volunteer.forEach { vol ->
                val head = listOf(vol.role, vol.organization, vol.period).filter { it.isNotBlank() }.joinToString(" — ")
                body.append(paragraph(head, isRtl, sizeHalfPt = 21, bold = true, colorHex = primaryHex, spaceAfter = 30))
                if (vol.description.isNotBlank()) body.append(paragraph(vol.description, isRtl, sizeHalfPt = 20, spaceAfter = 80))
            }
        }
        if (profile.references.isNotEmpty()) {
            body.append(paragraph(labels.referencesHeading, isRtl, sizeHalfPt = 24, bold = true, colorHex = primaryHex, spaceBefore = 180, spaceAfter = 60, bottomBorderHex = accentHex))
            profile.references.forEach { ref ->
                val text = listOf(ref.name, ref.titleAndOrg, ref.contact).filter { it.isNotBlank() }.joinToString(" • ")
                body.append(paragraph("• $text", isRtl, sizeHalfPt = 20, spaceAfter = 40))
            }
        }
        if (profile.additionalInfo.isNotBlank()) {
            body.append(paragraph(labels.additionalInfoHeading, isRtl, sizeHalfPt = 24, bold = true, colorHex = primaryHex, spaceBefore = 180, spaceAfter = 60, bottomBorderHex = accentHex))
            body.append(paragraph(profile.additionalInfo, isRtl, sizeHalfPt = 20))
        }

        val sectBidi = if (isRtl) "<w:bidi/>" else ""
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"
            xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <w:body>
    $body
    <w:sectPr>
      $sectBidi
      <w:pgSz w:w="11906" w:h="16838"/>
      <w:pgMar w:top="850" w:right="850" w:bottom="850" w:left="850"/>
    </w:sectPr>
  </w:body>
</w:document>"""
    }

    private fun contentTypesXml(hasImage: Boolean): String {
        val imgType = if (hasImage) """<Default Extension="jpg" ContentType="image/jpeg"/>""" else ""
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  $imgType
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
  <Override PartName="/word/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml"/>
</Types>"""
    }

    private fun rootRelsXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>"""

    private fun documentRelsXml(hasImage: Boolean): String {
        val imgRel = if (hasImage) """<Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/image" Target="media/photo.jpg"/>""" else ""
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
  $imgRel
</Relationships>"""
    }

    private fun stylesXml(primaryHex: String, isRtl: Boolean): String {
        val bidi = if (isRtl) "<w:bidi/>" else ""
        val font = if (isRtl) "Arial" else "Calibri"
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:styles xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:docDefaults>
    <w:rPrDefault>
      <w:rPr>
        <w:rFonts w:ascii="$font" w:hAnsi="$font" w:cs="$font"/>
        <w:color w:val="1E293B"/>
      </w:rPr>
    </w:rPrDefault>
    <w:pPrDefault><w:pPr>$bidi</w:pPr></w:pPrDefault>
  </w:docDefaults>
</w:styles>"""
    }
}
