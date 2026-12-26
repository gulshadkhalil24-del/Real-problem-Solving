package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.HazardReportEntity
import com.example.data.KarachiGeo
import com.example.data.PilotNeighborhood
import com.example.ui.theme.PrimaryBlue
import kotlin.math.hypot

@Composable
fun KarachiInteractiveMap(
    reports: List<HazardReportEntity>,
    language: AppLanguage,
    darkStyle: Boolean,
    modifier: Modifier = Modifier,
    selectedPin: Pair<Double, Double>? = null,
    selectedReportId: String? = null,
    onMapTap: ((Double, Double) -> Unit)? = null,
    onReportClick: ((HazardReportEntity) -> Unit)? = null,
    focusNeighborhood: PilotNeighborhood? = null
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val bgWater = if (darkStyle) Color(0xFF0A1424) else Color(0xFFDBEAFE)
    val landFill = if (darkStyle) Color(0xFF152236) else Color(0xFFF1F5F9)
    val gridColor = if (darkStyle) Color(0xFF20324D) else Color(0xFFE2E8F0)
    val roadColor = if (darkStyle) Color(0xFF334B6E) else Color(0xFFFFFFFF)
    val highwayColor = if (darkStyle) Color(0xFF476999) else Color(0xFFCBD5E1)
    val labelColor = if (darkStyle) android.graphics.Color.rgb(203, 213, 225) else android.graphics.Color.rgb(51, 65, 85)
    val pilotAccent = if (darkStyle) Color(0xFF60A5FA) else PrimaryBlue

    fun latLngToNormalized(lat: Double, lng: Double): Offset {
        val x = ((lng - KarachiGeo.MIN_LNG) / (KarachiGeo.MAX_LNG - KarachiGeo.MIN_LNG)).toFloat()
        val y = (1.0 - (lat - KarachiGeo.MIN_LAT) / (KarachiGeo.MAX_LAT - KarachiGeo.MIN_LAT)).toFloat()
        return Offset(x, y)
    }

    fun screenToLatLng(pos: Offset, width: Float, height: Float): Pair<Double, Double> {
        val cx = width / 2f
        val cy = height / 2f
        val unscaledX = ((pos.x - cx - panOffset.x) / scale) + cx
        val unscaledY = ((pos.y - cy - panOffset.y) / scale) + cy
        val nx = (unscaledX / width).coerceIn(0f, 1f)
        val ny = (unscaledY / height).coerceIn(0f, 1f)
        val lng = KarachiGeo.MIN_LNG + nx * (KarachiGeo.MAX_LNG - KarachiGeo.MIN_LNG)
        val lat = KarachiGeo.MAX_LAT - ny * (KarachiGeo.MAX_LAT - KarachiGeo.MIN_LAT)
        return lat to lng
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgWater)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val newScale = (scale * zoom).coerceIn(1f, 3.8f)
                        scale = newScale
                        val maxPanX = size.width * (newScale - 1f) * 0.55f
                        val maxPanY = size.height * (newScale - 1f) * 0.55f
                        panOffset = Offset(
                            x = (panOffset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                            y = (panOffset.y + pan.y).coerceIn(-maxPanY, maxPanY)
                        )
                    }
                }
                .pointerInput(reports, onMapTap, onReportClick, scale, panOffset) {
                    detectTapGestures { tap ->
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        val cx = w / 2f
                        val cy = h / 2f

                        if (onReportClick != null && reports.isNotEmpty()) {
                            val hit = reports.minByOrNull { r ->
                                val n = latLngToNormalized(r.latitude, r.longitude)
                                val sx = (n.x * w - cx) * scale + cx + panOffset.x
                                val sy = (n.y * h - cy) * scale + cy + panOffset.y
                                hypot(tap.x - sx, tap.y - sy)
                            }
                            if (hit != null) {
                                val n = latLngToNormalized(hit.latitude, hit.longitude)
                                val sx = (n.x * w - cx) * scale + cx + panOffset.x
                                val sy = (n.y * h - cy) * scale + cy + panOffset.y
                                if (hypot(tap.x - sx, tap.y - sy) <= 56f) {
                                    onReportClick(hit)
                                    return@detectTapGestures
                                }
                            }
                        }
                        if (onMapTap != null) {
                            val (lat, lng) = screenToLatLng(tap, w, h)
                            onMapTap(lat, lng)
                        }
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            fun project(lat: Double, lng: Double): Offset {
                val n = latLngToNormalized(lat, lng)
                return Offset(
                    x = (n.x * w - cx) * scale + cx + panOffset.x,
                    y = (n.y * h - cy) * scale + cy + panOffset.y
                )
            }

            // Landmass polygon approximating Karachi coastline (Arabian Sea to the south-west)
            val landPath = Path().apply {
                val p1 = project(24.99, 66.96)
                val p2 = project(24.99, 67.22)
                val p3 = project(24.78, 67.22)
                val p4 = project(24.79, 67.11)
                val p5 = project(24.795, 67.035)
                val p6 = project(24.83, 66.98)
                val p7 = project(24.88, 66.96)
                moveTo(p1.x, p1.y)
                lineTo(p2.x, p2.y)
                lineTo(p3.x, p3.y)
                lineTo(p4.x, p4.y)
                quadraticTo(project(24.81, 67.06).x, project(24.81, 67.06).y, p5.x, p5.y)
                lineTo(p6.x, p6.y)
                lineTo(p7.x, p7.y)
                close()
            }
            drawPath(landPath, color = landFill)

            // Subtle urban grid lines
            val step = 0.025
            var lat = KarachiGeo.MIN_LAT
            while (lat <= KarachiGeo.MAX_LAT) {
                drawLine(gridColor, project(lat, KarachiGeo.MIN_LNG), project(lat, KarachiGeo.MAX_LNG), strokeWidth = 1f)
                lat += step
            }
            var lng = KarachiGeo.MIN_LNG
            while (lng <= KarachiGeo.MAX_LNG) {
                drawLine(gridColor, project(KarachiGeo.MIN_LAT, lng), project(KarachiGeo.MAX_LAT, lng), strokeWidth = 1f)
                lng += step
            }

            // Major arterial Karachi roads
            val shahrahEFaisal = listOf(
                24.861 to 67.028,
                24.867 to 67.065,
                24.879 to 67.105,
                24.892 to 67.152,
                24.904 to 67.192
            )
            val universityRoad = listOf(
                24.884 to 67.058,
                24.909 to 67.081,
                24.930 to 67.104,
                24.951 to 67.132
            )
            val rashidMinhas = listOf(
                24.888 to 67.106,
                24.918 to 67.101,
                24.955 to 67.094
            )
            val nazimabadRoad = listOf(
                24.881 to 67.025,
                24.918 to 67.032,
                24.948 to 67.048,
                24.972 to 67.062
            )
            val korangiRoad = listOf(
                24.849 to 67.043,
                24.841 to 67.082,
                24.835 to 67.134,
                24.828 to 67.185
            )
            val cliftonLink = listOf(
                24.861 to 67.028,
                24.835 to 67.031,
                24.812 to 67.029
            )

            listOf(shahrahEFaisal, universityRoad, rashidMinhas, nazimabadRoad, korangiRoad, cliftonLink).forEach { road ->
                val path = Path()
                road.forEachIndexed { idx, (rLat, rLng) ->
                    val pt = project(rLat, rLng)
                    if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                }
                drawPath(path, color = highwayColor, style = Stroke(width = 7f * scale.coerceAtMost(1.8f), cap = StrokeCap.Round))
                drawPath(path, color = roadColor, style = Stroke(width = 3.5f * scale.coerceAtMost(1.8f), cap = StrokeCap.Round))
            }

            // Proposed pilot neighborhood anchors
            val paint = android.graphics.Paint().apply {
                isAntiAlias = true
                textSize = 26f
                color = labelColor
                textAlign = android.graphics.Paint.Align.CENTER
                typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
            }
            PilotNeighborhood.entries.forEach { n ->
                val pt = project(n.lat, n.lng)
                val isFocus = focusNeighborhood == n || n.isPrimaryPilot
                if (n.isPrimaryPilot) {
                    drawCircle(
                        color = pilotAccent.copy(alpha = 0.14f),
                        radius = 38f * scale.coerceAtMost(1.6f),
                        center = pt
                    )
                    drawCircle(
                        color = pilotAccent.copy(alpha = 0.55f),
                        radius = 38f * scale.coerceAtMost(1.6f),
                        center = pt,
                        style = Stroke(width = 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
                    )
                }
                drawCircle(
                    color = if (isFocus) pilotAccent else gridColor.copy(alpha = 0.9f),
                    radius = 5.5f,
                    center = pt
                )
                drawContext.canvas.nativeCanvas.drawText(
                    n.label(language),
                    pt.x,
                    pt.y - 12f,
                    paint
                )
            }

            // Real hazard markers from Room DB
            reports.forEach { report ->
                val pt = project(report.latitude, report.longitude)
                val color = severityColor(report.severity)
                val isSelected = report.reportId == selectedReportId
                val baseRadius = if (isSelected) 16f else 11.5f
                drawCircle(color = color.copy(alpha = 0.22f), radius = baseRadius * 1.9f, center = pt)
                drawCircle(color = Color.White, radius = baseRadius + 3f, center = pt)
                drawCircle(color = color, radius = baseRadius, center = pt)
            }

            // Selected tap-to-pin marker during reporting
            if (selectedPin != null) {
                val pt = project(selectedPin.first, selectedPin.second)
                drawCircle(color = PrimaryBlue.copy(alpha = 0.22f), radius = 28f, center = pt)
                drawCircle(color = Color.White, radius = 14f, center = pt)
                drawCircle(color = PrimaryBlue, radius = 10f, center = pt)
                drawCircle(color = Color.White, radius = 3.5f, center = pt)
            }
        }

        // Top-start subtle badge
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Text(
                text = if (language == AppLanguage.UR) "کراچی • اوپن نقشہ گرڈ" else "Karachi · Civic Grid Map",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        // Zoom controls (48dp touch targets)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                IconButton(onClick = { scale = (scale * 1.35f).coerceAtMost(3.8f) }) {
                    Icon(Icons.Outlined.Add, contentDescription = "Zoom in", modifier = Modifier.size(20.dp))
                }
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                IconButton(onClick = {
                    scale = (scale / 1.35f).coerceAtLeast(1f)
                    if (scale == 1f) panOffset = Offset.Zero
                }) {
                    Icon(Icons.Outlined.Remove, contentDescription = "Zoom out", modifier = Modifier.size(20.dp))
                }
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                IconButton(onClick = {
                    scale = 1f
                    panOffset = Offset.Zero
                }) {
                    Icon(Icons.Outlined.MyLocation, contentDescription = "Reset view", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
