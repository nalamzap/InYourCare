package dev.nalamzap.inyourcare.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attachments")
data class Attachment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: AttachmentType,
    val uri: String,
    val medicineId: Long? = null,
    val visitId: Long? = null
)

enum class AttachmentType {
    PRESCRIPTION,
    BILL
}
