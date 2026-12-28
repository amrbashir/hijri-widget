package me.amrbashir.hijriwidget.preference_activity.composables.ui

import android.graphics.drawable.AdaptiveIconDrawable
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.drawable.toBitmap

@Composable
fun adaptiveIconPainterResource(
	@DrawableRes id: Int,
): Painter {
	val res = LocalResources.current
	val theme = LocalContext.current.theme

	val adaptiveIconPainter =
		remember(id, res, theme) {
			val adaptiveIcon = ResourcesCompat.getDrawable(res, id, theme) as? AdaptiveIconDrawable
			adaptiveIcon?.let { BitmapPainter(it.toBitmap().asImageBitmap()) }
		}

	return adaptiveIconPainter ?: painterResource(id)
}
