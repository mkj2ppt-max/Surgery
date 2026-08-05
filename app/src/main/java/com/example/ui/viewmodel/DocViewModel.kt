package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ClinicalNoteEntity
import com.example.data.ConsentRecordEntity
import com.example.data.DocRepository
import com.example.data.PatientEntity
import com.example.data.ProcedureEntity
import com.example.data.SurgicalGuide
import com.example.data.ai.ClinicalAssistantService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DocViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DocRepository

    // Auth state for Junior Resident login
    val isLoggedIn = MutableStateFlow(true) // Default true for instant preview, can be toggled
    val loggedInUser = MutableStateFlow("Dr. K. Vignesh (JR-2)")
    val loggedInRole = MutableStateFlow("Junior Resident - Unit S-IV")

    // Gemini Clinical Assistant State
    val isAiAnalyzing = MutableStateFlow(false)
    val aiGuideResult = MutableStateFlow<SurgicalGuide?>(null)

    // Navigation and selection state
    val currentTab = MutableStateFlow("dashboard") // "dashboard", "patients", "notes", "procedures", "consent", "reports", "settings"
    val searchQuery = MutableStateFlow("")
    val wardFilter = MutableStateFlow("All")

    val selectedPatient = MutableStateFlow<PatientEntity?>(null)

    init {
        val db = AppDatabase.getDatabase(application, viewModelScope)
        repository = DocRepository(
            patientDao = db.patientDao(),
            noteDao = db.clinicalNoteDao(),
            procedureDao = db.procedureDao(),
            consentDao = db.consentDao()
        )
    }

    val allPatients: StateFlow<List<PatientEntity>> = repository.allPatients
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activePatients: StateFlow<List<PatientEntity>> = repository.activePatients
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingDischarges: StateFlow<List<PatientEntity>> = repository.pendingDischarges
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotes: StateFlow<List<ClinicalNoteEntity>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProcedures: StateFlow<List<ProcedureEntity>> = repository.allProcedures
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allConsents: StateFlow<List<ConsentRecordEntity>> = repository.allConsents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredPatients: StateFlow<List<PatientEntity>> = combine(
        allPatients,
        searchQuery,
        wardFilter
    ) { patients, query, ward ->
        patients.filter { p ->
            val matchesSearch = query.isBlank() ||
                    p.name.contains(query, ignoreCase = true) ||
                    p.ipNumber.contains(query, ignoreCase = true) ||
                    p.diagnosis.contains(query, ignoreCase = true) ||
                    p.wardBed.contains(query, ignoreCase = true)

            val matchesWard = ward == "All" || p.wardBed.contains(ward, ignoreCase = true)
            matchesSearch && matchesWard
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSelectedPatient(patient: PatientEntity?) {
        selectedPatient.value = patient
    }

    fun login(username: String, pass: String): Boolean {
        if (username.isNotBlank() && pass.isNotBlank()) {
            isLoggedIn.value = true
            loggedInUser.value = if (username.lowercase().contains("dr")) username else "Dr. $username"
            return true
        }
        return false
    }

    fun logout() {
        isLoggedIn.value = false
    }

    fun registerPatient(
        name: String,
        age: Int,
        gender: String,
        wardBed: String,
        diagnosis: String,
        consultant: String,
        jrName: String,
        onComplete: (Int) -> Unit = {}
    ) {
        viewModelScope.launch {
            val id = repository.registerPatient(
                name = name,
                age = age,
                gender = gender,
                wardBed = wardBed,
                diagnosis = diagnosis,
                consultant = consultant,
                juniorResident = jrName.ifBlank { loggedInUser.value }
            )
            onComplete(id)
        }
    }

    fun saveDraftNote(
        draftId: Int,
        patientId: Int,
        ipNumber: String,
        patientName: String,
        noteType: String,
        title: String,
        content: String,
        onComplete: (Int) -> Unit = {}
    ) {
        viewModelScope.launch {
            val id = repository.saveDraftNote(
                draftId = draftId,
                patientId = patientId,
                ipNumber = ipNumber,
                patientName = patientName,
                noteType = noteType,
                title = title,
                doctorName = loggedInUser.value,
                content = content
            )
            onComplete(id)
        }
    }

    fun addClinicalNote(
        patientId: Int,
        ipNumber: String,
        patientName: String,
        noteType: String,
        title: String,
        content: String,
        draftId: Int = 0,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.addClinicalNote(
                patientId = patientId,
                ipNumber = ipNumber,
                patientName = patientName,
                noteType = noteType,
                title = title,
                doctorName = loggedInUser.value,
                content = content,
                draftId = draftId
            )
            onComplete()
        }
    }

    fun deleteNote(id: Int, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteNote(id)
            onComplete()
        }
    }

    fun addProcedureNote(
        patientId: Int,
        ipNumber: String,
        patientName: String,
        procedureName: String,
        anesthesia: String,
        indication: String,
        notes: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.addProcedure(
                patientId = patientId,
                ipNumber = ipNumber,
                patientName = patientName,
                procedureName = procedureName,
                performedBy = loggedInUser.value,
                anesthesia = anesthesia,
                indication = indication,
                notes = notes
            )
            onComplete()
        }
    }

    fun addConsentRecord(
        patientId: Int,
        ipNumber: String,
        patientName: String,
        consentType: String,
        witnessName: String,
        riskFactors: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.addConsent(
                patientId = patientId,
                ipNumber = ipNumber,
                patientName = patientName,
                consentType = consentType,
                doctorInCharge = loggedInUser.value,
                witnessName = witnessName,
                riskFactors = riskFactors
            )
            onComplete()
        }
    }

    fun dischargePatient(patientId: Int, dischargeAdvice: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.dischargePatient(
                patientId = patientId,
                dischargeAdvice = dischargeAdvice,
                doctorName = loggedInUser.value
            )
            selectedPatient.value = null
            onComplete()
        }
    }

    fun updatePatientStatus(patientId: Int, newStatus: String) {
        viewModelScope.launch {
            repository.updatePatientStatus(patientId, newStatus)
            if (selectedPatient.value?.id == patientId) {
                selectedPatient.value = selectedPatient.value?.copy(status = newStatus)
            }
        }
    }

    fun consultGeminiClinicalAssistant(diagnosis: String, patientContext: String? = null) {
        if (diagnosis.isBlank()) return
        viewModelScope.launch {
            isAiAnalyzing.value = true
            val guide = ClinicalAssistantService.analyzeDiagnosisWithGemini(diagnosis, patientContext)
            aiGuideResult.value = guide
            isAiAnalyzing.value = false
        }
    }
}
