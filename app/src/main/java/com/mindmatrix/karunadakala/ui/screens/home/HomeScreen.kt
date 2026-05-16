@file:OptIn(ExperimentalMaterial3Api::class)

package com.mindmatrix.karunadakala.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.mindmatrix.karunadakala.data.model.ArtForm
import com.mindmatrix.karunadakala.data.model.Event
import com.mindmatrix.karunadakala.ui.screens.*
import com.mindmatrix.karunadakala.ui.theme.*
import com.mindmatrix.karunadakala.viewmodel.HomeViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun HomeScreen(
    onArtFormClick: (String) -> Unit,
    onExploreClick: () -> Unit,
    onMapClick: () -> Unit,
    onEventsClick: () -> Unit,
    onAdminClick: () -> Unit = {},
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Hero Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(PrimaryDark, Primary)
                        )
                    )
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "ಕರ್ನಾಟಕ ಕಲಾ",
                        fontSize = 20.sp,
                        color = KarnatakaYellow,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Karunada-Kala Source",
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Discover Karnataka's Living Heritage",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(shape = RoundedCornerShape(8.dp), color = KarnatakaYellow) {
                            Text(
                                "🎭 Art",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = OnBackground,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Surface(shape = RoundedCornerShape(8.dp), color = KarnatakaRed) {
                            Text(
                                "🗺 Map",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Surface(shape = RoundedCornerShape(8.dp), color = Color.White.copy(alpha = 0.2f)) {
                            Text(
                                "🤖 AI",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Quick Action Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard("Explore Arts", Icons.Filled.Explore, KarnatakaRed, Modifier.weight(1f), onExploreClick)
                QuickActionCard("Artisan Map", Icons.Filled.LocationOn, WorkshopColor, Modifier.weight(1f), onMapClick)
                QuickActionCard("Events", Icons.Filled.Event, PerformingColor, Modifier.weight(1f), onEventsClick)
            }
        }

        // Admin Seed Button
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clickable(onClick = { viewModel.seedData() }),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = KarnatakaRed.copy(alpha = 0.15f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Build,
                        contentDescription = "Admin",
                        tint = KarnatakaRed,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "🔧 Admin: Seed Database (Click to seed data)",
                        style = MaterialTheme.typography.labelMedium,
                        color = KarnatakaRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Upcoming Events Section
        item { SectionHeader("Upcoming Events", "See All", onEventsClick) }

        if (uiState.isLoading) {
            item {
                Box(
                    Modifier.fillMaxWidth().height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Primary)
                }
            }
        } else if (uiState.events.isEmpty()) {
            item {
                EmptyEventsCard()
            }
        } else {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.events) { event ->
                        EventCard(event = event)
                    }
                }
            }
        }

        // Featured Art Forms Section
        item { Spacer(Modifier.height(16.dp)) }
        item { SectionHeader("Featured Art Forms", "Explore All", onExploreClick) }

        if (uiState.isLoading) {
            item {
                Box(
                    Modifier.fillMaxWidth().height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Primary)
                }
            }
        } else if (uiState.featuredArtForms.isEmpty()) {
            item {
                EmptyArtFormsCard()
            }
        } else {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.featuredArtForms) { artForm ->
                        FeaturedArtFormCard(
                            artForm = artForm,
                            onClick = { onArtFormClick(artForm.id) }
                        )
                    }
                }
            }
        }

        // Heritage Info Banner
        item {
            Spacer(Modifier.height(16.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryLight)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🏛️", fontSize = 40.sp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Karnataka's Cultural Heritage",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryDark,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "50+ recognised traditional art forms. Explore, learn, and connect with artisans directly.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionCard(label: String, icon: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun EventCard(event: Event) {
    val (color, emoji) = getArtFormStyle(event.artFormName)

    Card(
        modifier = Modifier.width(260.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column {
            // Colored header with emoji
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 56.sp)
            }

            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    event.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryDark,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    event.artFormName,
                    style = MaterialTheme.typography.labelMedium,
                    color = color
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = OnSurfaceVariant
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        event.venue,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant,
                        maxLines = 1
                    )
                }
                event.date?.let { ts ->
                    Spacer(Modifier.height(4.dp))
                    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    Text(
                        sdf.format(ts.toDate()),
                        style = MaterialTheme.typography.labelSmall,
                        color = Primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun FeaturedArtFormCard(artForm: ArtForm, onClick: () -> Unit) {
    val (color, emoji) = getArtFormStyle(artForm.name)

    Card(
        modifier = Modifier
            .width(160.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column {
            // Colored header with emoji
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 52.sp)
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    artForm.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryDark,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    artForm.district,
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant,
                    maxLines = 1
                )
                Spacer(Modifier.height(4.dp))
                CategoryBadge(artForm.category)
            }
        }
    }
}

@Composable
fun EmptyEventsCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Surface)
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("📅", fontSize = 40.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                "No upcoming events",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant
            )
            Text(
                "Check back later for cultural events",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun EmptyArtFormsCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Surface)
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🎭", fontSize = 40.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                "No art forms found",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant
            )
            Text(
                "Click the Admin button to seed data",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}