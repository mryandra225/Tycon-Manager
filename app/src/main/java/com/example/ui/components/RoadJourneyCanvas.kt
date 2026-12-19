package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.TripEntity
import com.example.data.model.TruckBodyType
import com.example.data.model.TruckEntity
import com.example.data.model.WeatherCondition
import com.example.ui.theme.CanterAmber
import com.example.ui.theme.RoadAsphalt
import com.example.ui.theme.RoadShoulder
import com.example.ui.theme.SambalRed
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun RoadJourneyCanvas(
    trip: TripEntity,
    truck: TruckEntity?,
    teloletBurstToken: Int,
    modifier: Modifier = Modifier,
) {
    val isPausedForEvent = trip.activeEventType != null
    val weather = trip.weatherEnum
    val speedFactor = if (isPausedForEvent) 0f else (trip.currentSpeedKmh / 60.0).toFloat().coerceIn(0.4f, 1.8f)

    val infinite = rememberInfiniteTransition(label = "roadAnim")
    val scrollPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween((1200 / speedFactor.coerceAtLeast(0.4f)).toInt(), easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "scroll",
    )
    val bouncePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bounce",
    )

    var teloletWave by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(teloletBurstToken) {
        if (teloletBurstToken > 0) {
            for (step in 1..20) {
                teloletWave = step / 20f
                delay(28L)
            }
            teloletWave = 0f
        }
    }

    val desc = stringResource(R.string.cd_road_simulator)
    val truckBody = truck?.bodyTypeEnum ?: TruckBodyType.BAK_KAYU
    val truckColor = truck?.let { Color(it.colorHex) } ?: CanterAmber

    val skyColors = when (weather) {
        WeatherCondition.CERAH -> listOf(Color(0xFF0E6B63), Color(0xFFF3A75A), Color(0xFFFFD89B))
        WeatherCondition.BERAWAN -> listOf(Color(0xFF42626B), Color(0xFF8AA8AD), Color(0xFFD5E1DF))
        WeatherCondition.HUJAN -> listOf(Color(0xFF1F2B33), Color(0xFF3A4E59), Color(0xFF5D727D))
        WeatherCondition.MALAM -> listOf(Color(0xFF0B1424), Color(0xFF16283E), Color(0xFF28425E))
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(22.dp))
            .semantics { contentDescription = desc },
        shape = RoundedCornerShape(22.dp),
        tonalElevation = 4.dp,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val horizonY = h * 0.62f
                val roadTopY = h * 0.66f
                val phase = if (isPausedForEvent) 0f else scrollPhase

                // Sky
                drawRect(
                    brush = Brush.verticalGradient(skyColors, startY = 0f, endY = horizonY),
                    size = Size(w, horizonY + 8f),
                )

                // Sun or Moon
                val celestialPos = Offset(w * 0.78f, h * 0.24f)
                if (weather == WeatherCondition.CERAH) {
                    drawCircle(Color(0xFFFFF3C4).copy(alpha = 0.35f), radius = 58f, center = celestialPos)
                    drawCircle(Color(0xFFFFD166), radius = 32f, center = celestialPos)
                } else if (weather == WeatherCondition.MALAM) {
                    drawCircle(Color(0xFFF8FAFC).copy(alpha = 0.2f), radius = 38f, center = celestialPos)
                    drawCircle(Color(0xFFF1F5F9), radius = 20f, center = celestialPos)
                    // Stars
                    val starCoords = listOf(0.1f to 0.14f, 0.24f to 0.22f, 0.39f to 0.11f, 0.54f to 0.19f, 0.67f to 0.13f, 0.9f to 0.2f)
                    starCoords.forEach { (sx, sy) ->
                        drawCircle(Color.White.copy(alpha = 0.75f), radius = 2.5f, center = Offset(sx * w, sy * h))
                    }
                }

                // Distant volcano silhouette (parallax slow)
                val volcanoShift = -(phase * w * 0.15f)
                val volcanoColor = when (weather) {
                    WeatherCondition.CERAH -> Color(0xFF21524C)
                    WeatherCondition.MALAM -> Color(0xFF102030)
                    else -> Color(0xFF33474D)
                }
                for (rep in 0..1) {
                    val baseX = w * 0.2f + volcanoShift + rep * w
                    val path = Path().apply {
                        moveTo(baseX - w * 0.35f, horizonY + 8f)
                        lineTo(baseX - 28f, h * 0.28f)
                        lineTo(baseX + 18f, h * 0.26f)
                        lineTo(baseX + w * 0.38f, horizonY + 8f)
                        close()
                    }
                    drawPath(path, volcanoColor)
                }

                // Mid tropical ridge
                val hillColor = if (weather == WeatherCondition.MALAM) Color(0xFF0E2921) else Color(0xFF1A5A40)
                drawRect(color = hillColor, topLeft = Offset(0f, horizonY - 12f), size = Size(w, 26f))

                // Scrolling coconut palms along roadside
                val palmCount = 5
                for (i in 0..palmCount) {
                    val rawX = ((i.toFloat() / palmCount) - (phase * 0.5f)) % 1.15f
                    val px = ((rawX + 1.15f) % 1.15f - 0.08f) * w
                    val trunkTop = Offset(px + 8f, horizonY - 58f)
                    drawLine(Color(0xFF4A3520), Offset(px, horizonY + 4f), trunkTop, strokeWidth = 8f)
                    // Fronds
                    for (angle in listOf(-28f, -12f, 12f, 30f)) {
                        drawLine(
                            color = if (weather == WeatherCondition.MALAM) Color(0xFF0D3827) else Color(0xFF1B7A4A),
                            start = trunkTop,
                            end = Offset(trunkTop.x + angle * 1.4f, trunkTop.y + 18f),
                            strokeWidth = 6f,
                        )
                    }
                }

                // Road shoulder & grass
                drawRect(color = RoadShoulder, topLeft = Offset(0f, roadTopY - 8f), size = Size(w, 12f))
                drawRect(color = RoadAsphalt, topLeft = Offset(0f, roadTopY), size = Size(w, h - roadTopY))

                // Asphalt lane dashes
                val dashCount = 6
                val dashWidth = w / (dashCount * 1.8f)
                val dashStep = w / dashCount
                val dashOffset = phase * dashStep
                for (i in -1..dashCount + 1) {
                    val dx = i * dashStep - dashOffset
                    drawRoundRect(
                        color = Color(0xFFF3E7C9).copy(alpha = 0.85f),
                        topLeft = Offset(dx, roadTopY + (h - roadTopY) * 0.48f),
                        size = Size(dashWidth, 7f),
                        cornerRadius = CornerRadius(3f, 3f),
                    )
                }

                // Bottom white guardrail line
                drawLine(
                    color = Color.White.copy(alpha = 0.35f),
                    start = Offset(0f, h - 8f),
                    end = Offset(w, h - 8f),
                    strokeWidth = 4f,
                )

                // Truck position & suspension bounce
                val bounceY = if (isPausedForEvent) 0f else sin(bouncePhase) * (3.5f * speedFactor)
                val truckBaseX = w * 0.25f
                val wheelY = roadTopY + (h - roadTopY) * 0.36f
                val wheelRadius = 19f

                // Shadow under truck
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.38f),
                    topLeft = Offset(truckBaseX - 6f, wheelY + wheelRadius - 5f),
                    size = Size(if (truckBody == TruckBodyType.TRAILER) 248f else 205f, 12f),
                    cornerRadius = CornerRadius(6f, 6f),
                )

                // Headlight cone in rain or night
                if (weather == WeatherCondition.MALAM || weather == WeatherCondition.HUJAN) {
                    val cabFrontX = truckBaseX + (if (truckBody == TruckBodyType.TRAILER) 235f else 192f)
                    val beamPath = Path().apply {
                        moveTo(cabFrontX, wheelY - 18f)
                        lineTo(w + 40f, wheelY - 62f)
                        lineTo(w + 40f, wheelY + 34f)
                        close()
                    }
                    drawPath(
                        beamPath,
                        brush = Brush.horizontalGradient(
                            listOf(Color(0xFFFFF59D).copy(alpha = 0.46f), Color.Transparent),
                            startX = cabFrontX,
                            endX = w + 30f,
                        ),
                    )
                }

                // Exhaust smoke puffs
                val smokeDrift = phase * 65f
                drawCircle(
                    color = Color(0xFF94A3B8).copy(alpha = (0.45f - phase * 0.4f).coerceAtLeast(0f)),
                    radius = 9f + phase * 18f,
                    center = Offset(truckBaseX - 18f - smokeDrift, wheelY + 4f - phase * 14f),
                )

                // Overheat steam from cab hood!
                if (trip.engineTempC >= 98.0) {
                    val hoodX = truckBaseX + (if (truckBody == TruckBodyType.TRAILER) 225f else 182f)
                    drawCircle(
                        color = Color.White.copy(alpha = (0.7f - phase * 0.6f).coerceAtLeast(0f)),
                        radius = 10f + phase * 22f,
                        center = Offset(hoodX - phase * 25f, wheelY - 46f - phase * 38f + bounceY),
                    )
                    drawCircle(
                        color = SambalRed.copy(alpha = 0.3f),
                        radius = 16f,
                        center = Offset(hoodX, wheelY - 38f + bounceY),
                    )
                }

                // Cargo body depending on TruckBodyType
                val cargoTopY = wheelY - 94f + bounceY
                when (truckBody) {
                    TruckBodyType.BAK_KAYU -> {
                        // Iconic wooden bak with cargo tarp
                        drawRoundRect(
                            color = Color(0xFF8C5A2B),
                            topLeft = Offset(truckBaseX, cargoTopY + 12f),
                            size = Size(128f, 68f),
                            cornerRadius = CornerRadius(6f, 6f),
                        )
                        // Slats
                        for (row in 1..3) {
                            drawLine(
                                Color(0xFF5D3A1A),
                                Offset(truckBaseX + 4f, cargoTopY + 12f + row * 16f),
                                Offset(truckBaseX + 124f, cargoTopY + 12f + row * 16f),
                                strokeWidth = 3f,
                            )
                        }
                        // Merah-putih stripe
                        drawRect(Color(0xFFDC2626), Offset(truckBaseX, cargoTopY + 62f), Size(128f, 6f))
                        drawRect(Color.White, Offset(truckBaseX, cargoTopY + 68f), Size(128f, 5f))
                        // Tarpaulin bump on top
                        drawRoundRect(
                            color = Color(0xFF0A5C3B),
                            topLeft = Offset(truckBaseX + 6f, cargoTopY),
                            size = Size(116f, 18f),
                            cornerRadius = CornerRadius(8f, 8f),
                        )
                    }

                    TruckBodyType.BOX, TruckBodyType.WINGBOX -> {
                        drawRoundRect(
                            color = if (truckBody == TruckBodyType.WINGBOX) Color(0xFFF8FAFC) else Color(0xFFECEFF1),
                            topLeft = Offset(truckBaseX, cargoTopY),
                            size = Size(134f, 80f),
                            cornerRadius = CornerRadius(7f, 7f),
                        )
                        drawRect(
                            color = truckColor,
                            topLeft = Offset(truckBaseX, cargoTopY + 46f),
                            size = Size(134f, 12f),
                        )
                        drawRect(
                            color = CanterAmber,
                            topLeft = Offset(truckBaseX, cargoTopY + 58f),
                            size = Size(134f, 5f),
                        )
                    }

                    TruckBodyType.TRAILER -> {
                        drawRoundRect(
                            color = Color(0xFF0F766E),
                            topLeft = Offset(truckBaseX, cargoTopY - 4f),
                            size = Size(172f, 84f),
                            cornerRadius = CornerRadius(6f, 6f),
                        )
                        for (rib in 1..6) {
                            drawLine(
                                Color.White.copy(alpha = 0.16f),
                                Offset(truckBaseX + rib * 24f, cargoTopY + 2f),
                                Offset(truckBaseX + rib * 24f, cargoTopY + 72f),
                                strokeWidth = 3f,
                            )
                        }
                    }
                }

                // Cab
                val cabX = truckBaseX + if (truckBody == TruckBodyType.TRAILER) 178f else 136f
                drawRoundRect(
                    color = truckColor,
                    topLeft = Offset(cabX, cargoTopY + 18f),
                    size = Size(56f, 62f),
                    cornerRadius = CornerRadius(10f, 10f),
                )
                // Windshield
                drawRoundRect(
                    color = Color(0xFF1E3A4C),
                    topLeft = Offset(cabX + 20f, cargoTopY + 26f),
                    size = Size(30f, 24f),
                    cornerRadius = CornerRadius(5f, 5f),
                )
                // Merah-putih bumper stripe
                drawRect(Color(0xFFDC2626), Offset(cabX + 4f, cargoTopY + 66f), Size(52f, 5f))
                drawRect(Color.White, Offset(cabX + 4f, cargoTopY + 71f), Size(52f, 4f))
                // Chassis
                drawRect(Color(0xFF1F2937), Offset(truckBaseX + 6f, wheelY - 16f + bounceY), Size(cabX - truckBaseX + 46f, 12f))

                // Wheels
                val wheelPositions = if (truckBody == TruckBodyType.TRAILER) {
                    listOf(truckBaseX + 28f, truckBaseX + 74f, truckBaseX + 148f, cabX + 28f)
                } else {
                    listOf(truckBaseX + 32f, cabX + 28f)
                }
                wheelPositions.forEach { wx ->
                    drawCircle(Color(0xFF111827), radius = wheelRadius, center = Offset(wx, wheelY))
                    drawCircle(Color(0xFFCBD5E1), radius = wheelRadius * 0.45f, center = Offset(wx, wheelY))
                    val spokeAngle = phase * 2f * PI.toFloat()
                    drawLine(
                        Color(0xFF475569),
                        Offset(wx, wheelY),
                        Offset(wx + kotlin.math.cos(spokeAngle) * 8f, wheelY + sin(spokeAngle) * 8f),
                        strokeWidth = 3f,
                    )
                }

                // Telolet sound wave bursts!
                if (teloletWave > 0f) {
                    val hornOrigin = Offset(cabX + 54f, cargoTopY + 26f + bounceY)
                    for (ring in 0..2) {
                        val r = ((teloletWave + ring * 0.25f) % 1f) * 90f
                        val alpha = (1f - r / 90f).coerceIn(0f, 1f)
                        drawArc(
                            color = CanterAmber.copy(alpha = alpha),
                            startAngle = -45f,
                            sweepAngle = 90f,
                            useCenter = false,
                            topLeft = Offset(hornOrigin.x - r, hornOrigin.y - r),
                            size = Size(r * 2, r * 2),
                            style = Stroke(width = 5f),
                        )
                    }
                }

                // Rain overlay
                if (weather == WeatherCondition.HUJAN) {
                    val dropCount = 26
                    for (i in 0 until dropCount) {
                        val rx = ((i * 37f + phase * 220f) % w)
                        val ry = ((i * 53f + phase * 420f) % h)
                        drawLine(
                            color = Color(0xFFBAE6FD).copy(alpha = 0.5f),
                            start = Offset(rx, ry),
                            end = Offset(rx - 10f, ry + 24f),
                            strokeWidth = 2f,
                        )
                    }
                }
            }

            // Top-left status chip
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                shape = RoundedCornerShape(10.dp),
                color = Color.Black.copy(alpha = 0.58f),
            ) {
                Text(
                    text = "${trip.originCityId} → ${trip.destinationCityId} • ${weather.label.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                )
            }

            // Top-right speed badge
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                shape = RoundedCornerShape(10.dp),
                color = if (isPausedForEvent) SambalRed else Color.Black.copy(alpha = 0.62f),
            ) {
                Text(
                    text = if (isPausedForEvent) "TERHENTI" else "${trip.currentSpeedKmh.toInt()} KM/J",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                )
            }
        }
    }
}
