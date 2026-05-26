package dev.nalamzap.inyourcare.ui.visits

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.nalamzap.inyourcare.data.model.Attachment
import dev.nalamzap.inyourcare.data.model.AttachmentType
import dev.nalamzap.inyourcare.data.model.Visit
import dev.nalamzap.inyourcare.data.repository.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class VisitViewModel(
    application: Application,
    private val repository: AppRepository
) : AndroidViewModel(application) {

    val allVisits: StateFlow<List<Visit>> = repository.allVisits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    suspend fun getVisitById(id: Long): Visit? {
        return repository.getVisitById(id)
    }

    fun getAttachmentsForVisit(visitId: Long) = repository.getAttachmentsForVisit(visitId)

    fun saveVisit(visit: Visit, imageUris: List<Pair<Uri, AttachmentType>>) {
        viewModelScope.launch {
            val visitId = if (visit.id == 0L) {
                repository.insertVisit(visit)
            } else {
                repository.updateVisit(visit)
                visit.id
            }

            imageUris.forEach { (uri, type) ->
                val internalUri = saveImageToInternalStorage(uri)
                if (internalUri != null) {
                    repository.insertAttachment(
                        Attachment(
                            type = type,
                            uri = internalUri,
                            visitId = visitId
                        )
                    )
                }
            }
        }
    }

    fun deleteVisit(visit: Visit) {
        viewModelScope.launch {
            repository.deleteVisit(visit)
            // Note: Ideally also delete associated physical image files
        }
    }

    private fun saveImageToInternalStorage(uri: Uri): String? {
        return try {
            val context = getApplication<Application>()
            val inputStream = context.contentResolver.openInputStream(uri)
            val fileName = "img_${UUID.randomUUID()}.jpg"
            val file = File(context.filesDir, fileName)
            val outputStream = FileOutputStream(file)
            inputStream?.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
