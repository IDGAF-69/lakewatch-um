package my.edu.um.lakewatch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { TopAppBar(title = { Text("LakeWatch UM") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = TealPrimary, titleContentColor = androidx.compose.ui.graphics.Color.White)) },
        floatingActionButton = {
            FloatingActionButton(onClick = { tab = "record"; selectedPoint = null }) {
                Icon(Icons.Filled.Add, contentDescription = "Record observation")
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = tab == "map", onClick = { tab = "map"; selectedPoint = null },
                    icon = { Icon(Icons.Filled.Map, null) }, label = { Text("Map") })
                NavigationBarItem(selected = tab == "points", onClick = { tab = "points"; selectedPoint = null },
                    icon = { Icon(Icons.Filled.List, null) }, label = { Text("Points") })
                NavigationBarItem(selected = tab == "trends", onClick = { tab = "trends" },
                    icon = { Icon(Icons.Filled.ShowChart, null) }, label = { Text("Trends") })
                NavigationBarItem(selected = tab == "profile", onClick = { tab = "profile"; selectedPoint = null },
                    icon = { Icon(Icons.Filled.Person, null) }, label = { Text("Profile") })
            }
        }
    ) { padding ->
        androidx.compose.foundation.layout.Box(Modifier.padding(padding)) {
            val point = selectedPoint
            when {
                point != null -> PointDetailScreen(point, observations)
                tab == "map" -> MapScreen(points, observations, latestScore) { selectedPoint = it }
                tab == "points" -> PointsScreen(points, latestScore) { selectedPoint = it }
                tab == "record" -> RecordScreen(points, latestScore) { p, c, l, a, o, photo, lat, lng, labels ->
                    vm.record(p, c, l, a, o, latestScore(p.pointId), photo, lat, lng, labels)
                    val score = HealthScore.compute(c, l, a, o, labels.size)
                    tab = "map"; selectedPoint = null
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            "Observation saved ✓ ${p.name} · score $score (${HealthScore.band(score)})")
                    }
                }
                tab == "trends" -> {
                    val first = points.firstOrNull()
                    if (first != null) PointDetailScreen(first, observations)
                    else Text("No monitoring points yet.")
                }
                else -> ProfileScreen(currentUser, observations, points, flags,
                    onResolveFlag = { flagId, status -> vm.resolveFlag(flagId, status) },
                    onExport = { vm.summaryReport() },
                    onLogout = { vm.logout() })
            }
        }
    }
}
