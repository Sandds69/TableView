package kz.kbtu.tableview.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import kz.kbtu.tableview.R
import kz.kbtu.tableview.domain.model.VenueCategory
import kz.kbtu.tableview.presentation.preview.LightDarkPreviews
import kz.kbtu.tableview.presentation.theme.Sizes
import kz.kbtu.tableview.presentation.theme.TableViewTheme

/** Illustration from resources, tinted with theme colors (so dark mode works for free). */
@Composable
fun CategoryImage(
    category: VenueCategory,
    modifier: Modifier = Modifier,
) {
    val (drawable, description) = when (category) {
        VenueCategory.RESTAURANT -> R.drawable.ic_venue_restaurant to "Illustration of a plate with fork and knife"
        VenueCategory.BILLIARDS -> R.drawable.ic_venue_billiard to "Illustration of a billiard table with balls"
    }
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(drawable),
            contentDescription = description,
            modifier = Modifier.fillMaxSize(0.6f),
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onPrimaryContainer),
        )
    }
}

@LightDarkPreviews
@Composable
private fun CategoryImagePreview() {
    TableViewTheme {
        androidx.compose.foundation.layout.Row {
            CategoryImage(VenueCategory.RESTAURANT, Modifier.size(Sizes.thumbnail))
            CategoryImage(VenueCategory.BILLIARDS, Modifier.size(Sizes.thumbnail))
        }
    }
}
