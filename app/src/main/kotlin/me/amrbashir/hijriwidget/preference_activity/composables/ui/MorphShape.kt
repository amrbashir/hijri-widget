package me.amrbashir.hijriwidget.preference_activity.composables.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.compose.material3.toPath as morphToPath

/** A [Shape] drawing [morph] at [progress], scaled to the bounds it's drawn in. */
private class MorphShape(
	private val morph: Morph,
	private val progress: Float,
) : Shape {
	private val matrix = Matrix()
	private val path = Path()

	@OptIn(ExperimentalMaterial3ExpressiveApi::class)
	override fun createOutline(
		size: Size,
		layoutDirection: LayoutDirection,
		density: Density,
	): Outline {
		morph.morphToPath(progress = progress, path = path)
		matrix.reset()
		matrix.scale(size.width, size.height)
		return Outline.Generic(Path().apply { addPath(path) }.also { it.transform(matrix) })
	}
}

/** Remembers a [Morph] between two Material shapes. */
@Composable
private fun rememberMorph(
	start: RoundedPolygon,
	end: RoundedPolygon,
): Morph = remember(start, end) { Morph(start.normalized(), end.normalized()) }

/** Morphs from [start] to [end] with the fast spatial spring whenever [toEnd] changes. */
@Composable
fun animatedMorphShape(
	start: RoundedPolygon,
	end: RoundedPolygon,
	toEnd: Boolean,
): Shape {
	val morph = rememberMorph(start, end)
	val progress by animateFloatAsState(
		targetValue = if (toEnd) 1F else 0F,
		animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
	)
	return MorphShape(morph, progress)
}
