package dev.nalamzap.inyourcare.data.repository

import dev.nalamzap.inyourcare.data.local.AttachmentDao
import dev.nalamzap.inyourcare.data.local.MedicineDao
import dev.nalamzap.inyourcare.data.local.VisitDao
import dev.nalamzap.inyourcare.data.model.Attachment
import dev.nalamzap.inyourcare.data.model.Medicine
import dev.nalamzap.inyourcare.data.model.Visit
import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val medicineDao: MedicineDao,
    private val visitDao: VisitDao,
    private val attachmentDao: AttachmentDao
) {
    // Medicine
    val allMedicines: Flow<List<Medicine>> = medicineDao.getAllMedicines()
    suspend fun getMedicineById(id: Long) = medicineDao.getMedicineById(id)
    suspend fun insertMedicine(medicine: Medicine) = medicineDao.insertMedicine(medicine)
    suspend fun updateMedicine(medicine: Medicine) = medicineDao.updateMedicine(medicine)
    suspend fun deleteMedicine(medicine: Medicine) = medicineDao.deleteMedicine(medicine)

    // Visit
    val allVisits: Flow<List<Visit>> = visitDao.getAllVisits()
    suspend fun getVisitById(id: Long) = visitDao.getVisitById(id)
    suspend fun insertVisit(visit: Visit) = visitDao.insertVisit(visit)
    suspend fun updateVisit(visit: Visit) = visitDao.updateVisit(visit)
    suspend fun deleteVisit(visit: Visit) = visitDao.deleteVisit(visit)

    // Attachment
    val allAttachments: Flow<List<Attachment>> = attachmentDao.getAllAttachments()
    fun getAttachmentsForMedicine(medicineId: Long) = attachmentDao.getAttachmentsForMedicine(medicineId)
    fun getAttachmentsForVisit(visitId: Long) = attachmentDao.getAttachmentsForVisit(visitId)
    suspend fun insertAttachment(attachment: Attachment) = attachmentDao.insertAttachment(attachment)
    suspend fun deleteAttachment(attachment: Attachment) = attachmentDao.deleteAttachment(attachment)
}
