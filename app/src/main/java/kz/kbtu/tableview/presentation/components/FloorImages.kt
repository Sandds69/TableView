package kz.kbtu.tableview.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Static 2D Floor Plan rendering for Floor 1 (Ground Floor). */
@Composable
fun Floor1Image(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.2f)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF4F9F6))
            .border(3.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
            .padding(8.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Outer border
            drawRoundRect(
                color = Color(0xFF1E293B),
                size = Size(w, h),
                cornerRadius = CornerRadius(8f, 8f),
                style = Stroke(width = 4f),
            )

            // Billiard Zone dashed border
            val dashPathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            drawRoundRect(
                color = Color(0xFF0D9488),
                topLeft = Offset(w * 0.58f, h * 0.32f),
                size = Size(w * 0.38f, h * 0.48f),
                cornerRadius = CornerRadius(8f, 8f),
                style = Stroke(width = 3f, pathEffect = dashPathEffect),
            )

            // Billiard Tables
            drawRoundRect(
                color = Color(0xFF065F46),
                topLeft = Offset(w * 0.63f, h * 0.36f),
                size = Size(w * 0.28f, h * 0.18f),
                cornerRadius = CornerRadius(6f, 6f),
            )
            drawRoundRect(
                color = Color(0xFF065F46),
                topLeft = Offset(w * 0.63f, h * 0.58f),
                size = Size(w * 0.28f, h * 0.18f),
                cornerRadius = CornerRadius(6f, 6f),
            )
        }

        // Layout Overlay Labels
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "TableView Demo Restaurant",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFF0F172A),
                    )
                    Text(
                        text = "Ground floor · Main entrance",
                        fontSize = 10.sp,
                        color = Color(0xFF64748B),
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFEF3C7))
                        .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "FLOOR 1",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color(0xFF92400E),
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Top Facility Row (Restrooms, Lift, Stairs, Bar, Kitchen)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                // Restroom
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(Color(0xFFEFF6FF))
                        .border(1.dp, Color(0xFF3B82F6), RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("RESTROOM\n(Men / Women)", fontSize = 8.sp, textAlign = TextAlign.Center, color = Color(0xFF1E40AF))
                }
                // Lift & Stairs
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(Color(0xFFF1F5F9))
                        .border(1.dp, Color(0xFF64748B), RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("STAIRS & LIFT\n▲ Floor 2", fontSize = 8.sp, textAlign = TextAlign.Center, color = Color(0xFF334155))
                }
                // Bar
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(Color(0xFFFEF3C7))
                        .border(1.dp, Color(0xFFD97706), RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("BAR", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color(0xFF92400E))
                }
                // Kitchen
                Box(
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxSize()
                        .background(Color(0xFFF3F4F6))
                        .border(1.dp, Color(0xFF9CA3AF), RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("KITCHEN\nStaff only", fontSize = 8.sp, textAlign = TextAlign.Center, color = Color(0xFF4B5563))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Middle Area (Tables T1..T4 & Billiard Zone)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                // Tables T1..T4
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.SpaceAround,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StaticTableBadge("T1", "2 seats")
                        StaticTableBadge("T3", "4 seats")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StaticTableBadge("T2", "2 seats")
                        StaticTableBadge("T4", "4 seats")
                    }
                }

                // Billiard Zone Label
                Box(
                    modifier = Modifier
                        .weight(0.8f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Text(
                        text = "BILLIARD ZONE\nPool 1 & Pool 2",
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = Color(0xFF0F766E),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Bottom Row (Coat Check, Main Entrance, Host)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFFEF3C7))
                        .border(1.dp, Color(0xFFD97706), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text("COAT CHECK", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF92400E))
                }

                Box(
                    modifier = Modifier
                        .background(Color(0xFFDCFCE7))
                        .border(1.dp, Color(0xFF16A34A), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text("▲ MAIN ENTRANCE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                }

                Box(
                    modifier = Modifier
                        .background(Color(0xFFE0F2FE))
                        .border(1.dp, Color(0xFF0284C7), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text("HOST", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0369A1))
                }
            }
        }
    }
}

