package com.mindmatrix.karunadakala.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle

@Composable
fun SeedDataScreen(
    onSeedClick: () -> Unit,
    isSeeding: Boolean,
    isSeedingDone: Boolean,
    isSeedingError: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Seed Database",
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "This will populate Firestore with initial data",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Art Forms, Artisans, and Events will be added.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))

                when {
                    isSeeding -> {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Seeding data...")
                    }
                    isSeedingDone -> {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Data seeded successfully!", color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("You can now close this screen and use the app.")
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onSeedClick) {
                            Text("Seed Again")
                        }
                    }
                    !isSeedingError.isNullOrEmpty() -> {
                        Text("Error: $isSeedingError", color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onSeedClick) {
                            Text("Retry")
                        }
                    }
                    else -> {
                        Button(
                            onClick = onSeedClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text("Start Seeding")
                        }
                    }
                }
            }
        }
    }
}