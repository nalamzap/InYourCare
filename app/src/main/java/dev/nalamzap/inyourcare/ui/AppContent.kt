package dev.nalamzap.inyourcare.ui

import android.app.Application
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import dev.nalamzap.inyourcare.data.local.AppDatabase
import dev.nalamzap.inyourcare.data.model.*
import dev.nalamzap.inyourcare.data.repository.AppRepository
import dev.nalamzap.inyourcare.navigation.Route
import dev.nalamzap.inyourcare.ui.medications.*
import dev.nalamzap.inyourcare.ui.visits.*
import dev.nalamzap.inyourcare.ui.vault.*
import dev.nalamzap.inyourcare.ui.dashboard.*

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun AppContent() {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val database = AppDatabase.getDatabase(application)
    val repository = AppRepository(
        database.medicineDao(),
        database.visitDao(),
        database.attachmentDao()
    )

    val dashboardViewModel: DashboardViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return DashboardViewModel(repository) as T
            }
        }
    )

    val medicationViewModel: MedicationViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MedicationViewModel(application, repository) as T
            }
        }
    )

    val visitViewModel: VisitViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return VisitViewModel(application, repository) as T
            }
        }
    )

    val vaultViewModel: VaultViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return VaultViewModel(repository) as T
            }
        }
    )

    val backStack = rememberNavBackStack(Route.Dashboard)
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>()

    val currentRoute = backStack.lastOrNull() ?: Route.Dashboard
    
    val selectedItem = when (currentRoute) {
        is Route.Dashboard -> Route.Dashboard
        is Route.Medications, is Route.MedicineDetail, is Route.AddEditMedicine -> Route.Medications
        is Route.Visits, is Route.VisitDetail, is Route.AddEditVisit -> Route.Visits
        is Route.Vault -> Route.Vault
        else -> Route.Dashboard
    }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            item(
                selected = selectedItem == Route.Dashboard,
                onClick = { 
                    if (selectedItem != Route.Dashboard) {
                        backStack.clear()
                        backStack.add(Route.Dashboard)
                    }
                },
                icon = { Icon(Icons.Rounded.Dashboard, contentDescription = "Dashboard") },
                label = { Text("Dashboard") }
            )
            item(
                selected = selectedItem == Route.Medications,
                onClick = { 
                    if (selectedItem != Route.Medications) {
                        backStack.clear()
                        backStack.add(Route.Medications)
                    }
                },
                icon = { Icon(Icons.Rounded.Medication, contentDescription = "Medications") },
                label = { Text("Meds") }
            )
            item(
                selected = selectedItem == Route.Visits,
                onClick = { 
                    if (selectedItem != Route.Visits) {
                        backStack.clear()
                        backStack.add(Route.Visits)
                    }
                },
                icon = { Icon(Icons.Rounded.History, contentDescription = "Visits") },
                label = { Text("Visits") }
            )
            item(
                selected = selectedItem == Route.Vault,
                onClick = { 
                    if (selectedItem != Route.Vault) {
                        backStack.clear()
                        backStack.add(Route.Vault)
                    }
                },
                icon = { Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Vault") },
                label = { Text("Vault") }
            )
        }
    ) {
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            sceneStrategy = listDetailStrategy,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = { key ->
                when (val route = key as Route) {
                    is Route.Dashboard -> NavEntry(key) { 
                        val medsToday by dashboardViewModel.medicationsToTakeToday.collectAsState()
                        val recentVisits by dashboardViewModel.recentVisits.collectAsState()
                        DashboardScreen(
                            medsToday = medsToday,
                            recentVisits = recentVisits,
                            onMedicationClick = { id -> backStack.add(Route.MedicineDetail(id)) },
                            onVisitClick = { id -> backStack.add(Route.VisitDetail(id)) }
                        )
                    }
                    is Route.Medications -> NavEntry(key, metadata = ListDetailSceneStrategy.listPane()) {
                        val medicines by medicationViewModel.allMedicines.collectAsState()
                        MedicationListScreen(
                            medicines = medicines,
                            onMedicineClick = { id -> backStack.add(Route.MedicineDetail(id)) },
                            onAddClick = { backStack.add(Route.AddEditMedicine()) }
                        )
                    }
                    is Route.MedicineDetail -> NavEntry(key, metadata = ListDetailSceneStrategy.detailPane()) {
                        var medicine by remember { mutableStateOf<Medicine?>(null) }
                        LaunchedEffect(route.medicineId) {
                            medicine = medicationViewModel.getMedicineById(route.medicineId)
                        }
                        MedicineDetailScreen(
                            medicine = medicine,
                            onEditClick = { backStack.add(Route.AddEditMedicine(route.medicineId)) },
                            onDeleteClick = { 
                                medicine?.let { medicationViewModel.deleteMedicine(it) }
                                backStack.removeLastOrNull()
                            },
                            onBack = { backStack.removeLastOrNull() }
                        )
                    }
                    is Route.Visits -> NavEntry(key, metadata = ListDetailSceneStrategy.listPane()) {
                        val visits by visitViewModel.allVisits.collectAsState()
                        VisitListScreen(
                            visits = visits,
                            onVisitClick = { id -> backStack.add(Route.VisitDetail(id)) },
                            onAddVisitClick = { backStack.add(Route.AddEditVisit()) }
                        )
                    }
                    is Route.VisitDetail -> NavEntry(key, metadata = ListDetailSceneStrategy.detailPane()) {
                        var visit by remember { mutableStateOf<Visit?>(null) }
                        val attachments by visitViewModel.getAttachmentsForVisit(route.visitId).collectAsState(initial = emptyList())
                        LaunchedEffect(route.visitId) {
                            visit = visitViewModel.getVisitById(route.visitId)
                        }
                        VisitDetailScreen(
                            visit = visit,
                            attachments = attachments,
                            onEditClick = { backStack.add(Route.AddEditVisit(route.visitId)) },
                            onDeleteClick = { 
                                visit?.let { visitViewModel.deleteVisit(it) }
                                backStack.removeLastOrNull()
                            },
                            onBack = { backStack.removeLastOrNull() }
                        )
                    }
                    is Route.Vault -> NavEntry(key) { 
                        val attachments by vaultViewModel.allAttachments.collectAsState()
                        VaultScreen(attachments = attachments)
                    }
                    is Route.AddEditMedicine -> NavEntry(key) { 
                        var initialMedicine by remember { mutableStateOf<Medicine?>(null) }
                        LaunchedEffect(route.medicineId) {
                            if (route.medicineId != null) {
                                initialMedicine = medicationViewModel.getMedicineById(route.medicineId)
                            }
                        }
                        AddEditMedicineScreen(
                            initialMedicine = initialMedicine,
                            onSave = { 
                                medicationViewModel.saveMedicine(it)
                                backStack.removeLastOrNull()
                            },
                            onBack = { backStack.removeLastOrNull() }
                        )
                    }
                    is Route.AddEditVisit -> NavEntry(key) { 
                        var initialVisit by remember { mutableStateOf<Visit?>(null) }
                        LaunchedEffect(route.visitId) {
                            if (route.visitId != null) {
                                initialVisit = visitViewModel.getVisitById(route.visitId)
                            }
                        }
                        AddEditVisitScreen(
                            initialVisit = initialVisit,
                            onSave = { visit, images -> 
                                visitViewModel.saveVisit(visit, images)
                                backStack.removeLastOrNull()
                            },
                            onBack = { backStack.removeLastOrNull() }
                        )
                    }
                }
            }
        )
    }
}
