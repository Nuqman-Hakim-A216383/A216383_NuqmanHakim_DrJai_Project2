@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.a216383_nuqmanhakim_drjai_project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a216383_nuqmanhakim_drjai_project2.sensor.rememberGpsLocator
import com.example.a216383_nuqmanhakim_drjai_project2.ui.theme.WhistleSafeTheme
import android.widget.Toast
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

object Routes { //All the screens are route in here
    const val HOME = "home"
    const val DAFTAR = "daftar"
    const val SENARAI = "senarai"
    const val PROFIL = "profil"
    const val INFO = "info"
    const val PILIHAN = "pilihan"
    const val BUTIRAN = "butiran/{id}"
    const val DATA = "data"           // Project 2: API screen
    const val KOMUNITI = "komuniti"   // Project 2: Firestore screen
    fun butiran(id: Int) = "butiran/$id"
}

internal val Agencies = listOf("Polis", "JPJ", "Imigresen", "Kastam")
private val QuickAmounts = listOf("50", "100", "200", "500")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as WhistleApplication
        setContent {
            val viewModel: AduanViewModel = viewModel(factory = AduanViewModel.Factory(app.repository))
            val uiState by viewModel.uiState.collectAsState()

            WhistleSafeTheme(darkTheme = uiState.darkTheme) {
                WhistleApp(viewModel = viewModel)
            }
        }
    }
}

