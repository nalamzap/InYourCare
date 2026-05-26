package dev.nalamzap.inyourcare.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.nalamzap.inyourcare.data.model.Medicine
import dev.nalamzap.inyourcare.data.model.Visit
import java.time.format.DateTimeFormatter

import androidx.compose.ui.tooling.preview.Preview
import dev.nalamzap.inyourcare.ui.theme.InYourCareTheme
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    medsToday: List<Medicine>,
    recentVisits: List<Visit>,
    onMedicationClick: (Long) -> Unit,
    onVisitClick: (Long) -> Unit
) {
    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = { 
                    Column {
                        Text("Good Morning! ☀️", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("Your health journey today", style = MaterialTheme.typography.bodyLarge)
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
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
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            DashboardSection(
                title = "Meds for Today 💊",
                icon = Icons.Rounded.Medication
            ) {
                if (medsToday.isEmpty()) {
                    Text("All clear! No meds scheduled today. ✨", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    medsToday.forEach { med ->
                        SummaryCard(
                            title = med.name,
                            subtitle = med.dosage,
                            onClick = { onMedicationClick(med.id) }
                        )
                    }
                }
            }

            DashboardSection(
                title = "Recent Visits 🏥",
                icon = Icons.Rounded.MedicalServices
            ) {
                if (recentVisits.isEmpty()) {
                    Text("No recent visits logged.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    recentVisits.forEach { visit ->
                        SummaryCard(
                            title = "Dr. ${visit.doctorName}",
                            subtitle = visit.date.format(DateTimeFormatter.ofPattern("MMM dd")),
                            onClick = { onVisitClick(visit.id) }
                        )
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                shape = MaterialTheme.shapes.extraLarge,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Healthy Tip", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f))
                        Text("Drinking water after taking medicine helps absorption! 💧", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun DashboardPreview() {
    InYourCareTheme {
        DashboardScreen(
            medsToday = listOf(
                Medicine(id = 1, name = "Vitamin C", dosage = "500mg", frequency = "Daily", timings = emptyList(), startDate = LocalDate.now()),
                Medicine(id = 2, name = "B12", dosage = "1000mcg", frequency = "Daily", timings = emptyList(), startDate = LocalDate.now())
            ),
            recentVisits = listOf(
                Visit(id = 1, doctorName = "Smith", date = LocalDate.now(), reason = "Checkup")
            ),
            onMedicationClick = {},
            onVisitClick = {}
        )
    }
}

@Composable
fun DashboardSection(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            content()
        }
    }
}

@Composable
fun SummaryCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
        ListItem(
            headlineContent = { Text(title, fontWeight = FontWeight.Bold) },
            supportingContent = { Text(subtitle) },
            colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent)
        )
    }
}
