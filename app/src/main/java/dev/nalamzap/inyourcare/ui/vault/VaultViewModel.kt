package dev.nalamzap.inyourcare.ui.vault

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.nalamzap.inyourcare.data.model.Attachment
import dev.nalamzap.inyourcare.data.repository.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class VaultViewModel(
    private val repository: AppRepository
) : ViewModel() {

    val allAttachments: StateFlow<List<Attachment>> = repository.allAttachments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
