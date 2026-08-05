package com.example.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DocRepository(
    private val patientDao: PatientDao,
    private val noteDao: ClinicalNoteDao,
    private val procedureDao: ProcedureDao,
    private val consentDao: ConsentDao
) {
    val allPatients: Flow<List<PatientEntity>> = patientDao.getAllPatients()
    val activePatients: Flow<List<PatientEntity>> = patientDao.getActivePatients()
    val pendingDischarges: Flow<List<PatientEntity>> = patientDao.getPendingDischarges()

    val allNotes: Flow<List<ClinicalNoteEntity>> = noteDao.getAllNotes()
    val allProcedures: Flow<List<ProcedureEntity>> = procedureDao.getAllProcedures()
    val allConsents: Flow<List<ConsentRecordEntity>> = consentDao.getAllConsents()

    fun getNotesForPatient(patientId: Int): Flow<List<ClinicalNoteEntity>> = noteDao.getNotesForPatient(patientId)
    fun getProceduresForPatient(patientId: Int): Flow<List<ProcedureEntity>> = procedureDao.getProceduresForPatient(patientId)
    fun getConsentsForPatient(patientId: Int): Flow<List<ConsentRecordEntity>> = consentDao.getConsentsForPatient(patientId)

    suspend fun registerPatient(
        name: String,
        age: Int,
        gender: String,
        wardBed: String,
        diagnosis: String,
        consultant: String,
        juniorResident: String,
        customIpNo: String = ""
    ): Int {
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val ipNo = if (customIpNo.isNotBlank()) customIpNo else "IP-2026-${(8000..9999).random()}"

        val patient = PatientEntity(
            ipNumber = ipNo,
            name = name,
            age = age,
            gender = gender,
            wardBed = wardBed,
            admissionDate = dateStr,
            diagnosis = diagnosis,
            unit = "Unit S-IV",
            consultant = consultant,
            juniorResident = juniorResident,
            status = "Admitted",
            isDischargeSummaryPending = true
        )

        val pId = patientDao.insertPatient(patient).toInt()

        // Auto create initial Admission Note
        val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        noteDao.insertNote(
            ClinicalNoteEntity(
                patientId = pId,
                ipNumber = ipNo,
                patientName = name,
                noteType = "Admission Note",
                title = "Initial Surgery Ward Admission Note",
                date = dateStr,
                time = timeStr,
                authorDoctor = juniorResident,
                content = "Patient $name ($age Y/$gender) admitted under Unit S-IV ($wardBed) with diagnosis: $diagnosis. Primary Consultant: $consultant."
            )
        )

        return pId
    }

    suspend fun saveDraftNote(
        draftId: Int,
        patientId: Int,
        ipNumber: String,
        patientName: String,
        noteType: String,
        title: String,
        doctorName: String,
        content: String
    ): Int {
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

        val note = ClinicalNoteEntity(
            id = draftId,
            patientId = patientId,
            ipNumber = ipNumber,
            patientName = patientName,
            noteType = noteType,
            title = title,
            date = dateStr,
            time = timeStr,
            authorDoctor = doctorName,
            content = content,
            status = "Draft"
        )
        return noteDao.insertNote(note).toInt()
    }

    suspend fun addClinicalNote(
        patientId: Int,
        ipNumber: String,
        patientName: String,
        noteType: String,
        title: String,
        doctorName: String,
        content: String,
        draftId: Int = 0
    ) {
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

        noteDao.insertNote(
            ClinicalNoteEntity(
                id = draftId,
                patientId = patientId,
                ipNumber = ipNumber,
                patientName = patientName,
                noteType = noteType,
                title = title,
                date = dateStr,
                time = timeStr,
                authorDoctor = doctorName,
                content = content,
                status = "Signed"
            )
        )
    }

    suspend fun deleteNote(id: Int) {
        if (id != 0) {
            noteDao.deleteNote(id)
        }
    }

    suspend fun addProcedure(
        patientId: Int,
        ipNumber: String,
        patientName: String,
        procedureName: String,
        performedBy: String,
        anesthesia: String,
        indication: String,
        notes: String
    ) {
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        procedureDao.insertProcedure(
            ProcedureEntity(
                patientId = patientId,
                ipNumber = ipNumber,
                patientName = patientName,
                procedureName = procedureName,
                date = dateStr,
                performedBy = performedBy,
                anesthesia = anesthesia,
                indication = indication,
                notes = notes
            )
        )
    }

    suspend fun addConsent(
        patientId: Int,
        ipNumber: String,
        patientName: String,
        consentType: String,
        doctorInCharge: String,
        witnessName: String,
        riskFactors: String
    ) {
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        consentDao.insertConsent(
            ConsentRecordEntity(
                patientId = patientId,
                ipNumber = ipNumber,
                patientName = patientName,
                consentType = consentType,
                doctorInCharge = doctorInCharge,
                witnessName = witnessName,
                date = dateStr,
                isSigned = true,
                riskFactorsDisclosed = riskFactors
            )
        )
    }

    suspend fun dischargePatient(patientId: Int, dischargeAdvice: String, doctorName: String) {
        val patient = patientDao.getPatientById(patientId) ?: return
        patientDao.dischargePatient(patientId)

        // Add Discharge Summary Note
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

        noteDao.insertNote(
            ClinicalNoteEntity(
                patientId = patientId,
                ipNumber = patient.ipNumber,
                patientName = patient.name,
                noteType = "Discharge Summary",
                title = "Official Unit S-IV Discharge Summary",
                date = dateStr,
                time = timeStr,
                authorDoctor = doctorName,
                content = """
                    DISCHARGE SUMMARY - DEPT OF GENERAL SURGERY (UNIT S-IV)
                    Government Theni Medical College & Hospital
                    
                    Patient Name: ${patient.name} (${patient.age}Y/${patient.gender})
                    IP No: ${patient.ipNumber} | Ward: ${patient.wardBed}
                    Date of Admission: ${patient.admissionDate} | Date of Discharge: $dateStr
                    Diagnosis: ${patient.diagnosis}
                    Consultant: ${patient.consultant}
                    
                    HOSPITAL COURSE & ADVICE:
                    $dischargeAdvice
                    
                    FOLLOW UP:
                    Review in Surgery Outpatient Department (Unit S-IV OPD) on Tuesday / Friday at 09:00 AM with reports.
                """.trimIndent()
            )
        )
    }

    suspend fun updatePatientStatus(patientId: Int, newStatus: String) {
        val p = patientDao.getPatientById(patientId) ?: return
        patientDao.updatePatient(p.copy(status = newStatus))
    }
}
