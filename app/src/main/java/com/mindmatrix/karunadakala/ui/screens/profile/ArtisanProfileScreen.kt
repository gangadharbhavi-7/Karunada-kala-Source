package com.mindmatrix.karunadakala.ui.screens.profile

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mindmatrix.karunadakala.ui.screens.*
import com.mindmatrix.karunadakala.ui.theme.*
import com.mindmatrix.karunadakala.viewmodel.ProfileViewModel

@Composable
fun ArtisanProfileScreen(
    artisanId: String,
    onBack: () -> Unit,
    onSignupClick: (String) -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(artisanId) { viewModel.loadArtisan(artisanId) }

    when {
        uiState.isLoading -> FullScreenLoading()
        uiState.error != null -> ErrorCard(uiState.error!!) { viewModel.loadArtisan(artisanId) }
        uiState.artisan == null -> ErrorCard("Artisan not found") { onBack() }
        else -> {
            val artisan = uiState.artisan!!
            val isWorkshop = artisan.type.equals("workshop", ignoreCase = true)

            Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

                Box(
                    modifier = Modifier.fillMaxWidth().height(200.dp).background(
                        Brush.verticalGradient(
                            listOf(
                                if (isWorkshop) WorkshopColor else PerformanceColor,
                                if (isWorkshop) WorkshopColor.copy(0.7f) else PerformanceColor.copy(0.7f)
                            )
                        )
                    )
                ) {
                    IconButton(
                        onClick  = onBack,
                        modifier = Modifier.padding(16.dp).align(Alignment.TopStart)
                    ) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Column(
                        modifier            = Modifier.align(Alignment.BottomCenter).padding(bottom = 60.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .clip(CircleShape)
                                .border(3.dp, KarnatakaYellow, CircleShape)
                                .background(PrimaryLight),
                            contentAlignment = Alignment.Center
                        ) {
                            if (artisan.photoUrl.isNotBlank()) {
                                KKImage(
                                    url = artisan.photoUrl,
                                    contentDescription = artisan.name,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text("👤", fontSize = 40.sp)
                            }
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).offset(y = (-20).dp),
                    shape    = RoundedCornerShape(20.dp),
                    elevation= CardDefaults.cardElevation(6.dp),
                    colors   = CardDefaults.cardColors(containerColor = Surface)
                ) {
                    Column(
                        modifier            = Modifier.padding(20.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(artisan.name, style = MaterialTheme.typography.displayMedium, color = PrimaryDark, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(6.dp))
                        Text(artisan.artFormName, style = MaterialTheme.typography.titleMedium, color = KarnatakaRed)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            ArtisanTypeBadge(artisan.type)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(14.dp))
                                Text(artisan.district, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                            }
                        }
                    }
                }

                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text("About", style = MaterialTheme.typography.headlineMedium, color = PrimaryDark, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(artisan.bio, style = MaterialTheme.typography.bodyLarge, color = OnBackground, lineHeight = 26.sp)

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick  = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${artisan.phone}"))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth().height(60.dp),
                        shape    = RoundedCornerShape(16.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = KarnatakaRed),
                        elevation= ButtonDefaults.buttonElevation(4.dp)
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Tap to Call", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                            Text(artisan.phone, fontSize = 11.sp, color = Color.White.copy(0.85f))
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    OutlinedButton(
                        onClick  = { onSignupClick(artisan.artFormName) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape    = RoundedCornerShape(14.dp),
                        border   = BorderStroke(2.dp, Primary),
                        colors   = ButtonDefaults.outlinedButtonColors(contentColor = Primary)
                    ) {
                        Icon(Icons.Filled.School, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Register for Workshop", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }

                    Spacer(Modifier.height(24.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        InfoCard("Art Form", artisan.artFormName, "🎭", Modifier.weight(1f))
                        InfoCard("District", artisan.district, "📍", Modifier.weight(1f))
                    }

                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
fun InfoCard(label: String, value: String, emoji: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape    = RoundedCornerShape(14.dp),
        colors   = CardDefaults.cardColors(containerColor = PrimaryLight)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(emoji, fontSize = 22.sp)
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, color = PrimaryDark, fontWeight = FontWeight.SemiBold, maxLines = 2)
        }
    }
}