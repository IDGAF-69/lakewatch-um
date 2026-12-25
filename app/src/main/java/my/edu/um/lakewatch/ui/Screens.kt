package my.edu.um.lakewatch.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import my.edu.um.lakewatch.data.MonitoringPointEntity
import my.edu.um.lakewatch.data.ObservationEntity
import my.edu.um.lakewatch.data.AnomalyFlagEntity
import my.edu.um.lakewatch.data.UserEntity
import android.content.Intent
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import my.edu.um.lakewatch.domain.HealthScore
import my.edu.um.lakewatch.domain.LocationHelper
import my.edu.um.lakewatch.domain.MlKitPhotoClassifier
import my.edu.um.lakewatch.domain.SuggestedLabel
import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker


@Composable
fun LoginScreen(authError: String?,
                onLogin: (String, String) -> Unit,
                onRegister: (String, String, String, String) -> Unit) {
    var registering by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("observer") }
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("LakeWatch UM", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = TealPrimary)
        Text("Campus water-body health monitoring · SDG 6.6", color = Color.Gray)
        Spacer(Modifier.height(24.dp))
        if (registering) {
            OutlinedTextField(name, { name = it }, label = { Text("Display name") },
                modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
        }
        OutlinedTextField(email, { email = it }, label = { Text("Email") },
            modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(password, { password = it }, label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth())
        if (registering) {
            Spacer(Modifier.height(10.dp))
            Text("Role", fontWeight = FontWeight.Bold)
            Row {
                FilterChip(selected = role == "observer", onClick = { role = "observer" },
                    label = { Text("Observer") })
                Spacer(Modifier.width(8.dp))
                FilterChip(selected = role == "coordinator", onClick = { role = "coordinator" },
                    label = { Text("Coordinator") })
            }
        }
        authError?.let {
            Spacer(Modifier.height(10.dp))
            Text(it, color = PoorRed, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(18.dp))
        Button(onClick = {
            if (registering) onRegister(email, name, role, password) else onLogin(email, password)
        }, modifier = Modifier.fillMaxWidth()) {
            Text(if (registering) "Create account" else "Log in")
        }
        TextButton(onClick = { registering = !registering }, modifier = Modifier.fillMaxWidth()) {
            Text(if (registering) "Already have an account? Log in"
                 else "New here? Create an account")
        }
        Text("Demo account: observer@um.edu.my / demo1234 (coordinator)",
            fontSize = 12.sp, color = Color.Gray)
    }
}

@Composable
fun ScoreChip(score: Int?) {
    val label = if (score == null) "No data" else "${HealthScore.band(score)} · $score"
    // Darker fills / dark text on amber keep contrast >= 4.5:1 (was ~2.2:1).
    val (bg, fg) = when {
        score == null -> Color(0xFF5F6368) to Color.White
        score >= 70 -> Color(0xFF2E7D3B) to Color.White
        score >= 40 -> Color(0xFFF2C063) to Color(0xFF4A3200)
        else -> Color(0xFFB3261E) to Color.White
    }
    Surface(color = bg, shape = RoundedCornerShape(50)) {
        Text(label, color = fg, fontSize = 12.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
    }
}

/** In-app scoring formula (report Section 3): transparent deduction table. */
@Composable
fun ScoringDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("How the health score works") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Every observation starts at 100. Points are deducted for " +
                    "visible indicators only — this is not a laboratory " +
                    "water-quality measurement.")
                Spacer(Modifier.height(8.dp))
                listOf(
                    "Water colour: greenish −10 · brown −20 · grey −25",
                    "Floating litter: few items −15 · many items −30",
                    "Algae cover: patches −10 · extensive −20",
                    "Odour: mild −10 · strong −20",
                    "AI-confirmed labels: −5 each, capped at −15"
                ).forEach { Text("•  $it", fontSize = 13.sp) }
                Spacer(Modifier.height(8.dp))
                Text("Bands: Good 70–100 · Moderate 40–69 · Poor below 40. " +
                    "An anomaly flag is raised when a point drops by 20 or " +
                    "more, or enters the Poor band.", fontSize = 13.sp)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Got it") } }
    )
}

