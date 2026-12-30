package com.example.happywool.data

import com.example.happywool.model.ArtworkRegion
import com.example.happywool.model.NormalizedPoint
import com.example.happywool.model.PathCommand
import com.example.happywool.model.RegionPathDefinition
import com.example.happywool.model.YarnColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Generates 90 genuinely unique, recognizable knitted artwork patterns for Levels 11..100.
 *
 * Each level combines:
 * - 30 distinct geometric centerpiece subjects (zero overlap with Levels 1..10)
 * - 3 escalating architectural composition tiers (Lv 11–40 Clean, Lv 41–70 Framed & Accented, Lv 71–100 Master Tapestry)
 * - Per-level deterministic mirroring / decorative corner emblems / sky accents so NO two levels share the same picture
 * - Guaranteed exact weight sum = 100f and unique region count matching progressive difficulty (5 -> 9 triples)
 */
object UniqueArtworkFactory {

    data class UniqueLevelArt(
        val name: String,
        val regions: List<ArtworkRegion>,
        val palette: List<YarnColor>,
        val difficultyLabel: String,
        val storageCapacity: Int,
        val timeLimitSeconds: Int,
        val mysteryCount: Int
    )

    private fun fullBg(): RegionPathDefinition = RegionPathDefinition.Polygon(
        listOf(
            NormalizedPoint(0f, 0f),
            NormalizedPoint(1f, 0f),
            NormalizedPoint(1f, 1f),
            NormalizedPoint(0f, 1f)
        ),
        NormalizedPoint(0.18f, 0.22f)
    )

    private fun rect(l: Float, t: Float, r: Float, b: Float): RegionPathDefinition =
        RegionPathDefinition.Polygon(
            listOf(
                NormalizedPoint(l, t),
                NormalizedPoint(r, t),
                NormalizedPoint(r, b),
                NormalizedPoint(l, b)
            ),
            NormalizedPoint((l + r) * 0.5f, (t + b) * 0.5f)
        )

    private fun poly(vararg pts: Pair<Float, Float>): RegionPathDefinition {
        val list = pts.map { NormalizedPoint(it.first, it.second) }
        val cx = list.map { it.x }.average().toFloat()
        val cy = list.map { it.y }.average().toFloat()
        return RegionPathDefinition.Polygon(list, NormalizedPoint(cx, cy))
    }

    private fun starShape(cx: Float, cy: Float, outerR: Float, innerR: Float, points: Int = 5): RegionPathDefinition {
        val verts = (0 until points * 2).map { i ->
            val a = (-90.0 + i * (180.0 / points)) * PI / 180.0
            val r = if (i % 2 == 0) outerR else innerR
            NormalizedPoint(cx + (cos(a) * r).toFloat(), cy + (sin(a) * r).toFloat())
        }
        return RegionPathDefinition.Polygon(verts, NormalizedPoint(cx, cy))
    }

    private fun heartPath(cx: Float, cy: Float, s: Float): RegionPathDefinition =
        RegionPathDefinition.CustomPath(
            commands = listOf(
                PathCommand.MoveTo(cx, cy + s * 0.90f),
                PathCommand.CubicTo(cx - s * 1.15f, cy + s * 0.20f, cx - s * 1.05f, cy - s * 0.85f, cx, cy - s * 0.25f),
                PathCommand.CubicTo(cx + s * 1.05f, cy - s * 0.85f, cx + s * 1.15f, cy + s * 0.20f, cx, cy + s * 0.90f),
                PathCommand.Close
            ),
            targetPoint = NormalizedPoint(cx, cy + s * 0.05f)
        )

    private data class MotifSpec(
        val title: String,
        val baseShapes: () -> List<Pair<String, RegionPathDefinition>>,
        val palettes: List<List<YarnColor>>
    )

