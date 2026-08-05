package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.ui.platform.LocalContext
import com.example.util.PdfExporter
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Warning
import com.example.data.SurgicalGuide
import com.example.data.SurgicalKnowledgeGuide
import com.example.data.PatientEntity
import com.example.data.ClinicalNoteEntity
import com.example.data.ProcedureEntity
import com.example.data.ConsentRecordEntity
import java.io.File
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.TamilProcedureTemplates
import com.example.ui.components.ConsentCard
import com.example.ui.components.NoteCard
import com.example.ui.components.ProcedureCard
import com.example.ui.components.SurgicalHeader
import com.example.ui.theme.Amber500
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Navy800
import com.example.ui.theme.Teal600
import com.example.ui.viewmodel.DocViewModel

@Composable
fun AdmissionNotesModule(
    viewModel: DocViewModel
) {
    val activePatients by viewModel.activePatients.collectAsState()
    val allNotes by viewModel.allNotes.collectAsState()
    val admissionNotes = allNotes.filter { it.noteType == "Admission Note" }

    // Patient selector state
    var selectedPatient by remember { mutableStateOf<PatientEntity?>(viewModel.selectedPatient.value) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    // Section 2: Chief Complaints
    var chiefComplaints by remember {
        mutableStateOf("Acute pain in right lower abdomen for 2 days, accompanied by low grade fever and nausea.")
    }

    // Section 3: History of Present Illness
    var hpi by remember {
        mutableStateOf("Patient was apparently well 2 days ago when he developed acute onset right iliac fossa pain. Pain was initially periumbilical and shifted to RIF. Continuous, dull aching, aggravated by coughing and movement. Associated with 2 episodes of non-bilious vomiting and anorexia.")
    }

    // Section 4: Past History (Checkboxes)
    var pastDiabetes by remember { mutableStateOf(false) }
    var pastHypertension by remember { mutableStateOf(false) }
    var pastCAD by remember { mutableStateOf(false) }
    var pastCKD by remember { mutableStateOf(false) }
    var pastCOPD by remember { mutableStateOf(false) }
    var pastAsthma by remember { mutableStateOf(false) }
    var pastTB by remember { mutableStateOf(false) }
    var pastMalignancy by remember { mutableStateOf(false) }
    var pastPrevSurgery by remember { mutableStateOf(false) }
    var pastOthers by remember { mutableStateOf("") }

    // Section 5: Personal History
    var smoking by remember { mutableStateOf("Non-Smoker") }
    var alcohol by remember { mutableStateOf("Non-Alcoholic") }
    var tobacco by remember { mutableStateOf("Nil") }
    var diet by remember { mutableStateOf("Mixed") }
    var bowel by remember { mutableStateOf("Regular") }
    var bladder by remember { mutableStateOf("Regular") }

    // Section 6: Drug History
    var drugHistory by remember { mutableStateOf("No regular chronic medications. Took Tab Paracetamol 650mg OTC yesterday.") }

    // Section 7: Allergy History
    var allergyHistory by remember { mutableStateOf("No Known Drug Allergies (NKDA)") }

    // Section 8: General Examination & Vitals
    var pulse by remember { mutableStateOf("84") }
    var bp by remember { mutableStateOf("120/80") }
    var rr by remember { mutableStateOf("18") }
    var temp by remember { mutableStateOf("99.2") }
    var spo2 by remember { mutableStateOf("98") }
    var heightCm by remember { mutableStateOf("168") }
    var weightKg by remember { mutableStateOf("65") }

    // Auto-calculate BMI
    val heightM = (heightCm.toFloatOrNull() ?: 0f) / 100f
    val weightVal = weightKg.toFloatOrNull() ?: 0f
    val bmi = if (heightM > 0f && weightVal > 0f) {
        String.format("%.1f", weightVal / (heightM * heightM))
    } else "N/A"

    // Section 9: Systemic Examination
    var cvs by remember { mutableStateOf("S1 S2 heard, no murmur") }
    var rs by remember { mutableStateOf("NVBS, bilateral clear, no crepitations") }
    var cns by remember { mutableStateOf("Conscious, oriented to T/P/P, GCS 15/15") }
    var perAbdomen by remember { mutableStateOf("Soft, localized tenderness in Right Iliac Fossa at McBurney's point. Rebound tenderness (+). No generalized rigidity. Bowel sounds present.") }

    // Section 10: Local Examination
    var localExam by remember { mutableStateOf("McBurney's point tenderness (+), Rovsing's sign (+), Dunphy's sign (cough tenderness) (+). PR Exam: Tenderness in right pelvic peritoneal pouch.") }

    // Section 11: Pre-Op Investigations
    var cbc by remember { mutableStateOf("Hb: 13.2 g/dL, TC: 14,800 /cu.mm (N 84%), Platelets: 2.6 L") }
    var rft by remember { mutableStateOf("Urea: 22 mg/dL, Creatinine: 0.8 mg/dL") }
    var lft by remember { mutableStateOf("Total Bilirubin: 0.8 mg/dL, SGOT: 26 U/L, SGPT: 30 U/L") }
    var electrolytes by remember { mutableStateOf("Na+: 139 mEq/L, K+: 4.2 mEq/L, Cl-: 101 mEq/L") }
    var ptInr by remember { mutableStateOf("PT: 12.8s, INR: 1.04") }
    var bloodSugar by remember { mutableStateOf("RBS: 114 mg/dL") }
    var ecg by remember { mutableStateOf("Normal Sinus Rhythm, HR 84/min") }
    var xray by remember { mutableStateOf("CXR: Clear. Erect Abdomen X-ray: No free air under diaphragm.") }
    var usg by remember { mutableStateOf("USG Abdomen & Pelvis: Blind-ending aperistaltic non-compressible tubular lesion in RIF measuring 8.4mm with periappendiceal fat stranding. Features of Acute Appendicitis.") }
    var ctScan by remember { mutableStateOf("Not indicated / Pending") }
    var mriScan by remember { mutableStateOf("Not indicated") }

    // Section 12: Provisional Diagnosis
    var provisionalDiag by remember { mutableStateOf("Acute Appendicitis") }

    // Section 13: Differential Diagnosis
    var differentialDiag by remember { mutableStateOf("Right Ureteric Colic, Mesenteric Adenitis, Meckel's Diverticulitis, Acute Ileitis") }

    // Section 14: Initial Management Plan
    var managementPlan by remember { mutableStateOf("1. Keep NPO (Nil Per Os) with continuous IV Fluid RL @ 100 ml/hr\n2. Inj. Cefotaxime 1g IV BD\n3. Inj. Metronidazole 500mg IV TDS\n4. Inj. Pantoprazole 40mg IV OD\n5. Inj. Tramadol 50mg IV in 100ml NS SOW\n6. High Risk Surgical Consent & Emergency Anaesthesia Clearance\n7. Prepare for Emergency Open / Laparoscopic Appendectomy") }

    // UI State
    val context = LocalContext.current
    var showPrintDialog by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var saveSuccessMessage by remember { mutableStateOf<String?>(null) }

    // Draft & Auto-Save State
    var draftNoteId by remember { mutableStateOf(0) }
    var lastSavedTime by remember { mutableStateOf<String?>(null) }
    var isAutoSaving by remember { mutableStateOf(false) }

    // Build complete note payload
    fun buildFullNoteContent(): String {
        val p = selectedPatient
        val pastList = mutableListOf<String>().apply {
            if (pastDiabetes) add("Diabetes Mellitus")
            if (pastHypertension) add("Hypertension")
            if (pastCAD) add("CAD")
            if (pastCKD) add("CKD")
            if (pastCOPD) add("COPD")
            if (pastAsthma) add("Asthma")
            if (pastTB) add("Tuberculosis")
            if (pastMalignancy) add("Malignancy")
            if (pastPrevSurgery) add("Previous Surgery")
            if (pastOthers.isNotBlank()) add(pastOthers)
        }
        val pastStr = if (pastList.isEmpty()) "Nil Significant" else pastList.joinToString(", ")

        return """
            === SU-IV SURGICAL ADMISSION NOTE ===
            HOSPITAL: Govt Theni Medical College & Hospital (Department of General Surgery)
            DOCTOR / JR: ${p?.juniorResident ?: viewModel.loggedInUser.value}
            
            1. PATIENT DEMOGRAPHICS (READ ONLY)
            - UHID: ${p?.let { "UHID-TMCH-${it.id + 1000}" } ?: "N/A"}
            - IP Number: ${p?.ipNumber ?: "N/A"}
            - Name: ${p?.name ?: "N/A"}
            - Age/Sex: ${p?.age ?: "N/A"} Y / ${p?.gender ?: "N/A"}
            - Ward / Bed: ${p?.wardBed ?: "N/A"}
            - Consultant: ${p?.consultant ?: "Dr. S. K. Rajan (HOD)"}
            - Junior Resident: ${p?.juniorResident ?: viewModel.loggedInUser.value}
            
            2. CHIEF COMPLAINTS:
            $chiefComplaints
            
            3. HISTORY OF PRESENT ILLNESS (HPI):
            $hpi
            
            4. PAST HISTORY:
            $pastStr
            
            5. PERSONAL HISTORY:
            Smoking: $smoking | Alcohol: $alcohol | Tobacco: $tobacco
            Diet: $diet | Bowel: $bowel | Bladder: $bladder
            
            6. DRUG HISTORY:
            $drugHistory
            
            7. ALLERGY HISTORY:
            $allergyHistory
            
            8. GENERAL EXAMINATION & VITALS:
            Pulse: $pulse bpm | BP: $bp mmHg | RR: $rr /min | Temp: $temp °F | SpO2: $spo2 %
            Height: $heightCm cm | Weight: $weightKg kg | BMI: $bmi kg/m²
            
            9. SYSTEMIC EXAMINATION:
            CVS: $cvs
            RS: $rs
            CNS: $cns
            Per Abdomen: $perAbdomen
            
            10. LOCAL EXAMINATION:
            $localExam
            
            11. INVESTIGATIONS:
            CBC: $cbc
            RFT: $rft | LFT: $lft
            Electrolytes: $electrolytes | PT/INR: $ptInr
            RBS: $bloodSugar | ECG: $ecg | CXR: $xray
            USG: $usg
            CT: $ctScan | MRI: $mriScan
            
            12. PROVISIONAL DIAGNOSIS:
            $provisionalDiag
            
            13. DIFFERENTIAL DIAGNOSIS:
            $differentialDiag
            
            14. INITIAL MANAGEMENT PLAN:
            $managementPlan
        """.trimIndent()
    }

    // Auto-Restore existing draft for selected patient
    LaunchedEffect(selectedPatient, allNotes) {
        val p = selectedPatient
        if (p != null) {
            val existingDraft = allNotes.firstOrNull {
                it.patientId == p.id && it.noteType == "Admission Note" && it.status == "Draft"
            }
            if (existingDraft != null && draftNoteId == 0) {
                draftNoteId = existingDraft.id
                lastSavedTime = "${existingDraft.time} (Restored)"
            }
        }
    }

    // Periodic Auto-Save Mechanism
    LaunchedEffect(
        selectedPatient, chiefComplaints, hpi, pastDiabetes, pastHypertension, pastCAD, pastCKD,
        pastCOPD, pastAsthma, pastTB, pastMalignancy, pastPrevSurgery, pastOthers, smoking, alcohol,
        tobacco, diet, bowel, bladder, drugHistory, allergyHistory, pulse, bp, rr, temp, spo2,
        heightCm, weightKg, cvs, rs, cns, perAbdomen, localExam, cbc, rft, lft, electrolytes,
        ptInr, bloodSugar, ecg, xray, usg, ctScan, mriScan, provisionalDiag, differentialDiag, managementPlan
    ) {
        val p = selectedPatient
        if (p != null) {
            // Debounce 4 seconds before saving draft to avoid rapid DB writes while typing
            delay(4000L)
            isAutoSaving = true
            val fullContent = buildFullNoteContent()
            viewModel.saveDraftNote(
                draftId = draftNoteId,
                patientId = p.id,
                ipNumber = p.ipNumber,
                patientName = p.name,
                noteType = "Admission Note",
                title = "Draft Admission Note: ${provisionalDiag.ifBlank { "Unspecified" }}",
                content = fullContent
            ) { generatedId ->
                draftNoteId = generatedId
                isAutoSaving = false
                val formatter = SimpleDateFormat("hh:mm:ss a", Locale.getDefault())
                lastSavedTime = formatter.format(Date())
            }
        }
    }

    // Auto-populate when selecting patient
    fun applyPatientTemplate(p: PatientEntity) {
        selectedPatient = p
        provisionalDiag = p.diagnosis
        if (p.diagnosis.contains("Hernia", ignoreCase = true)) {
            chiefComplaints = "Swelling in right groin for 6 months, increased on standing & coughing"
            hpi = "Patient noticed swelling in right groin which appears on straining/walking and reduces on lying flat. Associated with dull aching discomfort."
            perAbdomen = "Soft, non-tender. Right inguinal region shows 4x3 cm reducible swelling."
            localExam = "Right Inguinal Swelling: Expansile cough impulse (+), reducible, lies above & medial to pubic tubercle. Deep ring occlusion test: Indirect hernia."
            usg = "USG Scrotum & Groin: Defect in deep ring with omental sac. No strangulation."
            managementPlan = "1. Pre-op routine investigations & PAC clearance\n2. Elective Right Inguinal Hernioplasty with Polypropylene Mesh\n3. Surgical Informed Consent & Bowel prep"
        } else if (p.diagnosis.contains("Cholecyst", ignoreCase = true) || p.diagnosis.contains("Gallbladder", ignoreCase = true)) {
            chiefComplaints = "Right upper quadrant abdominal pain for 3 days, aggravated after fatty meals"
            hpi = "Recurrent episodes of right hypochondrial pain radiating to right scapular region with nausea and fullness."
            perAbdomen = "Soft, Right Hypochondrium tenderness (+). Murphy's sign (+)."
            localExam = "Tenderness over Murphy's point. No palpable mass or jaundice."
            usg = "USG Abdomen: Distended Gallbladder, wall thickness 4.2mm, multiple acoustic shadowing calculi, pericholecystic fluid."
            managementPlan = "1. Conservative IV fluid therapy & NPO\n2. Inj. Cefoperazone + Sulbactam 1.5g IV BD\n3. LFT monitoring\n4. Planned Laparoscopic Cholecystectomy"
        } else if (p.diagnosis.contains("Abscess", ignoreCase = true)) {
            chiefComplaints = "Painful throbbing swelling over thigh/back for 4 days with fever"
            hpi = "Swelling noticed 4 days ago, rapidly increasing in size with severe throbbing pain, localized warmth, and fever."
            perAbdomen = "Soft, non-tender."
            localExam = "Localized erythematous tender swelling 5x4 cm, central fluctuation (+), local warmth (+)."
            usg = "USG Soft Tissue: Liquefied hypoechoic collection 30cc in subcutaneous plane."
            managementPlan = "1. Immediate Incision & Drainage under Local / Short GA\n2. Pus culture swab & Gram stain\n3. Daily dressing with Betadine & Inj. Amoxiclav 1.2g IV BD"
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("admission_notes_module"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title Header
        item {
            SurgicalHeader(
                title = "Admission Note Module",
                subtitle = "SU-IV – S-IV JR Documentation System • Department of General Surgery"
            )
        }

        // Live Status Banner
        item {
            Surface(
                color = if (isAutoSaving) Teal600.copy(alpha = 0.2f) else Emerald500.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (isAutoSaving) Teal600 else Emerald500)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                isAutoSaving -> "Auto-Saving Draft to Room DB..."
                                lastSavedTime != null -> "Draft Auto-Saved to Room DB ($lastSavedTime)"
                                else -> "Auto-Save Active (Room DB)"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Teal600
                        )
                    }
                    Text(
                        text = if (draftNoteId != 0) "Draft ID #$draftNoteId" else "14 Structured Sections Active",
                        style = MaterialTheme.typography.labelSmall,
                        color = Navy800
                    )
                }
            }
        }

        // SECTION 1: Patient Information (Read Only)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "1. Patient Information (Read Only)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Navy800
                        )
                        Surface(
                            color = Navy800.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "Auto-Fetched",
                                style = MaterialTheme.typography.labelSmall,
                                color = Navy800,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Select Patient from Registration Census:", style = MaterialTheme.typography.labelSmall)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { dropdownExpanded = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("adm_select_patient_btn")
                        ) {
                            Text(
                                text = selectedPatient?.let { "${it.name} (${it.ipNumber}) - Bed ${it.wardBed}" }
                                    ?: "Select Registered Patient...",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        DropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            activePatients.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text("${p.name} (${p.ipNumber}) - Bed ${p.wardBed} [${p.diagnosis}]") },
                                    onClick = {
                                        applyPatientTemplate(p)
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Read-only Patient Grid
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("UHID", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text(
                                        text = selectedPatient?.let { "UHID-TMCH-${it.id + 1000}" } ?: "UHID-TMCH-1002",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Navy800
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("IP Number", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text(
                                        text = selectedPatient?.ipNumber ?: "IP-2026-4892",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Teal600
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Patient Name", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text(
                                        text = selectedPatient?.name ?: "M. Shanmugam",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Age / Sex", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text(
                                        text = selectedPatient?.let { "${it.age} Y / ${it.gender}" } ?: "34 Y / Male",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Ward / Bed", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text(
                                        text = selectedPatient?.wardBed ?: "Male Surgical Ward - Bed 14",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Consultant", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text(
                                        text = selectedPatient?.consultant ?: "Dr. S. K. Rajan (HOD)",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Junior Resident (JR):", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Text(
                                text = selectedPatient?.juniorResident ?: viewModel.loggedInUser.value,
                                style = MaterialTheme.typography.bodySmall,
                                color = Teal600,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // SECTION 2 & 3: Chief Complaints & HPI
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "2. Chief Complaints & 3. History of Present Illness",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Navy800
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Quick Surgical Templates:", style = MaterialTheme.typography.labelSmall)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            FilterChip(
                                selected = chiefComplaints.contains("Right iliac fossa"),
                                onClick = {
                                    chiefComplaints = "Right iliac fossa pain x 2 days with nausea and fever"
                                    hpi = "Acute pain shifting from periumbilical to right iliac fossa, aggravated by coughing, associated with nausea & 2 episodes of vomiting."
                                    provisionalDiag = "Acute Appendicitis"
                                },
                                label = { Text("Acute RIF Pain (Appendicitis)") },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Teal600, selectedLabelColor = Color.White)
                            )
                        }
                        item {
                            FilterChip(
                                selected = chiefComplaints.contains("Right upper quadrant"),
                                onClick = {
                                    chiefComplaints = "Right upper quadrant abdominal pain x 3 days after fatty food"
                                    hpi = "Severe colicky right hypochondrial pain radiating to right shoulder, postprandial nausea, and mild fever."
                                    provisionalDiag = "Acute Cholecystitis"
                                },
                                label = { Text("RUQ Pain (Cholecystitis)") },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Teal600, selectedLabelColor = Color.White)
                            )
                        }
                        item {
                            FilterChip(
                                selected = chiefComplaints.contains("groin"),
                                onClick = {
                                    chiefComplaints = "Right groin swelling x 6 months, painful on coughing"
                                    hpi = "Swelling in right groin increasing on standing/straining and completely reducing on lying down."
                                    provisionalDiag = "Right Inguinal Hernia"
                                },
                                label = { Text("Groin Swelling (Hernia)") },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Teal600, selectedLabelColor = Color.White)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = chiefComplaints,
                        onValueChange = { chiefComplaints = it },
                        label = { Text("Chief Complaints (Multi-line)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp)
                            .testTag("adm_chief_complaints_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = hpi,
                        onValueChange = { hpi = it },
                        label = { Text("History of Present Illness (HPI)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .testTag("adm_hpi_input")
                    )
                }
            }
        }

        // SECTION 4: Past History (Checkboxes)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "4. Past History",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Navy800
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val checkItems = listOf(
                        Pair("Diabetes", pastDiabetes to { v: Boolean -> pastDiabetes = v }),
                        Pair("Hypertension", pastHypertension to { v: Boolean -> pastHypertension = v }),
                        Pair("CAD", pastCAD to { v: Boolean -> pastCAD = v }),
                        Pair("CKD", pastCKD to { v: Boolean -> pastCKD = v }),
                        Pair("COPD", pastCOPD to { v: Boolean -> pastCOPD = v }),
                        Pair("Asthma", pastAsthma to { v: Boolean -> pastAsthma = v }),
                        Pair("Tuberculosis", pastTB to { v: Boolean -> pastTB = v }),
                        Pair("Malignancy", pastMalignancy to { v: Boolean -> pastMalignancy = v }),
                        Pair("Previous Surgery", pastPrevSurgery to { v: Boolean -> pastPrevSurgery = v })
                    )

                    Column {
                        checkItems.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                rowItems.forEach { (label, stateTuple) ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { stateTuple.second(!stateTuple.first) }
                                    ) {
                                        Checkbox(
                                            checked = stateTuple.first,
                                            onCheckedChange = { stateTuple.second(it) },
                                            colors = CheckboxDefaults.colors(checkedColor = Teal600)
                                        )
                                        Text(text = label, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = pastOthers,
                        onValueChange = { pastOthers = it },
                        label = { Text("Others / Previous Surgical Details") },
                        placeholder = { Text("E.g., Appendectomy 5 yrs back, No known comorbidities") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("adm_past_others_input"),
                        singleLine = true
                    )
                }
            }
        }

        // SECTION 5: Personal History
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "5. Personal History",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Navy800
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = smoking,
                            onValueChange = { smoking = it },
                            label = { Text("Smoking") },
                            modifier = Modifier.weight(1f).testTag("adm_smoking_input"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = alcohol,
                            onValueChange = { alcohol = it },
                            label = { Text("Alcohol") },
                            modifier = Modifier.weight(1f).testTag("adm_alcohol_input"),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = tobacco,
                            onValueChange = { tobacco = it },
                            label = { Text("Tobacco") },
                            modifier = Modifier.weight(1f).testTag("adm_tobacco_input"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = diet,
                            onValueChange = { diet = it },
                            label = { Text("Diet") },
                            modifier = Modifier.weight(1f).testTag("adm_diet_input"),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = bowel,
                            onValueChange = { bowel = it },
                            label = { Text("Bowel Habit") },
                            modifier = Modifier.weight(1f).testTag("adm_bowel_input"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = bladder,
                            onValueChange = { bladder = it },
                            label = { Text("Bladder Habit") },
                            modifier = Modifier.weight(1f).testTag("adm_bladder_input"),
                            singleLine = true
                        )
                    }
                }
            }
        }

        // SECTION 6 & 7: Drug & Allergy History
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "6. Drug History & 7. Allergy History",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Navy800
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = drugHistory,
                        onValueChange = { drugHistory = it },
                        label = { Text("6. Drug History") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("adm_drug_history_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = allergyHistory,
                            onValueChange = { allergyHistory = it },
                            label = { Text("7. Allergy History") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("adm_allergy_history_input"),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { allergyHistory = "No Known Drug Allergies (NKDA)" },
                            colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("NKDA", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // SECTION 8: General Examination & Vitals
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "8. General Examination & Vitals",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Navy800
                        )
                        Surface(
                            color = Teal600.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "BMI: $bmi kg/m²",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Teal600,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = pulse,
                            onValueChange = { pulse = it },
                            label = { Text("Pulse (bpm)") },
                            modifier = Modifier.weight(1f).testTag("adm_pulse_input"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = bp,
                            onValueChange = { bp = it },
                            label = { Text("BP (mmHg)") },
                            modifier = Modifier.weight(1f).testTag("adm_bp_input"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = rr,
                            onValueChange = { rr = it },
                            label = { Text("RR (/min)") },
                            modifier = Modifier.weight(1f).testTag("adm_rr_input"),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = temp,
                            onValueChange = { temp = it },
                            label = { Text("Temp (°F)") },
                            modifier = Modifier.weight(1f).testTag("adm_temp_input"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = spo2,
                            onValueChange = { spo2 = it },
                            label = { Text("SpO₂ (%)") },
                            modifier = Modifier.weight(1f).testTag("adm_spo2_input"),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = heightCm,
                            onValueChange = { heightCm = it },
                            label = { Text("Height (cm)") },
                            modifier = Modifier.weight(1f).testTag("adm_height_input"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = weightKg,
                            onValueChange = { weightKg = it },
                            label = { Text("Weight (kg)") },
                            modifier = Modifier.weight(1f).testTag("adm_weight_input"),
                            singleLine = true
                        )
                    }
                }
            }
        }

        // SECTION 9: Systemic Examination
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "9. Systemic Examination",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Navy800
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = cvs,
                        onValueChange = { cvs = it },
                        label = { Text("CVS (Cardiovascular)") },
                        modifier = Modifier.fillMaxWidth().testTag("adm_cvs_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = rs,
                        onValueChange = { rs = it },
                        label = { Text("RS (Respiratory)") },
                        modifier = Modifier.fillMaxWidth().testTag("adm_rs_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = cns,
                        onValueChange = { cns = it },
                        label = { Text("CNS (Neurological)") },
                        modifier = Modifier.fillMaxWidth().testTag("adm_cns_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = perAbdomen,
                        onValueChange = { perAbdomen = it },
                        label = { Text("Per Abdomen (Palpation / Percussion / Auscultation)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp)
                            .testTag("adm_per_abdomen_input")
                    )
                }
            }
        }

        // SECTION 10: Local Examination
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "10. Local Examination",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Navy800
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = localExam,
                        onValueChange = { localExam = it },
                        label = { Text("Local Examination Findings (Multi-line)") },
                        placeholder = { Text("E.g., Localized tenderness at McBurney's point, Rovsing's sign (+), cough impulse, digital rectal exam...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .testTag("adm_local_exam_input")
                    )
                }
            }
        }

        // SECTION 11: Pre-Op Investigations
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "11. Pre-Operative Investigations",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Navy800
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = cbc,
                        onValueChange = { cbc = it },
                        label = { Text("CBC (Hb, TC, DC, Platelets)") },
                        modifier = Modifier.fillMaxWidth().testTag("adm_cbc_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = rft,
                            onValueChange = { rft = it },
                            label = { Text("RFT (Urea/Creat)") },
                            modifier = Modifier.weight(1f).testTag("adm_rft_input"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = lft,
                            onValueChange = { lft = it },
                            label = { Text("LFT (Bili/SGOT)") },
                            modifier = Modifier.weight(1f).testTag("adm_lft_input"),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = electrolytes,
                            onValueChange = { electrolytes = it },
                            label = { Text("Electrolytes (Na/K)") },
                            modifier = Modifier.weight(1f).testTag("adm_electrolytes_input"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = ptInr,
                            onValueChange = { ptInr = it },
                            label = { Text("PT / INR") },
                            modifier = Modifier.weight(1f).testTag("adm_ptinr_input"),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = bloodSugar,
                            onValueChange = { bloodSugar = it },
                            label = { Text("Blood Sugar (RBS)") },
                            modifier = Modifier.weight(1f).testTag("adm_bloodsugar_input"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = ecg,
                            onValueChange = { ecg = it },
                            label = { Text("ECG") },
                            modifier = Modifier.weight(1f).testTag("adm_ecg_input"),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = xray,
                        onValueChange = { xray = it },
                        label = { Text("X-Ray (Chest / Abdomen)") },
                        modifier = Modifier.fillMaxWidth().testTag("adm_xray_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = usg,
                        onValueChange = { usg = it },
                        label = { Text("USG Abdomen & Pelvis") },
                        modifier = Modifier.fillMaxWidth().height(80.dp).testTag("adm_usg_input")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = ctScan,
                        onValueChange = { ctScan = it },
                        label = { Text("CT Scan (Abdomen & Pelvis)") },
                        modifier = Modifier.fillMaxWidth().testTag("adm_ct_input"),
                        singleLine = true
                    )
                }
            }
        }

        // SECTION 12, 13 & 14: Diagnosis & Management Plan
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "12. Diagnosis, 13. Differential & 14. Initial Plan",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Navy800
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = provisionalDiag,
                        onValueChange = { provisionalDiag = it },
                        label = { Text("12. Provisional Diagnosis") },
                        modifier = Modifier.fillMaxWidth().testTag("adm_provisional_diag_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = differentialDiag,
                        onValueChange = { differentialDiag = it },
                        label = { Text("13. Differential Diagnosis") },
                        modifier = Modifier.fillMaxWidth().testTag("adm_diff_diag_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = managementPlan,
                        onValueChange = { managementPlan = it },
                        label = { Text("14. Initial Management Plan (Multi-line)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .testTag("adm_management_plan_input")
                    )
                }
            }
        }

        // Standard Textbook Academic Guide Card & Gemini AI Clinical Assistant
        item {
            SurgicalAcademicGuideCard(
                diagnosis = provisionalDiag.ifBlank { selectedPatient?.diagnosis ?: "Acute Appendicitis" },
                patientContext = selectedPatient?.let { "Name: ${it.name}, Age/Sex: ${it.age}/${it.gender}, Ward/Bed: ${it.wardBed}, Chief Complaints: $chiefComplaints, History of Present Illness: $hpi" },
                onApplyPlanToNote = { importedPlan ->
                    managementPlan = if (managementPlan.isBlank()) importedPlan else "$managementPlan\n\n$importedPlan"
                }
            )
        }

        // Error Banner
        validationError?.let { err ->
            item {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }

        // Success Banner
        saveSuccessMessage?.let { msg ->
            item {
                Surface(
                    color = Emerald500.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Emerald500)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = Emerald500
                        )
                    }
                }
            }
        }

        // ACTION BUTTONS & WORKFLOW BAR
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Navy800),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Admission Note Actions & Surgical Workflow",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // SAVE BUTTON
                        Button(
                            onClick = {
                                val p = selectedPatient
                                if (p == null) {
                                    validationError = "Please select a registered patient first!"
                                    return@Button
                                }
                                if (provisionalDiag.isBlank()) {
                                    validationError = "Provisional Diagnosis is required!"
                                    return@Button
                                }

                                validationError = null
                                val fullContent = buildFullNoteContent()
                                viewModel.addClinicalNote(
                                    patientId = p.id,
                                    ipNumber = p.ipNumber,
                                    patientName = p.name,
                                    noteType = "Admission Note",
                                    title = "Admission Note: $provisionalDiag",
                                    content = fullContent,
                                    draftId = draftNoteId,
                                    onComplete = {
                                        draftNoteId = 0
                                        saveSuccessMessage = "Admission Note for ${p.name} (${p.ipNumber}) successfully saved & signed in Room DB!"
                                    }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_admission_note_btn"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("SAVE & SIGN NOTE", color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        // PRINT BUTTON
                        OutlinedButton(
                            onClick = { showPrintDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("print_admission_note_btn"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PRINT", color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        // EXPORT PDF BUTTON
                        Button(
                            onClick = {
                                val p = selectedPatient
                                val tempNote = com.example.data.ClinicalNoteEntity(
                                    patientId = p?.id ?: 0,
                                    ipNumber = p?.ipNumber ?: "IP-2026-4892",
                                    patientName = p?.name ?: "M. Shanmugam",
                                    noteType = "Admission Note",
                                    title = "Admission Case Sheet: $provisionalDiag",
                                    authorDoctor = "Dr. K. Vignesh (JR-2)",
                                    content = buildFullNoteContent(),
                                    date = SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).format(Date()),
                                    time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                                )
                                val pdfFile = PdfExporter.exportClinicalNotePdf(context, tempNote, p)
                                if (pdfFile != null) {
                                    PdfExporter.openPdfFile(context, pdfFile)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Amber500),
                            modifier = Modifier
                                .weight(1.1f)
                                .height(48.dp)
                                .testTag("export_pdf_case_sheet_btn"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("EXPORT PDF", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // EDIT / RESET DRAFT BUTTON
                        OutlinedButton(
                            onClick = {
                                if (draftNoteId != 0) {
                                    viewModel.deleteNote(draftNoteId)
                                    draftNoteId = 0
                                }
                                chiefComplaints = ""
                                hpi = ""
                                pastDiabetes = false
                                pastHypertension = false
                                pastCAD = false
                                pastCKD = false
                                pastCOPD = false
                                pastAsthma = false
                                pastTB = false
                                pastMalignancy = false
                                pastPrevSurgery = false
                                pastOthers = ""
                                drugHistory = ""
                                allergyHistory = "No Known Drug Allergies (NKDA)"
                                localExam = ""
                                validationError = null
                                saveSuccessMessage = "Draft cleared and removed from Room DB."
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White.copy(alpha = 0.8f)),
                            modifier = Modifier.weight(1f).height(46.dp).testTag("reset_adm_btn"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = null, tint = Color.White.copy(alpha = 0.8f))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("CLEAR DRAFT", color = Color.White.copy(alpha = 0.8f))
                        }

                        // NEXT -> OPERATIVE NOTE BUTTON
                        Button(
                            onClick = {
                                val p = selectedPatient
                                if (p != null && provisionalDiag.isNotBlank()) {
                                    viewModel.addClinicalNote(
                                        patientId = p.id,
                                        ipNumber = p.ipNumber,
                                        patientName = p.name,
                                        noteType = "Admission Note",
                                        title = "Admission Note: $provisionalDiag",
                                        content = buildFullNoteContent(),
                                        onComplete = {
                                            viewModel.currentTab.value = "operative"
                                        }
                                    )
                                } else {
                                    viewModel.currentTab.value = "operative"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald500),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(46.dp)
                                .testTag("next_to_operative_btn"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("NEXT → OPERATIVE NOTE", color = Color.White, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color.White)
                        }
                    }
                }
            }
        }

        // Recent Saved Notes Section
        item {
            Text(
                text = "Signed Admission Notes (Unit S-IV Census)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        items(admissionNotes) { note ->
            NoteCard(note = note, onClick = {})
        }
    }

    // PRINT CASE SHEET MODAL DIALOG
    if (showPrintDialog) {
        AlertDialog(
            onDismissRequest = { showPrintDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Print, contentDescription = null, tint = Navy800)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Department of General Surgery - Case Sheet",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Navy800
                    )
                }
            },
            text = {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .padding(12.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = "GOVT THENI MEDICAL COLLEGE & HOSPITAL",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Teal600
                        )
                        Text(
                            text = "SU-IV – S-IV JR SURGICAL ADMISSION CASE SHEET",
                            style = MaterialTheme.typography.labelSmall,
                            color = Navy800
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = buildFullNoteContent(),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showPrintDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Teal600)
                ) {
                    Text("PRINT / DOWNLOAD CASE SHEET", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPrintDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun OperativeNotesModule(
    viewModel: DocViewModel
) {
    val activePatients by viewModel.activePatients.collectAsState()
    val allNotes by viewModel.allNotes.collectAsState()
    val operativeNotes = allNotes.filter { it.noteType == "Operative Note" }

    var selectedPatient by remember { mutableStateOf<PatientEntity?>(null) }
    var opTitle by remember { mutableStateOf("Emergency Open Appendectomy") }
    var opContent by remember { mutableStateOf("") }
    var dropdownExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("operative_notes_module"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SurgicalHeader(
                title = "Operative Notes Module",
                subtitle = "Intraoperative findings, procedure details, surgeons, anesthesia, and drain status"
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "New Surgical Operative Record",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Navy800
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { dropdownExpanded = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("op_select_patient_btn")
                        ) {
                            Text(
                                text = selectedPatient?.let { "${it.name} (${it.ipNumber}) - ${it.diagnosis}" }
                                    ?: "Select Surgical Patient...",
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        DropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            activePatients.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text("${p.name} (${p.ipNumber}) - ${p.diagnosis}") },
                                    onClick = {
                                        selectedPatient = p
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = opTitle,
                        onValueChange = { opTitle = it },
                        label = { Text("Operation / Procedure Name") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("op_title_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = opContent,
                        onValueChange = { opContent = it },
                        label = { Text("Anesthesia, Incision, Intra-op Findings, Steps, Drain & Closure") },
                        placeholder = { Text("SA given. Incision made... Appendix gangrenous at tip... Ligation with Vicryl... Peritoneal wash... Closed in layers...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .testTag("op_content_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val p = selectedPatient
                            if (p != null && opContent.isNotBlank()) {
                                viewModel.addClinicalNote(
                                    patientId = p.id,
                                    ipNumber = p.ipNumber,
                                    patientName = p.name,
                                    noteType = "Operative Note",
                                    title = opTitle,
                                    content = opContent,
                                    onComplete = {
                                        viewModel.updatePatientStatus(p.id, "Post-Op")
                                        opContent = ""
                                    }
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Navy800),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_operative_note_btn"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("SAVE OPERATIVE NOTE & SET POST-OP", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Academic & Operative Guide Card
        item {
            SurgicalAcademicGuideCard(
                diagnosis = selectedPatient?.diagnosis ?: opTitle,
                patientContext = selectedPatient?.let { "Patient: ${it.name}, Diagnosis: ${it.diagnosis}, Procedure: $opTitle" },
                onApplyPlanToNote = { importedSteps ->
                    opContent = if (opContent.isBlank()) importedSteps else "$opContent\n\n$importedSteps"
                }
            )
        }

        item {
            Text(
                text = "Recent Surgical Operative Notes",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        items(operativeNotes) { note ->
            NoteCard(note = note, onClick = {})
        }
    }
}

@Composable
fun DischargeSummaryModule(
    viewModel: DocViewModel
) {
    val context = LocalContext.current
    val pendingDischarges by viewModel.pendingDischarges.collectAsState()
    val allNotes by viewModel.allNotes.collectAsState()
    val allProcedures by viewModel.allProcedures.collectAsState()
    val dischargeNotes = allNotes.filter { it.noteType == "Discharge Summary" }

    var selectedPatient by remember { mutableStateOf<PatientEntity?>(null) }
    var selectedProcedureId by remember { mutableStateOf("appendectomy") }
    val selectedTemplate = TamilProcedureTemplates.templates.find { it.id == selectedProcedureId }
        ?: TamilProcedureTemplates.templates.first()

    var dischargeAdvice by remember { mutableStateOf(selectedTemplate.dischargeAdviceTa) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("discharge_summary_module"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SurgicalHeader(
                title = "Discharge Summary & Tamil Advice Module",
                subtitle = "Generate procedure-specific discharge summaries with authentic Tamil discharge advice"
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Issue Procedure Discharge Summary",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Navy800
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { dropdownExpanded = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("discharge_select_patient_btn")
                        ) {
                            Text(
                                text = selectedPatient?.let { "${it.name} (${it.ipNumber}) - ${it.diagnosis}" }
                                    ?: "Select Patient for Discharge...",
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        DropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            pendingDischarges.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text("${p.name} (${p.ipNumber}) - Bed ${p.wardBed}") },
                                    onClick = {
                                        selectedPatient = p
                                        dropdownExpanded = false
                                        val match = TamilProcedureTemplates.templates.find { tmpl ->
                                            p.diagnosis.contains(tmpl.id, ignoreCase = true) ||
                                            p.diagnosis.contains(tmpl.nameEn.take(5), ignoreCase = true) ||
                                            p.diagnosis.contains("Append", ignoreCase = true) && tmpl.id == "appendectomy" ||
                                            p.diagnosis.contains("Herni", ignoreCase = true) && tmpl.id == "hernioplasty" ||
                                            p.diagnosis.contains("Chole", ignoreCase = true) && tmpl.id == "cholecystectomy" ||
                                            p.diagnosis.contains("Abscess", ignoreCase = true) && tmpl.id == "abscess_id"
                                        }
                                        if (match != null) {
                                            selectedProcedureId = match.id
                                            dischargeAdvice = match.dischargeAdviceTa
                                        }
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Procedure-Specific Templates:",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(TamilProcedureTemplates.templates) { tmpl ->
                            FilterChip(
                                selected = selectedProcedureId == tmpl.id,
                                onClick = {
                                    selectedProcedureId = tmpl.id
                                    dischargeAdvice = tmpl.dischargeAdviceTa
                                },
                                label = { Text(tmpl.nameEn, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Teal600,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                dischargeAdvice = selectedTemplate.dischargeAdviceTa
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("🌐 Tamil Advice (தமிழ்)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                dischargeAdvice = "1. Tab Cefixime 200mg BD x 5 days\n2. Tab Paracetamol 650mg TDS\n3. Wound care and suture removal in Surgical OPD in 7-10 days\n4. Avoid heavy lifting and strenuous activity for 4 weeks\n5. Immediate Casualty review if fever, severe abdominal pain, or wound discharge occurs."
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("🇬🇧 English Advice", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = dischargeAdvice,
                        onValueChange = { dischargeAdvice = it },
                        label = { Text("Discharge Instructions & Medical Advice (தமிழ் / English)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .testTag("discharge_advice_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        color = Teal600.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "🏷️ தமிழ் வீடு திரும்பும் அறிவுரை குறிப்பு (${selectedTemplate.nameTa})",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Navy800
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = dischargeAdvice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val p = selectedPatient
                                if (p != null) {
                                    viewModel.dischargePatient(
                                        patientId = p.id,
                                        dischargeAdvice = dischargeAdvice,
                                        onComplete = {
                                            selectedPatient = null
                                        }
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Amber500),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("finalize_discharge_btn"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("SAVE & SIGN", color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                val p = selectedPatient
                                if (p != null) {
                                    val patientProcedures = allProcedures.filter { it.patientId == p.id || it.ipNumber == p.ipNumber }
                                    val patientNotes = allNotes.filter { it.patientId == p.id || it.ipNumber == p.ipNumber }
                                    val pdfFile = PdfExporter.exportDischargeSummaryPdf(
                                        context = context,
                                        patient = p,
                                        clinicalNotes = patientNotes,
                                        procedures = patientProcedures,
                                        dischargeAdviceOverride = dischargeAdvice
                                    )
                                    if (pdfFile != null) {
                                        PdfExporter.openPdfFile(context, pdfFile)
                                    }
                                } else {
                                    // Default demo patient
                                    val demoPatient = com.example.data.PatientEntity(
                                        id = 1,
                                        ipNumber = "IP-2026-4892",
                                        name = "M. Shanmugam",
                                        age = 34,
                                        gender = "Male",
                                        wardBed = "Ward S-IV / Bed 12",
                                        diagnosis = "Acute Appendicitis (Post Appendectomy)",
                                        consultant = "Dr. S. K. Rajan (HOD)",
                                        juniorResident = "Dr. K. Vignesh (JR-2)",
                                        admissionDate = "01-Aug-2026",
                                        status = "Discharged"
                                    )
                                    val pdfFile = PdfExporter.exportDischargeSummaryPdf(
                                        context = context,
                                        patient = demoPatient,
                                        clinicalNotes = allNotes,
                                        procedures = allProcedures,
                                        dischargeAdviceOverride = dischargeAdvice
                                    )
                                    if (pdfFile != null) {
                                        PdfExporter.openPdfFile(context, pdfFile)
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Navy800),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp)
                                .testTag("export_discharge_pdf_btn"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("EXPORT PDF", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Issued Discharge Summaries",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        items(dischargeNotes) { note ->
            NoteCard(note = note, onClick = {})
        }
    }
}

@Composable
fun ProcedureNotesModule(
    viewModel: DocViewModel
) {
    val activePatients by viewModel.activePatients.collectAsState()
    val allProcedures by viewModel.allProcedures.collectAsState()

    var selectedPatient by remember { mutableStateOf<PatientEntity?>(null) }
    var procName by remember { mutableStateOf("Abscess Incision & Drainage") }
    var anesthesia by remember { mutableStateOf("Local Anesthesia (2% Lignocaine)") }
    var indication by remember { mutableStateOf("Fluctuant purulent abscess") }
    var notes by remember { mutableStateOf("Cruciate incision made under strict aseptic precautions. Pus evacuated, swab sent for culture. Corrugated drain placed.") }
    var dropdownExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("procedure_notes_module"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SurgicalHeader(
                title = "Procedure Notes Module",
                subtitle = "Log minor surgical and bedside procedures (I&D, Suturing, ICD, Catheterization)"
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "New Bedside Procedure Log",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Navy800
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { dropdownExpanded = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("proc_select_patient_btn")
                        ) {
                            Text(
                                text = selectedPatient?.let { "${it.name} (${it.ipNumber})" } ?: "Select In-Patient...",
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        DropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            activePatients.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text("${p.name} (${p.ipNumber})") },
                                    onClick = {
                                        selectedPatient = p
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = procName,
                        onValueChange = { procName = it },
                        label = { Text("Procedure Performed") },
                        modifier = Modifier.fillMaxWidth().testTag("proc_name_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = anesthesia,
                        onValueChange = { anesthesia = it },
                        label = { Text("Anesthesia Type") },
                        modifier = Modifier.fillMaxWidth().testTag("proc_anesthesia_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Procedure Steps & Findings") },
                        modifier = Modifier.fillMaxWidth().height(100.dp).testTag("proc_notes_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val p = selectedPatient
                            if (p != null) {
                                viewModel.addProcedureNote(
                                    patientId = p.id,
                                    ipNumber = p.ipNumber,
                                    patientName = p.name,
                                    procedureName = procName,
                                    anesthesia = anesthesia,
                                    indication = indication,
                                    notes = notes
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald500),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_proc_btn"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("SAVE PROCEDURE RECORD", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text(
                text = "Logged Bedside Procedures",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        items(allProcedures) { proc ->
            ProcedureCard(procedure = proc)
        }
    }
}

@Composable
fun DailyProgressNotesModule(
    viewModel: DocViewModel
) {
    val activePatients by viewModel.activePatients.collectAsState()
    val allNotes by viewModel.allNotes.collectAsState()
    val progressNotes = allNotes.filter { it.noteType == "Daily Progress Note" }

    var selectedPatient by remember { mutableStateOf<PatientEntity?>(null) }
    var podTitle by remember { mutableStateOf("POD-1 Ward Round Assessment") }
    var podContent by remember { mutableStateOf("S/O: Patient comfortable, passed flatus.\nO/E: PR 76/min, BP 120/80. Abdomen soft, dressing intact.\nPlan: Continue IV antibiotics, start oral sips.") }
    var dropdownExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp).testTag("progress_notes_module"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SurgicalHeader(
                title = "Daily Progress Notes Module",
                subtitle = "Track daily ward rounds, Post-Operative Day (POD) status, vitals, and drain output"
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Add Ward Round Progress Note", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Navy800)

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { dropdownExpanded = true }, modifier = Modifier.fillMaxWidth().testTag("prog_select_patient_btn")) {
                            Text(selectedPatient?.let { "${it.name} (${it.ipNumber})" } ?: "Select Ward Patient...", color = MaterialTheme.colorScheme.onSurface)
                        }

                        DropdownMenu(expanded = dropdownExpanded, onDismissRequest = { dropdownExpanded = false }) {
                            activePatients.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text("${p.name} (${p.ipNumber}) - Bed ${p.wardBed}") },
                                    onClick = { selectedPatient = p; dropdownExpanded = false }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = podTitle,
                        onValueChange = { podTitle = it },
                        label = { Text("Round / POD Title") },
                        modifier = Modifier.fillMaxWidth().testTag("prog_title_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = podContent,
                        onValueChange = { podContent = it },
                        label = { Text("SOAP Notes (Subjective, Objective, Abdominal Exam, Plan)") },
                        modifier = Modifier.fillMaxWidth().height(120.dp).testTag("prog_content_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val p = selectedPatient
                            if (p != null) {
                                viewModel.addClinicalNote(
                                    patientId = p.id,
                                    ipNumber = p.ipNumber,
                                    patientName = p.name,
                                    noteType = "Daily Progress Note",
                                    title = podTitle,
                                    content = podContent,
                                    onComplete = { podContent = "" }
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_progress_note_btn"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("RECORD WARD ROUND NOTE", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text("Ward Round Progress Logs", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        }

        items(progressNotes) { note ->
            NoteCard(note = note, onClick = {})
        }
    }
}

@Composable
fun ConsentFormsModule(
    viewModel: DocViewModel
) {
    val activePatients by viewModel.activePatients.collectAsState()
    val allConsents by viewModel.allConsents.collectAsState()

    var selectedPatient by remember { mutableStateOf<PatientEntity?>(null) }
    var selectedProcedureId by remember { mutableStateOf("appendectomy") }
    val selectedTemplate = TamilProcedureTemplates.templates.find { it.id == selectedProcedureId }
        ?: TamilProcedureTemplates.templates.first()

    var consentType by remember { mutableStateOf(selectedTemplate.consentTitleTa) }
    var witnessName by remember { mutableStateOf("Staff Nurse S. Jayanthi") }
    var riskFactors by remember { mutableStateOf(selectedTemplate.consentRisksTa) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp).testTag("consent_forms_module"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SurgicalHeader(
                title = "Consent Forms & Tamil Informed Consent Module",
                subtitle = "Digital informed consent verification with procedure-specific Tamil consent templates"
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Record Surgical Informed Consent", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Navy800)

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { dropdownExpanded = true }, modifier = Modifier.fillMaxWidth().testTag("consent_select_patient_btn")) {
                            Text(selectedPatient?.let { "${it.name} (${it.ipNumber}) - ${it.diagnosis}" } ?: "Select Patient...", color = MaterialTheme.colorScheme.onSurface)
                        }

                        DropdownMenu(expanded = dropdownExpanded, onDismissRequest = { dropdownExpanded = false }) {
                            activePatients.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text("${p.name} (${p.ipNumber}) - ${p.diagnosis}") },
                                    onClick = {
                                        selectedPatient = p
                                        dropdownExpanded = false
                                        val match = TamilProcedureTemplates.templates.find { tmpl ->
                                            p.diagnosis.contains(tmpl.id, ignoreCase = true) ||
                                            p.diagnosis.contains(tmpl.nameEn.take(5), ignoreCase = true) ||
                                            p.diagnosis.contains("Append", ignoreCase = true) && tmpl.id == "appendectomy" ||
                                            p.diagnosis.contains("Herni", ignoreCase = true) && tmpl.id == "hernioplasty" ||
                                            p.diagnosis.contains("Chole", ignoreCase = true) && tmpl.id == "cholecystectomy" ||
                                            p.diagnosis.contains("Abscess", ignoreCase = true) && tmpl.id == "abscess_id"
                                        }
                                        if (match != null) {
                                            selectedProcedureId = match.id
                                            consentType = match.consentTitleTa
                                            riskFactors = match.consentRisksTa
                                        }
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Procedure Consent Templates:",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(TamilProcedureTemplates.templates) { tmpl ->
                            FilterChip(
                                selected = selectedProcedureId == tmpl.id,
                                onClick = {
                                    selectedProcedureId = tmpl.id
                                    consentType = tmpl.consentTitleTa
                                    riskFactors = tmpl.consentRisksTa
                                },
                                label = { Text(tmpl.nameEn, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Emerald500,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                consentType = selectedTemplate.consentTitleTa
                                riskFactors = selectedTemplate.consentRisksTa
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald500),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("🌐 Tamil Consent (தமிழ்)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                consentType = "High Risk Emergency Surgical Consent (${selectedTemplate.nameEn})"
                                riskFactors = "Infection, bleeding, visceral injury, anesthetic risks, wound dehiscence, ICU requirement."
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("🇬🇧 English Consent", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = consentType,
                        onValueChange = { consentType = it },
                        label = { Text("Consent Form Title") },
                        modifier = Modifier.fillMaxWidth().testTag("consent_type_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = witnessName,
                        onValueChange = { witnessName = it },
                        label = { Text("Witness / Staff Nurse Name") },
                        modifier = Modifier.fillMaxWidth().testTag("witness_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = riskFactors,
                        onValueChange = { riskFactors = it },
                        label = { Text("Disclosed Surgical Risks & Consent Statement (தமிழ் / English)") },
                        modifier = Modifier.fillMaxWidth().height(150.dp).testTag("risks_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        color = Emerald500.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "✍️ தமிழ் சம்மதப் படிவம் சரிபார்ப்பு (${selectedTemplate.nameTa})",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Navy800
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = riskFactors,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val p = selectedPatient
                            if (p != null) {
                                viewModel.addConsentRecord(
                                    patientId = p.id,
                                    ipNumber = p.ipNumber,
                                    patientName = p.name,
                                    consentType = consentType,
                                    witnessName = witnessName,
                                    riskFactors = riskFactors
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald500),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_consent_btn"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("SIGN & VERIFY CONSENT RECORD", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text("Verified Informed Consents", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        }

        items(allConsents) { consent ->
            ConsentCard(consent = consent)
        }
    }
}

@Composable
fun ReportsModule(
    viewModel: DocViewModel
) {
    val context = LocalContext.current
    val allPatients by viewModel.allPatients.collectAsState()
    val allNotes by viewModel.allNotes.collectAsState()
    val allProcedures by viewModel.allProcedures.collectAsState()
    val allConsents by viewModel.allConsents.collectAsState()

    var selectedExportPatient by remember { mutableStateOf<PatientEntity?>(null) }
    var exportStatusMessage by remember { mutableStateOf<String?>(null) }
    var lastExportedFile by remember { mutableStateOf<File?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp).testTag("reports_module"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SurgicalHeader(
                title = "Hospital Records & PDF Export Hub",
                subtitle = "Department ward census, clinical notes & formatted PDF discharge export center"
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Unit S-IV Statistical Overview", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Navy800)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Census Logged:", style = MaterialTheme.typography.bodyMedium)
                        Text("${allPatients.size} In-Patients", fontWeight = FontWeight.Bold, color = Navy800)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Clinical Case Notes:", style = MaterialTheme.typography.bodyMedium)
                        Text("${allNotes.size} Signed Notes", fontWeight = FontWeight.Bold, color = Teal600)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Bedside & OT Procedures:", style = MaterialTheme.typography.bodyMedium)
                        Text("${allProcedures.size} Logged", fontWeight = FontWeight.Bold, color = Emerald500)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Signed Consents:", style = MaterialTheme.typography.bodyMedium)
                        Text("${allConsents.size} Records", fontWeight = FontWeight.Bold, color = Amber500)
                    }
                }
            }
        }

        // PDF EXPORT CENTER CARD
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Navy800),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Patient Clinical Dossier & PDF Export Station",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Generate official formatted PDF medical records with hospital letterhead for discharge, case sheets, operative notes, and consent records.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Select Patient for PDF Export:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(allPatients) { patient ->
                            val isSel = selectedExportPatient?.id == patient.id
                            FilterChip(
                                selected = isSel,
                                onClick = { selectedExportPatient = patient },
                                label = { Text("${patient.name} (${patient.ipNumber})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Teal600,
                                    selectedLabelColor = Color.White,
                                    containerColor = Color.White.copy(alpha = 0.15f),
                                    labelColor = Color.White
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val activePatient = selectedExportPatient ?: allPatients.firstOrNull()

                    if (activePatient != null) {
                        Surface(
                            color = Color.White.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Target Patient: ${activePatient.name} | ${activePatient.ipNumber}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "Diagnosis: ${activePatient.diagnosis} | Ward/Bed: ${activePatient.wardBed}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // EXPORT BUTTONS GRID
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // 1. Discharge Summary PDF
                            Button(
                                onClick = {
                                    val patientNotes = allNotes.filter { it.patientId == activePatient.id || it.ipNumber == activePatient.ipNumber }
                                    val patientProcedures = allProcedures.filter { it.patientId == activePatient.id || it.ipNumber == activePatient.ipNumber }
                                    val pdfFile = PdfExporter.exportDischargeSummaryPdf(context, activePatient, patientNotes, patientProcedures)
                                    if (pdfFile != null) {
                                        lastExportedFile = pdfFile
                                        exportStatusMessage = "Discharge Summary PDF successfully generated: ${pdfFile.name}"
                                        PdfExporter.openPdfFile(context, pdfFile)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                                modifier = Modifier.fillMaxWidth().height(44.dp).testTag("export_dossier_discharge_pdf"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("EXPORT DISCHARGE SUMMARY (PDF)", fontWeight = FontWeight.Bold)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // 2. Admission Case Sheet PDF
                                OutlinedButton(
                                    onClick = {
                                        val admissionNote = allNotes.firstOrNull { (it.patientId == activePatient.id || it.ipNumber == activePatient.ipNumber) && it.noteType.contains("Admission", ignoreCase = true) }
                                            ?: ClinicalNoteEntity(
                                                patientId = activePatient.id,
                                                ipNumber = activePatient.ipNumber,
                                                patientName = activePatient.name,
                                                noteType = "Admission Note",
                                                title = "Admission Note: ${activePatient.diagnosis}",
                                                authorDoctor = activePatient.juniorResident,
                                                content = "Patient admitted with ${activePatient.diagnosis}. General examination stable. Abdominal examination reveals tenderness.",
                                                date = activePatient.admissionDate,
                                                time = "09:00"
                                            )
                                        val pdfFile = PdfExporter.exportClinicalNotePdf(context, admissionNote, activePatient)
                                        if (pdfFile != null) {
                                            lastExportedFile = pdfFile
                                            exportStatusMessage = "Admission Case Sheet PDF generated: ${pdfFile.name}"
                                            PdfExporter.openPdfFile(context, pdfFile)
                                        }
                                    },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier.weight(1f).height(44.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("📄 Case Sheet PDF", style = MaterialTheme.typography.labelMedium)
                                }

                                // 3. Operative / Procedure PDF
                                OutlinedButton(
                                    onClick = {
                                        val proc = allProcedures.firstOrNull { it.patientId == activePatient.id || it.ipNumber == activePatient.ipNumber }
                                            ?: ProcedureEntity(
                                                patientId = activePatient.id,
                                                ipNumber = activePatient.ipNumber,
                                                patientName = activePatient.name,
                                                procedureName = "Emergency Appendectomy",
                                                performedBy = activePatient.juniorResident,
                                                anesthesia = "Spinal Anesthesia",
                                                indication = activePatient.diagnosis,
                                                notes = "McBurney incision made. Appendix inflamed, retrocecal. Ligation and appendectomy performed smoothly.",
                                                date = activePatient.admissionDate
                                            )
                                        val pdfFile = PdfExporter.exportProcedureNotePdf(context, proc, activePatient)
                                        if (pdfFile != null) {
                                            lastExportedFile = pdfFile
                                            exportStatusMessage = "Operative Note PDF generated: ${pdfFile.name}"
                                            PdfExporter.openPdfFile(context, pdfFile)
                                        }
                                    },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier.weight(1f).height(44.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("🔪 Operative PDF", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }

                    // EXPORT STATUS BANNER
                    exportStatusMessage?.let { msg ->
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = Emerald500.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Emerald500)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                                lastExportedFile?.let { file ->
                                    TextButton(onClick = { PdfExporter.openPdfFile(context, file) }) {
                                        Text("OPEN", color = Emerald500, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PatientsCensusScreen(
    viewModel: DocViewModel,
    onOpenRegister: () -> Unit,
    onOpenPatientDetail: (PatientEntity) -> Unit
) {
    val filteredPatients by viewModel.filteredPatients.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val wardFilter by viewModel.wardFilter.collectAsState()
    var showWardDropdown by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("patients_census_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SurgicalHeader(
                title = "Unit S-IV Patient Census",
                subtitle = "Active In-Patients, Wards, Bed Allocations & Surgical Diagnoses"
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.searchQuery.value = it },
                    placeholder = { Text("Search IP No, Name, Diagnosis...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("patients_search_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onOpenRegister,
                    colors = ButtonDefaults.buttonColors(containerColor = Navy800),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("patients_new_ip_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New IP", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        if (filteredPatients.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No matching patient records found",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = { viewModel.searchQuery.value = ""; viewModel.wardFilter.value = "All" }) {
                            Text("Clear Search Filters")
                        }
                    }
                }
            }
        } else {
            items(filteredPatients) { patient ->
                com.example.ui.components.PatientCard(
                    patient = patient,
                    onClick = { onOpenPatientDetail(patient) }
                )
            }
        }
    }
}

@Composable
fun ClinicalNotesHubScreen(
    viewModel: DocViewModel
) {
    var selectedSubTab by remember { mutableStateOf("Admission") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("clinical_notes_hub_screen")
    ) {
        Surface(
            color = Navy800,
            tonalElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val subTabs = listOf("Admission", "Operative", "Discharge", "Procedure", "Progress", "Consent")
                subTabs.forEach { tab ->
                    val isSelected = selectedSubTab == tab
                    Surface(
                        selected = isSelected,
                        onClick = { selectedSubTab = tab },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) Teal600 else Color.Transparent,
                        modifier = Modifier.padding(2.dp)
                    ) {
                        Text(
                            text = tab,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (selectedSubTab) {
                "Admission" -> AdmissionNotesModule(viewModel = viewModel)
                "Operative" -> OperativeNotesModule(viewModel = viewModel)
                "Discharge" -> DischargeSummaryModule(viewModel = viewModel)
                "Procedure" -> ProcedureNotesModule(viewModel = viewModel)
                "Progress" -> DailyProgressNotesModule(viewModel = viewModel)
                "Consent" -> ConsentFormsModule(viewModel = viewModel)
                else -> AdmissionNotesModule(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun SettingsModule(
    viewModel: DocViewModel,
    onLogout: () -> Unit
) {
    val residentUser by viewModel.loggedInUser.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp).testTag("settings_module"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SurgicalHeader(
                title = "Settings & Unit Profile",
                subtitle = "Government Theni Medical College & Hospital • Department of General Surgery"
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Resident Account", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Navy800)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("LoggedIn: $residentUser", style = MaterialTheme.typography.bodyMedium)
                    Text("Unit Designation: Unit S-IV Junior Resident", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onLogout,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth().testTag("logout_btn"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("LOG OUT OF WORKSTATION", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun SurgicalAcademicGuideCard(
    diagnosis: String,
    patientContext: String? = null,
    onApplyPlanToNote: ((String) -> Unit)? = null
) {
    val coroutineScope = rememberCoroutineScope()
    var isAnalyzing by remember { mutableStateOf(false) }
    var geminiGuide by remember { mutableStateOf<SurgicalGuide?>(null) }
    
    // Default guide from static textbook knowledge base
    val defaultGuide = remember(diagnosis) {
        SurgicalKnowledgeGuide.getGuideForDiagnosis(diagnosis)
    }

    // Active guide (Gemini response if available, else static guide)
    val guide = geminiGuide ?: defaultGuide

    var selectedCategory by remember { mutableStateOf("Evaluation") }
    var isExpanded by remember { mutableStateOf(true) }

    Card(
        modifier = Modifier.fillMaxWidth().testTag("surgical_academic_guide_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Teal600.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        color = Navy800,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Book, contentDescription = null, tint = Amber500, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Gemini Clinical Assistant & Textbook Guide",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Navy800
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = Teal600.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = if (geminiGuide != null) "Gemini AI Live" else "AI Ready",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Teal600,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Target Diagnosis: ${guide.diagnosisName} (Bailey & Love • Sabiston • Maingot)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Teal600,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                IconButton(onClick = { isExpanded = !isExpanded }) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Expand/Collapse",
                        tint = Navy800
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))

                    // Gemini Trigger Button
                    Surface(
                        color = Navy800.copy(alpha = 0.05f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Navy800.copy(alpha = 0.15f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Analyze with Gemini AI Clinical Assistant",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Navy800
                                )
                                Text(
                                    text = "Generate evidence-based evaluation, surgical steps & citations",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = {
                                    if (diagnosis.isNotBlank() && !isAnalyzing) {
                                        coroutineScope.launch {
                                            isAnalyzing = true
                                            val result = com.example.data.ai.ClinicalAssistantService.analyzeDiagnosisWithGemini(
                                                diagnosis = diagnosis,
                                                patientContext = patientContext
                                            )
                                            geminiGuide = result
                                            isAnalyzing = false
                                        }
                                    }
                                },
                                enabled = !isAnalyzing && diagnosis.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                if (isAnalyzing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Analyzing...", style = MaterialTheme.typography.labelSmall)
                                } else {
                                    Icon(Icons.Default.MedicalServices, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Ask Gemini", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(10.dp))

                    val categories = listOf(
                        "Evaluation" to "🔍 Evaluation",
                        "Operative" to "🔪 Operative Steps",
                        "Scores" to "📊 Clinical Scores",
                        "Pearls" to "💡 JR Pearls",
                        "References" to "📚 Textbooks"
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(categories) { (key, label) ->
                            val isSel = selectedCategory == key
                            Surface(
                                selected = isSel,
                                onClick = { selectedCategory = key },
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSel) Teal600 else MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, if (isSel) Teal600 else Color.LightGray)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            when (selectedCategory) {
                                "Evaluation" -> {
                                    Text(
                                        text = "Further Diagnostic & Evaluation Protocol:",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Navy800
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    guide.furtherEvaluation.forEachIndexed { idx, item ->
                                        Row(modifier = Modifier.padding(vertical = 3.dp)) {
                                            Text(
                                                text = "${idx + 1}. ",
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                color = Teal600
                                            )
                                            Text(
                                                text = item,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                                "Operative" -> {
                                    Text(
                                        text = "Step-by-Step Operative Technique & Anatomy:",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Navy800
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    guide.operativeSteps.forEachIndexed { idx, step ->
                                        Row(modifier = Modifier.padding(vertical = 3.dp)) {
                                            Text(
                                                text = "• ",
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                color = Teal600
                                            )
                                            Text(
                                                text = step,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                                "Scores" -> {
                                    Text(
                                        text = "Clinical Decision Criteria & Scoring Guidelines:",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Navy800
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    guide.clinicalScoresAndCriteria.forEach { score ->
                                        Surface(
                                            color = Teal600.copy(alpha = 0.08f),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = score,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Navy800,
                                                modifier = Modifier.padding(8.dp)
                                            )
                                        }
                                    }
                                }
                                "Pearls" -> {
                                    Text(
                                        text = "Junior Resident (JR) Clinical Pearls & Pitfall Avoidance:",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Navy800
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    guide.juniorResidentPearls.forEach { pearl ->
                                        Surface(
                                            color = Amber500.copy(alpha = 0.12f),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = pearl,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                                color = Color(0xFF7A4B00),
                                                modifier = Modifier.padding(8.dp)
                                            )
                                        }
                                    }
                                }
                                "References" -> {
                                    Text(
                                        text = "Standard Textbook Citations & Recommended Reading:",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Navy800
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    guide.textbookReferences.forEach { ref ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Book,
                                                contentDescription = null,
                                                tint = Teal600,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = ref,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = Navy800
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (onApplyPlanToNote != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                val templatePlan = "EVALUATION PROTOCOL:\n" +
                                        guide.furtherEvaluation.mapIndexed { idx, s -> "${idx + 1}. $s" }.joinToString("\n") +
                                        "\n\nTEXTBOOK REFERENCES:\n" +
                                        guide.textbookReferences.joinToString("\n• ", prefix = "• ")
                                onApplyPlanToNote(templatePlan)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Navy800),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Import Evaluation Protocol & Citations into Management Plan", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}