// ================================================================
// APP ROOT
// ================================================================
@Composable
fun WhistleApp(
    viewModel: AduanViewModel = viewModel(),
    komunitiViewModel: KomunitiViewModel = viewModel(),   // Project 2: Firestore
    navController: NavHostController = rememberNavController()
) {
    val uiState by viewModel.uiState.collectAsState()
    val komunitiState by komunitiViewModel.uiState.collectAsState()

    // Short pop-up after sharing to Firestore
    val context = LocalContext.current
    LaunchedEffect(komunitiState.message) {
        if (komunitiState.message.isNotEmpty()) {
            Toast.makeText(context, komunitiState.message, Toast.LENGTH_SHORT).show()
            komunitiViewModel.clearMessage()
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            WhistleNavBar(
                currentRoute = currentRoute,
                onSelect = { route ->
                    if (route == Routes.HOME) {
                        navController.popBackStack(Routes.HOME, inclusive = false)
                    } else {
                        navController.navigate(route) {
                            popUpTo(Routes.HOME) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(animationSpec = tween(300)) },
            exitTransition = { fadeOut(animationSpec = tween(300)) },
            popEnterTransition = { fadeIn(animationSpec = tween(300)) },
            popExitTransition = { fadeOut(animationSpec = tween(300)) }
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    uiState = uiState,
                    onNavigate = { route -> navController.navigate(route) }
                )
            }

            composable(Routes.DAFTAR) {
                // Project 2: GPS sensor fills the location field
                val gps = rememberGpsLocator(
                    onAddress = viewModel::setLocation,
                    onError = viewModel::showError
                )
                DaftarScreen(
                    draft = uiState.draft,
                    error = uiState.error,
                    onDraftChange = viewModel::updateDraft,
                    onSubmit = {
                        val draft = uiState.draft
                        val share = uiState.shareToCommunity
                        if (viewModel.submitDraft()) {           // 1. save full report in Room
                            if (share) {
                                komunitiViewModel.shareAnonymously(draft)  // 2. anonymous copy to Firestore
                            }
                            navController.popBackStack()
                        }
                    },
                    onBack = { navController.popBackStack() },
                    locating = gps.isLocating,
                    onUseLocation = gps.start,
                    shareToCommunity = uiState.shareToCommunity,
                    onShareChange = viewModel::setShareToCommunity
                )
            }

            composable(Routes.SENARAI) {
                SenaraiScreen(
                    reports = uiState.reports,
                    onOpen = { id -> navController.navigate(Routes.butiran(id)) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.PROFIL) {
                ProfilScreen(
                    uiState = uiState,
                    onNicknameChange = viewModel::setNickname,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.INFO) {
                InfoScreen()
            }

            composable(Routes.PILIHAN) {
                PilihanScreen(
                    uiState = uiState,
                    onAnonymousChange = viewModel::setAnonymous,
                    onDarkChange = viewModel::setDarkTheme,
                    onClearAll = viewModel::clearAll
                )
            }

            // Project 2: SCREEN 7 - API (Retrofit)
            composable(Routes.DATA) {
                val dataViewModel: DataViewModel = viewModel()
                val dataState by dataViewModel.state.collectAsState()
                val country by dataViewModel.country.collectAsState()
                DataIntegritiScreen(
                    state = dataState,
                    country = country,
                    onSelectCountry = dataViewModel::selectCountry,
                    onRetry = dataViewModel::load
                )
            }

            // Project 2: SCREEN 8 - Cloud (Firestore)
            composable(Routes.KOMUNITI) {
                LaunchedEffect(Unit) { komunitiViewModel.startListening() }
                KomunitiScreen(
                    uiState = komunitiState,
                    onFilter = komunitiViewModel::setFilter
                )
            }

            composable(
                route = Routes.BUTIRAN,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entry ->
                val id = entry.arguments?.getInt("id") ?: 0
                ButiranScreen(
                    aduan = uiState.reports.firstOrNull { it.id == id },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

// ================================================================
// SCREEN 1: UTAMA (HOME)
// ================================================================
@Composable
fun HomeScreen(
    uiState: AduanUiState,
    onNavigate: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        WhistleHeader(
            name = uiState.displayName,
            isAnonymous = uiState.anonymous,
            onProfileClick = { onNavigate(Routes.PROFIL) }
        )
        StatusCard(
            lastSent = uiState.lastSent,
            reportCount = uiState.reports.size,
            totalAmount = uiState.totalAmount
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Menu utama",
                style = MaterialTheme.typography.titleMedium
            )
            PillBadge(
                text = "SDG 16 · Integriti",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        RegisterCard(onClick = { onNavigate(Routes.DAFTAR) })
        MenuGrid(
            uiState = uiState,
            onNavigate = onNavigate,
            modifier = Modifier.weight(1f)
        )
    }
}

// ================================================================
// SCREEN 2: DAFTAR ADUAN
// ================================================================
@Composable
fun DaftarScreen(
    draft: Aduan,
    error: String,
    onDraftChange: (Aduan) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit,
    locating: Boolean = false,                    // Project 2: GPS busy?
    onUseLocation: () -> Unit = {},               // Project 2: GPS button
    shareToCommunity: Boolean = false,            // Project 2: Firestore opt-in
    onShareChange: (Boolean) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        BackButton(onBack = onBack)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Daftar aduan",
                style = MaterialTheme.typography.titleLarge
            )
            PillBadge(
                text = "Sulit & Selamat",
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }

        AppCard(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                FormField(
                    label = "Nama pegawai",
                    value = draft.officer,
                    onValueChange = { onDraftChange(draft.copy(officer = it)) },
                    leadingIcon = Icons.Filled.Person
                )
                FormField(
                    label = "No. badan",
                    value = draft.badge,
                    onValueChange = { onDraftChange(draft.copy(badge = it)) },
                    leadingIcon = Icons.Filled.Info
                )
                FormField(
                    label = "Lokasi kejadian",
                    value = draft.location,
                    onValueChange = { onDraftChange(draft.copy(location = it)) },
                    leadingIcon = Icons.Filled.LocationOn
                )
                // Project 2: GPS sensor button
                OutlinedButton(
                    onClick = onUseLocation,
                    enabled = !locating,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    if (locating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Text(text = "  Mengesan lokasi...")
                    } else {
                        Icon(
                            imageVector = Icons.Filled.MyLocation,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(text = "  Guna lokasi semasa (GPS)")
                    }
                }
                FormField(
                    label = "Jumlah rasuah (RM)",
                    value = draft.amount,
                    onValueChange = {
                        onDraftChange(draft.copy(amount = it.filter { c -> c.isDigit() }))
                    },
                    leadingIcon = Icons.Filled.Star,
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickAmounts.forEach { preset ->
                        val isSelected = draft.amount == preset
                        val chipShape = MaterialTheme.shapes.small
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(chipShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.secondaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                )
                                .clickable { onDraftChange(draft.copy(amount = preset)) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "RM $preset",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }

                Text(
                    text = "Pilih agensi terlibat",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Agencies.forEach { name ->
                        val selected = draft.agency == name
                        val shape = MaterialTheme.shapes.small
                        val chipBg by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                Color.Transparent
                            },
                            label = "agencyBg"
                        )
                        val chipBase = Modifier
                            .weight(1f)
                            .clip(shape)
                            .background(chipBg)
                        val chipStyled = if (selected) {
                            chipBase
                        } else {
                            chipBase.border(1.dp, MaterialTheme.colorScheme.outline, shape)
                        }
                        Box(
                            modifier = chipStyled
                                .clickable { onDraftChange(draft.copy(agency = name)) }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 1
                            )
                        }
                    }
                }

                // Project 2: opt-in to share an ANONYMOUS copy to Firestore
                SwitchRow(
                    title = "Kongsi ke Komuniti",
                    subtitle = "Tanpa nama & no. badan pegawai",
                    checked = shareToCommunity,
                    onCheckedChange = onShareChange
                )

                if (error.isNotEmpty()) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }

                Button(
                    onClick = onSubmit,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier
                            .size(20.dp)
                            .padding(end = 6.dp)
                    )
                    Text(text = "Hantar aduan")
                }
            }
        }
    }
}

// ================================================================
// SCREEN 3: SENARAI ADUAN
// ================================================================
@Composable
fun SenaraiScreen(
    reports: List<Aduan>,
    onOpen: (Int) -> Unit,
    onBack: () -> Unit,
    //onCLick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        BackButton(onBack = onBack)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Senarai aduan",
                style = MaterialTheme.typography.titleLarge
            )
            PillBadge(
                text = "${reports.size} rekod",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        if (reports.isEmpty()) {
            AppCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    IconTile(color = MaterialTheme.colorScheme.primaryContainer) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text(
                        text = "Tiada rekod aduan lagi",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                    Text(
                        text = "Semua laporan yang anda hantar akan dipaparkan di sini dengan selamat.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                reports.reversed().forEach { aduan ->
                    AduanItemCard(aduan = aduan, onClick = { onOpen(aduan.id) })
                }
            }
        }
    }

}

@Composable
private fun AduanItemCard(aduan: Aduan, onClick: () -> Unit) {
    AppCard(onClick = onClick) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AgencyTag(name = aduan.agency)
                    PillBadge(
                        text = "Diterima",
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                Text(
                    text = "#WS-" + aduan.id.toString().padStart(2, '0'),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = aduan.officer,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = aduan.location,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Text(
                    text = "RM ${aduan.amount}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "No. badan: ${aduan.badge}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Lihat butiran",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(start = 4.dp)
                    )
                }
            }
        }
    }
}

// ================================================================
// BUTIRAN ADUAN
// ================================================================
@Composable
fun ButiranScreen(aduan: Aduan?, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        BackButton(onBack = onBack)

        if (aduan == null) {
            Text(
                text = "Aduan tidak dijumpai.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Text(
                text = "Butiran aduan",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            AppCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AgencyTag(name = aduan.agency)
                        Text(
                            text = "RUJUKAN #WS-" + aduan.id.toString().padStart(2, '0'),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = aduan.officer,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                    Text(
                        text = "RM ${aduan.amount}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(bottom = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    DetailRow(label = "No. badan", value = aduan.badge)
                    DetailRow(label = "Lokasi kejadian", value = aduan.location)
                    DetailRow(label = "Agensi terlibat", value = aduan.agency)
                    DetailRow(label = "Status laporan", value = "Diterima · Sulit")

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Identiti pelapor dilindungi di bawah prinsip SDG 16.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ================================================================
// SCREEN 4: PROFIL
// ================================================================
@Composable
fun ProfilScreen(
    uiState: AduanUiState,
    onNicknameChange: (String) -> Unit,
    onBack: () -> Unit
) {
    var nameInput by remember(uiState.nickname) { mutableStateOf(uiState.nickname) }
    var justSaved by remember { mutableStateOf(false) }

    val hasUnsavedChanges = nameInput.trim() != uiState.nickname

    LaunchedEffect(justSaved) {
        if (justSaved) {
            delay(1500.milliseconds)
            justSaved = false
        }
    }

    val buttonContainer by animateColorAsState(
        targetValue = if (justSaved) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.primary
        },
        label = "saveBtnColor"
    )
    val buttonContent by animateColorAsState(
        targetValue = if (justSaved) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onPrimary
        },
        label = "saveBtnContent"
    )

    val rankTitle = when {
        uiState.reports.size >= 5 -> "Wira Integriti"
        uiState.reports.size >= 2 -> "Warga Prihatin"
        uiState.reports.size == 1 -> "Pelapor Aktif"
        else -> "Pemerhati Baru"
    }
    val rankProgress by animateFloatAsState(
        targetValue = (uiState.reports.size.coerceAtMost(5) / 5f),
        animationSpec = tween(500),
        label = "rankProgress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        BackButton(onBack = onBack)
        Text(
            text = "Profil",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        AppCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        nameInput = it
                        if (justSaved) justSaved = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = {
                        Icon(imageVector = Icons.Filled.Person, contentDescription = null)
                    },
                    label = { Text(text = "Nama panggilan") },
                    placeholder = { Text(text = "Contoh: Aiman") },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    shape = MaterialTheme.shapes.medium,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                )
                Text(
                    text = "Dipaparkan di skrin utama. Mod anonim boleh dihidupkan di Pilihan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp, bottom = 14.dp)
                )
                Button(
                    onClick = {
                        val cleaned = nameInput.trim()
                        nameInput = cleaned
                        onNicknameChange(cleaned)
                        justSaved = true
                    },
                    enabled = hasUnsavedChanges || justSaved,
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonContainer,
                        contentColor = buttonContent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    if (justSaved) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier
                                .size(18.dp)
                                .padding(end = 6.dp)
                        )
                        Text(text = "Nama disimpan")
                    } else {
                        Text(text = "Simpan nama")
                    }
                }
            }
        }

        AppCard(modifier = Modifier.padding(top = 12.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Tahap sumbangan SDG 16",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = rankTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    PillBadge(
                        text = "${uiState.reports.size.coerceAtMost(5)}/5 tahap",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(rankProgress)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }

        Text(
            text = "Ringkasan aktiviti",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 20.dp, bottom = 12.dp)
        )

        AppCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatBlock(label = "Jumlah aduan", value = uiState.reports.size.toString())
                    StatBlock(label = "Jumlah rasuah", value = "RM ${uiState.totalAmount}")
                }
                DetailRow(label = "Purata setiap aduan", value = "RM ${uiState.averageAmount}")
                Text(
                    text = "Mengikut agensi",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                )
                Agencies.forEach { name ->
                    AgencyBar(
                        name = name,
                        count = uiState.countFor(name),
                        total = uiState.reports.size
                    )
                }
            }
        }
    }
}

