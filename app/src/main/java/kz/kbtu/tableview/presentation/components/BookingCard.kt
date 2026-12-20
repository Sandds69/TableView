package kz.kbtu.tableview.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import kz.kbtu.tableview.domain.model.Booking
import kz.kbtu.tableview.domain.model.VenueCategory
import kz.kbtu.tableview.presentation.preview.LightDarkPreviews
import kz.kbtu.tableview.presentation.theme.Sizes
import kz.kbtu.tableview.presentation.theme.Spacing
import kz.kbtu.tableview.presentation.theme.TableViewTheme
import kz.kbtu.tableview.presentation.util.dayLabel

@Composable
fun BookingCard(
    booking: Booking,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            modifier = Modifier.padding(Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            CategoryImage(booking.category, Modifier.size(Sizes.thumbnail))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                Text(
                    text = booking.venueName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${dayLabel(booking.dayOffset)} at ${booking.time}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (booking.tableNumber != null && booking.tableNumber > 0) {
                    Text(
                        text = "Table #${booking.tableNumber}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = if (booking.guests == 1) "1 guest" else "${booking.guests} guests",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onCancelClick) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Cancel booking at ${booking.venueName}",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@LightDarkPreviews
@Composable
private fun BookingCardPreview() {
    TableViewTheme {
        BookingCard(
            booking = Booking(
                id = "1", venueId = 100, venueName = "TableView Demo Restaurant",
                categoryName = VenueCategory.RESTAURANT.name, dayOffset = 1, time = "19:00", guests = 4,
                tableNumber = 3,
            ),
            onCancelClick = {},
            modifier = Modifier.padding(Spacing.md),
        )
    }
}
