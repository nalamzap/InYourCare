package dev.nalamzap.inyourcare.ui.vault

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import dev.nalamzap.inyourcare.data.model.Attachment

import androidx.compose.ui.tooling.preview.Preview
import dev.nalamzap.inyourcare.ui.theme.InYourCareTheme
import dev.nalamzap.inyourcare.data.model.AttachmentType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultScreen(
    attachments: List<Attachment>
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Document Vault 🔐", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
            )
        }
    ) { padding ->
        if (attachments.isEmpty()) {
            EmptyVaultContent(modifier = Modifier.padding(padding))
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(120.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(attachments) { attachment ->
                    Card(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        AsyncImage(
                            model = attachment.uri,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun VaultPreview() {
    InYourCareTheme {
        VaultScreen(
            attachments = listOf(
                Attachment(id = 1, type = AttachmentType.PRESCRIPTION, uri = ""),
                Attachment(id = 2, type = AttachmentType.BILL, uri = "")
            )
        )
    }
}

@Composable
fun EmptyVaultContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Rounded.PhotoLibrary,
            contentDescription = null,
            modifier = Modifier.size(120.dp),
            tint = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Your vault is empty!",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = androidx.compose.ui.graphics.Color.Gray
        )
        Text(
            text = "Attach prescriptions or bills to your visits! ✨",
            style = MaterialTheme.typography.bodyLarge,
            color = androidx.compose.ui.graphics.Color.Gray
        )
    }
}
