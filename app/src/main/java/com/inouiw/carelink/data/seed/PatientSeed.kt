package com.inouiw.carelink.data.seed

// What it does: adds fake demo data on the first run, so the app has something to show.
// The NHS number 943 476 5919 is a published NHS test number, not a real person.

import androidx.room.withTransaction
import com.inouiw.carelink.data.local.AllergyEntity
import com.inouiw.carelink.data.local.AppointmentEntity
import com.inouiw.carelink.data.local.CareLinkDatabase
import com.inouiw.carelink.data.local.ImmunisationEntity
import com.inouiw.carelink.data.local.MedicationEntity
import com.inouiw.carelink.data.local.MessageEntity
import com.inouiw.carelink.data.local.PatientEntity
import com.inouiw.carelink.data.local.TestResultEntity
import com.inouiw.carelink.data.local.UserEntity
import com.inouiw.carelink.data.security.PasswordHasher

// Demo data: one patient, one login, appointments, medicines, results and messages.
/**
 * Demo patient record. Everything here is fictional demo data.
 * NHS number 943 476 5919 is a published NHS test number, not a real patient.
 */
object PatientSeed {
    const val PATIENT_ID = 1L
    const val DEMO_EMAIL = "manojmourya@gmail.com"
    const val DEMO_PASSWORD = "test1234"