@Composable
private fun StatBlock(label: String, value: String) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AgencyBar(name: String, count: Int, total: Int) {
    val targetFraction = if (total == 0) 0f else count.toFloat() / total
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(400),
        label = "agencyFraction"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.width(88.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(10.dp)
                .clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}

// ================================================================
// SCREEN 5: INFO & PANDUAN
// ================================================================
@Composable
fun InfoScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Info & Panduan",
                style = MaterialTheme.typography.titleLarge
            )
            PillBadge(
                text = "SDG 16",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        InfoCard(
            title = "Cara membuat aduan",
            lines = listOf(
                "1. Tekan Pendaftaran aduan di skrin utama.",
                "2. Isi nama pegawai, no. badan, lokasi dan jumlah.",
                "3. Pilih agensi: Polis, JPJ, Imigresen atau Kastam.",
                "4. Tekan Hantar aduan, kemudian semak di Senarai aduan."
            )
        )
        InfoCard(
            title = "Tentang SDG 16",
            lines = listOf(
                "SDG 16 ialah Keamanan, Keadilan dan Institusi yang Kukuh.",
                "Rasuah melemahkan kepercayaan awam dan keadilan. WhistleSafe memperkasa rakyat untuk mencatat dan melaporkan salah laku dengan selamat."
            )
        )
        InfoCard(
            title = "Tips keselamatan pelapor",
            lines = listOf(
                "Catat tarikh, masa dan lokasi kejadian dengan tepat.",
                "Gunakan Mod anonim di Pilihan untuk melindungi identiti anda.",
                "Simpan sebarang bukti sokongan di tempat yang selamat."
            )
        )
        InfoCard(
            title = "Saluran Rasmi SPRM",
            lines = listOf(
                "Portal Rasmi SPRM: sprm.gov.my",
                "Talian Bebas Tol: 1-800-88-6000 · Lindungi identiti anda di bawah Akta Perlindungan Pemberi Maklumat 2010."
            )
        )
    }
}

