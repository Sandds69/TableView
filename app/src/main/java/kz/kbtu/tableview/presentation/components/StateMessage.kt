package kz.kbtu.tableview.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import kz.kbtu.tableview.presentation.preview.LightDarkPreviews
import kz.kbtu.tableview.presentation.theme.Sizes
import kz.kbtu.tableview.presentation.theme.Spacing
import kz.kbtu.tableview.presentation.theme.TableViewTheme

/** Friendly full-area message: used for empty lists and for errors. */
@Composable
fun StateMessage(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.CenterVertically),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(Sizes.stateIcon),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null) {
            Button(
                onClick = onAction,
                modifier = Modifier.heightIn(min = Sizes.touchTarget),
            ) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun LoadingIndicator(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@LightDarkPreviews
@Composable
private fun StateMessageEmptyPreview() {
    TableViewTheme {
        StateMessage(
            icon = Icons.Filled.Search,
            title = "No places found",
            message = "Try a different search or reset the filters.",
            actionLabel = "Reset filters",
        )
    }
}

@LightDarkPreviews
@Composable
private fun StateMessageErrorPreview() {
    TableViewTheme {
        StateMessage(
            icon = Icons.Filled.Warning,
            title = "Can't load places",
            message = "Can't reach the server. Check your connection.",
            actionLabel = "Try again",
        )
    }
}

@LightDarkPreviews
@Composable
private fun StateMessageNoActionPreview() {
    TableViewTheme {
        StateMessage(
            icon = Icons.Filled.DateRange,
            title = "Nothing here yet",
            message = "A message without a button.",
        )
    }
}

@LightDarkPreviews
@Composable
private fun LoadingIndicatorPreview() {
    TableViewTheme { LoadingIndicator() }
}
