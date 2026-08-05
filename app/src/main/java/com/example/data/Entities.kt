package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patients")
data class PatientEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val ipNumber: String,
    val name: String,
    val age: Int,
    val gender: String, // "Male", "Female", "Transgender"
    val wardBed: String, // e.g., "Surgical Ward 4 - Bed 12"
    val admissionDate: String,
    val diagnosis: String,
    val unit: String = "Unit S-IV",
    val consultant: String,
    val juniorResident: String,
    val status: String, // "Admitted", "Post-Op", "Pre-Op", "Discharged"
    val isDischargeSummaryPending: Boolean = true
)

@Entity(tableName = "clinical_notes")
data class ClinicalNoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val patientId: Int,
    val ipNumber: String,
    val patientName: String,
    val noteType: String, // "Admission Note", "Discharge Summary", "Operative Note", "Procedure Note", "Daily Progress Note", "Consent Form"
    val title: String,
    val date: String,
    val time: String,
    val authorDoctor: String,
    val content: String,
    val additionalDataJson: String = "", // e.g. Pre-op evaluation, Operative findings, POD day, advice
    val status: String = "Signed" // "Draft", "Signed"
)

@Entity(tableName = "procedures")
data class ProcedureEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val patientId: Int,
    val ipNumber: String,
    val patientName: String,
    val procedureName: String, // "Incision & Drainage", "Primary Suturing", "ICD Insertion", "Foley Catheterization", "Central Line"
    val date: String,
    val performedBy: String,
    val anesthesia: String,
    val indication: String,
    val notes: String
)

@Entity(tableName = "consent_records")
data class ConsentRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val patientId: Int,
    val ipNumber: String,
    val patientName: String,
    val consentType: String, // "High Risk Surgical Consent", "General Anesthesia Consent", "Blood Transfusion Consent"
    val doctorInCharge: String,
    val witnessName: String,
    val date: String,
    val isSigned: Boolean,
    val riskFactorsDisclosed: String
)
