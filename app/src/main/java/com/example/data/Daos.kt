package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PatientDao {
    @Query("SELECT * FROM patients ORDER BY id DESC")
    fun getAllPatients(): Flow<List<PatientEntity>>

    @Query("SELECT * FROM patients WHERE status != 'Discharged' ORDER BY id DESC")
    fun getActivePatients(): Flow<List<PatientEntity>>

    @Query("SELECT * FROM patients WHERE id = :id")
    suspend fun getPatientById(id: Int): PatientEntity?

    @Query("SELECT * FROM patients WHERE ipNumber = :ipNo LIMIT 1")
    suspend fun getPatientByIp(ipNo: String): PatientEntity?

    @Query("SELECT * FROM patients WHERE isDischargeSummaryPending = 1 ORDER BY id DESC")
    fun getPendingDischarges(): Flow<List<PatientEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatient(patient: PatientEntity): Long

    @Update
    suspend fun updatePatient(patient: PatientEntity)

    @Query("UPDATE patients SET status = 'Discharged', isDischargeSummaryPending = 0 WHERE id = :id")
    suspend fun dischargePatient(id: Int)
}

@Dao
interface ClinicalNoteDao {
    @Query("SELECT * FROM clinical_notes ORDER BY id DESC")
    fun getAllNotes(): Flow<List<ClinicalNoteEntity>>

    @Query("SELECT * FROM clinical_notes WHERE patientId = :patientId ORDER BY id DESC")
    fun getNotesForPatient(patientId: Int): Flow<List<ClinicalNoteEntity>>

    @Query("SELECT * FROM clinical_notes WHERE noteType = :type ORDER BY id DESC")
    fun getNotesByType(type: String): Flow<List<ClinicalNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: ClinicalNoteEntity): Long

    @Query("DELETE FROM clinical_notes WHERE id = :id")
    suspend fun deleteNote(id: Int)
}

@Dao
interface ProcedureDao {
    @Query("SELECT * FROM procedures ORDER BY id DESC")
    fun getAllProcedures(): Flow<List<ProcedureEntity>>

    @Query("SELECT * FROM procedures WHERE patientId = :patientId ORDER BY id DESC")
    fun getProceduresForPatient(patientId: Int): Flow<List<ProcedureEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProcedure(procedure: ProcedureEntity): Long
}

@Dao
interface ConsentDao {
    @Query("SELECT * FROM consent_records ORDER BY id DESC")
    fun getAllConsents(): Flow<List<ConsentRecordEntity>>

    @Query("SELECT * FROM consent_records WHERE patientId = :patientId ORDER BY id DESC")
    fun getConsentsForPatient(patientId: Int): Flow<List<ConsentRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConsent(consent: ConsentRecordEntity): Long
}
