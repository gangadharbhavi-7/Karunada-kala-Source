package com.mindmatrix.karunadakala.ui.screens.events

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
//import androidx.hilt.navigation.compose.hiltViewModel
import com.mindmatrix.karunadakala.data.model.Event
import com.mindmatrix.karunadakala.ui.screens.*
import com.mindmatrix.karunadakala.ui.theme.*
import com.mindmatrix.karunadakala.viewmodel.EventsViewModel
import java.text.SimpleDateFormat
import java.util.*
import androidx.lifecycle.viewmodel.compose.viewModel


@Composable
fun EventsScreen(
    viewModel: EventsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        KKTopBar(title = "Upcoming Events", subtitle = "Karnataka Cultural Calendar")

        when {
            uiState.isLoading -> FullScreenLoading()
            uiState.error != null -> ErrorCard(uiState.error!!, viewModel::loadEvents)
            uiState.events.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No upcoming events", color = OnSurfaceVariant)
                }
            }
            else -> {
                LazyColumn(
                    contentPadding        = PaddingValues(16.dp),
                    verticalArrangement   = Arrangement.spacedBy(14.dp),
                    modifier              = Modifier.fillMaxSize()
                ) {
                    item {
                        Text(
                            "${uiState.events.size} upcoming events",
                            style  = MaterialTheme.typography.labelMedium,
                            color  = OnSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    items(uiState.events, key = { it.id }) { event ->
                        EventListCard(event = event)
                    }
                }
            }
        }
    }
}

@Composable
fun EventListCard(event: Event) {
    val sdf = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())
    val dateStr = event.date?.let { sdf.format(it.toDate()) } ?: "Date TBA"

    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(3.dp),
        colors    = CardDefaults.cardColors(containerColor = Surface)
    ) {
        Row(modifier = Modifier.padding(16.dp)) {

            // Date badge
            Box(
                modifier         = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(KarnatakaRed),
                contentAlignment = Alignment.Center
            ) {
                val parts = dateStr.split(" ")
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (parts.size >= 3) {
                        Text(parts[1], style = MaterialTheme.typography.headlineMedium,
                            color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                        Text(parts[2], style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f))
                    } else {
                        Text("📅", fontSize = 24.sp)
                    }
                }
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(event.title, style = MaterialTheme.typography.titleLarge, color = PrimaryDark,
                    fontWeight = FontWeight.Bold, maxLines = 2)
                Spacer(Modifier.height(4.dp))

                // Art form badge
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PerformingColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        event.artFormName,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        style    = MaterialTheme.typography.labelSmall,
                        color    = PerformingColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null,
                        tint = OnSurfaceVariant, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(event.venue, style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant, maxLines = 1)
                }

                Spacer(Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarToday, contentDescription = null,
                        tint = Primary, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(dateStr, style = MaterialTheme.typography.labelMedium,
                        color = Primary, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}