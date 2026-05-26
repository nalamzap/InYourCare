package dev.nalamzap.inyourcare.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalTime

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dosage: String,
    val frequency: String,
    val timings: List<LocalTime>,
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val isReminderEnabled: Boolean = true
)
