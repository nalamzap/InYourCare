package dev.nalamzap.inyourcare.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.nalamzap.inyourcare.data.model.Medicine
import dev.nalamzap.inyourcare.data.model.Visit
import dev.nalamzap.inyourcare.data.repository.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

class DashboardViewModel(
    private val repository: AppRepository
) : ViewModel() {

    val medicationsToTakeToday: StateFlow<List<Medicine>> = repository.allMedicines
        .map { medicines ->
            medicines.filter { it.isReminderEnabled } // Simplification: assume all enabled ones are for today
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentVisits: StateFlow<List<Visit>> = repository.allVisits
        .map { it.take(3) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