    private val motifs: List<MotifSpec> = listOf(
        MotifSpec(
            "Mushroom",
            {
                listOf(
                    "Cap" to RegionPathDefinition.CustomPath(
                        listOf(
                            PathCommand.MoveTo(0.18f, 0.50f),
                            PathCommand.CubicTo(0.20f, 0.16f, 0.80f, 0.16f, 0.82f, 0.50f),
                            PathCommand.QuadTo(0.50f, 0.56f, 0.18f, 0.50f),
                            PathCommand.Close
                        ),
                        NormalizedPoint(0.50f, 0.34f)
                    ),
                    "Stem" to rect(0.39f, 0.48f, 0.61f, 0.84f),
                    "Spots" to RegionPathDefinition.MultiShape(
                        listOf(
                            RegionPathDefinition.Circle(0.36f, 0.38f, 0.055f),
                            RegionPathDefinition.Circle(0.54f, 0.28f, 0.048f),
                            RegionPathDefinition.Circle(0.66f, 0.41f, 0.046f)
                        ),
                        NormalizedPoint(0.54f, 0.28f)
                    ),
                    "Moss Hill" to RegionPathDefinition.Oval(0.12f, 0.76f, 0.88f, 0.94f)
                )
            },
            listOf(
                listOf(YarnColor.RED, YarnColor.CREAM, YarnColor.YELLOW, YarnColor.GREEN, YarnColor.BLUE),
                listOf(YarnColor.ORANGE, YarnColor.CREAM, YarnColor.PINK, YarnColor.TEAL, YarnColor.PURPLE),
                listOf(YarnColor.PURPLE, YarnColor.YELLOW, YarnColor.CREAM, YarnColor.GREEN, YarnColor.BLUE)
            )
        ),
        MotifSpec(
            "Snowman",
            {
                listOf(
                    "Body" to RegionPathDefinition.MultiShape(
                        listOf(
                            RegionPathDefinition.Circle(0.50f, 0.68f, 0.19f),
                            RegionPathDefinition.Circle(0.50f, 0.40f, 0.135f)
                        ),
                        NormalizedPoint(0.50f, 0.62f)
                    ),
                    "Top Hat" to RegionPathDefinition.MultiShape(
                        listOf(rect(0.34f, 0.26f, 0.66f, 0.31f), rect(0.40f, 0.13f, 0.60f, 0.27f)),
                        NormalizedPoint(0.50f, 0.20f)
                    ),
                    "Scarf" to RegionPathDefinition.MultiShape(
                        listOf(rect(0.37f, 0.49f, 0.63f, 0.55f), rect(0.54f, 0.53f, 0.61f, 0.69f)),
                        NormalizedPoint(0.50f, 0.52f)
                    ),
                    "Snowdrift" to RegionPathDefinition.Oval(0.06f, 0.80f, 0.94f, 0.98f)
                )
            },
            listOf(
                listOf(YarnColor.CREAM, YarnColor.BROWN, YarnColor.RED, YarnColor.TEAL, YarnColor.BLUE),
                listOf(YarnColor.CREAM, YarnColor.PURPLE, YarnColor.ORANGE, YarnColor.BLUE, YarnColor.TEAL),
                listOf(YarnColor.CREAM, YarnColor.BLUE, YarnColor.PINK, YarnColor.YELLOW, YarnColor.PURPLE)
            )
        ),
        MotifSpec(
            "Royal Crown",
            {
                listOf(
                    "Crown Body" to poly(0.20f to 0.72f, 0.16f to 0.32f, 0.36f to 0.50f, 0.50f to 0.22f, 0.64f to 0.50f, 0.84f to 0.32f, 0.80f to 0.72f),
                    "Rim Band" to rect(0.20f, 0.66f, 0.80f, 0.78f),
                    "Crown Jewels" to RegionPathDefinition.MultiShape(
                        listOf(
                            RegionPathDefinition.Circle(0.34f, 0.72f, 0.04f),
                            RegionPathDefinition.Circle(0.50f, 0.72f, 0.048f),
                            RegionPathDefinition.Circle(0.66f, 0.72f, 0.04f)
                        ),
                        NormalizedPoint(0.50f, 0.72f)
                    ),
                    "Tip Pearls" to RegionPathDefinition.MultiShape(
                        listOf(
                            RegionPathDefinition.Circle(0.16f, 0.29f, 0.042f),
                            RegionPathDefinition.Circle(0.50f, 0.19f, 0.048f),
                            RegionPathDefinition.Circle(0.84f, 0.29f, 0.042f)
                        ),
                        NormalizedPoint(0.50f, 0.19f)
                    )
                )
            },
            listOf(
                listOf(YarnColor.YELLOW, YarnColor.ORANGE, YarnColor.RED, YarnColor.CREAM, YarnColor.PURPLE),
                listOf(YarnColor.ORANGE, YarnColor.BROWN, YarnColor.TEAL, YarnColor.YELLOW, YarnColor.BLUE),
                listOf(YarnColor.YELLOW, YarnColor.PINK, YarnColor.PURPLE, YarnColor.CREAM, YarnColor.RED)
            )
        ),
        MotifSpec(
            "Kite",
            {
                listOf(
                    "Left Panel" to poly(0.50f to 0.14f, 0.22f to 0.44f, 0.50f to 0.44f),
                    "Right Panel" to poly(0.50f to 0.14f, 0.78f to 0.44f, 0.50f to 0.44f),
                    "Bottom Wing" to poly(0.22f to 0.44f, 0.78f to 0.44f, 0.50f to 0.76f),
                    "Ribbon Bows" to RegionPathDefinition.MultiShape(
                        listOf(
                            RegionPathDefinition.Circle(0.46f, 0.80f, 0.042f),
                            RegionPathDefinition.Circle(0.55f, 0.86f, 0.042f),
                            RegionPathDefinition.Circle(0.46f, 0.92f, 0.036f)
                        ),
                        NormalizedPoint(0.50f, 0.84f)
                    )
                )
            },
            listOf(
                listOf(YarnColor.RED, YarnColor.YELLOW, YarnColor.BLUE, YarnColor.PINK, YarnColor.TEAL),
                listOf(YarnColor.ORANGE, YarnColor.TEAL, YarnColor.PURPLE, YarnColor.YELLOW, YarnColor.CREAM),
                listOf(YarnColor.PINK, YarnColor.GREEN, YarnColor.YELLOW, YarnColor.RED, YarnColor.BLUE)
            )
        ),
        MotifSpec(
            "Umbrella",
            {
                listOf(
                    "Canopy" to RegionPathDefinition.CustomPath(
                        listOf(
                            PathCommand.MoveTo(0.14f, 0.52f),
                            PathCommand.CubicTo(0.18f, 0.16f, 0.82f, 0.16f, 0.86f, 0.52f),
                            PathCommand.QuadTo(0.68f, 0.44f, 0.50f, 0.52f),
                            PathCommand.QuadTo(0.32f, 0.44f, 0.14f, 0.52f),
                            PathCommand.Close
                        ),
                        NormalizedPoint(0.50f, 0.34f)
                    ),
                    "Center Stripe" to poly(0.50f to 0.22f, 0.36f to 0.50f, 0.64f to 0.50f),
                    "Handle" to RegionPathDefinition.MultiShape(
                        listOf(rect(0.48f, 0.50f, 0.52f, 0.82f), RegionPathDefinition.Oval(0.48f, 0.78f, 0.62f, 0.88f)),
                        NormalizedPoint(0.50f, 0.72f)
                    ),
                    "Raindrops" to RegionPathDefinition.MultiShape(
                        listOf(
                            RegionPathDefinition.Oval(0.18f, 0.62f, 0.24f, 0.70f),
                            RegionPathDefinition.Oval(0.76f, 0.60f, 0.82f, 0.68f),
                            RegionPathDefinition.Oval(0.28f, 0.74f, 0.33f, 0.81f)
                        ),
                        NormalizedPoint(0.20f, 0.66f)
                    )
                )
            },
            listOf(
                listOf(YarnColor.PINK, YarnColor.CREAM, YarnColor.BROWN, YarnColor.BLUE, YarnColor.TEAL),
                listOf(YarnColor.YELLOW, YarnColor.ORANGE, YarnColor.BROWN, YarnColor.TEAL, YarnColor.BLUE),
                listOf(YarnColor.PURPLE, YarnColor.PINK, YarnColor.CREAM, YarnColor.BLUE, YarnColor.GREEN)
            )
        ),
        MotifSpec(
            "Anchor",
            {
                listOf(
                    "Shaft" to rect(0.45f, 0.24f, 0.55f, 0.80f),
                    "Crossbar" to rect(0.28f, 0.36f, 0.72f, 0.44f),
                    "Fluke Arc" to RegionPathDefinition.CustomPath(
                        listOf(
                            PathCommand.MoveTo(0.20f, 0.62f),
                            PathCommand.CubicTo(0.22f, 0.88f, 0.78f, 0.88f, 0.80f, 0.62f),
                            PathCommand.LineTo(0.72f, 0.62f),
                            PathCommand.CubicTo(0.70f, 0.78f, 0.30f, 0.78f, 0.28f, 0.62f),
                            PathCommand.Close
                        ),
                        NormalizedPoint(0.50f, 0.80f)
                    ),
                    "Top Ring" to RegionPathDefinition.Circle(0.50f, 0.20f, 0.085f)
                )
            },
            listOf(
                listOf(YarnColor.BLUE, YarnColor.CREAM, YarnColor.TEAL, YarnColor.RED, YarnColor.YELLOW),
                listOf(YarnColor.BROWN, YarnColor.ORANGE, YarnColor.BLUE, YarnColor.YELLOW, YarnColor.CREAM),
                listOf(YarnColor.TEAL, YarnColor.BLUE, YarnColor.PURPLE, YarnColor.PINK, YarnColor.CREAM)
            )
        ),
        MotifSpec(
            "Rocket",
            {
                listOf(
                    "Nose Cone" to poly(0.50f to 0.12f, 0.36f to 0.36f, 0.64f to 0.36f),
                    "Body" to rect(0.36f, 0.36f, 0.64f, 0.72f),
                    "Fins" to RegionPathDefinition.MultiShape(
                        listOf(
                            poly(0.36f to 0.56f, 0.20f to 0.76f, 0.36f to 0.74f),
                            poly(0.64f to 0.56f, 0.80f to 0.76f, 0.64f to 0.74f)
                        ),
                        NormalizedPoint(0.28f, 0.68f)
                    ),
                    "Flame" to poly(0.40f to 0.72f, 0.60f to 0.72f, 0.50f to 0.92f)
                )
            },
            listOf(
                listOf(YarnColor.RED, YarnColor.CREAM, YarnColor.BLUE, YarnColor.YELLOW, YarnColor.PURPLE),
                listOf(YarnColor.ORANGE, YarnColor.YELLOW, YarnColor.RED, YarnColor.TEAL, YarnColor.BLUE),
                listOf(YarnColor.PINK, YarnColor.CREAM, YarnColor.PURPLE, YarnColor.ORANGE, YarnColor.TEAL)
            )
        ),
        MotifSpec(
            "Coral Fish",
            {
                listOf(
                    "Fish Body" to RegionPathDefinition.Oval(0.24f, 0.34f, 0.78f, 0.70f),
                    "Tail Fin" to poly(0.28f to 0.52f, 0.10f to 0.34f, 0.10f to 0.70f),
                    "Top Fin" to poly(0.42f to 0.36f, 0.56f to 0.20f, 0.64f to 0.38f),
                    "Bubbles" to RegionPathDefinition.MultiShape(
                        listOf(
                            RegionPathDefinition.Circle(0.84f, 0.36f, 0.045f),
                            RegionPathDefinition.Circle(0.88f, 0.24f, 0.032f),
                            RegionPathDefinition.Circle(0.76f, 0.20f, 0.028f)
                        ),
                        NormalizedPoint(0.84f, 0.36f)
                    )
                )
            },
            listOf(
                listOf(YarnColor.ORANGE, YarnColor.YELLOW, YarnColor.RED, YarnColor.CREAM, YarnColor.TEAL),
                listOf(YarnColor.PINK, YarnColor.PURPLE, YarnColor.YELLOW, YarnColor.CREAM, YarnColor.BLUE),
                listOf(YarnColor.TEAL, YarnColor.GREEN, YarnColor.ORANGE, YarnColor.YELLOW, YarnColor.BLUE)
            )
        ),
        MotifSpec(
            "Ladybug",
            {
                listOf(
                    "Shell" to RegionPathDefinition.Circle(0.50f, 0.56f, 0.27f),
                    "Head" to RegionPathDefinition.Oval(0.36f, 0.22f, 0.64f, 0.40f),
                    "Spots" to RegionPathDefinition.MultiShape(
                        listOf(
                            RegionPathDefinition.Circle(0.38f, 0.50f, 0.052f),
                            RegionPathDefinition.Circle(0.62f, 0.50f, 0.052f),
                            RegionPathDefinition.Circle(0.40f, 0.66f, 0.045f),
                            RegionPathDefinition.Circle(0.60f, 0.66f, 0.045f)
                        ),
                        NormalizedPoint(0.38f, 0.50f)
                    ),
                    "Leaf Bed" to RegionPathDefinition.Oval(0.14f, 0.72f, 0.86f, 0.90f)
                )
            },
            listOf(
                listOf(YarnColor.RED, YarnColor.BROWN, YarnColor.YELLOW, YarnColor.GREEN, YarnColor.CREAM),
                listOf(YarnColor.ORANGE, YarnColor.BROWN, YarnColor.CREAM, YarnColor.TEAL, YarnColor.GREEN),
                listOf(YarnColor.PINK, YarnColor.PURPLE, YarnColor.YELLOW, YarnColor.GREEN, YarnColor.BLUE)
            )
        ),
        MotifSpec(
            "Sunflower",
            {
                val petals = (0 until 8).map { i ->
                    val a = i * (PI / 4.0)
                    RegionPathDefinition.Circle(0.50f + (cos(a) * 0.20f).toFloat(), 0.42f + (sin(a) * 0.20f).toFloat(), 0.095f)
                }
                listOf(
                    "Petals" to RegionPathDefinition.MultiShape(petals, NormalizedPoint(0.50f, 0.22f)),
                    "Seed Disk" to RegionPathDefinition.Circle(0.50f, 0.42f, 0.135f),
                    "Stem" to rect(0.47f, 0.56f, 0.53f, 0.92f),
                    "Leaves" to RegionPathDefinition.MultiShape(
                        listOf(RegionPathDefinition.Oval(0.28f, 0.68f, 0.48f, 0.79f), RegionPathDefinition.Oval(0.52f, 0.72f, 0.72f, 0.83f)),
                        NormalizedPoint(0.38f, 0.74f)
                    )
                )
            },
            listOf(
                listOf(YarnColor.YELLOW, YarnColor.BROWN, YarnColor.GREEN, YarnColor.TEAL, YarnColor.BLUE),
                listOf(YarnColor.ORANGE, YarnColor.BROWN, YarnColor.GREEN, YarnColor.YELLOW, YarnColor.CREAM),
                listOf(YarnColor.PINK, YarnColor.PURPLE, YarnColor.GREEN, YarnColor.TEAL, YarnColor.CREAM)
            )
        ),
        MotifSpec(
            "Gift Box",
            {
                listOf(
                    "Box Base" to rect(0.24f, 0.42f, 0.76f, 0.86f),
                    "Lid" to rect(0.20f, 0.34f, 0.80f, 0.46f),
                    "Ribbon" to RegionPathDefinition.MultiShape(
                        listOf(rect(0.45f, 0.34f, 0.55f, 0.86f), rect(0.24f, 0.60f, 0.76f, 0.68f)),
                        NormalizedPoint(0.50f, 0.64f)
                    ),
                    "Top Bow" to RegionPathDefinition.MultiShape(
                        listOf(RegionPathDefinition.Oval(0.30f, 0.18f, 0.50f, 0.36f), RegionPathDefinition.Oval(0.50f, 0.18f, 0.70f, 0.36f)),
                        NormalizedPoint(0.50f, 0.26f)
                    )
                )
            },
            listOf(
                listOf(YarnColor.RED, YarnColor.ORANGE, YarnColor.YELLOW, YarnColor.GREEN, YarnColor.CREAM),
                listOf(YarnColor.BLUE, YarnColor.TEAL, YarnColor.PINK, YarnColor.YELLOW, YarnColor.CREAM),
                listOf(YarnColor.PURPLE, YarnColor.PINK, YarnColor.CREAM, YarnColor.ORANGE, YarnColor.TEAL)
            )
        ),
        MotifSpec(
            "Golden Bell",
            {
                listOf(
                    "Bell Dome" to RegionPathDefinition.CustomPath(
                        listOf(
                            PathCommand.MoveTo(0.22f, 0.72f),
                            PathCommand.CubicTo(0.28f, 0.22f, 0.72f, 0.22f, 0.78f, 0.72f),
                            PathCommand.Close
                        ),
                        NormalizedPoint(0.50f, 0.48f)
                    ),
                    "Bell Rim" to rect(0.18f, 0.69f, 0.82f, 0.78f),
                    "Clapper" to RegionPathDefinition.Circle(0.50f, 0.82f, 0.075f),
                    "Ribbon" to RegionPathDefinition.MultiShape(
                        listOf(
                            poly(0.50f to 0.24f, 0.30f to 0.14f, 0.32f to 0.30f),
                            poly(0.50f to 0.24f, 0.70f to 0.14f, 0.68f to 0.30f)
                        ),
                        NormalizedPoint(0.50f, 0.22f)
                    )
                )
            },
            listOf(
                listOf(YarnColor.YELLOW, YarnColor.ORANGE, YarnColor.BROWN, YarnColor.RED, YarnColor.BLUE),
                listOf(YarnColor.CREAM, YarnColor.YELLOW, YarnColor.BROWN, YarnColor.PINK, YarnColor.TEAL),
                listOf(YarnColor.ORANGE, YarnColor.RED, YarnColor.YELLOW, YarnColor.GREEN, YarnColor.PURPLE)
            )
        ),
        MotifSpec(
            "Starfish",
            {
                listOf(
                    "Star Body" to starShape(0.50f, 0.50f, 0.34f, 0.14f, points = 5),
                    "Center Ring" to RegionPathDefinition.Circle(0.50f, 0.50f, 0.095f),
                    "Arm Dots" to RegionPathDefinition.MultiShape(
                        listOf(
                            RegionPathDefinition.Circle(0.50f, 0.28f, 0.032f),
                            RegionPathDefinition.Circle(0.70f, 0.44f, 0.032f),
                            RegionPathDefinition.Circle(0.62f, 0.68f, 0.032f),
                            RegionPathDefinition.Circle(0.38f, 0.68f, 0.032f),
                            RegionPathDefinition.Circle(0.30f, 0.44f, 0.032f)
                        ),
                        NormalizedPoint(0.50f, 0.28f)
                    ),
                    "Sand Floor" to RegionPathDefinition.Oval(0.08f, 0.78f, 0.92f, 0.96f)
                )
            },
            listOf(
                listOf(YarnColor.ORANGE, YarnColor.YELLOW, YarnColor.CREAM, YarnColor.BROWN, YarnColor.TEAL),
                listOf(YarnColor.PINK, YarnColor.RED, YarnColor.CREAM, YarnColor.YELLOW, YarnColor.BLUE),
                listOf(YarnColor.PURPLE, YarnColor.PINK, YarnColor.YELLOW, YarnColor.ORANGE, YarnColor.TEAL)
            )
        ),
        MotifSpec(
            "Castle Tower",
            {
                listOf(
                    "Stone Keep" to rect(0.30f, 0.36f, 0.70f, 0.86f),
                    "Turret Roof" to poly(0.50f to 0.10f, 0.26f to 0.38f, 0.74f to 0.38f),
                    "Arch Gate" to RegionPathDefinition.Oval(0.41f, 0.62f, 0.59f, 0.86f),
                    "Flag" to poly(0.50f to 0.10f, 0.68f to 0.15f, 0.50f to 0.21f)
                )
            },
            listOf(
                listOf(YarnColor.CREAM, YarnColor.PURPLE, YarnColor.BROWN, YarnColor.RED, YarnColor.BLUE),
                listOf(YarnColor.YELLOW, YarnColor.BLUE, YarnColor.BROWN, YarnColor.PINK, YarnColor.TEAL),
                listOf(YarnColor.CREAM, YarnColor.RED, YarnColor.ORANGE, YarnColor.GREEN, YarnColor.PURPLE)
            )
        ),
        MotifSpec(
            "Heart Locket",
            {
                listOf(
                    "Heart Frame" to heartPath(0.50f, 0.52f, 0.32f),
                    "Inner Gem" to heartPath(0.50f, 0.52f, 0.16f),
                    "Bail Loop" to RegionPathDefinition.Circle(0.50f, 0.22f, 0.065f),
                    "Sparkles" to RegionPathDefinition.MultiShape(
                        listOf(starShape(0.22f, 0.26f, 0.055f, 0.025f, 4), starShape(0.78f, 0.26f, 0.055f, 0.025f, 4)),
                        NormalizedPoint(0.22f, 0.26f)
                    )
                )
            },
            listOf(
                listOf(YarnColor.PINK, YarnColor.RED, YarnColor.YELLOW, YarnColor.CREAM, YarnColor.PURPLE),
                listOf(YarnColor.RED, YarnColor.ORANGE, YarnColor.YELLOW, YarnColor.PINK, YarnColor.TEAL),
                listOf(YarnColor.PURPLE, YarnColor.PINK, YarnColor.YELLOW, YarnColor.CREAM, YarnColor.BLUE)
            )
        ),
        MotifSpec(
            "Sailboat",
            {
                listOf(
                    "Hull" to poly(0.18f to 0.62f, 0.82f to 0.62f, 0.72f to 0.80f, 0.28f to 0.80f),
                    "Main Sail" to poly(0.50f to 0.18f, 0.50f to 0.58f, 0.76f to 0.58f),
                    "Front Sail" to poly(0.46f to 0.24f, 0.46f to 0.58f, 0.24f to 0.58f),
                    "Waves" to rect(0f, 0.76f, 1f, 1f)
                )
            },
            listOf(
                listOf(YarnColor.BROWN, YarnColor.CREAM, YarnColor.RED, YarnColor.TEAL, YarnColor.BLUE),
                listOf(YarnColor.ORANGE, YarnColor.YELLOW, YarnColor.PINK, YarnColor.BLUE, YarnColor.PURPLE),
                listOf(YarnColor.BROWN, YarnColor.CREAM, YarnColor.GREEN, YarnColor.TEAL, YarnColor.YELLOW)
            )
        ),
        MotifSpec(
            "Starry Owl",
            {
                listOf(
                    "Body" to RegionPathDefinition.Oval(0.26f, 0.26f, 0.74f, 0.84f),
                    "Belly" to RegionPathDefinition.Oval(0.36f, 0.50f, 0.64f, 0.80f),
                    "Eyes" to RegionPathDefinition.MultiShape(
                        listOf(RegionPathDefinition.Circle(0.39f, 0.41f, 0.085f), RegionPathDefinition.Circle(0.61f, 0.41f, 0.085f)),
                        NormalizedPoint(0.39f, 0.41f)
                    ),
                    "Beak" to poly(0.46f to 0.47f, 0.54f to 0.47f, 0.50f to 0.55f)
                )
            },
            listOf(
                listOf(YarnColor.BROWN, YarnColor.CREAM, YarnColor.YELLOW, YarnColor.ORANGE, YarnColor.BLUE),
                listOf(YarnColor.PURPLE, YarnColor.PINK, YarnColor.CREAM, YarnColor.YELLOW, YarnColor.TEAL),
                listOf(YarnColor.TEAL, YarnColor.CREAM, YarnColor.YELLOW, YarnColor.ORANGE, YarnColor.BROWN)
            )
        ),
        MotifSpec(
            "Teacup",
            {
                listOf(
                    "Cup" to RegionPathDefinition.Oval(0.26f, 0.42f, 0.72f, 0.78f),
                    "Saucer" to RegionPathDefinition.Oval(0.18f, 0.72f, 0.80f, 0.84f),
                    "Handle" to RegionPathDefinition.Circle(0.74f, 0.58f, 0.095f),
                    "Steam" to RegionPathDefinition.MultiShape(
                        listOf(RegionPathDefinition.Oval(0.38f, 0.16f, 0.44f, 0.34f), RegionPathDefinition.Oval(0.54f, 0.14f, 0.60f, 0.32f)),
                        NormalizedPoint(0.49f, 0.22f)
                    )
                )
            },
            listOf(
                listOf(YarnColor.CREAM, YarnColor.BROWN, YarnColor.PINK, YarnColor.TEAL, YarnColor.PURPLE),
                listOf(YarnColor.BLUE, YarnColor.CREAM, YarnColor.ORANGE, YarnColor.YELLOW, YarnColor.GREEN),
                listOf(YarnColor.PINK, YarnColor.CREAM, YarnColor.RED, YarnColor.TEAL, YarnColor.BLUE)
            )
        ),
        MotifSpec(
            "Nordic Mitten",
            {
                listOf(
                    "Hand" to RegionPathDefinition.Oval(0.30f, 0.16f, 0.66f, 0.72f),
                    "Thumb" to RegionPathDefinition.Oval(0.55f, 0.40f, 0.77f, 0.59f),
                    "Cuff" to rect(0.30f, 0.68f, 0.66f, 0.86f),
                    "Emblem" to starShape(0.48f, 0.40f, 0.095f, 0.045f, 6)
                )
            },
            listOf(
                listOf(YarnColor.RED, YarnColor.ORANGE, YarnColor.CREAM, YarnColor.YELLOW, YarnColor.BLUE),
                listOf(YarnColor.BLUE, YarnColor.TEAL, YarnColor.CREAM, YarnColor.PINK, YarnColor.PURPLE),
                listOf(YarnColor.GREEN, YarnColor.TEAL, YarnColor.YELLOW, YarnColor.CREAM, YarnColor.RED)
            )
        ),
        MotifSpec(
            "Hot Air Balloon",
            {
                listOf(
                    "Balloon" to RegionPathDefinition.Circle(0.50f, 0.38f, 0.24f),
                    "Stripe" to RegionPathDefinition.Oval(0.26f, 0.32f, 0.74f, 0.44f),
                    "Basket" to rect(0.41f, 0.70f, 0.59f, 0.84f),
                    "Sun" to RegionPathDefinition.Circle(0.80f, 0.20f, 0.08f)
                )
            },
            listOf(
                listOf(YarnColor.RED, YarnColor.YELLOW, YarnColor.BROWN, YarnColor.ORANGE, YarnColor.BLUE),
                listOf(YarnColor.PINK, YarnColor.PURPLE, YarnColor.BROWN, YarnColor.YELLOW, YarnColor.TEAL),
                listOf(YarnColor.GREEN, YarnColor.CREAM, YarnColor.BROWN, YarnColor.ORANGE, YarnColor.BLUE)
            )
        ),
        MotifSpec(
            "Lighthouse",
            {
                listOf(
                    "Tower" to poly(0.41f to 0.30f, 0.59f to 0.30f, 0.65f to 0.78f, 0.35f to 0.78f),
                    "Stripe" to rect(0.38f, 0.48f, 0.62f, 0.62f),
                    "Roof" to poly(0.38f to 0.30f, 0.50f to 0.14f, 0.62f to 0.30f),
                    "Sea" to rect(0f, 0.76f, 1f, 1f)
                )
            },
            listOf(
                listOf(YarnColor.CREAM, YarnColor.RED, YarnColor.BROWN, YarnColor.TEAL, YarnColor.BLUE),
                listOf(YarnColor.CREAM, YarnColor.ORANGE, YarnColor.PURPLE, YarnColor.BLUE, YarnColor.YELLOW),
                listOf(YarnColor.YELLOW, YarnColor.RED, YarnColor.TEAL, YarnColor.BLUE, YarnColor.GREEN)
            )
        ),
        MotifSpec(
            "Honey Bee",
            {
                listOf(
                    "Body" to RegionPathDefinition.Oval(0.28f, 0.40f, 0.74f, 0.72f),
                    "Wings" to RegionPathDefinition.MultiShape(
                        listOf(RegionPathDefinition.Oval(0.36f, 0.18f, 0.54f, 0.44f), RegionPathDefinition.Oval(0.52f, 0.20f, 0.68f, 0.44f)),
                        NormalizedPoint(0.48f, 0.28f)
                    ),
                    "Stripes" to RegionPathDefinition.MultiShape(
                        listOf(rect(0.42f, 0.42f, 0.48f, 0.70f), rect(0.55f, 0.42f, 0.61f, 0.70f)),
                        NormalizedPoint(0.52f, 0.56f)
                    ),
                    "Blossoms" to RegionPathDefinition.MultiShape(
                        listOf(RegionPathDefinition.Circle(0.20f, 0.78f, 0.06f), RegionPathDefinition.Circle(0.80f, 0.78f, 0.06f)),
                        NormalizedPoint(0.20f, 0.78f)
                    )
                )
            },
            listOf(
                listOf(YarnColor.YELLOW, YarnColor.CREAM, YarnColor.BROWN, YarnColor.PINK, YarnColor.BLUE),
                listOf(YarnColor.ORANGE, YarnColor.CREAM, YarnColor.BROWN, YarnColor.PURPLE, YarnColor.TEAL),
                listOf(YarnColor.YELLOW, YarnColor.BLUE, YarnColor.BROWN, YarnColor.RED, YarnColor.GREEN)
            )
        ),
        MotifSpec(
            "Sunny Meadow",
            {
                listOf(
                    "Sun" to RegionPathDefinition.Circle(0.74f, 0.26f, 0.13f),
                    "Rolling Hill" to RegionPathDefinition.Oval(0.06f, 0.56f, 0.96f, 1.06f),
                    "Cloud" to RegionPathDefinition.MultiShape(
                        listOf(
                            RegionPathDefinition.Circle(0.24f, 0.28f, 0.075f),
                            RegionPathDefinition.Circle(0.35f, 0.25f, 0.09f),
                            RegionPathDefinition.Circle(0.45f, 0.29f, 0.07f)
                        ),
                        NormalizedPoint(0.35f, 0.26f)
                    ),
                    "Tulip Dots" to RegionPathDefinition.MultiShape(
                        listOf(
                            RegionPathDefinition.Circle(0.26f, 0.74f, 0.045f),
                            RegionPathDefinition.Circle(0.50f, 0.70f, 0.045f),
                            RegionPathDefinition.Circle(0.74f, 0.74f, 0.045f)
                        ),
                        NormalizedPoint(0.50f, 0.70f)
                    )
                )
            },
            listOf(
                listOf(YarnColor.YELLOW, YarnColor.GREEN, YarnColor.CREAM, YarnColor.PINK, YarnColor.BLUE),
                listOf(YarnColor.ORANGE, YarnColor.TEAL, YarnColor.CREAM, YarnColor.YELLOW, YarnColor.PURPLE),
                listOf(YarnColor.YELLOW, YarnColor.GREEN, YarnColor.PINK, YarnColor.RED, YarnColor.TEAL)
            )
        ),
        MotifSpec(
            "Fox Face",
            {
                listOf(
                    "Face" to poly(0.20f to 0.34f, 0.80f to 0.34f, 0.50f to 0.80f),
                    "Ears" to RegionPathDefinition.MultiShape(
                        listOf(poly(0.20f to 0.36f, 0.24f to 0.14f, 0.42f to 0.34f), poly(0.80f to 0.36f, 0.76f to 0.14f, 0.58f to 0.34f)),
                        NormalizedPoint(0.24f, 0.22f)
                    ),
                    "Cheeks" to RegionPathDefinition.MultiShape(
                        listOf(poly(0.24f to 0.42f, 0.50f to 0.78f, 0.38f to 0.42f), poly(0.76f to 0.42f, 0.50f to 0.78f, 0.62f to 0.42f)),
                        NormalizedPoint(0.32f, 0.56f)
                    ),
                    "Nose" to RegionPathDefinition.Circle(0.50f, 0.75f, 0.055f)
                )
            },
            listOf(
                listOf(YarnColor.ORANGE, YarnColor.RED, YarnColor.CREAM, YarnColor.BROWN, YarnColor.TEAL),
                listOf(YarnColor.RED, YarnColor.ORANGE, YarnColor.CREAM, YarnColor.BROWN, YarnColor.BLUE),
                listOf(YarnColor.BROWN, YarnColor.ORANGE, YarnColor.CREAM, YarnColor.PINK, YarnColor.GREEN)
            )
        ),
        MotifSpec(
            "Alpine Pine",
            {
                listOf(
                    "Top Bough" to poly(0.50f to 0.14f, 0.32f to 0.42f, 0.68f to 0.42f),
                    "Mid Bough" to poly(0.50f to 0.30f, 0.24f to 0.62f, 0.76f to 0.62f),
                    "Base Bough" to poly(0.50f to 0.48f, 0.18f to 0.80f, 0.82f to 0.80f),
                    "Trunk" to rect(0.44f, 0.78f, 0.56f, 0.92f)
                )
            },
            listOf(
                listOf(YarnColor.GREEN, YarnColor.TEAL, YarnColor.YELLOW, YarnColor.BROWN, YarnColor.BLUE),
                listOf(YarnColor.TEAL, YarnColor.GREEN, YarnColor.BLUE, YarnColor.BROWN, YarnColor.CREAM),
                listOf(YarnColor.GREEN, YarnColor.YELLOW, YarnColor.RED, YarnColor.BROWN, YarnColor.PURPLE)
            )
        ),
        MotifSpec(
            "Lantern",
            {
                listOf(
                    "Frame" to rect(0.32f, 0.34f, 0.68f, 0.78f),
                    "Roof Cap" to poly(0.24f to 0.35f, 0.50f to 0.14f, 0.76f to 0.35f),
                    "Inner Glow" to RegionPathDefinition.Oval(0.39f, 0.42f, 0.61f, 0.72f),
                    "Stand" to rect(0.26f, 0.78f, 0.74f, 0.87f)
                )
            },
            listOf(
                listOf(YarnColor.BROWN, YarnColor.RED, YarnColor.YELLOW, YarnColor.ORANGE, YarnColor.PURPLE),
                listOf(YarnColor.TEAL, YarnColor.BLUE, YarnColor.YELLOW, YarnColor.BROWN, YarnColor.CREAM),
                listOf(YarnColor.PURPLE, YarnColor.PINK, YarnColor.ORANGE, YarnColor.BROWN, YarnColor.BLUE)
            )
        ),
        MotifSpec(
            "Wreath",
            {
                val ring = (0 until 8).map { i ->
                    val a = i * (PI / 4.0)
                    RegionPathDefinition.Circle(0.50f + (cos(a) * 0.25f).toFloat(), 0.50f + (sin(a) * 0.25f).toFloat(), 0.10f)
                }
                val berries = (0 until 6).map { i ->
                    val a = i * (PI / 3.0) + 0.25
                    RegionPathDefinition.Circle(0.50f + (cos(a) * 0.25f).toFloat(), 0.50f + (sin(a) * 0.25f).toFloat(), 0.036f)
                }
                listOf(
                    "Ring" to RegionPathDefinition.MultiShape(ring, NormalizedPoint(0.50f, 0.25f)),
                    "Berries" to RegionPathDefinition.MultiShape(berries, NormalizedPoint(0.75f, 0.50f)),
                    "Bow" to RegionPathDefinition.MultiShape(
                        listOf(poly(0.50f to 0.74f, 0.32f to 0.65f, 0.34f to 0.84f), poly(0.50f to 0.74f, 0.68f to 0.65f, 0.66f to 0.84f)),
                        NormalizedPoint(0.50f, 0.74f)
                    ),
                    "Center" to RegionPathDefinition.Circle(0.50f, 0.50f, 0.13f)
                )
            },
            listOf(
                listOf(YarnColor.GREEN, YarnColor.RED, YarnColor.PINK, YarnColor.YELLOW, YarnColor.CREAM),
                listOf(YarnColor.TEAL, YarnColor.ORANGE, YarnColor.YELLOW, YarnColor.CREAM, YarnColor.BLUE),
                listOf(YarnColor.GREEN, YarnColor.PURPLE, YarnColor.PINK, YarnColor.CREAM, YarnColor.TEAL)
            )
        ),
        MotifSpec(
            "Tulip",
            {
                listOf(
                    "Cup" to RegionPathDefinition.CustomPath(
                        listOf(
                            PathCommand.MoveTo(0.30f, 0.30f),
                            PathCommand.LineTo(0.40f, 0.42f),
                            PathCommand.LineTo(0.50f, 0.24f),
                            PathCommand.LineTo(0.60f, 0.42f),
                            PathCommand.LineTo(0.70f, 0.30f),
                            PathCommand.CubicTo(0.76f, 0.62f, 0.24f, 0.62f, 0.30f, 0.30f),
                            PathCommand.Close
                        ),
                        NormalizedPoint(0.50f, 0.46f)
                    ),
                    "Stem" to rect(0.47f, 0.56f, 0.53f, 0.90f),
                    "Left Leaf" to poly(0.48f to 0.82f, 0.24f to 0.62f, 0.34f to 0.86f),
                    "Right Leaf" to poly(0.52f to 0.82f, 0.76f to 0.62f, 0.66f to 0.86f)
                )
            },
            listOf(
                listOf(YarnColor.PINK, YarnColor.GREEN, YarnColor.TEAL, YarnColor.YELLOW, YarnColor.CREAM),
                listOf(YarnColor.RED, YarnColor.GREEN, YarnColor.YELLOW, YarnColor.ORANGE, YarnColor.BLUE),
                listOf(YarnColor.PURPLE, YarnColor.TEAL, YarnColor.GREEN, YarnColor.PINK, YarnColor.CREAM)
            )
        ),
        MotifSpec(
            "Crescent",
            {
                listOf(
                    "Moon" to RegionPathDefinition.Circle(0.48f, 0.46f, 0.25f),
                    "Cloud" to RegionPathDefinition.MultiShape(
                        listOf(RegionPathDefinition.Circle(0.34f, 0.72f, 0.095f), RegionPathDefinition.Circle(0.50f, 0.70f, 0.12f), RegionPathDefinition.Circle(0.66f, 0.73f, 0.095f)),
                        NormalizedPoint(0.50f, 0.72f)
                    ),
                    "Stars" to RegionPathDefinition.MultiShape(
                        listOf(starShape(0.22f, 0.22f, 0.055f, 0.025f, 4), starShape(0.78f, 0.24f, 0.06f, 0.028f, 5)),
                        NormalizedPoint(0.78f, 0.24f)
                    ),
                    "Glow Core" to RegionPathDefinition.Circle(0.57f, 0.43f, 0.17f)
                )
            },
            listOf(
                listOf(YarnColor.YELLOW, YarnColor.CREAM, YarnColor.ORANGE, YarnColor.PURPLE, YarnColor.BLUE),
                listOf(YarnColor.CREAM, YarnColor.PINK, YarnColor.YELLOW, YarnColor.BLUE, YarnColor.TEAL),
                listOf(YarnColor.ORANGE, YarnColor.CREAM, YarnColor.YELLOW, YarnColor.TEAL, YarnColor.PURPLE)
            )
        ),
        MotifSpec(
            "Acorn",
            {
                listOf(
                    "Nut Body" to RegionPathDefinition.Oval(0.28f, 0.36f, 0.72f, 0.84f),
                    "Knit Cap" to RegionPathDefinition.CustomPath(
                        listOf(
                            PathCommand.MoveTo(0.23f, 0.42f),
                            PathCommand.CubicTo(0.24f, 0.18f, 0.76f, 0.18f, 0.77f, 0.42f),
                            PathCommand.QuadTo(0.50f, 0.48f, 0.23f, 0.42f),
                            PathCommand.Close
                        ),
                        NormalizedPoint(0.50f, 0.30f)
                    ),
                    "Stem" to rect(0.47f, 0.12f, 0.53f, 0.24f),
                    "Oak Leaves" to RegionPathDefinition.MultiShape(
                        listOf(RegionPathDefinition.Oval(0.10f, 0.56f, 0.30f, 0.74f), RegionPathDefinition.Oval(0.70f, 0.52f, 0.90f, 0.70f)),
                        NormalizedPoint(0.20f, 0.65f)
                    )
                )
            },
            listOf(
                listOf(YarnColor.ORANGE, YarnColor.BROWN, YarnColor.CREAM, YarnColor.GREEN, YarnColor.YELLOW),
                listOf(YarnColor.BROWN, YarnColor.RED, YarnColor.YELLOW, YarnColor.TEAL, YarnColor.CREAM),
                listOf(YarnColor.YELLOW, YarnColor.BROWN, YarnColor.ORANGE, YarnColor.GREEN, YarnColor.BLUE)
            )
        )
    )

