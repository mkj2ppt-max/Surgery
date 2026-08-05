package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import com.example.ui.screens.ClinicalNotesHubScreen
import com.example.ui.screens.PatientsCensusScreen
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PatientEntity
import com.example.ui.screens.AdmissionNotesModule
import com.example.ui.screens.ConsentFormsModule
import com.example.ui.screens.DailyProgressNotesModule
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DischargeSummaryModule
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.OperativeNotesModule
import com.example.ui.screens.PatientDetailDialog
import com.example.ui.screens.PatientRegistrationDialog
import com.example.ui.screens.ProcedureNotesModule
import com.example.ui.screens.ReportsModule
import com.example.ui.screens.SettingsModule
import com.example.ui.theme.DocSystemTheme
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal600
import com.example.ui.viewmodel.DocViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: DocViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DocSystemTheme {
                MainAppNavHost(viewModel = viewModel)
            }
        }
    }
}

data class NavModuleItem(
    val route: String,
    val title: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppNavHost(viewModel: DocViewModel) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val currentTab by viewModel.currentTab.collectAsState()
    val residentUser by viewModel.loggedInUser.collectAsState()

    var showRegistrationDialog by remember { mutableStateOf(false) }
    var selectedPatientForDetail by remember { mutableStateOf<PatientEntity?>(null) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val bottomNavs = listOf(
        NavModuleItem("dashboard", "Dashboard", Icons.Default.Dashboard),
        NavModuleItem("patients", "Patients", Icons.Default.People),
        NavModuleItem("notes", "Notes", Icons.Default.Assignment),
        NavModuleItem("reports", "Reports", Icons.Default.Assessment),
        NavModuleItem("settings", "Settings", Icons.Default.Settings)
    )

    val navItems = listOf(
        NavModuleItem("dashboard", "Dashboard", Icons.Default.Dashboard),
        NavModuleItem("patients", "Patients Census", Icons.Default.People),
        NavModuleItem("notes", "Clinical Notes", Icons.Default.Assignment),
        NavModuleItem("admission", "Admission Notes", Icons.Default.PersonAdd),
        NavModuleItem("discharge", "Discharge Summary", Icons.Default.Description),
        NavModuleItem("operative", "Operative Notes", Icons.Default.Healing),
        NavModuleItem("procedure", "Procedure Notes", Icons.Default.MedicalServices),
        NavModuleItem("progress", "Daily Progress", Icons.Default.Assignment),
        NavModuleItem("consent", "Consent Forms", Icons.Default.Shield),
        NavModuleItem("reports", "Reports & Audit", Icons.Default.Assessment),
        NavModuleItem("settings", "Settings", Icons.Default.Settings)
    )

    if (!isLoggedIn) {
        LoginScreen(
            onLoginSuccess = { user ->
                viewModel.login(user, "password")
            }
        )
    } else {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = Navy900,
                    drawerContentColor = Color.White
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Teal600.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.MedicalServices, contentDescription = null, tint = Teal600)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "SU-IV S-IV JR Documentation System",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                                Text(
                                    text = "Department of General Surgery",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Teal600
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Govt Theni Medical College & Hospital",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }

                    Surface(
                        color = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {}

                    navItems.forEach { item ->
                        NavigationDrawerItem(
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(item.title) },
                            selected = currentTab == item.route,
                            onClick = {
                                viewModel.currentTab.value = item.route
                                scope.launch { drawerState.close() }
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = Teal600,
                                selectedIconColor = Color.White,
                                selectedTextColor = Color.White,
                                unselectedIconColor = Color.White.copy(alpha = 0.8f),
                                unselectedTextColor = Color.White.copy(alpha = 0.8f)
                            ),
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .testTag("drawer_item_${item.route}")
                        )
                    }
                }
            }
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    text = "SU-IV S-IV JR Documentation System",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "Department of General Surgery • Govt Theni Medical College",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.testTag("menu_drawer_button")
                            ) {
                                Icon(Icons.Default.Menu, contentDescription = "Open Drawer", tint = Color.White)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Navy800)
                    )
                },
                floatingActionButton = {
                    ExtendedFloatingActionButton(
                        onClick = { showRegistrationDialog = true },
                        icon = { Icon(Icons.Default.Add, contentDescription = null, tint = Color.White) },
                        text = { Text("New Patient", fontWeight = FontWeight.Bold, color = Color.White) },
                        containerColor = Teal600,
                        contentColor = Color.White,
                        modifier = Modifier.testTag("global_new_patient_fab")
                    )
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = Navy800,
                        contentColor = Color.White
                    ) {
                        bottomNavs.forEach { item ->
                            NavigationBarItem(
                                selected = currentTab == item.route,
                                onClick = { viewModel.currentTab.value = item.route },
                                icon = { Icon(item.icon, contentDescription = item.title) },
                                label = { Text(item.title, fontSize = 10.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Teal600,
                                    selectedTextColor = Teal600,
                                    indicatorColor = Color.White.copy(alpha = 0.15f),
                                    unselectedIconColor = Color.White.copy(alpha = 0.7f),
                                    unselectedTextColor = Color.White.copy(alpha = 0.7f)
                                ),
                                modifier = Modifier.testTag("bottom_nav_${item.route}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    when (currentTab) {
                        "dashboard" -> DashboardScreen(
                            viewModel = viewModel,
                            onOpenRegister = { showRegistrationDialog = true },
                            onOpenPatientDetail = { patient -> selectedPatientForDetail = patient },
                            onNavigateToModule = { module -> viewModel.currentTab.value = module }
                        )
                        "patients" -> PatientsCensusScreen(
                            viewModel = viewModel,
                            onOpenRegister = { showRegistrationDialog = true },
                            onOpenPatientDetail = { patient -> selectedPatientForDetail = patient }
                        )
                        "notes" -> ClinicalNotesHubScreen(viewModel = viewModel)
                        "admission" -> AdmissionNotesModule(viewModel = viewModel)
                        "operative" -> OperativeNotesModule(viewModel = viewModel)
                        "discharge" -> DischargeSummaryModule(viewModel = viewModel)
                        "procedure" -> ProcedureNotesModule(viewModel = viewModel)
                        "progress" -> DailyProgressNotesModule(viewModel = viewModel)
                        "consent" -> ConsentFormsModule(viewModel = viewModel)
                        "reports" -> ReportsModule(viewModel = viewModel)
                        "settings" -> SettingsModule(viewModel = viewModel, onLogout = { viewModel.logout() })
                        else -> DashboardScreen(
                            viewModel = viewModel,
                            onOpenRegister = { showRegistrationDialog = true },
                            onOpenPatientDetail = { patient -> selectedPatientForDetail = patient },
                            onNavigateToModule = { module -> viewModel.currentTab.value = module }
                        )
                    }

                    // Dialogs
                    if (showRegistrationDialog) {
                        PatientRegistrationDialog(
                            viewModel = viewModel,
                            onDismiss = { showRegistrationDialog = false }
                        )
                    }

                    selectedPatientForDetail?.let { p ->
                        PatientDetailDialog(
                            patient = p,
                            viewModel = viewModel,
                            onDismiss = { selectedPatientForDetail = null },
                            onOpenDischargeForm = { patient ->
                                selectedPatientForDetail = null
                                viewModel.currentTab.value = "discharge"
                            },
                            onOpenNewNoteForm = { patient ->
                                selectedPatientForDetail = null
                                viewModel.currentTab.value = "admission"
                            }
                        )
                    }
                }
            }
        }
    }
}
