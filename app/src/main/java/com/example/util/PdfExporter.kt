package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.ClinicalNoteEntity
import com.example.data.ConsentRecordEntity
import com.example.data.PatientEntity
import com.example.data.ProcedureEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExporter {

    private const val TAG = "PdfExporter"

    // Page A4 Dimensions in PostScript points (72 points/inch)
    private const val PAGE_WIDTH = 595 // 8.27 inches * 72
    private const val PAGE_HEIGHT = 842 // 11.69 inches * 72
    private const val MARGIN = 36 // 0.5 inch margin

    /**
     * Generates a PDF for a single Clinical Note or Admission Note.
     */
    fun exportClinicalNotePdf(
        context: Context,
        note: ClinicalNoteEntity,
        patient: PatientEntity?
    ): File? {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        var currentY = drawHeader(
            canvas = canvas,
            docTitle = note.noteType.uppercase(Locale.ROOT) + " - " + note.title,
            patient = patient,
            ipNumber = note.ipNumber,
            patientName = note.patientName,
            doctorName = note.authorDoctor,
            dateStr = "${note.date} ${note.time}".trim()
        )

        currentY = drawBodyContent(canvas, note.content, currentY)

        drawFooter(canvas, 1, 1, note.authorDoctor)

        document.finishPage(page)

        val fileName = "Clinical_Note_${note.ipNumber.replace("/", "_")}_${System.currentTimeMillis()}.pdf"
        val pdfFile = saveDocument(context, document, fileName)
        return pdfFile
    }

    /**
     * Generates a PDF Discharge Summary for a patient.
     */
    fun exportDischargeSummaryPdf(
        context: Context,
        patient: PatientEntity,
        clinicalNotes: List<ClinicalNoteEntity>,
        procedures: List<ProcedureEntity>,
        dischargeAdviceOverride: String = ""
    ): File? {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        val dateToday = SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).format(Date())

        var currentY = drawHeader(
            canvas = canvas,
            docTitle = "PATIENT DISCHARGE SUMMARY",
            patient = patient,
            ipNumber = patient.ipNumber,
            patientName = patient.name,
            doctorName = patient.juniorResident,
            dateStr = dateToday
        )

        val summaryText = StringBuilder().apply {
            append("1. DIAGNOSIS ON ADMISSION:\n")
            append("${patient.diagnosis}\n\n")

            append("2. ADMISSION & DISCHARGE DETAILS:\n")
            append("• Admission Date: ${patient.admissionDate}\n")
            append("• Discharge Date: $dateToday\n")
            append("• Ward / Bed: ${patient.wardBed}\n")
            append("• Status at Discharge: ${patient.status.uppercase(Locale.ROOT)}\n\n")

            append("3. SURGICAL PROCEDURES PERFORMED:\n")
            if (procedures.isEmpty()) {
                append("Conservative medical management / No operative procedure performed.\n\n")
            } else {
                procedures.forEachIndexed { idx, proc ->
                    append("${idx + 1}. ${proc.procedureName}\n")
                    append("   Performed By: ${proc.performedBy} | Anesthesia: ${proc.anesthesia}\n")
                    append("   Indication: ${proc.indication}\n")
                    if (proc.notes.isNotBlank()) append("   Notes: ${proc.notes}\n")
                }
                append("\n")
            }

            append("4. CLINICAL COURSE & HOSPITAL SUMMARY:\n")
            if (clinicalNotes.isEmpty()) {
                append("Patient was admitted and evaluated by Department of General Surgery (Unit S-IV). Systemic vitals remained stable throughout hospital stay.\n\n")
            } else {
                clinicalNotes.take(3).forEach { note ->
                    append("• [${note.noteType}] ${note.title}:\n")
                    append("  ${note.content.take(250)}...\n")
                }
                append("\n")
            }

            append("5. DISCHARGE ADVICE & MEDICATIONS:\n")
            val adviceText = dischargeAdviceOverride.ifBlank {
                "1. Tab. Paracetamol 650mg TDS x 5 days\n2. Tab. Pantoprazole 40mg OD (Before food) x 7 days\n3. Cap. Amoxicillin+Clavulanate 625mg BD x 5 days\n4. Clean and sterile dressing every 48 hours.\n5. High protein, soft diet as tolerated."
            }
            append("$adviceText\n\n")

            append("6. FOLLOW-UP ADVICE:\n")
            append("• Review in Surgical OPD (Room 12, S-IV) after 7 days on Next Tuesday.\n")
            append("• Emergency Warning Signs: Severe pain, fever (>100°F), wound discharge, or vomiting -> Report immediately to Surgery Casualty.")
        }.toString()

        currentY = drawBodyContent(canvas, summaryText, currentY)

        drawFooter(canvas, 1, 1, patient.juniorResident, consultantName = patient.consultant)

        document.finishPage(page)

        val fileName = "Discharge_Summary_${patient.ipNumber.replace("/", "_")}_${System.currentTimeMillis()}.pdf"
        val pdfFile = saveDocument(context, document, fileName)
        return pdfFile
    }

    /**
     * Generates a PDF for a Surgical Operative Note.
     */
    fun exportProcedureNotePdf(
        context: Context,
        procedure: ProcedureEntity,
        patient: PatientEntity?
    ): File? {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        var currentY = drawHeader(
            canvas = canvas,
            docTitle = "SURGICAL OPERATIVE NOTE",
            patient = patient,
            ipNumber = procedure.ipNumber,
            patientName = procedure.patientName,
            doctorName = procedure.performedBy,
            dateStr = procedure.date
        )

        val procText = StringBuilder().apply {
            append("PROCEDURE TITLE: ${procedure.procedureName}\n")
            append("PERFORMED BY: ${procedure.performedBy}\n")
            append("ANESTHESIA TYPE: ${procedure.anesthesia}\n")
            append("INDICATION: ${procedure.indication}\n\n")
            append("OPERATIVE FINDINGS & STEPS:\n")
            append(procedure.notes.ifBlank { "Standard surgical technique executed without intraoperative complications." })
        }.toString()

        currentY = drawBodyContent(canvas, procText, currentY)

        drawFooter(canvas, 1, 1, procedure.performedBy)

        document.finishPage(page)

        val fileName = "Operative_Note_${procedure.ipNumber.replace("/", "_")}_${System.currentTimeMillis()}.pdf"
        val pdfFile = saveDocument(context, document, fileName)
        return pdfFile
    }

    /**
     * Generates a PDF for Informed Consent Record.
     */
    fun exportConsentPdf(
        context: Context,
        consent: ConsentRecordEntity,
        patient: PatientEntity?
    ): File? {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        var currentY = drawHeader(
            canvas = canvas,
            docTitle = "INFORMED SURGICAL CONSENT RECORD",
            patient = patient,
            ipNumber = consent.ipNumber,
            patientName = consent.patientName,
            doctorName = consent.doctorInCharge,
            dateStr = consent.date
        )

        val consentText = StringBuilder().apply {
            append("CONSENT TYPE: ${consent.consentType}\n")
            append("EXPLAINING SURGEON: ${consent.doctorInCharge}\n")
            append("WITNESS NAME: ${consent.witnessName}\n\n")
            append("EXPLAINED RISK FACTORS & COMPLICATIONS:\n")
            append("${consent.riskFactorsDisclosed}\n\n")
            append("DECLARATION OF INFORMED CONSENT:\n")
            append("I, the patient/relative, hereby confirm that the nature of the surgical procedure, anesthesia risks, alternative treatment options, and potential complications have been thoroughly explained to me in my primary language (Tamil/English) by the medical team. I voluntarily give my informed consent for the operation and emergency interventions if required during surgery.")
        }.toString()

        currentY = drawBodyContent(canvas, consentText, currentY)

        drawFooter(canvas, 1, 1, consent.doctorInCharge)

        document.finishPage(page)

        val fileName = "Consent_${consent.ipNumber.replace("/", "_")}_${System.currentTimeMillis()}.pdf"
        val pdfFile = saveDocument(context, document, fileName)
        return pdfFile
    }

    private fun drawHeader(
        canvas: Canvas,
        docTitle: String,
        patient: PatientEntity?,
        ipNumber: String,
        patientName: String,
        doctorName: String,
        dateStr: String
    ): Float {
        var y = MARGIN.toFloat() + 20

        // Header Background Banner
        val headerBg = Paint().apply {
            color = Color.parseColor("#0B2545") // Navy Blue
            style = Paint.Style.FILL
        }
        canvas.drawRect(RectF(MARGIN.toFloat(), y - 15, (PAGE_WIDTH - MARGIN).toFloat(), y + 65), headerBg)

        // Hospital Name
        val titlePaint = TextPaint().apply {
            color = Color.WHITE
            textSize = 14f
            isFakeBoldText = true
            isAntiAlias = true
        }
        canvas.drawText("GOVT THENI MEDICAL COLLEGE & HOSPITAL", MARGIN + 12f, y + 8, titlePaint)

        // Department
        val deptPaint = TextPaint().apply {
            color = Color.parseColor("#E0F2FE")
            textSize = 10f
            isAntiAlias = true
        }
        canvas.drawText("DEPARTMENT OF GENERAL SURGERY – UNIT S-IV | THENI, TAMIL NADU", MARGIN + 12f, y + 26, deptPaint)

        // Doc Title in banner
        val docTypePaint = TextPaint().apply {
            color = Color.parseColor("#FFC107") // Amber
            textSize = 11f
            isFakeBoldText = true
            isAntiAlias = true
        }
        canvas.drawText(docTitle.uppercase(Locale.ROOT), MARGIN + 12f, y + 46, docTypePaint)

        y += 85

        // Patient Metadata Table Box
        val boxPaint = Paint().apply {
            color = Color.parseColor("#F1F5F9")
            style = Paint.Style.FILL
        }
        val strokePaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(RectF(MARGIN.toFloat(), y, (PAGE_WIDTH - MARGIN).toFloat(), y + 80), 8f, 8f, boxPaint)
        canvas.drawRoundRect(RectF(MARGIN.toFloat(), y, (PAGE_WIDTH - MARGIN).toFloat(), y + 80), 8f, 8f, strokePaint)

        val metaPaint = TextPaint().apply {
            color = Color.parseColor("#1E293B")
            textSize = 9.5f
            isAntiAlias = true
        }
        val metaBold = TextPaint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 9.5f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val col1X = MARGIN + 12f
        val col2X = MARGIN + 280f

        canvas.drawText("Patient Name: ", col1X, y + 20, metaBold)
        canvas.drawText(patientName, col1X + 75, y + 20, metaPaint)

        canvas.drawText("IP Number: ", col2X, y + 20, metaBold)
        canvas.drawText(ipNumber, col2X + 65, y + 20, metaPaint)

        canvas.drawText("Age / Sex: ", col1X, y + 40, metaBold)
        val ageSex = if (patient != null) "${patient.age} Y / ${patient.gender}" else "N/A"
        canvas.drawText(ageSex, col1X + 75, y + 40, metaPaint)

        canvas.drawText("Ward / Bed: ", col2X, y + 40, metaBold)
        val wardBed = patient?.wardBed ?: "Ward S-IV"
        canvas.drawText(wardBed, col2X + 65, y + 40, metaPaint)

        canvas.drawText("Consultant: ", col1X, y + 60, metaBold)
        val consultant = patient?.consultant ?: "Dr. S. K. Rajan (HOD)"
        canvas.drawText(consultant, col1X + 75, y + 60, metaPaint)

        canvas.drawText("Date: ", col2X, y + 60, metaBold)
        canvas.drawText(dateStr, col2X + 65, y + 60, metaPaint)

        return y + 95
    }

    private fun drawBodyContent(canvas: Canvas, text: String, startY: Float): Float {
        var y = startY
        val textPaint = TextPaint().apply {
            color = Color.parseColor("#1E293B")
            textSize = 9f
            isAntiAlias = true
        }

        val contentWidth = PAGE_WIDTH - (MARGIN * 2)

        val staticLayout = StaticLayout.Builder.obtain(
            text, 0, text.length, textPaint, contentWidth
        )
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2f, 1.15f)
            .setIncludePad(true)
            .build()

        canvas.save()
        canvas.translate(MARGIN.toFloat(), y)
        staticLayout.draw(canvas)
        canvas.restore()

        y += staticLayout.height + 20
        return y
    }

    private fun drawFooter(
        canvas: Canvas,
        pageNumber: Int,
        totalPages: Int,
        doctorName: String,
        consultantName: String = "Dr. S. K. Rajan (HOD)"
    ) {
        val footerY = PAGE_HEIGHT - MARGIN.toFloat() - 50

        val linePaint = Paint().apply {
            color = Color.parseColor("#94A3B8")
            strokeWidth = 1f
        }
        canvas.drawLine(MARGIN.toFloat(), footerY, (PAGE_WIDTH - MARGIN).toFloat(), footerY, linePaint)

        val sigTitle = TextPaint().apply {
            color = Color.parseColor("#334155")
            textSize = 9f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val sigSub = TextPaint().apply {
            color = Color.parseColor("#64748B")
            textSize = 8f
            isAntiAlias = true
        }

        val leftSigX = MARGIN + 20f
        val rightSigX = PAGE_WIDTH - MARGIN - 180f

        canvas.drawText("________________________", leftSigX, footerY + 25, sigSub)
        canvas.drawText(doctorName, leftSigX, footerY + 38, sigTitle)
        canvas.drawText("Junior Resident (JR-2), Unit S-IV", leftSigX, footerY + 48, sigSub)

        canvas.drawText("________________________", rightSigX, footerY + 25, sigSub)
        canvas.drawText(consultantName, rightSigX, footerY + 38, sigTitle)
        canvas.drawText("Senior Consultant / Unit Chief", rightSigX, footerY + 48, sigSub)

        val pagePaint = TextPaint().apply {
            color = Color.parseColor("#94A3B8")
            textSize = 8f
            isAntiAlias = true
        }
        val pageStr = "Page $pageNumber of $totalPages | Official Hospital Record - TMCH General Surgery"
        canvas.drawText(pageStr, MARGIN + 120f, PAGE_HEIGHT - MARGIN + 10f, pagePaint)
    }

    private fun saveDocument(context: Context, document: PdfDocument, fileName: String): File? {
        return try {
            val docsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                ?: context.filesDir
            if (!docsDir.exists()) docsDir.mkdirs()

            val file = File(docsDir, fileName)
            FileOutputStream(file).use { out ->
                document.writeTo(out)
            }
            document.close()
            Log.d(TAG, "Successfully generated PDF at: ${file.absolutePath}")
            file
        } catch (e: Exception) {
            Log.e(TAG, "Failed to write PDF file: ${e.message}", e)
            document.close()
            null
        }
    }

    /**
     * Helper to open or share a generated PDF file using an Android Intent.
     */
    fun openPdfFile(context: Context, file: File) {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            val chooser = Intent.createChooser(intent, "Open Patient PDF Record")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            Log.e(TAG, "Unable to open PDF viewer intent: ${e.message}")
            Toast.makeText(context, "PDF saved to Documents: ${file.name}", Toast.LENGTH_LONG).show()
        }
    }
}
