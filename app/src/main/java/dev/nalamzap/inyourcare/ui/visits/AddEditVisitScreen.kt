package dev.nalamzap.inyourcare.ui.visits

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImage
import dev.nalamzap.inyourcare.data.model.AttachmentType
import dev.nalamzap.inyourcare.data.model.Visit
import dev.nalamzap.inyourcare.ui.theme.InYourCareTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditVisitScreen(
    initialVisit: Visit? = null,
    onSave: (Visit, List<Pair<Uri, AttachmentType>>) -> Unit,
    onBack: () -> Unit
) {
    var doctorName by remember { mutableStateOf(initialVisit?.doctorName ?: "") }
    var hospitalName by remember { mutableStateOf(initialVisit?.hospitalName ?: "") }
    var date by remember { mutableStateOf(initialVisit?.date ?: LocalDate.now()) }
    var reason by remember { mutableStateOf(initialVisit?.reason ?: "") }
    var notes by remember { mutableStateOf(initialVisit?.notes ?: "") }
    
    val selectedImages = remember { mutableStateListOf<Pair<Uri, AttachmentType>>() }
    var showDatePicker by remember { mutableStateOf(false) }

    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImages.add(it to AttachmentType.PRESCRIPTION)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (initialVisit == null) "Log Healthcare Visit 🏥" else "Edit Visit ✏️", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            OutlinedTextField(
                value = doctorName,
                onValueChange = { doctorName = it },
                label = { Text("Doctor's Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) }
            )

            OutlinedTextField(
                value = hospitalName,
                onValueChange = { hospitalName = it },
                label = { Text("Hospital/Clinic (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                leadingIcon = { Icon(Icons.Rounded.LocalHospital, contentDescription = null) }
            )

            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("Reason for Visit") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null) }
            )

            ListItem(
                headlineContent = { Text("Visit Date") },
                supportingContent = { Text(date.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))) },
                leadingContent = { Icon(Icons.Rounded.CalendarToday, contentDescription = null) },
                trailingContent = {
                    TextButton(onClick = { showDatePicker = true }) {
                        Text("Change")
                    }
                }
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes & Observation") },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                shape = MaterialTheme.shapes.large,
                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Notes, contentDescription = null) }
            )

            Text("Attachments (Prescriptions & Bills)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            
            if (selectedImages.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    selectedImages.forEach { (uri, type) ->
                        Card(
                            modifier = Modifier.size(100.dp),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Box {
                                AsyncImage(
                                    model = uri,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                IconButton(
                                    onClick = { selectedImages.remove(uri to type) },
                                    modifier = Modifier.align(Alignment.TopEnd).size(24.dp).padding(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove", tint = androidx.compose.ui.graphics.Color.White)
                                }
                                Badge(
                                    modifier = Modifier.align(Alignment.BottomStart).padding(4.dp),
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        type.name.lowercase().replaceFirstChar { it.uppercase() },
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { imageLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large
            ) {
                Icon(Icons.Rounded.AddAPhoto, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Attach Document")
            }

            Button(
                onClick = {
                    if (doctorName.isNotEmpty() && reason.isNotEmpty()) {
                        onSave(
                            Visit(
                                id = initialVisit?.id ?: 0L,
                                doctorName = doctorName,
                                hospitalName = hospitalName.ifEmpty { null },
                                date = date,
                                reason = reason,
                                notes = notes.ifEmpty { null }
                            ),
                            selectedImages.toList()
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Text("Save Visit Record", style = MaterialTheme.typography.titleMedium)
            }
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        date = LocalDate.ofEpochDay(it / (24 * 60 * 60 * 1000))
                    }
                    showDatePicker = false
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun AddEditVisitPreview() {
    InYourCareTheme {
        AddEditVisitScreen(
            onSave = { _, _ -> },
            onBack = {}
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement
    ) {
        content()
    }
}
