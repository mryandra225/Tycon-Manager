package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.IndonesiaRegions
import com.example.data.catalog.NusantaraCatalog
import com.example.data.model.TripEntity
import com.example.ui.theme.CanterAmber
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MapIslandDark
import com.example.ui.theme.MapIslandLight
import com.example.ui.theme.MapOceanDeep
import com.example.ui.theme.MapOceanLight
import com.example.ui.theme.MonoFont
import com.example.ui.theme.SambalRed

@Composable
fun NusantaraMapCanvas(
    activeTrips: List<TripEntity>,
    reputation: Int,
    modifier: Modifier = Modifier,
) {
    val isDark = isSystemInDarkTheme()
    val oceanTop = if (isDark) MapOceanDeep else Color(0xFFCFE6EB)
    val oceanBottom = if (isDark) Color(0xFF0C222A) else MapOceanLight
    val islandColor = if (isDark) MapIslandDark else MapIslandLight
    val islandBorder = if (isDark) Color(0xFF3E7861) else Color(0xFF6B9972)
    val gridColor = if (isDark) Color.White.copy(alpha = 0.05f) else Color(0xFF1F4E5A).copy(alpha = 0.08f)
    val routeBaseColor = if (isDark) Color.White.copy(alpha = 0.28f) else EmeraldPrimary.copy(alpha = 0.35f)
    val labelColor = if (isDark) Color(0xFFE5F0EB) else Color(0xFF102A1E)

    val textMeasurer = rememberTextMeasurer()
    val infinite = rememberInfiniteTransition(label = "mapPulse")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse",
    )

    val mapDesc = stringResource(R.string.cd_map_nusantara)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(212.dp)
            .clip(RoundedCornerShape(20.dp))
            .semantics { contentDescription = mapDesc },
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 2.dp,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Ocean gradient backdrop
                drawRect(
                    brush = Brush.verticalGradient(listOf(oceanTop, oceanBottom)),
                )

                // Subtle nautical grid
                val gridStepX = w / 10f
                val gridStepY = h / 6f
                for (i in 1..9) {
                    drawLine(gridColor, Offset(i * gridStepX, 0f), Offset(i * gridStepX, h), 1f)
                }
                for (j in 1..5) {
                    drawLine(gridColor, Offset(0f, j * gridStepY), Offset(w, j * gridStepY), 1f)
                }

                // Stylized Indonesian Archipelago silhouettes
                fun drawIsland(points: List<Pair<Float, Float>>) {
                    val path = Path().apply {
                        val first = points.first()
                        moveTo(first.first * w, first.second * h)
                        for (idx in 1 until points.size) {
                            val p = points[idx]
                            lineTo(p.first * w, p.second * h)
                        }
                        close()
                    }
                    drawPath(path, color = islandColor)
                    drawPath(path, color = islandBorder, style = Stroke(width = 2.5f))
                }

                // Sumatera
                drawIsland(
                    listOf(
                        0.08f to 0.13f, 0.15f to 0.16f, 0.21f to 0.34f,
                        0.28f to 0.49f, 0.33f to 0.65f, 0.30f to 0.72f,
                        0.24f to 0.65f, 0.17f to 0.54f, 0.11f to 0.33f,
                    ),
                )
                // Jawa
                drawIsland(
                    listOf(
                        0.32f to 0.70f, 0.42f to 0.70f, 0.56f to 0.73f,
                        0.58f to 0.84f, 0.47f to 0.85f, 0.34f to 0.80f,
                    ),
                )
                // Bali & Nusa Tenggara
                drawIsland(
                    listOf(
                        0.59f to 0.77f, 0.65f to 0.77f, 0.66f to 0.85f, 0.59f to 0.84f,
                    ),
                )
                drawIsland(
                    listOf(
                        0.68f to 0.80f, 0.79f to 0.81f, 0.78f to 0.87f, 0.68f to 0.86f,
                    ),
                )
                // Kalimantan
                drawIsland(
                    listOf(
                        0.41f to 0.33f, 0.54f to 0.22f, 0.63f to 0.29f,
                        0.66f to 0.45f, 0.58f to 0.59f, 0.44f to 0.57f, 0.38f to 0.46f,
                    ),
                )
                // Sulawesi
                drawIsland(
                    listOf(
                        0.67f to 0.42f, 0.73f to 0.34f, 0.77f to 0.41f,
                        0.72f to 0.49f, 0.79f to 0.57f, 0.75f to 0.66f,
                        0.67f to 0.66f, 0.66f to 0.53f,
                    ),
                )
                // Papua edge hint
                drawIsland(
                    listOf(
                        0.85f to 0.46f, 0.96f to 0.52f, 0.98f to 0.73f,
                        0.90f to 0.71f, 0.85f to 0.57f,
                    ),
                )

                // Dashed route corridors
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                NusantaraCatalog.corridors.forEach { (fromId, toId) ->
                    val a = NusantaraCatalog.cityById[fromId] ?: return@forEach
                    val b = NusantaraCatalog.cityById[toId] ?: return@forEach
                    drawLine(
                        color = routeBaseColor,
                        start = Offset(a.normX * w, a.normY * h),
                        end = Offset(b.normX * w, b.normY * h),
                        strokeWidth = 2.5f,
                        pathEffect = dashEffect,
                        cap = StrokeCap.Round,
                    )
                }

                // Active trips glowing paths
                activeTrips.forEach { trip ->
                    val a = IndonesiaRegions.resolveNode(trip.originCityId)
                    val b = IndonesiaRegions.resolveNode(trip.destinationCityId)
                    val start = Offset(a.normX * w, a.normY * h)
                    val end = Offset(b.normX * w, b.normY * h)
                    val t = (trip.progressPct / 100.0).toFloat().coerceIn(0f, 1f)
                    val current = Offset(
                        x = start.x + (end.x - start.x) * t,
                        y = start.y + (end.y - start.y) * t,
                    )
                    val hasEvent = trip.activeEventType != null
                    val accent = if (hasEvent) SambalRed else CanterAmber

                    // Route line remaining & completed
                    drawLine(
                        color = accent.copy(alpha = 0.4f),
                        start = start,
                        end = end,
                        strokeWidth = 4f,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = accent,
                        start = start,
                        end = current,
                        strokeWidth = 6f,
                        cap = StrokeCap.Round,
                    )

                    // Animated pulse ring on truck marker
                    drawCircle(
                        color = accent.copy(alpha = (1f - pulse) * 0.55f),
                        radius = 10f + pulse * 16f,
                        center = current,
                    )
                    drawCircle(color = Color.White, radius = 9f, center = current)
                    drawCircle(color = accent, radius = 6f, center = current)
                }

                // City nodes & labels
                NusantaraCatalog.cities.forEach { city ->
                    val unlocked = reputation >= city.minRep
                    val pt = Offset(city.normX * w, city.normY * h)
                    drawCircle(
                        color = if (unlocked) Color.White else Color.Gray.copy(alpha = 0.5f),
                        radius = 5.5f,
                        center = pt,
                    )
                    drawCircle(
                        color = if (unlocked) EmeraldPrimary else Color(0xFF6B7280),
                        radius = 3.5f,
                        center = pt,
                    )

                    val showLabel = city.id in setOf("BTJ", "MDN", "PLB", "JKT", "SMG", "SBY", "DPS", "KOE", "BJM", "BPN", "MKS", "MDC", "AMQ", "DJJ")
                    if (showLabel) {
                        val measured = textMeasurer.measure(
                            text = city.code,
                            style = TextStyle(
                                fontFamily = MonoFont,
                                fontSize = 7.8.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (unlocked) labelColor else labelColor.copy(alpha = 0.55f),
                            ),
                        )
                        val offsetY = when (city.id) {
                            "SMG", "SBY", "JKT", "BTJ", "MDC", "BPN" -> -measured.size.height - 6f
                            else -> 7f
                        }
                        drawText(
                            textLayoutResult = measured,
                            topLeft = Offset(
                                (pt.x - measured.size.width / 2f).coerceIn(4f, w - measured.size.width - 4f),
                                (pt.y + offsetY).coerceIn(4f, h - measured.size.height - 4f),
                            ),
                        )
                    }
                }
            }

            // Corner legend pill
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
            ) {
                Text(
                    text = if (activeTrips.isEmpty()) "PETA 38 PROVINSI • ${IndonesiaRegions.totalKotaKabupaten} KOTA/KAB"
                    else "PETA LIVE • ${activeTrips.size} TRUK DI JALAN",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}
