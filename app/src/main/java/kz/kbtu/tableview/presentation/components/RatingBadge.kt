package kz.kbtu.tableview.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kz.kbtu.tableview.presentation.preview.LightDarkPreviews
import kz.kbtu.tableview.presentation.theme.Sizes
import kz.kbtu.tableview.presentation.theme.Spacing
import kz.kbtu.tableview.presentation.theme.TableViewTheme

@Composable
fun RatingBadge(
    rating: Double,
    modifier: Modifier = Modifier,
) {
    val text = "%.1f".format(rating)
    Row(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "Rating $text out of 5"
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,
            modifier = Modifier.size(Sizes.iconSmall),
            tint = MaterialTheme.colorScheme.secondary,
        )
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@LightDarkPreviews
@Composable
private fun RatingBadgePreview() {
    TableViewTheme { RatingBadge(4.7) }
}