/** Static 2D Floor Plan rendering for Floor 2 (Upper Floor). */
@Composable
fun Floor2Image(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.2f)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF4F9F6))
            .border(3.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
            .padding(8.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Outer border
            drawRoundRect(
                color = Color(0xFF1E293B),
                size = Size(w, h),
                cornerRadius = CornerRadius(8f, 8f),
                style = Stroke(width = 4f),
            )

            // Billiard Zone dashed border
            val dashPathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            drawRoundRect(
                color = Color(0xFF0D9488),
                topLeft = Offset(w * 0.58f, h * 0.32f),
                size = Size(w * 0.38f, h * 0.48f),
                cornerRadius = CornerRadius(8f, 8f),
                style = Stroke(width = 3f, pathEffect = dashPathEffect),
            )

            // Billiard Tables 3 & 4
            drawRoundRect(
                color = Color(0xFF065F46),
                topLeft = Offset(w * 0.63f, h * 0.36f),
                size = Size(w * 0.28f, h * 0.18f),
                cornerRadius = CornerRadius(6f, 6f),
            )
            drawRoundRect(
                color = Color(0xFF065F46),
                topLeft = Offset(w * 0.63f, h * 0.58f),
                size = Size(w * 0.28f, h * 0.18f),
                cornerRadius = CornerRadius(6f, 6f),
            )
        }

        // Layout Overlay Labels
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "TableView Demo Restaurant",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFF0F172A),
                    )
                    Text(
                        text = "Upper floor · via stairs or lift",
                        fontSize = 10.sp,
                        color = Color(0xFF64748B),
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFEF3C7))
                        .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "FLOOR 2",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color(0xFF92400E),
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Top Facility Row (Restrooms, Lift, Stairs, Bar, Lounge)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                // Restroom
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(Color(0xFFEFF6FF))
                        .border(1.dp, Color(0xFF3B82F6), RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("RESTROOM\n(Men / Women)", fontSize = 8.sp, textAlign = TextAlign.Center, color = Color(0xFF1E40AF))
                }
                // Lift & Stairs
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(Color(0xFFF1F5F9))
                        .border(1.dp, Color(0xFF64748B), RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("STAIRS & LIFT\n▼ Floor 1", fontSize = 8.sp, textAlign = TextAlign.Center, color = Color(0xFF334155))
                }
                // Bar
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(Color(0xFFFEF3C7))
                        .border(1.dp, Color(0xFFD97706), RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("BAR", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color(0xFF92400E))
                }
                // Lounge
                Box(
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxSize()
                        .background(Color(0xFFEEF2FF))
                        .border(1.dp, Color(0xFF6366F1), RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("LOUNGE\nFree seating", fontSize = 8.sp, textAlign = TextAlign.Center, color = Color(0xFF4338CA))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Middle Area (Tables T5..T8 & Billiard Zone)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                // Tables T5..T8
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.SpaceAround,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StaticTableBadge("T5", "4 seats")
                        StaticTableBadge("T6", "6 seats")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StaticTableBadge("T7", "6 seats")
                        StaticTableBadge("T8", "8 seats")
                    }
                }

                // Billiard Zone Label
                Box(
                    modifier = Modifier
                        .weight(0.8f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Text(
                        text = "BILLIARD ZONE\nPool 3 & Pool 4",
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = Color(0xFF0F766E),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Bottom Emergency Exit
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("▼ EMERGENCY EXIT", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
            }
        }
    }
}

@Composable
private fun StaticTableBadge(label: String, seats: String) {
    Box(
        modifier = Modifier
            .width(64.dp)
            .height(36.dp)
            .background(Color(0xFFDCFCE7))
            .border(1.dp, Color(0xFF16A34A), RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color(0xFF15803D))
            Text(seats, fontSize = 7.sp, color = Color(0xFF166534))
        }
    }
}
