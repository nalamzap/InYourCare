package dev.nalamzap.inyourcare.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import dev.nalamzap.inyourcare.data.local.AppDatabase
import dev.nalamzap.inyourcare.data.repository.AppRepository

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    val repository = AppRepository(
        database.medicineDao(),
        database.visitDao(),
        database.attachmentDao()
    )
}
