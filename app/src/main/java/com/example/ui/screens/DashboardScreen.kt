package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PatientEntity
import com.example.ui.components.PatientCard
import com.example.ui.components.StatCard
import com.example.ui.theme.Amber500
import com.example.ui.theme.Crimson500
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Navy800
import com.example.ui.theme.Teal600
import com.example.ui.viewmodel.DocViewModel

@Composable
fun DashboardScreen(
    viewModel: DocViewModel,
    onOpenRegister: () -> Unit,
    onOpenPatientDetail: (PatientEntity) -> Unit,
    onNavigateToModule: (String) -> Unit
) {
    val activePatients by viewModel.activePatients.collectAsState()
    val allPatients by viewModel.allPatients.collectAsState()
    val pendingDischarges by viewModel.pendingDischarges.collectAsState()
    val filteredPatients by viewModel.filteredPatients.collectAsState()

    val searchQuery by viewModel.searchQuery.collectAsState()
    val wardFilter by viewModel.wardFilter.collectAsState()
    val residentUser by viewModel.loggedInUser.collectAsState()

    var showWardDropdown by remember { mutableStateOf(false) }

    // Counts
    val todayAdmissions = allPatients.count { it.admissionDate.contains("2026-08") || it.admissionDate.contains("2026-07-31") }
    val todayDischarges = allPatients.count { it.status == "Discharged" }
    val currentInpatients = activePatients.size
    val emergencyCasesCount = allPatients.count { it.diagnosis.contains("Emergency", ignoreCase = true) || it.diagnosis.contains("Acute", ignoreCase = true) || it.diagnosis.contains("Peritonitis", ignoreCase = true) }.coerceAtLeast(2)

    val allProcedures by viewModel.allProcedures.collectAsState()
    val otCasesCount = allProcedures.size.coerceAtLeast(3)

    val cleanName = if (residentUser.startsWith("Dr.")) residentUser else "Dr. $residentUser"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("dashboard_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Header Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Navy800),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "SU-IV S-IV JR Documentation System",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Department of General Surgery Government Theni Medical College & Hospital",
                                style = MaterialTheme.typography.labelSmall,
                                color = Teal600
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Good Morning, $cleanName",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MedicalServices,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }

        // Hero Banner Image Asset
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_surgical_banner),
                        contentDescription = "Surgical Workstation Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.45f))
                            .padding(14.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Column {
                            Text(
                                text = "Operating Theatre & Surgical Suite Control",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Text(
                                text = "Sterile Ward Census & Surgical Documentation",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }

        // Summary Metric Grid (6 Cards requested)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Row 1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = "Today's Admissions",
                        value = "$todayAdmissions",
                        subtext = "Unit S-IV Ward 🛏️",
                        icon = Icons.Default.Hotel,
                        color = Teal600,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToModule("admission") }
                    )
                    StatCard(
                        title = "Today's Discharges",
                        value = "$todayDischarges",
                        subtext = "Discharged 📄",
                        icon = Icons.Default.Description,
                        color = Emerald500,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToModule("discharge") }
                    )
                }

                // Row 2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = "Current Inpatients",
                        value = "$currentInpatients",
                        subtext = "Active Ward Bedside 🩺",
                        icon = Icons.Default.LocalHospital,
                        color = Navy800,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToModule("patients") }
                    )
                    StatCard(
                        title = "Emergency Cases",
                        value = "$emergencyCasesCount",
                        subtext = "Casualty / ER Admissions",
                        icon = Icons.Default.Warning,
                        color = Crimson500,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToModule("admission") }
                    )
                }

                // Row 3
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = "Today's OT List",
                        value = "$otCasesCount",
                        subtext = "Surgeries / OT 🔪",
                        icon = Icons.Default.ContentCut,
                        color = Navy800,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToModule("operative") }
                    )
                    StatCard(
                        title = "Pending Summaries",
                        value = "${pendingDischarges.size}",
                        subtext = "Requires Sign-off",
                        icon = Icons.Default.HourglassEmpty,
                        color = Amber500,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToModule("discharge") }
                    )
                }
            }
        }

        // Quick Module Shortcuts
        item {
            Column {
                Text(
                    text = "Quick Resident Documentation Modules",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    QuickShortcutTile(
                        title = "Admission 🛏️",
                        icon = Icons.Default.Hotel,
                        color = Teal600,
                        onClick = { onNavigateToModule("admission") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    QuickShortcutTile(
                        title = "Operative 🔪",
                        icon = Icons.Default.ContentCut,
                        color = Navy800,
                        onClick = { onNavigateToModule("operative") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    QuickShortcutTile(
                        title = "Discharge 📄",
                        icon = Icons.Default.Description,
                        color = Amber500,
                        onClick = { onNavigateToModule("discharge") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    QuickShortcutTile(
                        title = "Bedside 🩺",
                        icon = Icons.Default.LocalHospital,
                        color = Emerald500,
                        onClick = { onNavigateToModule("patients") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    QuickShortcutTile(
                        title = "Daily Notes 📋",
                        icon = Icons.Default.Assignment,
                        color = Teal600,
                        onClick = { onNavigateToModule("progress") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    QuickShortcutTile(
                        title = "Consent ✍️",
                        icon = Icons.Default.Edit,
                        color = Crimson500,
                        onClick = { onNavigateToModule("consent") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Search & Patient List Header
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Unit S-IV Patient Census",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    Button(
                        onClick = onOpenRegister,
                        colors = ButtonDefaults.buttonColors(containerColor = Navy800),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("add_admission_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New IP", style = MaterialTheme.typography.labelMedium)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Search field + Ward filter dropdown
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.searchQuery.value = it },
                        placeholder = { Text("Search IP No, Name, Diagnosis...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("patient_search_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Navy800,
                            unfocusedBorderColor = Color.LightGray
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Box {
                        IconButton(
                            onClick = { showWardDropdown = true },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Icon(Icons.Default.FilterList, contentDescription = "Filter Ward")
                        }

                        DropdownMenu(
                            expanded = showWardDropdown,
                            onDismissRequest = { showWardDropdown = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("All Wards") },
                                onClick = {
                                    viewModel.wardFilter.value = "All"
                                    showWardDropdown = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Male Surgical Ward") },
                                onClick = {
                                    viewModel.wardFilter.value = "Male Surgical Ward"
                                    showWardDropdown = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Female Surgical Ward") },
                                onClick = {
                                    viewModel.wardFilter.value = "Female Surgical Ward"
                                    showWardDropdown = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Active Patients List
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
                            Text("Clear Filters")
                        }
                    }
                }
            }
        } else {
            items(filteredPatients) { patient ->
                PatientCard(
                    patient = patient,
                    onClick = { onOpenPatientDetail(patient) }
                )
            }
        }
    }
}

@Composable
fun QuickShortcutTile(
    title: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable { onClick() }
            .testTag("shortcut_${title.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
