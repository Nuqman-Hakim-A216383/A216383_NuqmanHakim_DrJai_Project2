package com.example.a216383_nuqmanhakim_drjai_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.a216383_nuqmanhakim_drjai_project2.data.cloud.CommunityAlert
import com.example.a216383_nuqmanhakim_drjai_project2.data.remote.IndicatorPoint
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ================================================================
// SCREEN 7: DATA INTEGRITI  (REST API via Retrofit)
// ================================================================
@Composable
fun DataIntegritiScreen(
    state: DataUiState,
    country: String,
    onSelectCountry: (String) -> Unit,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        ScreenTitle(title = "Data Integriti", badge = "API · World Bank")

        Text(
            text = "Skor Kawalan Rasuah (Control of Corruption), -2.5 lemah hingga +2.5 kukuh.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Country chips: tapping one calls the API again
        ChipRow(
            options = CountryOptions.map { it.second },
            selected = CountryOptions.first { it.first == country }.second,
            onSelect = { name -> onSelectCountry(CountryOptions.first { it.second == name }.first) }
        )

        // The screen shows ONE of the three states
        when (state) {
            is DataUiState.Loading -> CenterBox {
                CircularProgressIndicator()
                Text(
                    text = "Memuat data dari World Bank...",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            is DataUiState.Error -> CenterBox {
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
                Button(onClick = onRetry, modifier = Modifier.padding(top = 12.dp)) {
                    Text(text = "Cuba lagi")
                }
            }

            is DataUiState.Success -> {
                val latest = state.points.first()
                LatestScoreCard(point = latest)
                Text(
                    text = "Trend tahunan",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(state.points) { point -> ScoreRow(point) }
                    item {
                        Text(
                            text = "Sumber: World Bank, Worldwide Governance Indicators",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LatestScoreCard(point: IndicatorPoint) {
    val positive = point.value >= 0
    AppCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Skor terkini (${point.year})",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = String.format(Locale.US, "%+.2f", point.value),
                style = MaterialTheme.typography.displaySmall,
                color = if (positive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            Text(
                text = if (positive) "Di atas purata dunia" else "Di bawah purata dunia",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ScoreRow(point: IndicatorPoint) {
    // map -2.5..+2.5 to 0..1 for the bar
    val progress = ((point.value + 2.5) / 5.0).toFloat().coerceIn(0f, 1f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = point.year,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.width(48.dp)
        )
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(MaterialTheme.shapes.small)
        )
        Text(
            text = String.format(Locale.US, "%+.2f", point.value),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}

// ================================================================
// SCREEN 8: KOMUNITI  (Firebase Firestore, shared by all users)
// ================================================================
@Composable
fun KomunitiScreen(uiState: KomunitiUiState, onFilter: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        ScreenTitle(title = "Komuniti", badge = "Firestore · Langsung")

        Text(
            text = "Amaran tanpa nama daripada pengguna lain. Nama dan no. badan pegawai tidak pernah dikongsi.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        ChipRow(
            options = listOf("Semua") + Agencies,
            selected = uiState.filter,
            onSelect = onFilter
        )

        when {
            uiState.loading -> CenterBox { CircularProgressIndicator() }

            uiState.error.isNotEmpty() -> CenterBox {
                Text(text = uiState.error, color = MaterialTheme.colorScheme.error)
            }

            uiState.visibleAlerts.isEmpty() -> CenterBox {
                Text(
                    text = "Belum ada amaran. Hidupkan \"Kongsi ke Komuniti\" semasa mendaftar aduan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            else -> LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.visibleAlerts) { alert -> AlertCard(alert) }
            }
        }
    }
}

@Composable
private fun AlertCard(alert: CommunityAlert) {
    AppCard {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AgencyTag(name = alert.agency)
                Text(
                    text = "RM ${alert.amount}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = alert.location.ifBlank { "Lokasi tidak dinyatakan" },
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = formatTime(alert.timestamp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

private fun formatTime(millis: Long): String =
    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(millis))

// ================================================================
// Small shared pieces for the two new screens
// ================================================================
@Composable
private fun ScreenTitle(title: String, badge: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge)
        PillBadge(
            text = badge,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun ChipRow(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            val shape = MaterialTheme.shapes.small
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .border(1.dp, MaterialTheme.colorScheme.outline, shape)
                    .clickable { onSelect(option) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun CenterBox(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        content()
    }
}

// ================================================================
// PREVIEWS (sample data, no internet / Firebase needed)
// ================================================================
@Preview(name = "8 - Data Integriti", showBackground = true, widthDp = 360, heightDp = 700)
@Composable
fun PreviewDataIntegriti() {
    PreviewFrame {
        DataIntegritiScreen(
            state = DataUiState.Success(
                listOf(
                    IndicatorPoint("2023", 0.21),
                    IndicatorPoint("2022", 0.16),
                    IndicatorPoint("2021", 0.10)
                )
            ),
            country = "MY",
            onSelectCountry = {},
            onRetry = {}
        )
    }
}

@Preview(name = "9 - Komuniti", showBackground = true, widthDp = 360, heightDp = 700)
@Composable
fun PreviewKomuniti() {
    PreviewFrame {
        KomunitiScreen(
            uiState = KomunitiUiState(
                loading = false,
                alerts = listOf(
                    CommunityAlert("Polis", "Sekatan jalan, Kajang", 200, 1765400000000),
                    CommunityAlert("JPJ", "Plaza Tol Sungai Besi", 500, 1765300000000)
                )
            ),
            onFilter = {}
        )
    }
}
