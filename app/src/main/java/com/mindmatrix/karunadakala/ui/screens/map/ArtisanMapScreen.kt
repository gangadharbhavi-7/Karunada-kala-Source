package com.mindmatrix.karunadakala.ui.screens.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.model.*
import com.google.maps.android.compose.*
import com.mindmatrix.karunadakala.data.model.Artisan
import com.mindmatrix.karunadakala.ui.screens.*
import com.mindmatrix.karunadakala.ui.theme.*
import com.mindmatrix.karunadakala.viewmodel.MapViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ArtisanMapScreen(
    onArtisanClick: (String) -> Unit,
    viewModel: MapViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedArtisan by remember { mutableStateOf<Artisan?>(null) }

    val karnatakaCenter = LatLng(14.5, 75.7)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(karnatakaCenter, 6.5f)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            KKTopBar(
                title    = "Artisan Map",
                subtitle = "Tap a pin to see artisan details"
            )

            Row(
                modifier = Modifier.fillMaxWidth().background(Surface).padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LegendItem("🔵 Workshop", WorkshopColor)
                LegendItem("🔴 Performance", PerformanceColor)
                Spacer(Modifier.weight(1f))
                Text("${uiState.artisans.size} artisans", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    uiState.isLoading -> FullScreenLoading()
                    uiState.error != null -> ErrorCard(uiState.error!!, viewModel::loadArtisans)
                    else -> {
                        GoogleMap(
                            modifier              = Modifier.fillMaxSize(),
                            cameraPositionState   = cameraPositionState,
                            uiSettings            = MapUiSettings(zoomControlsEnabled = true, myLocationButtonEnabled = false)
                        ) {
                            uiState.artisans.forEach { artisan ->
                                val pos = LatLng(artisan.latitude, artisan.longitude)
                                val isWorkshop = artisan.type.equals("workshop", ignoreCase = true)
                                Marker(
                                    state   = MarkerState(position = pos),
                                    title   = artisan.name,
                                    snippet = "${artisan.artFormName} · ${artisan.district}",
                                    icon    = BitmapDescriptorFactory.defaultMarker(
                                        if (isWorkshop) BitmapDescriptorFactory.HUE_AZURE
                                        else            BitmapDescriptorFactory.HUE_RED
                                    ),
                                    onClick = {
                                        selectedArtisan = artisan
                                        false
                                    }
                                )
                            }
                        }
                    }
                }

                selectedArtisan?.let { artisan ->
                    ArtisanBottomSheet(
                        artisan        = artisan,
                        onViewProfile  = { onArtisanClick(artisan.id) },
                        onDismiss      = { selectedArtisan = null },
                        modifier       = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(50)).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
    }
}

@Composable
fun ArtisanBottomSheet(
    artisan: Artisan,
    onViewProfile: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier  = modifier.fillMaxWidth().padding(12.dp),
        shape     = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        colors    = CardDefaults.cardColors(containerColor = Surface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier         = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(PrimaryLight),
                    contentAlignment = Alignment.Center
                ) {
                    KKImage(
                        url                = artisan.photoUrl,
                        contentDescription = artisan.name,
                        modifier           = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(artisan.name, style = MaterialTheme.typography.titleLarge, color = PrimaryDark, fontWeight = FontWeight.Bold)
                    Text(artisan.artFormName, style = MaterialTheme.typography.bodySmall, color = KarnatakaRed)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(13.dp))
                        Text(artisan.district, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                    }
                }
                ArtisanTypeBadge(artisan.type)
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = OnSurfaceVariant)
                }
            }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick  = onViewProfile,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape    = RoundedCornerShape(12.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = KarnatakaRed)
            ) {
                Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("View Full Profile", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
        }
    }
}