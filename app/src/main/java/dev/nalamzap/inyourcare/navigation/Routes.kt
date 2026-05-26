package dev.nalamzap.inyourcare.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route : NavKey {
    @Serializable
    data object Dashboard : Route

    @Serializable
    data object Medications : Route

    @Serializable
    data object Visits : Route

    @Serializable
    data object Vault : Route

    @Serializable
    data class MedicineDetail(val medicineId: Long) : Route

    @Serializable
    data class VisitDetail(val visitId: Long) : Route

    @Serializable
    data class AddEditMedicine(val medicineId: Long? = null) : Route

    @Serializable
    data class AddEditVisit(val visitId: Long? = null) : Route
}
