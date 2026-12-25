package my.edu.um.lakewatch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import my.edu.um.lakewatch.data.MonitoringPointEntity
import my.edu.um.lakewatch.domain.HealthScore
import my.edu.um.lakewatch.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LakeWatchTheme { LakeWatchApp() } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LakeWatchApp(vm: LakeWatchViewModel = viewModel()) {
    val points by vm.points.collectAsState()
    val observations by vm.observations.collectAsState()
    val flags by vm.openFlags.collectAsState()
    val currentUser by vm.currentUser.collectAsState()
    val authError by vm.authError.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf("map") }
    var selectedPoint by remember { mutableStateOf<MonitoringPointEntity?>(null) }
    val latestScore: (String) -> Int? = { vm.latestScore(it, observations) }

    if (currentUser == null) {
        LoginScreen(authError,
            onLogin = { email, password -> vm.login(email, password) },
            onRegister = { email, name, role, password -> vm.register(email, name, role, password) })
        return
    }
    // Detail only overlays Map/Points; switching tab always clears it, so
    // Trends/Profile can never be trapped behind a point detail page.
    val detailPoint = if (tab == "map" || tab == "points") selectedPoint else null
    BackHandler(enabled = detailPoint != null) { selectedPoint = null }
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { TopAppBar(title = { Text(detailPoint?.name ?: "LakeWatch UM") },
            navigationIcon = {
                if (detailPoint != null) {
                    IconButton(onClick = { selectedPoint = null }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = TealPrimary, titleContentColor = androidx.compose.ui.graphics.Color.White)) },
        floatingActionButton = {
            // Hidden on Record so it never covers the submit button.
            if (tab != "record") {
                FloatingActionButton(onClick = { tab = "record"; selectedPoint = null }) {
                    Icon(Icons.Filled.Add, contentDescription = "Record observation")
                }
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = tab == "map", onClick = { tab = "map"; selectedPoint = null },
                    icon = { Icon(Icons.Filled.Map, null) }, label = { Text("Map") })
                NavigationBarItem(selected = tab == "points", onClick = { tab = "points"; selectedPoint = null },
                    icon = { Icon(Icons.Filled.List, null) }, label = { Text("Points") })
                NavigationBarItem(selected = tab == "trends", onClick = { tab = "trends"; selectedPoint = null },
                    icon = { Icon(Icons.Filled.ShowChart, null) }, label = { Text("Trends") })
                NavigationBarItem(selected = tab == "profile", onClick = { tab = "profile"; selectedPoint = null },
                    icon = { Icon(Icons.Filled.Person, null) }, label = { Text("Profile") })
            }
        }
    ) { padding ->
        androidx.compose.foundation.layout.Box(Modifier.padding(padding)) {
            val point = detailPoint
            when {
                point != null -> PointDetailScreen(point, observations) { selectedPoint = null }
                tab == "map" -> MapScreen(points, observations, latestScore) { selectedPoint = it }
                tab == "points" -> PointsScreen(points, latestScore) { selectedPoint = it }
                tab == "record" -> RecordScreen(points, latestScore) { p, c, l, a, o, photo, lat, lng, labels, wildlife, notes ->
                    scope.launch {
                        vm.record(p, c, l, a, o, latestScore(p.pointId), photo, lat, lng, labels,
                            wildlife, notes)
                            .onSuccess { obs ->
                                tab = "map"; selectedPoint = null
                                snackbarHostState.showSnackbar(
                                    "Observation saved ✓ ${p.name} · score ${obs.healthScore} " +
                                    "(${HealthScore.band(obs.healthScore)}) · ID ${obs.observationId.take(8)}")
                            }
                            .onFailure { e ->
                                snackbarHostState.showSnackbar(
                                    "Could not save observation: ${e.message ?: "unknown error"}")
                            }
                    }
                }
                tab == "trends" -> TrendsScreen(points, observations)
                else -> ProfileScreen(currentUser, observations, points, flags,
                    onResolveFlag = { flagId, status -> vm.resolveFlag(flagId, status) },
                    onExport = { vm.summaryReport() },
                    onLogout = { vm.logout() })
            }
        }
    }
}
