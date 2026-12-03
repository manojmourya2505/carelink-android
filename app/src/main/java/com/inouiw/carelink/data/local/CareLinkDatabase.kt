package com.inouiw.carelink.data.local

// What it does: the Room database. It lists the tables and gives access to the queries.
// On the phone it is one file called carelink.db.

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PatientEntity::class,
        UserEntity::class,
        AppointmentEntity::class,
        MedicationEntity::class,
        PrescriptionOrderEntity::class,
        AllergyEntity::class,
        ImmunisationEntity::class,
        TestResultEntity::class,
        MessageEntity::class,
    ],
    version = 1,
    exportSchema = false
)
// The database. Every table is listed in the annotation above.
abstract class CareLinkDatabase : RoomDatabase() {
    abstract fun dao(): CareLinkDao

    companion object {
        // Creates the database file. 'version = 1' must go up by one whenever a table changes.
        fun create(context: Context): CareLinkDatabase =
            Room.databaseBuilder(context.applicationContext, CareLinkDatabase::class.java, "carelink.db")
                .build()
    }
}
