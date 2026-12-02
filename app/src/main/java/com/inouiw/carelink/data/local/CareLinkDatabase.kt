package com.inouiw.carelink.data.local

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
abstract class CareLinkDatabase : RoomDatabase() {
    abstract fun dao(): CareLinkDao

    companion object {
        fun create(context: Context): CareLinkDatabase =
            Room.databaseBuilder(context.applicationContext, CareLinkDatabase::class.java, "carelink.db")
                .build()
    }
}
