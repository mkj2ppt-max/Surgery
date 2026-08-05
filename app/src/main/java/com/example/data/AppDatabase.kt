package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        PatientEntity::class,
        ClinicalNoteEntity::class,
        ProcedureEntity::class,
        ConsentRecordEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun patientDao(): PatientDao
    abstract fun clinicalNoteDao(): ClinicalNoteDao
    abstract fun procedureDao(): ProcedureDao
    abstract fun consentDao(): ConsentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "su_iv_surgery_database"
                )
                    .addCallback(AppDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class AppDatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialSurgicalData(database)
                    }
                }
            }

            private suspend fun populateInitialSurgicalData(db: AppDatabase) {
                val patientDao = db.patientDao()
                val noteDao = db.clinicalNoteDao()
                val procDao = db.procedureDao()
                val consentDao = db.consentDao()

                // Patient 1
                val p1Id = patientDao.insertPatient(
                    PatientEntity(
                        ipNumber = "IP-2026-8941",
                        name = "M. Murugan",
                        age = 42,
                        gender = "Male",
                        wardBed = "Male Surgical Ward (Unit S-IV) - Bed 04",
                        admissionDate = "2026-08-03",
                        diagnosis = "Acute Appendicitis with Localized Peritonitis",
                        consultant = "Prof. Dr. R. Sundararajan, MS",
                        juniorResident = "Dr. K. Vignesh, JR-2",
                        status = "Post-Op",
                        isDischargeSummaryPending = true
                    )
                ).toInt()

                // Patient 2
                val p2Id = patientDao.insertPatient(
                    PatientEntity(
                        ipNumber = "IP-2026-8945",
                        name = "K. Lakshmi",
                        age = 58,
                        gender = "Female",
                        wardBed = "Female Surgical Ward (Unit S-IV) - Bed 11",
                        admissionDate = "2026-08-04",
                        diagnosis = "Symptomatic Cholelithiasis (Gallstone Disease)",
                        consultant = "Dr. M. Selvam, MS (Assoc. Prof)",
                        juniorResident = "Dr. P. Arunkumar, JR-1",
                        status = "Pre-Op",
                        isDischargeSummaryPending = true
                    )
                ).toInt()

                // Patient 3
                val p3Id = patientDao.insertPatient(
                    PatientEntity(
                        ipNumber = "IP-2026-8910",
                        name = "R. Velusamy",
                        age = 65,
                        gender = "Male",
                        wardBed = "Male Surgical Ward (Unit S-IV) - Bed 18",
                        admissionDate = "2026-07-31",
                        diagnosis = "Right Inguinal Hernia (Lichtenstein Mesh Repair Done)",
                        consultant = "Prof. Dr. R. Sundararajan, MS",
                        juniorResident = "Dr. K. Vignesh, JR-2",
                        status = "Admitted",
                        isDischargeSummaryPending = true
                    )
                ).toInt()

                // Patient 4 (Discharged recently, pending summary)
                val p4Id = patientDao.insertPatient(
                    PatientEntity(
                        ipNumber = "IP-2026-8890",
                        name = "S. Saravanan",
                        age = 35,
                        gender = "Male",
                        wardBed = "Male Surgical Ward (Unit S-IV) - Bed 02",
                        admissionDate = "2026-07-28",
                        diagnosis = "Right Thigh Abscess (Incision & Drainage Done)",
                        consultant = "Dr. M. Selvam, MS",
                        juniorResident = "Dr. P. Arunkumar, JR-1",
                        status = "Discharged",
                        isDischargeSummaryPending = true
                    )
                ).toInt()

                // Clinical Notes
                noteDao.insertNote(
                    ClinicalNoteEntity(
                        patientId = p1Id,
                        ipNumber = "IP-2026-8941",
                        patientName = "M. Murugan",
                        noteType = "Operative Note",
                        title = "Emergency Open Appendectomy",
                        date = "2026-08-03",
                        time = "22:15",
                        authorDoctor = "Dr. K. Vignesh, JR-2",
                        content = """
                            OPERATIVE NOTE - UNIT S-IV
                            Procedure: Open Emergency Appendectomy under SA
                            Anesthesia: Spinal Anesthesia (0.5% Bupivacaine 3.0 ml)
                            Surgeon: Dr. K. Vignesh (JR-2) under supervision of Prof. Dr. R. Sundararajan
                            Incision: Gridiron incision in right iliac fossa
                            Intraoperative Findings:
                            - Appendix retrocecal, inflamed, swollen (8x1.5 cm) with fibrinous exudate.
                            - Base intact, no cecal perforation.
                            - Free serosanguinous fluid (~30ml) in RIF drained.
                            Procedure Steps:
                            1. Mesoappendix crushed, ligated with 2-0 Vicryl.
                            2. Appendix crushed at base, ligated with 1-0 Silk and divided.
                            3. Appendicular stump invaginated using purse-string suture.
                            4. Peritoneal wash given with warm normal saline.
                            5. Closure in layers (Peritoneum 2-0 Vicryl, Muscle 1 Vicryl, Skin stapled).
                            Post-op status: Stable, Shifted to Ward S-IV.
                        """.trimIndent()
                    )
                )

                noteDao.insertNote(
                    ClinicalNoteEntity(
                        patientId = p1Id,
                        ipNumber = "IP-2026-8941",
                        patientName = "M. Murugan",
                        noteType = "Daily Progress Note",
                        title = "POD-1 Ward Round Assessment",
                        date = "2026-08-04",
                        time = "08:30",
                        authorDoctor = "Dr. K. Vignesh, JR-2",
                        content = """
                            POD-1 Progress Note (Unit S-IV)
                            S/O: Mild incisional pain (3/10). Passed flatus (+). No vomiting.
                            O/E: Conscious, oriented, febrile 98.4°F. PR: 78/min, BP: 120/80 mmHg.
                            Abdomen: Soft, non-distended. RIF dressing clean, dry, no soakage.
                            Bowel Sounds: Present.
                            Plan:
                            1. Continue IV Ceftriaxone 1g BD, IV Metronidazole 500mg TDS.
                            2. IV Paracetamol 1g BD.
                            3. Sips of water allowed today, soft diet from evening if tolerated.
                            4. Mobilize in ward.
                        """.trimIndent()
                    )
                )

                noteDao.insertNote(
                    ClinicalNoteEntity(
                        patientId = p2Id,
                        ipNumber = "IP-2026-8945",
                        patientName = "K. Lakshmi",
                        noteType = "Admission Note",
                        title = "Surgical Admission Evaluation",
                        date = "2026-08-04",
                        time = "10:15",
                        authorDoctor = "Dr. P. Arunkumar, JR-1",
                        content = """
                            ADMISSION NOTE - UNIT S-IV
                            C/O: Right hypochondriac pain off and on for 2 months, aggravated after fatty meals.
                            H/O Present Illness: Episodic biliary colic. No history of jaundice, fever, or melena.
                            Physical Exam: Soft, tenderness in right hypochondrium. Murphy's Sign (+).
                            Ultrasound Abdomen: Multiple gallbladder calculi (largest 12mm), GB wall 2.8mm, CBD normal (4.2mm).
                            Plan: Elective Laparoscopic Cholecystectomy scheduled for Thursday.
                        """.trimIndent()
                    )
                )

                // Procedures
                procDao.insertProcedure(
                    ProcedureEntity(
                        patientId = p4Id,
                        ipNumber = "IP-2026-8890",
                        patientName = "S. Saravanan",
                        procedureName = "Incision & Drainage (Thigh Abscess)",
                        date = "2026-07-28",
                        performedBy = "Dr. P. Arunkumar, JR-1",
                        anesthesia = "Local Anesthesia (2% Lignocaine)",
                        indication = "Flucutant tender abscess right anterior thigh (5x4 cm)",
                        notes = "Cruciate incision made over most fluctuant area. 45ml thick purulent pus evacuated. Pus swab sent for C/S. Corrugated rubber drain inserted and packed with Betadine gauze."
                    )
                )

                // Consents
                consentDao.insertConsent(
                    ConsentRecordEntity(
                        patientId = p1Id,
                        ipNumber = "IP-2026-8941",
                        patientName = "M. Murugan",
                        consentType = "High Risk Emergency Surgical Consent",
                        doctorInCharge = "Dr. K. Vignesh, JR-2",
                        witnessName = "Staff Nurse S. Jayanthi",
                        date = "2026-08-03",
                        isSigned = true,
                        riskFactorsDisclosed = "Infection, bleeding, visceral injury, anesthesia risks, conversion to open procedure."
                    )
                )

                consentDao.insertConsent(
                    ConsentRecordEntity(
                        patientId = p2Id,
                        ipNumber = "IP-2026-8945",
                        patientName = "K. Lakshmi",
                        consentType = "Elective Surgery & Laparoscopy Consent",
                        doctorInCharge = "Dr. P. Arunkumar, JR-1",
                        witnessName = "Staff Nurse M. Chitra",
                        date = "2026-08-04",
                        isSigned = true,
                        riskFactorsDisclosed = "Biliary leak, CBD injury, conversion to open cholecystectomy, bleeding, port site infection."
                    )
                )
            }
        }
    }
}
