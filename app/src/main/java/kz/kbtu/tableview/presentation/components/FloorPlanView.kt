package kz.kbtu.tableview.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kz.kbtu.tableview.presentation.theme.Spacing

data class TableItem(
    val number: Int,
    val seats: Int,
    val zone: String,
)

val DEMO_TABLES = listOf(
    TableItem(1, 2, "Window Zone"),
    TableItem(2, 2, "Window Zone"),
    TableItem(3, 4, "Main Hall"),
    TableItem(4, 4, "Main Hall"),
    TableItem(5, 4, "Main Hall"),
    TableItem(6, 6, "VIP Lounge"),
    TableItem(7, 6, "VIP Lounge"),
    TableItem(8, 8, "Terrace"),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FloorPlanView(
    hasFloorPlan: Boolean,
    guests: Int,
    selectedTableNumber: Int?,
    bookedTableNumbers: Set<Int>,
    onTableSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedFloorTab by remember { mutableIntStateOf(1) }
    var isFullscreen by remember { mutableStateOf(false) }

    if (isFullscreen) {
        FullscreenFloorPlanDialog(
            selectedFloorTab = selectedFloorTab,
            onDismiss = { isFullscreen = false },
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
        ) {
            SectionHeader(title = "Floor Plans")

            Spacer(modifier = Modifier.height(Spacing.xs))

            if (!hasFloorPlan) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ) {
                    Row(
                        modifier = Modifier.padding(Spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "Venue floor plan has not been uploaded",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            } else {
                // Floor Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    FilterChip(
                        selected = selectedFloorTab == 1,
                        onClick = { selectedFloorTab = 1 },
                        label = { Text("Floor 1") },
                    )
                    FilterChip(
                        selected = selectedFloorTab == 2,
                        onClick = { selectedFloorTab = 2 },
                        label = { Text("Floor 2") },
                    )
                }

                Spacer(modifier = Modifier.height(Spacing.xs))

                // Preview Image Container (Fits screen width, tap opens fullscreen)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { isFullscreen = true },
                ) {
                    if (selectedFloorTab == 1) {
                        Floor1Image()
                    } else {
                        Floor2Image()
                    }
                }

                Text(
                    text = "Tap image to view in fullscreen",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(top = Spacing.xs)
                        .align(Alignment.CenterHorizontally),
                )

                Spacer(modifier = Modifier.height(Spacing.md))

                SectionHeader(title = "Table Selection")

                // Legend
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = Spacing.xs),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LegendItem(color = Color(0xFF22C55E), label = "Available")
                    LegendItem(color = Color(0xFFEAB308), label = "Selected")
                    LegendItem(color = Color(0xFFEF4444), label = "Booked")
                    LegendItem(color = Color(0xFF94A3B8), label = "Incompatible")
                }

                Spacer(modifier = Modifier.height(Spacing.sm))

                // 2D Floor Layout Grid
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    maxItemsInEachRow = 4,
                ) {
                    DEMO_TABLES.forEach { table ->
                        val isBooked = table.number in bookedTableNumbers
                        val isSelected = selectedTableNumber == table.number
                        val isCapacityExceeded = guests > table.seats
                        val isClickable = !isBooked && !isCapacityExceeded

                        val backgroundColor = when {
                            isBooked -> Color(0xFFFEE2E2)
                            isSelected -> Color(0xFFFEF9C3)
                            isCapacityExceeded -> Color(0xFFF1F5F9)
                            else -> Color(0xFFDCFCE7)
                        }

                        val borderColor = when {
                            isBooked -> Color(0xFFEF4444)
                            isSelected -> Color(0xFFEAB308)
                            isCapacityExceeded -> Color(0xFFCBD5E1)
                            else -> Color(0xFF22C55E)
                        }

                        val textColor = when {
                            isBooked -> Color(0xFF991B1B)
                            isSelected -> Color(0xFF854D0E)
                            isCapacityExceeded -> Color(0xFF64748B)
                            else -> Color(0xFF166534)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(80.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(backgroundColor)
                                .border(2.dp, borderColor, RoundedCornerShape(12.dp))
                                .clickable(enabled = isClickable) {
                                    onTableSelected(table.number)
                                }
                                .semantics {
                                    contentDescription = "Table ${table.number}, ${table.seats} seats, ${
                                        when {
                                            isBooked -> "Booked"
                                            isSelected -> "Selected"
                                            isCapacityExceeded -> "Incompatible (Max ${table.seats} seats)"
                                            else -> "Available"
                                        }
                                    }"
                                }
                                .padding(Spacing.xs),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = "T${table.number}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = textColor,
                                )
                                Text(
                                    text = when {
                                        isBooked -> "Booked"
                                        isCapacityExceeded -> "Max ${table.seats}"
                                        else -> "${table.seats} seats"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = textColor,
                                )
                            }
                        }
                    }
                }

                // Table capacity validation warning
                val selectedTable = DEMO_TABLES.firstOrNull { it.number == selectedTableNumber }
                if (selectedTable != null && guests > selectedTable.seats) {
                    Spacer(modifier = Modifier.height(Spacing.xs))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.errorContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(Spacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "This table supports a maximum of ${selectedTable.seats} guests.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FullscreenFloorPlanDialog(
    selectedFloorTab: Int,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center,
        ) {
            ZoomableImageContainer(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
            ) {
                if (selectedFloorTab == 1) {
                    Floor1Image(modifier = Modifier.fillMaxWidth())
                } else {
                    Floor2Image(modifier = Modifier.fillMaxWidth())
                }
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 36.dp, end = 16.dp)
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape),
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Close full screen floor plan",
                    tint = Color.White,
                )
            }
        }
    }
}

@Composable
fun ZoomableImageContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(1f, 4f)
                    val maxOffset = (scale - 1f) * 300f
                    offset = Offset(
                        x = (offset.x + pan.x).coerceIn(-maxOffset, maxOffset),
                        y = (offset.y + pan.y).coerceIn(-maxOffset, maxOffset),
                    )
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        scale = if (scale > 1.2f) 1f else 2.5f
                        offset = Offset.Zero
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.graphicsLayer(
                scaleX = scale,
                scaleY = scale,
                translationX = offset.x,
                translationY = offset.y,
            ),
        ) {
            content()
        }
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