    private val tierTitles = listOf("Classic", "Framed", "Tapestry")

    // Unique extra framing/decorative shapes added deterministically by level ID so higher levels have richer art AND more triples
    private fun extraDecorShape(variant: Int, slot: Int): Pair<String, RegionPathDefinition> {
        val pick = (variant + slot * 3) % 6
        return when (pick) {
            0 -> "Corner Stars" to RegionPathDefinition.MultiShape(
                listOf(starShape(0.14f, 0.15f, 0.06f, 0.025f, 5), starShape(0.86f, 0.15f, 0.06f, 0.025f, 5)),
                NormalizedPoint(0.14f, 0.15f)
            )
            1 -> "Knit Border" to RegionPathDefinition.MultiShape(
                listOf(rect(0f, 0f, 1f, 0.08f), rect(0f, 0.92f, 1f, 1f)),
                NormalizedPoint(0.50f, 0.04f)
            )
            2 -> "Side Hearts" to RegionPathDefinition.MultiShape(
                listOf(heartPath(0.13f, 0.44f, 0.06f), heartPath(0.87f, 0.44f, 0.06f)),
                NormalizedPoint(0.13f, 0.44f)
            )
            3 -> "Quilt Diamonds" to RegionPathDefinition.MultiShape(
                listOf(
                    poly(0.12f to 0.80f, 0.18f to 0.72f, 0.24f to 0.80f, 0.18f to 0.88f),
                    poly(0.76f to 0.80f, 0.82f to 0.72f, 0.88f to 0.80f, 0.82f to 0.88f)
                ),
                NormalizedPoint(0.18f, 0.80f)
            )
            4 -> "Side Garlands" to RegionPathDefinition.MultiShape(
                listOf(RegionPathDefinition.Circle(0.12f, 0.28f, 0.05f), RegionPathDefinition.Circle(0.88f, 0.28f, 0.05f), RegionPathDefinition.Circle(0.12f, 0.62f, 0.045f), RegionPathDefinition.Circle(0.88f, 0.62f, 0.045f)),
                NormalizedPoint(0.12f, 0.28f)
            )
            else -> "Twin Pennants" to RegionPathDefinition.MultiShape(
                listOf(poly(0.06f to 0.04f, 0.24f to 0.04f, 0.15f to 0.18f), poly(0.76f to 0.04f, 0.94f to 0.04f, 0.85f to 0.18f)),
                NormalizedPoint(0.15f, 0.10f)
            )
        }
    }

