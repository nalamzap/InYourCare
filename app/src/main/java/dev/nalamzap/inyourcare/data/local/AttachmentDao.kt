package dev.nalamzap.inyourcare.data.local

import androidx.room.*
import dev.nalamzap.inyourcare.data.model.Attachment
import kotlinx.coroutines.flow.Flow

@Dao
interface AttachmentDao {
    @Query("SELECT * FROM attachments")
    fun getAllAttachments(): Flow<List<Attachment>>

    @Query("SELECT * FROM attachments WHERE medicineId = :medicineId")
    fun getAttachmentsForMedicine(medicineId: Long): Flow<List<Attachment>>

    @Query("SELECT * FROM attachments WHERE visitId = :visitId")
    fun getAttachmentsForVisit(visitId: Long): Flow<List<Attachment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttachment(attachment: Attachment): Long

    @Delete
    suspend fun deleteAttachment(attachment: Attachment)
}
