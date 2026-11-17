package kz.kbtu.tableview.presentation.preview

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

/** One annotation = a light and a dark preview. */
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.ANNOTATION_CLASS, AnnotationTarget.FUNCTION)
@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
annotation class LightDarkPreviews
