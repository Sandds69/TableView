package kz.kbtu.tableview.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import kz.kbtu.tableview.presentation.preview.LightDarkPreviews
import kz.kbtu.tableview.presentation.theme.Spacing
import kz.kbtu.tableview.presentation.theme.TableViewTheme

/** Small message bar with one action and a close button, e.g. "Location permission is off". */
@Composable
fun NearMeBanner(
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
    ) {
        Row(
            modifier = Modifier.padding(start = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(vertical = Spacing.sm),
            )
            TextButton(onClick = onAction) { Text(actionLabel) }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Filled.Close, contentDescription = "Dismiss message")
            }
        }
    }
}

@LightDarkPreviews
@Composable
private fun NearMeBannerPreview() {
    TableViewTheme {
        NearMeBanner(
            message = "Location permission is off, so we can't show places near you.",
            actionLabel = "Settings",
            onAction = {},
            onDismiss = {},
            modifier = Modifier.padding(Spacing.md),
        )
    }
}
