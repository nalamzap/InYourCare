package dev.nalamzap.inyourcare.ui.medications

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.nalamzap.inyourcare.data.model.Medicine
import dev.nalamzap.inyourcare.data.repository.AppRepository
import dev.nalamzap.inyourcare.reminders.ReminderReceiver
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

class MedicationViewModel(
    application: Application,
    private val repository: AppRepository
) : AndroidViewModel(application) {

    val allMedicines: StateFlow<List<Medicine>> = repository.allMedicines
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    suspend fun getMedicineById(id: Long): Medicine? {
        return repository.getMedicineById(id)
    }

    fun saveMedicine(medicine: Medicine) {
        viewModelScope.launch {
            val id = if (medicine.id == 0L) {
                repository.insertMedicine(medicine)
            } else {
                repository.updateMedicine(medicine)
                medicine.id
            }
            
            if (medicine.isReminderEnabled) {
                scheduleReminders(medicine.copy(id = id))
            } else {
                cancelReminders(medicine.id)
            }
        }
    }

    fun deleteMedicine(medicine: Medicine) {
        viewModelScope.launch {
            repository.deleteMedicine(medicine)
            cancelReminders(medicine.id)
        }
    }

    private fun scheduleReminders(medicine: Medicine) {
        // Clean up old WorkManager tasks if any
        androidx.work.WorkManager.getInstance(getApplication()).cancelAllWorkByTag("medication_${medicine.id}")

        val alarmManager = getApplication<Application>().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        medicine.timings.forEachIndexed { index, time ->
            val intent = Intent(getApplication(), ReminderReceiver::class.java).apply {
                putExtra("medicine_name", medicine.name)
                putExtra("dosage", medicine.dosage)
                // Use unique action or ID to distinguish between different medicines/timings
                action = "dev.nalamzap.inyourcare.REMIND_${medicine.id}_$index"
            }

            val pendingIntent = PendingIntent.getBroadcast(
                getApplication(),
                (medicine.id.toInt() * 100) + index,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val triggerTime = calculateTriggerTime(time)
            
            // For medication, exact alarms are better.
            // Note: On Android 12+, we need SCHEDULE_EXACT_ALARM permission
            try {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            } catch (e: SecurityException) {
                // Fallback to inexact if permission is missing
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }
        }
    }

    private fun cancelReminders(medicineId: Long) {
        val alarmManager = getApplication<Application>().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        // In a real app, we'd need to know how many timings there were to cancel all of them, 
        // or store the pending intent IDs. 
        // Simplified: cancel by creating matching intents (requires knowing index)
        // Better: Medicine should probably have its timings as a separate entity with IDs.
        // For now, let's assume max 10 timings.
        for (index in 0..10) {
            val intent = Intent(getApplication(), ReminderReceiver::class.java).apply {
                action = "dev.nalamzap.inyourcare.REMIND_${medicineId}_$index"
            }
            val pendingIntent = PendingIntent.getBroadcast(
                getApplication(),
                (medicineId.toInt() * 100) + index,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            pendingIntent?.let { alarmManager.cancel(it) }
        }
    }

    private fun calculateTriggerTime(time: LocalTime): Long {
        val now = LocalDateTime.now()
        var scheduledTime = now.with(time)
        if (scheduledTime.isBefore(now)) {
            scheduledTime = scheduledTime.plusDays(1)
        }
        return scheduledTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
}
