package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.ui.platform.LocalContext
import com.example.util.PdfExporter
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ClinicalNoteEntity
import com.example.data.PatientEntity
import com.example.ui.components.ConsentCard
import com.example.ui.components.NoteCard
import com.example.ui.components.PatientStatusPill
import com.example.ui.components.ProcedureCard
import com.example.ui.theme.Amber500
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Navy800
import com.example.ui.theme.Teal600
import com.example.ui.viewmodel.DocViewModel

@Composable
fun PatientRegistrationDialog(
    viewModel: DocViewModel,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("45") }
    var gender by remember { mutableStateOf("Male") }
    var wardBed by remember { mutableStateOf("Male Surgical Ward (Unit S-IV) - Bed 08") }
    var diagnosis by remember { mutableStateOf("") }
    var consultant by remember { mutableStateOf("Prof. Dr. R. Sundararajan, MS") }
    var jrName by remember { mutableStateOf("Dr. K. Vignesh, JR-2") }
    var errorMsg by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(16.dp)
                .testTag("patient_registration_dialog"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Navy800.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, tint = Navy800)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "New In-Patient Admission",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Navy800
                            )
                            Text(
                                text = "Unit S-IV • Dept of General Surgery",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Patient Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_patient_name"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it },
                        label = { Text("Age (Years)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reg_patient_age"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1.5f)) {
                        Text("Gender", style = MaterialTheme.typography.labelSmall)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = gender == "Male",
                                onClick = { gender = "Male" },
                                modifier = Modifier.testTag("gender_male")
                            )
                            Text("M", style = MaterialTheme.typography.bodySmall)

                            Spacer(modifier = Modifier.width(4.dp))

                            RadioButton(
                                selected = gender == "Female",
                                onClick = { gender = "Female" },
                                modifier = Modifier.testTag("gender_female")
                            )
                            Text("F", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = wardBed,
                    onValueChange = { wardBed = it },
                    label = { Text("Ward & Bed Location") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_ward_bed"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = diagnosis,
                    onValueChange = { diagnosis = it },
                    label = { Text("Primary Diagnosis / Provisional Surgical Dx") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_diagnosis"),
                    singleLine = false,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = consultant,
                    onValueChange = { consultant = it },
                    label = { Text("Consultant in Charge") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_consultant"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = jrName,
                    onValueChange = { jrName = it },
                    label = { Text("Admitting Junior Resident") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_jr_name"),
                    singleLine = true
                )

                if (errorMsg.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (name.isBlank() || diagnosis.isBlank()) {
                            errorMsg = "Please provide Patient Name and Primary Diagnosis."
                        } else {
                            val ageInt = age.toIntOrNull() ?: 30
                            viewModel.registerPatient(
                                name = name,
                                age = ageInt,
                                gender = gender,
                                wardBed = wardBed,
                                diagnosis = diagnosis,
                                consultant = consultant,
                                jrName = jrName,
                                onComplete = { onDismiss() }
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Navy800),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("submit_registration_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("REGISTER IN-PATIENT & CREATE ADMISSION NOTE", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PatientDetailDialog(
    patient: PatientEntity,
    viewModel: DocViewModel,
    onDismiss: () -> Unit,
    onOpenDischargeForm: (PatientEntity) -> Unit,
    onOpenNewNoteForm: (PatientEntity) -> Unit
) {
    val allNotes by viewModel.allNotes.collectAsState()
    val allProcedures by viewModel.allProcedures.collectAsState()
    val allConsents by viewModel.allConsents.collectAsState()

    val patientNotes = allNotes.filter { it.patientId == patient.id }
    val patientProcedures = allProcedures.filter { it.patientId == patient.id }
    val patientConsents = allConsents.filter { it.patientId == patient.id }

    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Patient Timeline ⭐", "Clinical Notes", "Procedures", "Consents")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.94f)
                .padding(8.dp)
                .testTag("patient_detail_dialog"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = patient.ipNumber,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            PatientStatusPill(status = patient.status)
                        }
                        Text(
                            text = "${patient.name} (${patient.age}Y / ${patient.gender})",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Info banner
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Dx: ${patient.diagnosis}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Ward: ${patient.wardBed}", style = MaterialTheme.typography.labelSmall, color = Teal600)
                            Text("Admitted: ${patient.admissionDate}", style = MaterialTheme.typography.labelSmall)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Consultant: ${patient.consultant}", style = MaterialTheme.typography.labelSmall)
                            Text("Resident: ${patient.juniorResident}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onOpenNewNoteForm(patient) },
                        colors = ButtonDefaults.buttonColors(containerColor = Navy800),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_note_btn"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Note", style = MaterialTheme.typography.labelMedium)
                    }

                    if (patient.status != "Discharged") {
                        Button(
                            onClick = { onOpenDischargeForm(patient) },
                            colors = ButtonDefaults.buttonColors(containerColor = Amber500),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("discharge_summary_btn"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Discharge Summary", style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Tabs
                TabRow(selectedTabIndex = selectedTabIndex) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = { Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.testTag("tab_$index")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Tab Content
                when (selectedTabIndex) {
                    0 -> {
                        PatientTimelineView(
                            patient = patient,
                            notes = patientNotes,
                            onOpenNewNoteForm = { onOpenNewNoteForm(patient) },
                            onOpenDischargeForm = { onOpenDischargeForm(patient) }
                        )
                    }
                    1 -> {
                        if (patientNotes.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("No clinical notes recorded yet.")
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(patientNotes) { note ->
                                    NoteCard(note = note, onClick = {})
                                }
                            }
                        }
                    }
                    2 -> {
                        if (patientProcedures.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("No bedside procedures recorded yet.")
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(patientProcedures) { proc ->
                                    ProcedureCard(procedure = proc)
                                }
                            }
                        }
                    }
                    3 -> {
                        if (patientConsents.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("No consent records found.")
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(patientConsents) { consent ->
                                    ConsentCard(consent = consent)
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
fun PatientTimelineView(
    patient: PatientEntity,
    notes: List<ClinicalNoteEntity>,
    onOpenNewNoteForm: () -> Unit,
    onOpenDischargeForm: () -> Unit
) {
    val context = LocalContext.current
    val admissionNote = notes.firstOrNull { it.noteType == "Admission Note" }
    val operativeNote = notes.firstOrNull { it.noteType == "Operative Note" }
    val progressNotes = notes.filter { it.noteType == "Daily Progress Note" || it.title.contains("POD", ignoreCase = true) }
    val dischargeSummary = notes.firstOrNull { it.noteType == "Discharge Summary" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("patient_timeline_view"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = Teal600.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Teal600)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "👤 ${patient.name} • Unit S-IV Care Journey",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Navy800
                        )
                        Text(
                            text = "Follow the linear patient workflow from registration to discharge summary.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 1. Registered
        item {
            TimelineItemCard(
                title = "Patient Registered",
                subtitle = "IP: ${patient.ipNumber} | ${patient.admissionDate}",
                statusText = "✔ Registered",
                statusColor = Emerald500,
                icon = Icons.Default.Hotel,
                description = "Admitted to ${patient.wardBed} under Consultant ${patient.consultant}. Diagnosis: ${patient.diagnosis}",
                isCompleted = true
            )
        }

        // 2. Admission Note
        item {
            val isDone = admissionNote != null
            TimelineItemCard(
                title = "Admission Note",
                subtitle = if (isDone) "Recorded on ${admissionNote?.date} ${admissionNote?.time}" else "Pending Admission Documentation",
                statusText = if (isDone) "✔ Admission Note Completed" else "⏳ Pending Note",
                statusColor = if (isDone) Emerald500 else Amber500,
                icon = Icons.Default.Hotel,
                description = admissionNote?.content ?: "Record clinical findings, presenting complaints, and provisional surgical diagnosis.",
                isCompleted = isDone,
                actionButtonText = if (!isDone) "➕ Record Admission Note" else null,
                onActionClick = onOpenNewNoteForm
            )
        }

        // 3. Surgery / Operative Note
        item {
            val isDone = operativeNote != null || patient.status == "Post-Op"
            TimelineItemCard(
                title = "Surgery / Operative Note 🔪",
                subtitle = if (operativeNote != null) "Performed on ${operativeNote.date}" else "Surgical Procedure Status",
                statusText = if (isDone) "✔ Surgery / Operative Note Recorded" else "⏳ Pending OT Note",
                statusColor = if (isDone) Emerald500 else Amber500,
                icon = Icons.Default.ContentCut,
                description = operativeNote?.content ?: "Document operative findings, incision type, intra-op details, and post-op order set.",
                isCompleted = isDone,
                actionButtonText = if (!isDone) "➕ Record Operative Note" else null,
                onActionClick = onOpenNewNoteForm
            )
        }

        // 4. Daily Progress Notes (POD 1, POD 2, POD 3...)
        item {
            val isDone = progressNotes.isNotEmpty()
            TimelineItemCard(
                title = "Daily Progress Notes (POD-1, POD-2...)",
                subtitle = if (isDone) "${progressNotes.size} Daily Progress Note(s) Recorded" else "Post-Op Daily Rounds",
                statusText = if (isDone) "✔ ${progressNotes.size} Progress Note(s) Logged" else "⏳ Add Rounds Note",
                statusColor = if (isDone) Emerald500 else Teal600,
                icon = Icons.Default.Assignment,
                description = if (isDone) {
                    progressNotes.joinToString(separator = "\n\n") { "• ${it.title} (${it.date}): ${it.content}" }
                } else {
                    "Record daily ward progress, post-operative day (POD) status, vitals, drain outputs, and wound examination."
                },
                isCompleted = isDone,
                actionButtonText = "➕ Log Daily Progress / POD Note",
                onActionClick = onOpenNewNoteForm
            )
        }

        // 5. Discharge Summary
        item {
            val isDone = dischargeSummary != null || patient.status == "Discharged"
            TimelineItemCard(
                title = "Discharge Summary 📄",
                subtitle = if (isDone) "Discharged on ${dischargeSummary?.date ?: "Record"}" else "Final Sign-off Required",
                statusText = if (isDone) "✔ Discharged & Summary Completed" else "⏳ Discharge Pending",
                statusColor = if (isDone) Emerald500 else Amber500,
                icon = Icons.Default.Description,
                description = dischargeSummary?.content ?: "Generate formal surgical discharge summary, treatment summary, and OPD review schedule.",
                isCompleted = isDone,
                actionButtonText = if (!isDone) "📄 Prepare Discharge Summary" else null,
                onActionClick = onOpenDischargeForm
            )
        }

        // 6. PDF Export & Archive
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Navy800)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "💾 PDF Case File & Archive",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Export full patient history, operative notes, and discharge record for hospital archives.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = {
                                val pdfFile = PdfExporter.exportDischargeSummaryPdf(context, patient, notes, emptyList())
                                if (pdfFile != null) {
                                    PdfExporter.openPdfFile(context, pdfFile)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export Formatted Patient Case File PDF", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineItemCard(
    title: String,
    subtitle: String,
    statusText: String,
    statusColor: Color,
    icon: ImageVector,
    description: String,
    isCompleted: Boolean,
    actionButtonText: String? = null,
    onActionClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (isCompleted) Emerald500.copy(alpha = 0.15f) else Teal600.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isCompleted) Emerald500 else Teal600,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    color = statusColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = statusText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (actionButtonText != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onActionClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Navy800),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(actionButtonText, style = MaterialTheme.typography.labelMedium, color = Color.White)
                }
            }
        }
    }
}

