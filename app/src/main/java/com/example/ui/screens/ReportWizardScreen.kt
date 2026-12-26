package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.AppLanguage
import com.example.data.HazardCategory
import com.example.data.HazardReportEntity
import com.example.data.HazardSeverity
import com.example.data.KarachiGeo
import com.example.data.PilotNeighborhood
import com.example.i18n.AppStrings
import com.example.ui.ReportDraft
import com.example.ui.components.KarachiInteractiveMap
import com.example.ui.components.SeverityBadge
import com.example.ui.components.categoryIcon
import com.example.ui.components.severityColor
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReportWizardScreen(
    strings: AppStrings,
    language: AppLanguage,
    draft: ReportDraft,
    enabledCategories: Set<String>,
    isSubmitting: Boolean,
    onUpdateDraft: ((ReportDraft) -> ReportDraft) -> Unit,
    onRefreshDuplicates: () -> Unit,
    onSubmit: ((HazardReportEntity) -> Unit) -> Unit,
    onOpenSubmittedReport: (String) -> Unit,
    onClose: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) } // 0..5 (5 = confirmed)
    var gpsStatusMessage by remember { mutableStateOf<String?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    BackHandler {
        if (step in 1..4) step-- else onClose()
    }

    // Zero-permission Android Photo Picker (Play Policy compliant!)
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val newStrings = uris.map { it.toString() }
            onUpdateDraft { d -> d.copy(photoUris = (d.photoUris + newStrings).distinct().take(5)) }
        }
    }

    @SuppressLint("MissingPermission")
    fun readLastKnownLocation() {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        var best = providers.mapNotNull { p ->
            try {
                manager?.getLastKnownLocation(p)
            } catch (_: SecurityException) {
                null
            }
        }.maxByOrNull { it.time }

        if (best != null) {
            val lat = best.latitude.coerceIn(KarachiGeo.MIN_LAT, KarachiGeo.MAX_LAT)
            val lng = best.longitude.coerceIn(KarachiGeo.MIN_LNG, KarachiGeo.MAX_LNG)
            val nearest = KarachiGeo.nearestNeighborhood(lat, lng)
            onUpdateDraft { d ->
                d.copy(
                    latitude = lat,
                    longitude = lng,
                    neighborhood = nearest
                )
            }
            gpsStatusMessage = "${strings.gpsDetectedMsg} (${KarachiGeo.formatLocation(best.latitude, best.longitude, false)})"
        } else {
            gpsStatusMessage = strings.gpsDeniedHint
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            readLastKnownLocation()
        } else {
            gpsStatusMessage = strings.gpsDeniedHint
        }
    }

    val stepLabels = listOf(
        strings.stepCategory,
        strings.stepPhotos,
        strings.stepLocation,
        strings.stepDetails,
        strings.stepReview,
        strings.stepConfirm
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(strings.reportTitleHeader, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${step + 1}/${stepLabels.size} · ${stepLabels[step]}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { if (step in 1..4) step-- else onClose() }) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = strings.btnBack)
                    }
                },
                actions = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            if (step < 5) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (step > 0) {
                            OutlinedButton(
                                onClick = {
                                    validationError = null
                                    step--
                                },
                                modifier = Modifier.weight(0.4f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(strings.btnBack)
                            }
                        }
                        Button(
                            onClick = {
                                validationError = null
                                when (step) {
                                    3 -> {
                                        if (draft.title.trim().length < 4) {
                                            validationError = if (language == AppLanguage.UR) "عنوان کم از کم 4 حروف کا ہو۔" else "Headline must be at least 4 characters."
                                        } else if (draft.description.trim().length < 10) {
                                            validationError = if (language == AppLanguage.UR) "تفصیل کم از کم 10 حروف کی ہو۔" else "Description must be at least 10 characters."
                                        } else {
                                            onRefreshDuplicates()
                                            step = 4
                                        }
                                    }
                                    4 -> {
                                        onSubmit { step = 5 }
                                    }
                                    else -> step++
                                }
                            },
                            enabled = !isSubmitting,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("wizard_primary_button")
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            } else {
                                Text(if (step == 4) strings.btnSubmitReport else strings.btnNext)
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            LinearProgressIndicator(
                progress = { (step + 1) / 6f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = if (step == 5) SuccessGreen else PrimaryBlue,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (validationError != null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = validationError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            )
                        }
                    }
                }

                when (step) {
                    // STEP 0: Category selection
                    0 -> {
                        item {
                            Text(
                                text = if (language == AppLanguage.UR) "خطرے کی قسم منتخب کریں" else "What type of road hazard did you spot?",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                        val cats = HazardCategory.entries.filter { it.id in enabledCategories }
                        items(cats.chunked(2)) { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                pair.forEach { cat ->
                                    val selected = draft.category == cat
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { onUpdateDraft { it.copy(category = cat) } },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) PrimaryBlue.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) PrimaryBlue else MaterialTheme.colorScheme.outline)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                categoryIcon(cat),
                                                contentDescription = null,
                                                tint = if (selected) PrimaryBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(24.dp)
                                            )
                                            Text(
                                                text = cat.label(language),
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // STEP 1: Multi-Photo Upload via zero-permission Photo Picker
                    1 -> {
                        item {
                            Text(
                                text = if (language == AppLanguage.UR) "تصاویر منسلک کریں" else "Attach Photo Evidence",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = strings.noPhotosAttached,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        item {
                            OutlinedButton(
                                onClick = {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("add_photos_button")
                            ) {
                                Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("${strings.btnAddPhotos} (${draft.photoUris.size}/5)")
                            }
                        }
                        if (draft.photoUris.isNotEmpty()) {
                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(draft.photoUris) { uriString ->
                                        Box(
                                            modifier = Modifier
                                                .size(120.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        ) {
                                            AsyncImage(
                                                model = Uri.parse(uriString),
                                                contentDescription = "Selected hazard photo",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            IconButton(
                                                onClick = {
                                                    onUpdateDraft { d -> d.copy(photoUris = d.photoUris - uriString) }
                                                },
                                                modifier = Modifier.align(Alignment.TopEnd)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(26.dp)
                                                        .clip(CircleShape)
                                                        .background(Color.Black.copy(alpha = 0.65f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Outlined.Close, contentDescription = "Remove photo", tint = Color.White, modifier = Modifier.size(15.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // STEP 2: Location (GPS + Interactive Karachi Map + Neighborhood Picker)
                    2 -> {
                        item {
                            Text(strings.tapMapHint, style = MaterialTheme.typography.titleMedium)
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Button(
                                    onClick = {
                                        val fineGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                        val coarseGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                        if (fineGranted || coarseGranted) {
                                            readLastKnownLocation()
                                        } else {
                                            locationPermissionLauncher.launch(
                                                arrayOf(
                                                    Manifest.permission.ACCESS_COARSE_LOCATION,
                                                    Manifest.permission.ACCESS_FINE_LOCATION
                                                )
                                            )
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("detect_gps_button")
                                ) {
                                    Icon(Icons.Outlined.GpsFixed, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.btnDetectGps)
                                }
                            }
                            if (gpsStatusMessage != null) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = gpsStatusMessage!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        item {
                            KarachiInteractiveMap(
                                reports = emptyList(),
                                language = language,
                                darkStyle = false,
                                selectedPin = draft.latitude to draft.longitude,
                                focusNeighborhood = draft.neighborhood,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp),
                                onMapTap = { lat, lng ->
                                    val nearest = KarachiGeo.nearestNeighborhood(lat, lng)
                                    onUpdateDraft {
                                        it.copy(latitude = lat, longitude = lng, neighborhood = nearest)
                                    }
                                }
                            )
                        }
                        item {
                            Text(strings.labelNeighborhood, style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                PilotNeighborhood.entries.forEach { area ->
                                    val sel = draft.neighborhood == area
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .clickable {
                                                onUpdateDraft {
                                                    it.copy(
                                                        neighborhood = area,
                                                        latitude = area.lat,
                                                        longitude = area.lng
                                                    )
                                                }
                                            },
                                        shape = RoundedCornerShape(20.dp),
                                        color = if (sel) PrimaryBlue else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, if (sel) PrimaryBlue else MaterialTheme.colorScheme.outline)
                                    ) {
                                        Text(
                                            text = area.label(language),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            OutlinedTextField(
                                value = draft.address,
                                onValueChange = { v -> onUpdateDraft { it.copy(address = v) } },
                                label = { Text(strings.labelAddress) },
                                placeholder = { Text("e.g., Block 7 near Rashid Minhas Rd") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = KarachiGeo.formatLocation(draft.latitude, draft.longitude, false),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }

                    // STEP 3: Details & Severity
                    3 -> {
                        item {
                            OutlinedTextField(
                                value = draft.title,
                                onValueChange = { v -> onUpdateDraft { it.copy(title = v) } },
                                label = { Text(strings.labelTitle) },
                                placeholder = { Text("e.g., Deep open manhole on service lane") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("report_title_input")
                            )
                        }
                        item {
                            OutlinedTextField(
                                value = draft.description,
                                onValueChange = { v -> onUpdateDraft { it.copy(description = v) } },
                                label = { Text(strings.labelDescription) },
                                minLines = 4,
                                maxLines = 6,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("report_desc_input")
                            )
                        }
                        item {
                            Text(strings.labelSeverity, style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                HazardSeverity.entries.forEach { sev ->
                                    val selected = draft.severity == sev
                                    val c = severityColor(sev)
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onUpdateDraft { it.copy(severity = sev) } },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) c.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) c else MaterialTheme.colorScheme.outline)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(c)
                                            )
                                            Text(sev.label(language), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // STEP 4: Duplicate Check & Review
                    4 -> {
                        if (draft.duplicates.isNotEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = WarningAmber.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.5f))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = WarningAmber)
                                            Text(strings.dupWarningTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        }
                                        Text(strings.dupWarningBody, style = MaterialTheme.typography.bodySmall)
                                        draft.duplicates.take(3).forEach { cand ->
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.surface
                                            ) {
                                                Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                                    Text("${cand.report.reportId}: ${cand.report.title}", style = MaterialTheme.typography.labelLarge)
                                                    Text(
                                                        text = "${cand.distanceMeters.toInt()}m away · ${(cand.score * 100).toInt()}% match",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(draft.category.label(language), style = MaterialTheme.typography.labelLarge, color = PrimaryBlue)
                                        SeverityBadge(draft.severity, language)
                                    }
                                    Text(draft.title, style = MaterialTheme.typography.titleLarge)
                                    Text(draft.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = "${draft.neighborhood.label(language)} · ${draft.address.ifBlank { KarachiGeo.formatLocation(draft.latitude, draft.longitude, false) }}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = "${strings.stepPhotos}: ${draft.photoUris.size}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // STEP 5: Submission Confirmation
                    5 -> {
                        val saved = draft.submittedReport
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(SuccessGreen.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(40.dp))
                                }
                                Text(strings.reportSuccessTitle, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                                if (saved != null) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = PrimaryBlue.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = "${strings.reportIdLabel}: ${saved.reportId}",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = PrimaryBlue,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = strings.reportSuccessSubtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 8.dp)) {
                                    if (saved != null) {
                                        Button(
                                            onClick = { onOpenSubmittedReport(saved.reportId) },
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text(strings.issueDetailTitle)
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = onClose,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(strings.btnDone)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
