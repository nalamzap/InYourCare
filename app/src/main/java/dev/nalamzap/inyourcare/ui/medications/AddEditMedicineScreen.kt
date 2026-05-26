package dev.nalamzap.inyourcare.ui.medications

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.nalamzap.inyourcare.data.model.Medicine
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

import androidx.compose.ui.tooling.preview.Preview
import dev.nalamzap.inyourcare.ui.theme.InYourCareTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMedicineScreen(
    initialMedicine: Medicine? = null,
    onSave: (Medicine) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf(initialMedicine?.name ?: "") }
    var dosage by remember { mutableStateOf(initialMedicine?.dosage ?: "") }
    var frequency by remember { mutableStateOf(initialMedicine?.frequency ?: "Daily") }
    var timings by remember { mutableStateOf(initialMedicine?.timings ?: listOf<LocalTime>()) }
    var startDate by remember { mutableStateOf(initialMedicine?.startDate ?: LocalDate.now()) }
    var isReminderEnabled by remember { mutableStateOf(initialMedicine?.isReminderEnabled ?: true) }

    var showTimePicker by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (initialMedicine == null) "Add Medicine ✨" else "Edit Medicine ✏️", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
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
                value = name,
                onValueChange = { name = it },
                label = { Text("Medicine Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                leadingIcon = { Icon(Icons.Rounded.Medication, contentDescription = null) }
            )

            OutlinedTextField(
                value = dosage,
                onValueChange = { dosage = it },
                label = { Text("Dosage (e.g., 1 tablet, 5ml)") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                leadingIcon = { Icon(Icons.Rounded.Numbers, contentDescription = null) }
            )

            Text("Frequency", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            val frequencies = listOf("Daily", "Twice Daily", "Three Times Daily", "Weekly")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                frequencies.take(3).forEach { freq ->
                    FilterChip(
                        selected = frequency == freq,
                        onClick = { frequency = freq },
                        label = { Text(freq) }
                    )
                }
            }

            Text("Reminder Timings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                timings.forEach { time ->
                    InputChip(
                        selected = true,
                        onClick = { timings = timings.filter { it != time } },
                        label = { Text(time.format(DateTimeFormatter.ofPattern("HH:mm"))) },
                        trailingIcon = { Icon(Icons.Rounded.Close, contentDescription = "Remove", modifier = Modifier.size(16.dp)) }
                    )
                }
                AssistChip(
                    onClick = { showTimePicker = true },
                    label = { Text("Add Time") },
                    leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null) }
                )
            }

            ListItem(
                headlineContent = { Text("Start Date") },
                supportingContent = { Text(startDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))) },
                leadingContent = { Icon(Icons.Rounded.CalendarToday, contentDescription = null) },
                trailingContent = {
                    TextButton(onClick = { showDatePicker = true }) {
                        Text("Change")
                    }
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Reminders Enabled", style = MaterialTheme.typography.bodyLarge)
                }
                Switch(checked = isReminderEnabled, onCheckedChange = { isReminderEnabled = it })
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (name.isNotEmpty()) {
                        onSave(
                            Medicine(
                                id = initialMedicine?.id ?: 0L,
                                name = name,
                                dosage = dosage,
                                frequency = frequency,
                                timings = timings,
                                startDate = startDate,
                                isReminderEnabled = isReminderEnabled
                            )
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Text("Save Medication", style = MaterialTheme.typography.titleMedium)
            }
        }
    }

    if (showTimePicker) {
        val state = rememberTimePickerState()
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    timings = (timings + LocalTime.of(state.hour, state.minute)).distinct().sorted()
                    showTimePicker = false
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            },
            text = { TimePicker(state = state) }
        )
    }

    if (showDatePicker) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        startDate = LocalDate.ofEpochDay(it / (24 * 60 * 60 * 1000))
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
fun AddEditMedicinePreview() {
    InYourCareTheme {
        AddEditMedicineScreen(
            onSave = {},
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