@Composable
private fun InfoCard(title: String, lines: List<String>) {
    AppCard(modifier = Modifier.padding(bottom = 12.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            lines.forEach { line ->
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

// ================================================================
// SCREEN 6: PILIHAN
// ================================================================
@Composable
fun PilihanScreen(
    uiState: AduanUiState,
    onAnonymousChange: (Boolean) -> Unit,
    onDarkChange: (Boolean) -> Unit,
    onClearAll: () -> Unit
) {
    var showConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = "Pilihan",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        AppCard(modifier = Modifier.padding(bottom = 12.dp)) {
            SwitchRow(
                title = "Mod anonim",
                subtitle = "Sembunyikan nama panggilan di skrin utama",
                checked = uiState.anonymous,
                onCheckedChange = onAnonymousChange
            )
        }
        AppCard(modifier = Modifier.padding(bottom = 12.dp)) {
            SwitchRow(
                title = "Tema gelap",
                subtitle = "Tukar paparan seluruh aplikasi",
                checked = uiState.darkTheme,
                onCheckedChange = onDarkChange
            )
        }
        AppCard(modifier = Modifier.padding(bottom = 12.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Pengurusan rekod",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Padam semua rekod aduan yang disimpan pada peranti (${uiState.reports.size} rekod).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Button(
                    onClick = { showConfirm = true },
                    enabled = uiState.reports.isNotEmpty(),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    Text(text = "Padam semua rekod")
                }
            }
        }
        Text(
            text = "WhistleSafe · v1.0.0 · Integriti & Ketelusan",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text(text = "Padam semua rekod aduan?") },
            text = { Text(text = "Tindakan ini tidak boleh dibatalkan.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAll()
                        showConfirm = false
                    }
                ) {
                    Text(text = "Padam", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) {
                    Text(text = "Batal")
                }
            }
        )
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

// ================================================================
// SHARED UI COMPONENTS
// ================================================================

@Composable
internal fun PillBadge(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        shape = CircleShape,
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun BackButton(onBack: () -> Unit) {
    TextButton(onClick = onBack) {
        Text(text = "← Kembali")
    }
}

@Composable
internal fun AgencyTag(name: String) {
    Box(
        modifier = Modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
internal fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = MaterialTheme.colorScheme.onSurface
    )
    val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    val elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)

    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = colors,
            border = border,
            elevation = elevation,
            content = content
        )
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = colors,
            border = border,
            elevation = elevation,
            content = content
        )
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    leadingIcon: ImageVector? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        singleLine = true,
        leadingIcon = if (leadingIcon != null) {
            { Icon(imageVector = leadingIcon, contentDescription = null) }
        } else {
            null
        },
        label = { Text(text = label) },
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = MaterialTheme.shapes.medium,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction
        )
    )
}