    // Adds the demo data only if the database is empty.
    // 'withTransaction' means everything is saved, or nothing is.
    suspend fun seedIfEmpty(db: CareLinkDatabase) {
        val dao = db.dao()
        if (dao.patientCount() > 0) return

        val salt = PasswordHasher.newSalt()
        val hash = PasswordHasher.hash(DEMO_PASSWORD, salt)

        db.withTransaction {
            dao.insertPatient(
                PatientEntity(
                    id = PATIENT_ID,
                    fullName = "Manoj Mourya Neeli",
                    preferredName = "Manoj",
                    nhsNumber = "943 476 5919",
                    dateOfBirth = "1995-06-14",
                    sex = "Male",
                    phone = "07700 900123",
                    address = "Flat 4, 21 Tonbridge Road, Maidstone, Kent ME16 8RX",
                    gpPractice = "Riverside Medical Centre",
                    gpPracticeAddress = "12 Station Road, Maidstone ME14 1AB",
                    nominatedPharmacy = "Boots Pharmacy, High Street, Maidstone",
                )
            )
            dao.insertUser(UserEntity(DEMO_EMAIL, PATIENT_ID, hash, salt, biometricEnabled = false))

            dao.insertAppointments(
                listOf(
                    AppointmentEntity(
                        1, PATIENT_ID, "Blood pressure review", "Dr Sarah Patel (GP)",
                        "Riverside Medical Centre", "12 Station Road, Maidstone ME14 1AB",
                        "2026-12-08T10:30", 15, "IN_PERSON", "BOOKED",
                        "Bring your home blood pressure readings from the last 7 days and a list of any medicines you take. Arrive 5 minutes early to check in."
                    ),
                    AppointmentEntity(
                        2, PATIENT_ID, "Blood test results call", "James Okafor (Practice Nurse)",
                        "Telephone appointment", "We will call 07700 900123",
                        "2026-12-18T14:15", 10, "PHONE", "BOOKED",
                        "The nurse will call to talk about your cholesterol and vitamin D results from 24 November. Please keep your phone nearby; we will try twice."
                    ),
                    AppointmentEntity(
                        3, PATIENT_ID, "Annual asthma review", "James Okafor (Practice Nurse)",
                        "Video consultation", "A link will be sent by text",
                        "2027-01-11T09:40", 20, "VIDEO", "BOOKED",
                        "Have your inhalers with you. You'll get a text with the video link 15 minutes before."
                    ),
                    AppointmentEntity(
                        4, PATIENT_ID, "Fasting blood test", "Priya Sharma (Healthcare Assistant)",
                        "Riverside Medical Centre", "12 Station Road, Maidstone ME14 1AB",
                        "2026-11-24T08:20", 10, "IN_PERSON", "ATTENDED",
                        "No food for 10 to 12 hours before. Water is fine."
                    ),
                    AppointmentEntity(
                        5, PATIENT_ID, "Flu vaccination", "Riverside flu clinic",
                        "Riverside Medical Centre", "12 Station Road, Maidstone ME14 1AB",
                        "2026-10-14T11:00", 5, "IN_PERSON", "ATTENDED",
                        "Seasonal flu vaccine."
                    ),
                )
            )

            dao.insertMedications(
                listOf(
                    MedicationEntity(1, PATIENT_ID, "Amlodipine 5mg tablets", "Take ONE tablet once a day", "28 tablets", true, "2026-11-10"),
                    MedicationEntity(2, PATIENT_ID, "Clenil Modulite 100micrograms/dose inhaler", "Inhale TWO puffs twice a day", "1 x 200 dose inhaler", true, "2026-10-28"),
                    MedicationEntity(3, PATIENT_ID, "Salbutamol 100micrograms/dose inhaler", "Inhale ONE or TWO puffs when needed", "1 x 200 dose inhaler", true, "2026-09-15"),
                    MedicationEntity(4, PATIENT_ID, "Colecalciferol 800 unit capsules", "Take ONE capsule once a day", "30 capsules", true, "2026-11-26"),
                )
            )

            dao.insertAllergies(
                listOf(AllergyEntity(1, PATIENT_ID, "Penicillin", "Itchy rash", "2019-03-02"))
            )

            dao.insertImmunisations(
                listOf(
                    ImmunisationEntity(1, PATIENT_ID, "Influenza (seasonal)", "2026-10-14"),
                    ImmunisationEntity(2, PATIENT_ID, "Tetanus, diphtheria and polio booster", "2022-03-03"),
                    ImmunisationEntity(3, PATIENT_ID, "Hepatitis A", "2019-08-21"),
                )
            )

            val taken = "2026-11-24"
            dao.insertTestResults(
                listOf(
                    TestResultEntity(1, PATIENT_ID, "Cholesterol", "Total cholesterol", "5.4", "mmol/L", "under 5.0", "HIGH", taken),
                    TestResultEntity(2, PATIENT_ID, "Cholesterol", "LDL cholesterol", "3.3", "mmol/L", "under 3.0", "HIGH", taken),
                    TestResultEntity(3, PATIENT_ID, "Cholesterol", "HDL cholesterol", "1.1", "mmol/L", "above 1.0", "NORMAL", taken),
                    TestResultEntity(4, PATIENT_ID, "Diabetes", "HbA1c", "39", "mmol/mol", "under 42", "NORMAL", taken),
                    TestResultEntity(5, PATIENT_ID, "Kidney", "eGFR", "over 90", "mL/min/1.73m²", "over 90", "NORMAL", taken),
                    TestResultEntity(6, PATIENT_ID, "Kidney", "Creatinine", "82", "µmol/L", "59 to 104", "NORMAL", taken),
                    TestResultEntity(7, PATIENT_ID, "Kidney", "Sodium", "139", "mmol/L", "133 to 146", "NORMAL", taken),
                    TestResultEntity(8, PATIENT_ID, "Kidney", "Potassium", "4.3", "mmol/L", "3.5 to 5.3", "NORMAL", taken),
                    TestResultEntity(9, PATIENT_ID, "Liver", "ALT", "28", "U/L", "under 41", "NORMAL", taken),
                    TestResultEntity(10, PATIENT_ID, "Blood count", "Haemoglobin", "148", "g/L", "130 to 170", "NORMAL", taken),
                    TestResultEntity(11, PATIENT_ID, "Vitamins", "Vitamin D", "38", "nmol/L", "50 to 175", "LOW", taken),
                )
            )

            dao.insertMessages(
                listOf(
                    MessageEntity(
                        1, PATIENT_ID, "Riverside Medical Centre", "Your blood test results are back",
                        "Dr Patel has reviewed your results from 24 November. Your cholesterol and vitamin D need a follow-up. A nurse call has been booked for 18 December.",
                        "2026-11-27T16:05", isRead = false
                    ),
                    MessageEntity(
                        2, PATIENT_ID, "Riverside Medical Centre", "Flu vaccine reminder",
                        "You are eligible for a free flu vaccine this winter.",
                        "2026-09-29T09:00", isRead = true
                    ),
                )
            )
        }
    }
}
