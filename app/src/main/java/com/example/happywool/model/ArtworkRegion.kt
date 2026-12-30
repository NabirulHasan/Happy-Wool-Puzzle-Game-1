package com.example.happywool.model

import androidx.compose.runtime.Immutable

@Immutable
data class NormalizedPoint(
    val x: Float,
    val y: Float
)

@Immutable
sealed class PathCommand {
    data class MoveTo(val x: Float, val y: Float) : PathCommand()
    data class LineTo(val x: Float, val y: Float) : PathCommand()
    data class QuadTo(val cx: Float, val cy: Float, val x: Float, val y: Float) : PathCommand()
    data class CubicTo(
        val cx1: Float, val cy1: Float,
        val cx2: Float, val cy2: Float,
        val x: Float, val y: Float
    ) : PathCommand()
    data object Close : PathCommand()
}

@Immutable
sealed class RegionPathDefinition {
    abstract val targetPoint: NormalizedPoint

    @Immutable
    data class Circle(
        val cx: Float,
        val cy: Float,
        val radius: Float
    ) : RegionPathDefinition() {
        override val targetPoint: NormalizedPoint = NormalizedPoint(cx, cy)
    }

    @Immutable
    data class Oval(
        val left: Float,
        val top: Float,
        val right: Float,
        val bottom: Float
    ) : RegionPathDefinition() {
        override val targetPoint: NormalizedPoint =
            NormalizedPoint((left + right) / 2f, (top + bottom) / 2f)
    }

    @Immutable
    data class Polygon(
        val points: List<NormalizedPoint>,
        override val targetPoint: NormalizedPoint = averagePoint(points)
    ) : RegionPathDefinition()

    @Immutable
    data class CustomPath(
        val commands: List<PathCommand>,
        override val targetPoint: NormalizedPoint
    ) : RegionPathDefinition()

    @Immutable
    data class MultiShape(
        val shapes: List<RegionPathDefinition>,
        override val targetPoint: NormalizedPoint
    ) : RegionPathDefinition()

    companion object {
        fun averagePoint(points: List<NormalizedPoint>): NormalizedPoint {
            if (points.isEmpty()) return NormalizedPoint(0.5f, 0.5f)
            return NormalizedPoint(
                x = points.map { it.x }.average().toFloat(),
                y = points.map { it.y }.average().toFloat()
            )
        }
    }
}

@Immutable
data class ArtworkRegion(
    val id: Int,
    val name: String,
    val progressWeight: Float,
    val pathDefinition: RegionPathDefinition,
    val isBackground: Boolean = false
)

@Immutable
data class ArtworkRegionState(
    val regionId: Int,
    val name: String,
    val progressWeight: Float,
    val assignedColor: YarnColor?,
    val animationProgress: Float,
    val completed: Boolean,
    val isBackground: Boolean
)