@Composable
fun HowScoringButton() {
    var show by remember { mutableStateOf(false) }
    TextButton(onClick = { show = true },
        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 2.dp)) {
        Text("How scoring works", fontSize = 13.sp)
    }
    if (show) ScoringDialog { show = false }
}

@Composable
fun MapScreen(points: List<MonitoringPointEntity>, observations: List<ObservationEntity>,
              latestScore: (String) -> Int?, onPointClick: (MonitoringPointEntity) -> Unit) {
    val context = LocalContext.current
    var mapView by remember { mutableStateOf<MapView?>(null) }
    var centredFor by remember { mutableStateOf<Set<String>?>(null) }
    DisposableEffect(mapView) {
        val mv = mapView
        mv?.onResume()
        // No onDetach here: it tears down the MapView repository, and any
        // Marker created afterwards crashes in MarkerInfoWindow (NPE).
        onDispose { mv?.onPause() }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Campus water health", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("SDG 6.6 · OpenStreetMap · tap a marker for details", color = Color.Gray, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        // Real map via osmdroid (OpenStreetMap tiles, no API key required).
        AndroidView(
            modifier = Modifier.fillMaxWidth().height(340.dp).clip(RoundedCornerShape(16.dp)),
            factory = { ctx ->
                Configuration.getInstance().userAgentValue = ctx.packageName
                MapView(ctx).apply {
                    mapView = this
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(15.0)
                    // UM campus and nearby rivers — recentres on the average of points below.
                    controller.setCenter(GeoPoint(3.1193, 101.6573))
                }
            },
            update = { map ->
                map.overlays.clear()
                points.forEach { point ->
                    val score = latestScore(point.pointId)
                    val marker = Marker(map).apply {
                        position = GeoPoint(point.latitude, point.longitude)
                        // Colour-coded by latest health band (FR4.1).
                        // osmdroid redraws markers at intrinsic size, ignoring
                        // drawable bounds, so scale the bitmap itself to 32%.
                        icon = ContextCompat.getDrawable(
                            context, org.osmdroid.library.R.drawable.marker_default)
                            ?.mutate()?.let { d ->
                                d.setTint(bandColor(score).toArgb())
                                val bmp = android.graphics.Bitmap.createBitmap(
                                    d.intrinsicWidth, d.intrinsicHeight,
                                    android.graphics.Bitmap.Config.ARGB_8888)
                                d.setBounds(0, 0, bmp.width, bmp.height)
                                d.draw(android.graphics.Canvas(bmp))
                                val w = (bmp.width * 0.32).toInt().coerceAtLeast(18)
                                val h = (bmp.height * 0.32).toInt().coerceAtLeast(18)
                                android.graphics.drawable.BitmapDrawable(
                                    context.resources,
                                    android.graphics.Bitmap.createScaledBitmap(bmp, w, h, true))
                            }
                        title = point.name
                        snippet = if (score == null) "No observations yet"
                                  else "${HealthScore.band(score)} · $score"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        setOnMarkerClickListener { _, _ -> onPointClick(point); true }
                    }
                    map.overlays.add(marker)
                }
                // Centre only when the set of points changes, so user
                // pan/zoom is not undone by unrelated recompositions.
                val ids = points.map { it.pointId }.toSet()
                if (points.isNotEmpty() && centredFor != ids) {
                    centredFor = ids
                    map.controller.setCenter(GeoPoint(
                        points.map { it.latitude }.average(),
                        points.map { it.longitude }.average()))
                }
                map.invalidate()
            }
        )
        Spacer(Modifier.height(10.dp))
        Text("Markers show each point's latest health score.", fontSize = 13.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("● Good 70+" to GoodGreen, "● Moderate 40–69" to ModerateAmber,
                "● Poor <40" to PoorRed, "● No data" to Color.Gray).forEach { (label, colour) ->
                Text(label, color = colour, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }
        HowScoringButton()
        if (points.isEmpty()) {
            Text("No monitoring points yet. Points appear here once seeded " +
                "or added by a coordinator.", color = Color.Gray, fontSize = 13.sp)
        }
        Spacer(Modifier.height(6.dp))
        points.forEach { point ->
            Row(Modifier.fillMaxWidth().clickable { onPointClick(point) }.padding(vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text(point.name, Modifier.weight(1f))
                ScoreChip(latestScore(point.pointId))
            }
        }
        Spacer(Modifier.height(88.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PointsScreen(points: List<MonitoringPointEntity>, latestScore: (String) -> Int?,
                 onPointClick: (MonitoringPointEntity) -> Unit) {
    var filter by rememberSaveable { mutableStateOf("All") }
    val ranked = points.sortedBy { latestScore(it.pointId) ?: Int.MAX_VALUE }
        .filter { point ->
            val score = latestScore(point.pointId)
            when (filter) {
                "Good" -> score != null && score >= 70
                "Moderate" -> score != null && score in 40..69
                "Poor" -> score != null && score < 40
                "No data" -> score == null
                else -> true
            }
        }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 88.dp)) {
        item {
            Text("Monitoring points", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Ranked worst first · filter by latest band (FR4.2)",
                color = Color.Gray, fontSize = 13.sp)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("All", "Good", "Moderate", "Poor", "No data").forEach { band ->
                    FilterChip(selected = filter == band, onClick = { filter = band },
                        label = { Text(band) })
                }
            }
            HowScoringButton()
            if (points.isEmpty()) {
                Text("No monitoring points yet.", color = Color.Gray, fontSize = 13.sp)
            } else if (ranked.isEmpty()) {
                Text("No points in the \"$filter\" band yet. Record an observation " +
                    "or pick another filter.", color = Color.Gray, fontSize = 13.sp)
            }
        }
        items(ranked) { point ->
            Card(Modifier.fillMaxWidth().clickable { onPointClick(point) }) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(point.name, fontWeight = FontWeight.Bold)
                        Text(point.waterBody, color = Color.Gray, fontSize = 13.sp)
                    }
                    ScoreChip(latestScore(point.pointId))
                }
            }
        }
    }
}

/** Score-over-time chart with axis labels and inset padding (no clipping). */
@Composable
fun TrendChart(observations: List<ObservationEntity>) {
    val fmt = remember { SimpleDateFormat("d MMM", Locale.US) }
    Column {
        Row(Modifier.fillMaxWidth()) {
            Text("100", fontSize = 11.sp, color = Color.Gray)
            Spacer(Modifier.weight(1f))
            Text("score", fontSize = 11.sp, color = Color.Gray)
        }
        Canvas(Modifier.fillMaxWidth().height(110.dp).padding(horizontal = 10.dp)) {
            val padY = 10f
            fun y(score: Int) = padY + (size.height - 2 * padY) * (1 - score / 100f)
            // Band guides at 70 / 40.
            listOf(70 to GoodGreen, 40 to PoorRed).forEach { (value, colour) ->
                drawLine(colour.copy(alpha = 0.4f), Offset(0f, y(value)),
                    Offset(size.width, y(value)), strokeWidth = 2f)
            }
            val stepX = if (observations.size > 1)
                size.width / (observations.size - 1) else 0f
            observations.zipWithNext().forEachIndexed { i, (a, b) ->
                drawLine(TealPrimary, Offset(i * stepX, y(a.healthScore)),
                    Offset((i + 1) * stepX, y(b.healthScore)), strokeWidth = 5f)
            }
            observations.forEachIndexed { i, obs ->
                drawCircle(bandColor(obs.healthScore), radius = 8f,
                    center = Offset(i * stepX, y(obs.healthScore)))
            }
        }
        Row(Modifier.fillMaxWidth()) {
            Text("0", fontSize = 11.sp, color = Color.Gray)
            Spacer(Modifier.weight(1f))
            observations.firstOrNull()?.let {
                Text(fmt.format(Date(it.createdAt)), fontSize = 11.sp, color = Color.Gray)
            }
            Spacer(Modifier.weight(1f))
            observations.lastOrNull()?.let {
                Text(fmt.format(Date(it.createdAt)), fontSize = 11.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun PointDetailScreen(point: MonitoringPointEntity, observations: List<ObservationEntity>,
                      onBack: (() -> Unit)? = null) {
    val mine = observations.filter { it.pointId == point.pointId }.sortedBy { it.createdAt }
    val latest = mine.lastOrNull()
    val fmt = remember { SimpleDateFormat("d MMM yyyy HH:mm", Locale.US) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        if (onBack != null) {
            TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) { Text("← Back") }
        }
        Text(point.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(point.waterBody + " · " + mine.size + " observations", color = Color.Gray, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(latest?.healthScore?.toString() ?: "—", fontSize = 40.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.width(10.dp)); ScoreChip(latest?.healthScore)
        }
        if (latest == null) {
            Text("No observations yet at this point. Tap + to record the first one.",
                color = Color.Gray, fontSize = 13.sp)
        }
        // Latest photo (stored in filesDir, survives cache clearing).
        latest?.photoUri?.let { uri ->
            Spacer(Modifier.height(10.dp))
            AsyncImage(model = Uri.parse(uri), contentDescription = "Latest observation photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(16.dp)))
            Text("Latest photo · ${fmt.format(Date(latest.createdAt))}",
                fontSize = 12.sp, color = Color.Gray)
        }
        Spacer(Modifier.height(12.dp))
        Text("Score trend", fontWeight = FontWeight.Bold)
        if (mine.size >= 2) {
            TrendChart(mine)
        } else {
            Text("Record at least two observations to see a trend.", color = Color.Gray)
        }
        Spacer(Modifier.height(12.dp))
        latest?.let {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text("Latest observation", fontWeight = FontWeight.Bold)
                    Text("Water: ${it.waterColour} · Litter: ${it.litterLevel} · Algae: ${it.algaeLevel} · Odour: ${it.odourLevel}",
                        fontSize = 13.sp)
                    it.wildlifeNotes?.let { w -> Text("Wildlife: $w", fontSize = 13.sp) }
                    it.notes?.let { n -> Text("Notes: $n", fontSize = 13.sp) }
                    Text("Stored on this device · ID ${it.observationId.take(8)}",
                        fontSize = 13.sp, color = Color.Gray)
                }
            }
        }
        if (mine.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            Text("Observation history", fontWeight = FontWeight.Bold)
            mine.asReversed().forEach { obs ->
                Row(Modifier.fillMaxWidth().padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(fmt.format(Date(obs.createdAt)), fontSize = 13.sp)
                        Text("water ${obs.waterColour} · litter ${obs.litterLevel} · " +
                            "algae ${obs.algaeLevel} · odour ${obs.odourLevel}",
                            fontSize = 12.sp, color = Color.Gray)
                    }
                    ScoreChip(obs.healthScore)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Health score is a visual-indicator index, not a laboratory water-quality measurement.",
            fontSize = 12.sp, color = Color.Gray)
        Spacer(Modifier.height(88.dp))
    }
}

/** Trends tab: pick a point, see its score trend (not a detail-page trap). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrendsScreen(points: List<MonitoringPointEntity>,
                 observations: List<ObservationEntity>) {
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    val point = points.firstOrNull { it.pointId == selectedId } ?: points.firstOrNull()
    val mine = observations.filter { it.pointId == point?.pointId }
        .sortedBy { it.createdAt }
    val fmt = remember { SimpleDateFormat("d MMM yyyy HH:mm", Locale.US) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Score trends", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Pick a monitoring point to see how its score changes over time.",
            color = Color.Gray, fontSize = 13.sp)
        Spacer(Modifier.height(10.dp))
        if (points.isEmpty()) {
            Text("No monitoring points yet.", color = Color.Gray, fontSize = 13.sp)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            points.forEach { p ->
                FilterChip(selected = point?.pointId == p.pointId,
                    onClick = { selectedId = p.pointId },
                    label = { Text(p.name.substringAfter("— ").trim()) })
            }
        }
        point?.let {
            Spacer(Modifier.height(12.dp))
            Text(it.name, fontWeight = FontWeight.Bold)
            Text("${mine.size} observation(s)", fontSize = 13.sp, color = Color.Gray)
            Spacer(Modifier.height(8.dp))
            when {
                mine.isEmpty() -> Text(
                    "No observations yet at this point. Tap + to record the first one.",
                    color = Color.Gray, fontSize = 13.sp)
                mine.size == 1 -> Text(
                    "Only one observation so far (${mine.first().healthScore}). " +
                    "Record another round to see a trend.",
                    color = Color.Gray, fontSize = 13.sp)
                else -> TrendChart(mine)
            }
            if (mine.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                mine.asReversed().forEach { obs ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(fmt.format(Date(obs.createdAt)),
                            Modifier.weight(1f), fontSize = 13.sp)
                        ScoreChip(obs.healthScore)
                    }
                }
            }
        }
        Spacer(Modifier.height(88.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecordScreen(points: List<MonitoringPointEntity>, latestScore: (String) -> Int?,
                 onSubmit: (MonitoringPointEntity, String, String, String, String,
                            String?, Double?, Double?, List<Pair<String, Float>>,
                            String?, String?) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Form state survives rotation / process recreation (rememberSaveable).
    // Selected point is stored by ID so points Flow emissions never reset it.
    var selectedPointId by rememberSaveable { mutableStateOf<String?>(null) }
    val point = points.firstOrNull { it.pointId == selectedPointId } ?: points.firstOrNull()
    var colour by rememberSaveable { mutableStateOf("clear") }
    var litter by rememberSaveable { mutableStateOf("none") }
    var algae by rememberSaveable { mutableStateOf("none") }
    var odour by rememberSaveable { mutableStateOf("none") }
    var photoUriString by rememberSaveable { mutableStateOf<String?>(null) }
    val photoUri: Uri? = photoUriString?.let { Uri.parse(it) }
    var latitudeText by rememberSaveable { mutableStateOf<String?>(null) }
    var longitudeText by rememberSaveable { mutableStateOf<String?>(null) }
    val latitude: Double? = latitudeText?.toDoubleOrNull()
    val longitude: Double? = longitudeText?.toDoubleOrNull()
    var locationStatus by rememberSaveable { mutableStateOf("Location not captured yet") }
    var aiSuggestions by remember { mutableStateOf<List<SuggestedLabel>>(emptyList()) }
    var aiFailed by remember { mutableStateOf(false) }
    var wildlifeNotes by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var gpsLoading by remember { mutableStateOf(false) }
    var confirmedLabelsText by rememberSaveable { mutableStateOf("") }
    val confirmedLabels: List<String> =
        if (confirmedLabelsText.isBlank()) emptyList() else confirmedLabelsText.split(",")
    var aiForPhoto by rememberSaveable { mutableStateOf<String?>(null) }
    var aiAppliedNote by rememberSaveable { mutableStateOf("") }
    var aiRunning by remember { mutableStateOf(false) }
    var cameraError by rememberSaveable { mutableStateOf("") }
    val classifier = remember { MlKitPhotoClassifier() }

    // AI photo screening (Module 3): run on-device whenever a photo is chosen.
    LaunchedEffect(photoUriString) {
        val uri = photoUri ?: return@LaunchedEffect
        aiRunning = true
        val result = classifier.classify(context, uri)
        aiSuggestions = result.labels
        aiFailed = result.failed
        // FR3.2: suggestions start UNconfirmed; observer ticks each label.
        // A new photo clears previous ticks; recreation keeps user's ticks.
        if (aiForPhoto != photoUriString) {
            aiForPhoto = photoUriString
            confirmedLabelsText = ""
            aiAppliedNote = ""
        }
        aiRunning = false
    }

    // Camera: system camera app writing to a FileProvider URI (FR2.1).
    var pendingPhotoUriString by rememberSaveable {
        // filesDir (not cacheDir): observation photos must survive cache clearing.
        val dir = File(context.filesDir, "photos").apply { mkdirs() }
        val file = File(dir, "obs_${System.currentTimeMillis()}.jpg")
        mutableStateOf(
            FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file).toString())
    }
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()) { success ->
        if (success) photoUriString = pendingPhotoUriString
    }
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            // Copy into filesDir: gallery URIs may lose permission / be deleted.
            scope.launch {
                val copied = withContext(Dispatchers.IO) {
                    runCatching {
                        val dir = File(context.filesDir, "photos").apply { mkdirs() }
                        val file = File(dir, "obs_${System.currentTimeMillis()}.jpg")
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            file.outputStream().use { input.copyTo(it) }
                        } ?: error("empty stream")
                        FileProvider.getUriForFile(context,
                            context.packageName + ".fileprovider", file).toString()
                    }.getOrNull()
                }
                photoUriString = copied ?: uri.toString()
            }
        }
    }

    fun fetchLocation() {
        if (gpsLoading) return
        gpsLoading = true
        locationStatus = "Getting GPS fix… (up to 10 s)"
        scope.launch {
            val location = LocationHelper.currentLocation(context)
            gpsLoading = false
            if (location != null) {
                latitudeText = location.latitude.toString()
                longitudeText = location.longitude.toString()
                locationStatus = "GPS %.5f, %.5f (±%.0f m)".format(
                    location.latitude, location.longitude, location.accuracy)
                // Auto-select nearest monitoring point (user can override below).
                LocationHelper.nearest(location.latitude, location.longitude, points,
                    { it.latitude }, { it.longitude })?.let { selectedPointId = it.pointId }
            } else {
                locationStatus = "No GPS fix within 10 s — point coordinates " +
                    "will be used, or try again outdoors"
            }
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()) { fetchLocation() }

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 32.dp)) {
        item {
            Text("Record observation", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Photo + GPS + indicators, under a minute (NFR1).", color = Color.Gray, fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))
            if (photoUri != null) {
                AsyncImage(model = photoUri, contentDescription = "Observation photo",
                    modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(16.dp)))
                Spacer(Modifier.height(8.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    // Fresh file per shot so the AI effect reruns on the new URI.
                    runCatching {
                        val dir = File(context.filesDir, "photos").apply { mkdirs() }
                        val file = File(dir, "obs_${System.currentTimeMillis()}.jpg")
                        pendingPhotoUriString = FileProvider.getUriForFile(
                            context, context.packageName + ".fileprovider", file).toString()
                        cameraError = ""
                        cameraLauncher.launch(Uri.parse(pendingPhotoUriString))
                    }.onFailure {
                        cameraError = "Camera unavailable on this device — " +
                            "use From gallery instead."
                    }
                }) { Text("Take photo") }
                OutlinedButton(onClick = { galleryLauncher.launch("image/*") }) { Text("From gallery") }
            }
            if (cameraError.isNotEmpty()) {
                Text(cameraError, color = Color(0xFFB3261E), fontSize = 13.sp)
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = {
                    if (LocationHelper.hasPermission(context)) fetchLocation()
                    else permissionLauncher.launch(arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION))
                }, enabled = !gpsLoading) {
                    Text(if (gpsLoading) "Locating…" else "Capture GPS")
                }
                Spacer(Modifier.width(10.dp))
                if (gpsLoading) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Text(locationStatus, fontSize = 13.sp, color = Color.Gray)
            }
        }
        item { Text("Monitoring point (nearest auto-selected)", fontWeight = FontWeight.Bold) }
        items(points) { p ->
            Row(Modifier.fillMaxWidth().clickable { selectedPointId = p.pointId }.padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = point?.pointId == p.pointId,
                    onClick = { selectedPointId = p.pointId })
                Text(p.name)
            }
        }
        item { IndicatorChips("Water colour", listOf("clear" to "Clear", "greenish" to "Greenish", "brown" to "Brown", "grey" to "Grey"), colour) { colour = it } }
        item { IndicatorChips("Floating litter", listOf("none" to "None", "few" to "Few items", "many" to "Many items"), litter) { litter = it } }
        item { IndicatorChips("Algae cover", listOf("none" to "None", "patches" to "Patches", "extensive" to "Extensive"), algae) { algae = it } }
        item { IndicatorChips("Odour", listOf("none" to "None", "mild" to "Mild", "strong" to "Strong"), odour) { odour = it } }
        item {
            Text("AI photo screening", fontWeight = FontWeight.Bold)
            when {
                photoUri == null ->
                    Text("Take or pick a photo to run on-device litter/pollution screening.",
                        fontSize = 13.sp, color = Color.Gray)
                aiRunning -> Text("Analysing photo on device…", fontSize = 13.sp)
                aiFailed ->
                    Text("AI screening could not run on this photo. " +
                        "Your manual ratings still apply.",
                        fontSize = 13.sp, color = PoorRed)
                aiSuggestions.isEmpty() ->
                    Text("No litter/pollution signs detected (threshold 0.30). " +
                        "If you can see litter, rate it manually below.",
                        fontSize = 13.sp, color = Color.Gray)
                else -> {
                    Text("AI found possible litter/pollution — tap a label to confirm " +
                        "the ones you can actually see. Confirming applies it to your " +
                        "ratings and score; nothing is confirmed by default:",
                        fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        aiSuggestions.forEach { suggestion ->
                            FilterChip(
                                selected = suggestion.label in confirmedLabels,
                                onClick = {
                                    val litterLabels = setOf("plastic_item", "plastic_bottle", "metal_can", "litter")
                                    if (suggestion.label in confirmedLabels) {
                                        confirmedLabelsText = (confirmedLabels - suggestion.label).joinToString(",")
                                        aiAppliedNote = "AI label removed — your manual Litter rating is unchanged."
                                    } else {
                                        confirmedLabelsText = (confirmedLabels + suggestion.label).joinToString(",")
                                        if (suggestion.label in litterLabels && litter == "none") {
                                            litter = "few"
                                            aiAppliedNote = "AI suggestion applied to Litter (Few items) — you can change it below."
                                        } else if (suggestion.label in litterLabels) {
                                            aiAppliedNote = "AI label confirmed — Litter already rated, score updated."
                                        } else {
                                            aiAppliedNote = "AI label confirmed — score updated."
                                        }
                                    }
                                },
                                label = { Text("${suggestion.label} %.0f%%".format(suggestion.confidence * 100)) }
                            )
                        }
                    }
                    // FR3.2 conflict prompt: AI sees litter but observer rated none (or vice versa).
                    val aiSeesLitter = aiSuggestions.any { it.label in setOf("plastic_item", "plastic_bottle", "metal_can", "litter") }
                    if (aiAppliedNote.isNotEmpty()) {
                        Text(aiAppliedNote, color = GoodGreen, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    if (aiSeesLitter && litter == "none") {
                        Text("AI detected litter but you rated litter as None — please double-check.",
                            color = PoorRed, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item {
            Text("Wildlife & notes (optional)", fontWeight = FontWeight.Bold)
            OutlinedTextField(wildlifeNotes, { wildlifeNotes = it },
                label = { Text("Wildlife seen, e.g. fish, birds, monitor lizard") },
                modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(notes, { notes = it },
                label = { Text("Notes, e.g. smell near drain, recent rain") },
                modifier = Modifier.fillMaxWidth())
        }
        item {
            val preview = HealthScore.compute(colour, litter, algae, odour, confirmedLabels.size)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Preview score: ", fontWeight = FontWeight.Bold); ScoreChip(preview)
            }
            Spacer(Modifier.height(10.dp))
            val hasEvidence = photoUri != null || latitude != null
            if (!hasEvidence) {
                Text("Add a photo or capture GPS before submitting.",
                    color = PoorRed, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
            }
            Button(onClick = {
                point?.let {
                    onSubmit(it, colour, litter, algae, odour,
                        photoUriString, latitude, longitude,
                        aiSuggestions.filter { s -> s.label in confirmedLabels }
                            .map { s -> s.label to s.confidence },
                        wildlifeNotes.ifBlank { null }, notes.ifBlank { null })
                }
            }, modifier = Modifier.fillMaxWidth(),
                enabled = point != null && hasEvidence) { Text("Submit observation") }
            Text("Observations are stored on this device; export a summary from Profile to share.",
                color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IndicatorChips(title: String, options: List<Pair<String, String>>, selected: String, onPick: (String) -> Unit) {
    Column {
        Text(title, fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEach { (value, label) ->
                FilterChip(selected = selected == value, onClick = { onPick(value) }, label = { Text(label) })
            }
        }
    }
}

@Composable
fun ProfileScreen(user: UserEntity?, observations: List<ObservationEntity>,
                  points: List<MonitoringPointEntity>, flags: List<AnomalyFlagEntity>,
                  onResolveFlag: (String, String) -> Unit,
                  onExport: () -> String, onLogout: () -> Unit) {
    val context = LocalContext.current
    val mine = observations.filter { it.userId == user?.userId }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 88.dp)) {
        item {
            Text("Profile", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(user?.displayName ?: "Guest", fontWeight = FontWeight.Bold)
                    Text("${user?.email ?: ""} · role: ${user?.role ?: "—"}", fontSize = 13.sp)
                    Text("${mine.size} observations recorded by you · stored on this device",
                        fontSize = 13.sp)
                }
            }
        }
        item {
            // FR6.3 summary report export via Android share sheet.
            Button(onClick = {
                val dir = File(context.cacheDir, "reports").apply { mkdirs() }
                val file = File(dir, "lakewatch-summary.md")
                file.writeText(onExport())
                val uri = FileProvider.getUriForFile(
                    context, context.packageName + ".fileprovider", file)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/markdown"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "LakeWatch UM — Water Health Summary")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, "Share summary report"))
            }, modifier = Modifier.fillMaxWidth()) { Text("Export summary report") }
        }
        item { Text("Anomaly flags (${flags.size} open)", fontWeight = FontWeight.Bold) }
        if (flags.isEmpty()) {
            item { Text("No open anomalies. Flags appear when a point's score drops ≥20 or enters Poor.",
                color = Color.Gray, fontSize = 13.sp) }
        }
        items(flags) { flag ->
            val pointName = points.firstOrNull { it.pointId == flag.pointId }?.name ?: flag.pointId
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(pointName, fontWeight = FontWeight.Bold)
                    Text("Score ${flag.previousScore} → ${flag.newScore} · ${flag.status}",
                        fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { onResolveFlag(flag.flagId, "reviewed") }) { Text("Reviewed") }
                        OutlinedButton(onClick = { onResolveFlag(flag.flagId, "actioned") }) { Text("Actioned") }
                        OutlinedButton(onClick = { onResolveFlag(flag.flagId, "dismissed") }) { Text("Dismiss") }
                    }
                }
            }
        }
        item { Text("My observations (${mine.size})", fontWeight = FontWeight.Bold) }
        if (mine.isEmpty()) {
            item { Text("No observations yet. Tap + to record one.",
                color = Color.Gray, fontSize = 13.sp) }
        }
        items(mine.take(20)) { obs ->
            val pointName = points.firstOrNull { it.pointId == obs.pointId }?.name ?: obs.pointId
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(pointName)
                    Text("stored on this device · ID ${obs.observationId.take(8)}",
                        fontSize = 12.sp, color = Color.Gray)
                }
                ScoreChip(obs.healthScore)
            }
        }
        item {
            OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Log out") }
        }
    }
}