@Composable
private fun WhistleHeader(
    name: String,
    isAnonymous: Boolean,
    onProfileClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Selamat datang, $name",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "WhistleSafe",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Platform Lapor Rasuah · SDG 16",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .clickable(onClick = onProfileClick),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = android.R.drawable.ic_menu_myplaces),
                contentDescription = "Profil pengguna",
                modifier = Modifier.size(26.dp),
                colorFilter = ColorFilter.tint(
                    if (isAnonymous) MaterialTheme.colorScheme.outline
                    else MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}

@Composable
private fun StatusCard(
    lastSent: Aduan?,
    reportCount: Int,
    totalAmount: Long
) {
    val received = lastSent != null
    val title = if (received) "Aduan diterima" else "Anda dilindungi"
    val hint = if (lastSent != null) {
        "${lastSent.agency} · RM ${lastSent.amount} direkodkan"
    } else {
        "Laporan dihantar secara sulit & anonim."
    }

    val startColor by animateColorAsState(
        targetValue = if (received) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.primary
        },
        label = "statusStart"
    )
    val endColor by animateColorAsState(
        targetValue = if (received) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.tertiary
        },
        label = "statusEnd"
    )
    val content by animateColorAsState(
        targetValue = if (received) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onPrimary
        },
        label = "statusContent"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent,
            contentColor = content
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(startColor, endColor)))
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(content.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (received) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = content,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 14.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.bodySmall,
                        color = content.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    if (totalAmount > 0L) {
                        Text(
                            text = "Jumlah nilai: RM $totalAmount",
                            style = MaterialTheme.typography.labelSmall,
                            color = content.copy(alpha = 0.9f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = reportCount.toString(),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Aduan",
                        style = MaterialTheme.typography.labelSmall,
                        color = content.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
private fun RegisterCard(onClick: () -> Unit) {
    AppCard(onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconTile(color = MaterialTheme.colorScheme.primary) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Pendaftaran aduan",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Tekan untuk mendaftar aduan baharu",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun IconTile(color: Color, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun MenuGrid(
    uiState: AduanUiState,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MenuCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                title = "Senarai aduan",
                subtitle = "Jejak status kes",
                badge = "${uiState.reports.size} kes",
                icon = R.drawable.ic_senarai,
                onClick = { onNavigate(Routes.SENARAI) }
            )
            MenuCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                title = "Profil",
                subtitle = "Nama dan ringkasan",
                badge = if (uiState.anonymous) "Anonim" else "Aktif",
                icon = R.drawable.ic_profil,
                onClick = { onNavigate(Routes.PROFIL) }
            )
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MenuCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                title = "Panduan",
                subtitle = "Cara membuat aduan",
                badge = "4 tip",
                icon = R.drawable.ic_panduan,
                onClick = { onNavigate(Routes.INFO) }
            )
            MenuCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                title = "Pilihan",
                subtitle = "Tetapan aplikasi",
                badge = if (uiState.darkTheme) "Gelap" else "Cerah",
                icon = R.drawable.ic_pilihan,
                onClick = { onNavigate(Routes.PILIHAN) }
            )
        }
    }
}

@Composable
private fun MenuCard(
    modifier: Modifier,
    title: String,
    subtitle: String,
    badge: String,
    icon: Int,
    onClick: (() -> Unit)? = null
) {
    AppCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                IconTile(color = MaterialTheme.colorScheme.primaryContainer) {
                    Image(
                        painter = painterResource(id = icon),
                        contentDescription = title,
                        modifier = Modifier.size(26.dp),
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onPrimaryContainer)
                    )
                }
                PillBadge(
                    text = badge,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun WhistleNavBar(currentRoute: String?, onSelect: (String) -> Unit) {
    NavigationBar {
        NavigationBarItem(
            selected = currentRoute == Routes.HOME,
            onClick = { onSelect(Routes.HOME) },
            icon = { Icon(Icons.Filled.Home, contentDescription = null) },
            label = { Text("Utama") }
        )
        NavigationBarItem(
            selected = currentRoute == Routes.KOMUNITI,
            onClick = { onSelect(Routes.KOMUNITI) },
            icon = { Icon(Icons.Filled.Groups, contentDescription = null) },
            label = { Text("Komuniti") }
        )
        NavigationBarItem(
            selected = currentRoute == Routes.DATA,
            onClick = { onSelect(Routes.DATA) },
            icon = { Icon(Icons.Filled.BarChart, contentDescription = null) },
            label = { Text("Data") }
        )
        NavigationBarItem(
            selected = currentRoute == Routes.INFO,
            onClick = { onSelect(Routes.INFO) },
            icon = { Icon(Icons.Filled.Info, contentDescription = null) },
            label = { Text("Info") }
        )
        NavigationBarItem(
            selected = currentRoute == Routes.PILIHAN,
            onClick = { onSelect(Routes.PILIHAN) },
            icon = { Icon(Icons.Filled.MoreVert, contentDescription = null) },
            label = { Text("Pilihan") }
        )
    }
}

// ================================================================
// PREVIEWS
// ================================================================
private val SampleReports = listOf(
    Aduan(1, "Ahmad Razak", "RF 12345", "Sekatan Jalan Raya, KL", "200", "Polis"),
    Aduan(2, "Siti Nurhaliza", "JP 9087", "Plaza Tol Sungai Besi", "500", "JPJ")
)

private val SampleState = AduanUiState(
    reports = SampleReports,
    lastSent = SampleReports.last(),
    nickname = "Aiman"
)

@Composable
internal fun PreviewFrame(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    WhistleSafeTheme(darkTheme = darkTheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            content = content
        )
    }
}

@Preview(name = "0 - Whole app", showBackground = true, widthDp = 360, heightDp = 780)
@Composable
fun PreviewWholeApp() {
    WhistleSafeTheme(darkTheme = false) {
        WhistleApp()
    }
}

@Preview(name = "1 - Home", showBackground = true, widthDp = 360, heightDp = 700)
@Composable
fun PreviewHome() {
    PreviewFrame { HomeScreen(uiState = SampleState, onNavigate = {}) }
}

@Preview(name = "2 - Daftar aduan", showBackground = true, widthDp = 360, heightDp = 700)
@Composable
fun PreviewDaftar() {
    PreviewFrame {
        DaftarScreen(
            draft = Aduan(officer = "Ahmad Razak", agency = "Polis"),
            error = "Sila isi semua ruangan.",
            onDraftChange = {},
            onSubmit = {},
            onBack = {}
        )
    }
}

@Preview(name = "3 - Senarai aduan", showBackground = true, widthDp = 360, heightDp = 700)
@Composable
fun PreviewSenarai() {
    PreviewFrame { SenaraiScreen(reports = SampleReports, onOpen = {}, onBack = {}) }
}

@Preview(name = "4 - Profil", showBackground = true, widthDp = 360, heightDp = 700)
@Composable
fun PreviewProfil() {
    PreviewFrame {
        ProfilScreen(uiState = SampleState, onNicknameChange = {}, onBack = {})
    }
}

@Preview(name = "5 - Info", showBackground = true, widthDp = 360, heightDp = 700)
@Composable
fun PreviewInfo() {
    PreviewFrame { InfoScreen() }
}

@Preview(name = "6 - Pilihan", showBackground = true, widthDp = 360, heightDp = 700)
@Composable
fun PreviewPilihan() {
    PreviewFrame {
        PilihanScreen(
            uiState = SampleState,
            onAnonymousChange = {},
            onDarkChange = {},
            onClearAll = {}
        )
    }
}

@Preview(name = "7 - Home (dark)", showBackground = true, widthDp = 360, heightDp = 700)
@Composable
fun PreviewHomeDark() {
    PreviewFrame(darkTheme = true) { HomeScreen(uiState = SampleState, onNavigate = {}) }
}