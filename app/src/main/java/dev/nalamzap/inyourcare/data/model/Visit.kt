package dev.nalamzap.inyourcare.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "visits")
data class Visit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val doctorName: String,
    val hospitalName: String? = null,
    val date: LocalDate,
    val reason: String,
    val notes: String? = null
)