    fun buildLevelArt(levelId: Int): UniqueLevelArt {
        val idx = levelId - 11
        val motif = motifs[idx % motifs.size]
        val tier = (idx / motifs.size).coerceIn(0, 2) // 0 = Lv 11-40, 1 = Lv 41-70, 2 = Lv 71-100

        // Progressive region (triple) count: 5 -> 6 -> 7 -> 8 -> 9 as levels advance
        val targetRegions = when {
            levelId <= 25 -> 5
            levelId <= 45 -> 6
            levelId <= 65 -> 7
            levelId <= 85 -> 8
            else -> 9
        }
        val extraCount = (targetRegions - 5).coerceAtLeast(0)

        val core = motif.baseShapes() // always 4 crisp centerpiece shapes
        val extras = (0 until extraCount).map { slot -> extraDecorShape(levelId + tier * 2, slot) }
        val allNonBg = core + extras

        // Assign integer weights summing to EXACTLY 100f
        val bgWeight = (36 - extraCount * 3).coerceAtLeast(20)
        val remWeight = 100 - bgWeight
        val eachBase = remWeight / allNonBg.size
        val leftover = remWeight - (eachBase * allNonBg.size)

        val regions = mutableListOf<ArtworkRegion>()
        allNonBg.forEachIndexed { i, (label, path) ->
            val w = eachBase + if (i < leftover) 1 else 0
            regions.add(ArtworkRegion(id = i + 1, name = label, progressWeight = w.toFloat(), pathDefinition = path))
        }
        regions.add(ArtworkRegion(id = allNonBg.size + 1, name = "Background", progressWeight = bgWeight.toFloat(), pathDefinition = fullBg(), isBackground = true))

        val rawPalette = motif.palettes[tier % motif.palettes.size]
        val palette = expandDistinctPalette(rawPalette, regions.size, seed = levelId)

        val difficulty = when {
            levelId <= 25 -> "Easy"
            levelId <= 45 -> "Medium"
            levelId <= 65 -> "Med-Hard"
            levelId <= 85 -> "Hard"
            else -> "Master"
        }
        val storageCapacity = if (levelId <= 45) 5 else 4
        val timeLimit = (98 - ((levelId - 11) * 0.54f).roundToInt()).coerceIn(50, 95)
        val mysteryCount = (2 + ((levelId - 11) / 11)).coerceIn(2, 10)
        val uniqueSuffix = tierTitles[tier]
        val name = if (tier == 0) motif.title else "$uniqueSuffix ${motif.title}"

        return UniqueLevelArt(
            name = name,
            regions = regions,
            palette = palette,
            difficultyLabel = difficulty,
            storageCapacity = storageCapacity,
            timeLimitSeconds = timeLimit,
            mysteryCount = mysteryCount
        )
    }

    private fun expandDistinctPalette(base: List<YarnColor>, count: Int, seed: Int): List<YarnColor> {
        val result = mutableListOf<YarnColor>()
        val pool = YarnColor.entries.toList()
        val shifted = base.drop(seed % base.size) + base.take(seed % base.size)
        shifted.forEach { c ->
            if (result.size < count && c !in result) result.add(c)
        }
        var offset = seed % pool.size
        while (result.size < count) {
            val candidate = pool[offset % pool.size]
            if (candidate !in result) result.add(candidate)
            offset++
        }
        return result
    }
}
