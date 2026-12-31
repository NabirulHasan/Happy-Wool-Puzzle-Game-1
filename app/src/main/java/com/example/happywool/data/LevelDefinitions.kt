package com.example.happywool.data

import com.example.happywool.model.ArtworkRegion
import com.example.happywool.model.LevelData
import com.example.happywool.model.NormalizedPoint
import com.example.happywool.model.PathCommand
import com.example.happywool.model.RegionPathDefinition
import com.example.happywool.model.YarnColor
import com.example.happywool.model.YarnItemData
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

object LevelDefinitions {

    private fun fullBackground(): RegionPathDefinition = RegionPathDefinition.Polygon(
        points = listOf(
            NormalizedPoint(0f, 0f),
            NormalizedPoint(1f, 0f),
            NormalizedPoint(1f, 1f),
            NormalizedPoint(0f, 1f)
        ),
        targetPoint = NormalizedPoint(0.18f, 0.22f)
    )

    private fun buildDeterministicYarnItems(
        levelId: Int,
        colors: List<YarnColor>,
        shuffle: Boolean,
        mysteryCount: Int = 0
    ): List<YarnItemData> {
        val pool = mutableListOf<YarnColor>()
        colors.forEach { color ->
            repeat(3) { pool.add(color) }
        }
        if (shuffle) {
            val rng = Random(levelId * 997 + 31)
            pool.shuffle(rng)
            // Anti-cluster pass: push identical colors apart so matches aren't adjacent
            for (i in 1 until pool.size) {
                if (pool[i] == pool[i - 1]) {
                    val swapIdx = ((i + 2) until pool.size).firstOrNull { pool[it] != pool[i - 1] }
                    if (swapIdx != null) {
                        val tmp = pool[i]
                        pool[i] = pool[swapIdx]
                        pool[swapIdx] = tmp
                    }
                }
            }
        }
        // Deterministically choose mystery linen-wrapped spools for added challenge
        val mysteryIndices = if (mysteryCount > 0) {
            val candidates = pool.indices.toMutableList()
            candidates.shuffle(Random(levelId * 419 + 17))
            candidates.take(mysteryCount.coerceAtMost(pool.size / 2)).toSet()
        } else {
            emptySet()
        }
        val result = mutableListOf<YarnItemData>()
        val perShelfCounts = IntArray(4)
        pool.forEachIndexed { idx, color ->
            val shelfIdx = if (pool.size <= 12) {
                idx % 4
            } else {
                when {
                    idx < 6 -> 0
                    else -> 1 + ((idx - 6) % 3)
                }
            }
            val slotIdx = perShelfCounts[shelfIdx]++
            result.add(
                YarnItemData(
                    id = levelId * 100 + idx + 1,
                    color = color,
                    shelfIndex = shelfIdx,
                    slotIndex = slotIdx,
                    isMystery = idx in mysteryIndices
                )
            )
        }
        return result
    }

    private fun level1YarnItems(): List<YarnItemData> = listOf(
        // Place 3 PINK spools in the front row across distinct columns (id % 6 = 0,1,2)
        // for an instant satisfying ear + flower match on the player's first triple.
        YarnItemData(102, YarnColor.PINK, shelfIndex = 0, slotIndex = 0),
        YarnItemData(103, YarnColor.PINK, shelfIndex = 0, slotIndex = 1),
        YarnItemData(104, YarnColor.PINK, shelfIndex = 0, slotIndex = 2),
        YarnItemData(105, YarnColor.ORANGE, shelfIndex = 1, slotIndex = 0),
        YarnItemData(106, YarnColor.ORANGE, shelfIndex = 1, slotIndex = 1),
        YarnItemData(107, YarnColor.ORANGE, shelfIndex = 1, slotIndex = 2),
        YarnItemData(108, YarnColor.GREEN, shelfIndex = 2, slotIndex = 0),
        YarnItemData(109, YarnColor.GREEN, shelfIndex = 2, slotIndex = 1),
        YarnItemData(110, YarnColor.GREEN, shelfIndex = 2, slotIndex = 2),
        YarnItemData(111, YarnColor.YELLOW, shelfIndex = 3, slotIndex = 0),
        YarnItemData(112, YarnColor.YELLOW, shelfIndex = 3, slotIndex = 1),
        YarnItemData(113, YarnColor.YELLOW, shelfIndex = 3, slotIndex = 2),
    )

    // --- Shared vector artwork builders (all normalized 0..1) ---

    private fun kittenAndFlowerRegions(): List<ArtworkRegion> {
        val flowerCx = 0.74f
        val flowerCy = 0.56f
        val petals = (0 until 6).map { i ->
            val a = i * (PI / 3.0) - (PI / 6.0)
            RegionPathDefinition.Circle(
                cx = flowerCx + (cos(a) * 0.115f).toFloat(),
                cy = flowerCy + (sin(a) * 0.135f).toFloat(),
                radius = 0.088f
            )
        }
        val leftEar = RegionPathDefinition.CustomPath(
            commands = listOf(
                PathCommand.MoveTo(0.24f, 0.37f),
                PathCommand.CubicTo(0.20f, 0.25f, 0.21f, 0.13f, 0.27f, 0.13f),
                PathCommand.CubicTo(0.32f, 0.13f, 0.39f, 0.22f, 0.42f, 0.27f),
                PathCommand.CubicTo(0.35f, 0.30f, 0.29f, 0.34f, 0.24f, 0.37f),
                PathCommand.Close
            ),
            targetPoint = NormalizedPoint(0.29f, 0.24f)
        )
        val earAndFlower = RegionPathDefinition.MultiShape(
            shapes = listOf(leftEar) + petals,
            targetPoint = NormalizedPoint(0.54f, 0.40f)
        )
        val fluffyCheek = RegionPathDefinition.CustomPath(
            commands = listOf(
                PathCommand.MoveTo(0.24f, 0.37f),
                PathCommand.CubicTo(0.20f, 0.41f, 0.14f, 0.43f, 0.16f, 0.48f),
                PathCommand.CubicTo(0.18f, 0.52f, 0.14f, 0.55f, 0.19f, 0.59f),
                PathCommand.CubicTo(0.25f, 0.64f, 0.36f, 0.66f, 0.43f, 0.63f),
                PathCommand.CubicTo(0.38f, 0.57f, 0.33f, 0.49f, 0.34f, 0.38f),
                PathCommand.CubicTo(0.30f, 0.36f, 0.27f, 0.36f, 0.24f, 0.37f),
                PathCommand.Close
            ),
            targetPoint = NormalizedPoint(0.26f, 0.50f)
        )
        val grassLeft = RegionPathDefinition.CustomPath(
            commands = listOf(
                PathCommand.MoveTo(0.08f, 0.96f),
                PathCommand.LineTo(0.08f, 0.80f),
                PathCommand.CubicTo(0.11f, 0.72f, 0.16f, 0.75f, 0.17f, 0.81f),
                PathCommand.CubicTo(0.13f, 0.70f, 0.12f, 0.58f, 0.18f, 0.60f),
                PathCommand.CubicTo(0.22f, 0.62f, 0.25f, 0.72f, 0.27f, 0.80f),
                PathCommand.LineTo(0.33f, 0.96f),
                PathCommand.Close
            ),
            targetPoint = NormalizedPoint(0.19f, 0.80f)
        )
        val stem = RegionPathDefinition.Polygon(
            listOf(
                NormalizedPoint(0.722f, 0.64f),
                NormalizedPoint(0.758f, 0.64f),
                NormalizedPoint(0.758f, 0.96f),
                NormalizedPoint(0.722f, 0.96f)
            )
        )
        val leafLeft = RegionPathDefinition.CustomPath(
            commands = listOf(
                PathCommand.MoveTo(0.73f, 0.85f),
                PathCommand.CubicTo(0.63f, 0.84f, 0.56f, 0.77f, 0.57f, 0.71f),
                PathCommand.CubicTo(0.64f, 0.71f, 0.71f, 0.76f, 0.73f, 0.85f),
                PathCommand.Close
            ),
            targetPoint = NormalizedPoint(0.65f, 0.78f)
        )
        val leafRight = RegionPathDefinition.CustomPath(
            commands = listOf(
                PathCommand.MoveTo(0.75f, 0.84f),
                PathCommand.CubicTo(0.84f, 0.83f, 0.92f, 0.76f, 0.91f, 0.70f),
                PathCommand.CubicTo(0.84f, 0.70f, 0.77f, 0.75f, 0.75f, 0.84f),
                PathCommand.Close
            ),
            targetPoint = NormalizedPoint(0.83f, 0.77f)
        )
        val foliage = RegionPathDefinition.MultiShape(
            shapes = listOf(grassLeft, stem, leafLeft, leafRight),
            targetPoint = NormalizedPoint(0.74f, 0.80f)
        )
        val flowerCenter = RegionPathDefinition.Circle(
            cx = flowerCx,
            cy = flowerCy,
            radius = 0.068f
        )
        return listOf(
            ArtworkRegion(1, "Ear & Petals", 25f, earAndFlower),
            ArtworkRegion(2, "Fluffy Cheek", 30f, fluffyCheek),
            ArtworkRegion(3, "Garden Leaves", 25f, foliage),
            ArtworkRegion(4, "Flower Center", 20f, flowerCenter),
        )
    }

    private fun flowerRegions(): List<ArtworkRegion> {
        val cx = 0.50f; val cy = 0.42f
        val petals = (0 until 6).map { i ->
            val a = i * (PI / 3.0)
            RegionPathDefinition.Circle(cx + (cos(a) * 0.17f).toFloat(), cy + (sin(a) * 0.19f).toFloat(), 0.115f)
        }
        val stemAndLeaf = RegionPathDefinition.MultiShape(
            shapes = listOf(
                RegionPathDefinition.Polygon(
                    listOf(
                        NormalizedPoint(0.47f, 0.56f), NormalizedPoint(0.53f, 0.56f),
                        NormalizedPoint(0.53f, 0.90f), NormalizedPoint(0.47f, 0.90f)
                    )
                ),
                RegionPathDefinition.CustomPath(
                    commands = listOf(
                        PathCommand.MoveTo(0.52f, 0.77f),
                        PathCommand.CubicTo(0.62f, 0.64f, 0.76f, 0.65f, 0.79f, 0.74f),
                        PathCommand.CubicTo(0.71f, 0.85f, 0.59f, 0.84f, 0.52f, 0.77f),
                        PathCommand.Close
                    ),
                    targetPoint = NormalizedPoint(0.65f, 0.74f)
                )
            ),
            targetPoint = NormalizedPoint(0.50f, 0.74f)
        )
        return listOf(
            ArtworkRegion(1, "Petals", 34f, RegionPathDefinition.MultiShape(petals, NormalizedPoint(0.50f, 0.24f))),
            ArtworkRegion(2, "Center", 12f, RegionPathDefinition.Circle(cx, cy, 0.115f)),
            ArtworkRegion(3, "Stem & Leaf", 10f, stemAndLeaf),
            ArtworkRegion(4, "Background", 44f, fullBackground(), isBackground = true),
        )
    }

    private fun iceCreamRegions(): List<ArtworkRegion> = listOf(
        ArtworkRegion(1, "Main Scoop", 24f, RegionPathDefinition.Circle(0.50f, 0.28f, 0.15f)),
        ArtworkRegion(2, "Second Scoop", 22f, RegionPathDefinition.Oval(0.32f, 0.34f, 0.68f, 0.58f)),
        ArtworkRegion(
            3, "Cone", 18f,
            RegionPathDefinition.Polygon(
                listOf(NormalizedPoint(0.34f, 0.53f), NormalizedPoint(0.66f, 0.53f), NormalizedPoint(0.50f, 0.90f)),
                targetPoint = NormalizedPoint(0.50f, 0.68f)
            )
        ),
        ArtworkRegion(4, "Background", 36f, fullBackground(), isBackground = true),
    )

    private fun cupcakeRegions(): List<ArtworkRegion> {
        val frosting = RegionPathDefinition.CustomPath(
            commands = listOf(
                PathCommand.MoveTo(0.24f, 0.54f),
                PathCommand.CubicTo(0.18f, 0.40f, 0.30f, 0.32f, 0.38f, 0.27f),
                PathCommand.CubicTo(0.45f, 0.18f, 0.57f, 0.18f, 0.62f, 0.27f),
                PathCommand.CubicTo(0.72f, 0.32f, 0.82f, 0.40f, 0.76f, 0.54f),
                PathCommand.QuadTo(0.66f, 0.60f, 0.58f, 0.55f),
                PathCommand.QuadTo(0.50f, 0.61f, 0.42f, 0.55f),
                PathCommand.QuadTo(0.34f, 0.60f, 0.24f, 0.54f),
                PathCommand.Close
            ),
            targetPoint = NormalizedPoint(0.50f, 0.38f)
        )
        val sprinkles = RegionPathDefinition.MultiShape(
            shapes = listOf(
                RegionPathDefinition.Circle(0.50f, 0.18f, 0.055f),
                RegionPathDefinition.Circle(0.38f, 0.40f, 0.030f),
                RegionPathDefinition.Circle(0.56f, 0.35f, 0.028f),
                RegionPathDefinition.Circle(0.65f, 0.45f, 0.028f),
                RegionPathDefinition.Circle(0.45f, 0.47f, 0.025f),
            ),
            targetPoint = NormalizedPoint(0.50f, 0.20f)
        )
        return listOf(
            ArtworkRegion(1, "Frosting", 30f, frosting),
            ArtworkRegion(2, "Cake", 18f, RegionPathDefinition.Oval(0.25f, 0.46f, 0.75f, 0.62f)),
            ArtworkRegion(
                3, "Wrapper", 12f,
                RegionPathDefinition.Polygon(
                    listOf(
                        NormalizedPoint(0.27f, 0.56f), NormalizedPoint(0.73f, 0.56f),
                        NormalizedPoint(0.66f, 0.86f), NormalizedPoint(0.34f, 0.86f)
                    ),
                    targetPoint = NormalizedPoint(0.50f, 0.71f)
                )
            ),
            ArtworkRegion(4, "Topper & Sprinkles", 5f, sprinkles),
            ArtworkRegion(5, "Background", 35f, fullBackground(), isBackground = true),
        )
    }

    private fun butterflyRegions(): List<ArtworkRegion> {
        val leftWing = RegionPathDefinition.MultiShape(
            shapes = listOf(
                RegionPathDefinition.CustomPath(
                    commands = listOf(
                        PathCommand.MoveTo(0.47f, 0.46f),
                        PathCommand.CubicTo(0.32f, 0.16f, 0.10f, 0.20f, 0.15f, 0.44f),
                        PathCommand.CubicTo(0.18f, 0.54f, 0.35f, 0.54f, 0.47f, 0.50f),
                        PathCommand.Close
                    ),
                    targetPoint = NormalizedPoint(0.30f, 0.36f)
                ),
                RegionPathDefinition.Oval(0.20f, 0.51f, 0.46f, 0.78f)
            ),
            targetPoint = NormalizedPoint(0.29f, 0.40f)
        )
        val rightWing = RegionPathDefinition.MultiShape(
            shapes = listOf(
                RegionPathDefinition.CustomPath(
                    commands = listOf(
                        PathCommand.MoveTo(0.53f, 0.46f),
                        PathCommand.CubicTo(0.68f, 0.16f, 0.90f, 0.20f, 0.85f, 0.44f),
                        PathCommand.CubicTo(0.82f, 0.54f, 0.65f, 0.54f, 0.53f, 0.50f),
                        PathCommand.Close
                    ),
                    targetPoint = NormalizedPoint(0.70f, 0.36f)
                ),
                RegionPathDefinition.Oval(0.54f, 0.51f, 0.80f, 0.78f)
            ),
            targetPoint = NormalizedPoint(0.71f, 0.40f)
        )
        val spots = RegionPathDefinition.MultiShape(
            shapes = listOf(
                RegionPathDefinition.Circle(0.29f, 0.38f, 0.055f),
                RegionPathDefinition.Circle(0.71f, 0.38f, 0.055f),
                RegionPathDefinition.Circle(0.33f, 0.64f, 0.045f),
                RegionPathDefinition.Circle(0.67f, 0.64f, 0.045f),
            ),
            targetPoint = NormalizedPoint(0.29f, 0.38f)
        )
        return listOf(
            ArtworkRegion(1, "Left Wing", 24f, leftWing),
            ArtworkRegion(2, "Right Wing", 24f, rightWing),
            ArtworkRegion(3, "Body", 8f, RegionPathDefinition.Oval(0.45f, 0.28f, 0.55f, 0.76f)),
            ArtworkRegion(4, "Wing Spots", 8f, spots),
            ArtworkRegion(5, "Background", 36f, fullBackground(), isBackground = true),
        )
    }

    private fun catRegions(): List<ArtworkRegion> {
        val furHead = RegionPathDefinition.MultiShape(
            shapes = listOf(
                RegionPathDefinition.Polygon(listOf(NormalizedPoint(0.23f, 0.46f), NormalizedPoint(0.25f, 0.16f), NormalizedPoint(0.44f, 0.32f))),
                RegionPathDefinition.Polygon(listOf(NormalizedPoint(0.77f, 0.46f), NormalizedPoint(0.75f, 0.16f), NormalizedPoint(0.56f, 0.32f))),
                RegionPathDefinition.Oval(0.21f, 0.30f, 0.79f, 0.84f)
            ),
            targetPoint = NormalizedPoint(0.50f, 0.52f)
        )
        val innerEars = RegionPathDefinition.MultiShape(
            shapes = listOf(
                RegionPathDefinition.Polygon(listOf(NormalizedPoint(0.28f, 0.42f), NormalizedPoint(0.29f, 0.25f), NormalizedPoint(0.39f, 0.34f))),
                RegionPathDefinition.Polygon(listOf(NormalizedPoint(0.72f, 0.42f), NormalizedPoint(0.71f, 0.25f), NormalizedPoint(0.61f, 0.34f))),
            ),
            targetPoint = NormalizedPoint(0.31f, 0.33f)
        )
        return listOf(
            ArtworkRegion(1, "Fur", 38f, furHead),
            ArtworkRegion(2, "Inner Ears", 8f, innerEars),
            ArtworkRegion(
                3, "Nose", 5f,
                RegionPathDefinition.Polygon(
                    listOf(NormalizedPoint(0.44f, 0.57f), NormalizedPoint(0.56f, 0.57f), NormalizedPoint(0.50f, 0.65f)),
                    targetPoint = NormalizedPoint(0.50f, 0.60f)
                )
            ),
            ArtworkRegion(
                4, "Eyes", 4f,
                RegionPathDefinition.MultiShape(
                    listOf(RegionPathDefinition.Circle(0.38f, 0.51f, 0.048f), RegionPathDefinition.Circle(0.62f, 0.51f, 0.048f)),
                    NormalizedPoint(0.38f, 0.51f)
                )
            ),
            ArtworkRegion(5, "Background", 45f, fullBackground(), isBackground = true),
        )
    }

    private fun houseRegions(): List<ArtworkRegion> = listOf(
        ArtworkRegion(
            1, "Roof", 20f,
            RegionPathDefinition.Polygon(
                listOf(NormalizedPoint(0.14f, 0.46f), NormalizedPoint(0.44f, 0.19f), NormalizedPoint(0.74f, 0.46f)),
                targetPoint = NormalizedPoint(0.44f, 0.34f)
            )
        ),
        ArtworkRegion(
            2, "Main Wall", 25f,
            RegionPathDefinition.Polygon(
                listOf(NormalizedPoint(0.20f, 0.46f), NormalizedPoint(0.68f, 0.46f), NormalizedPoint(0.68f, 0.85f), NormalizedPoint(0.20f, 0.85f)),
                targetPoint = NormalizedPoint(0.44f, 0.62f)
            )
        ),
        ArtworkRegion(
            3, "Door", 10f,
            RegionPathDefinition.Polygon(
                listOf(NormalizedPoint(0.38f, 0.62f), NormalizedPoint(0.51f, 0.62f), NormalizedPoint(0.51f, 0.85f), NormalizedPoint(0.38f, 0.85f)),
                targetPoint = NormalizedPoint(0.445f, 0.74f)
            )
        ),
        ArtworkRegion(
            4, "Window", 7f,
            RegionPathDefinition.Polygon(
                listOf(NormalizedPoint(0.25f, 0.54f), NormalizedPoint(0.35f, 0.54f), NormalizedPoint(0.35f, 0.66f), NormalizedPoint(0.25f, 0.66f)),
                targetPoint = NormalizedPoint(0.30f, 0.60f)
            )
        ),
        ArtworkRegion(
            5, "Tree", 13f,
            RegionPathDefinition.MultiShape(
                listOf(
                    RegionPathDefinition.Polygon(listOf(NormalizedPoint(0.78f, 0.60f), NormalizedPoint(0.84f, 0.60f), NormalizedPoint(0.84f, 0.85f), NormalizedPoint(0.78f, 0.85f))),
                    RegionPathDefinition.Circle(0.81f, 0.52f, 0.115f)
                ),
                targetPoint = NormalizedPoint(0.81f, 0.52f)
            )
        ),
        ArtworkRegion(6, "Sky", 25f, fullBackground(), isBackground = true),
    )

    private fun rainbowStripe(outerR: Float, innerR: Float): RegionPathDefinition {
        val cx = 0.50f; val cy = 0.84f; val steps = 18
        val commands = mutableListOf<PathCommand>()
        for (i in 0..steps) {
            val a = PI + (PI * i / steps)
            val x = cx + (cos(a) * outerR).toFloat()
            val y = cy + (sin(a) * outerR * 1.15f).toFloat()
            if (i == 0) commands.add(PathCommand.MoveTo(x, y)) else commands.add(PathCommand.LineTo(x, y))
        }
        for (i in steps downTo 0) {
            val a = PI + (PI * i / steps)
            commands.add(PathCommand.LineTo(cx + (cos(a) * innerR).toFloat(), cy + (sin(a) * innerR * 1.15f).toFloat()))
        }
        commands.add(PathCommand.Close)
        val midR = (outerR + innerR) / 2f
        return RegionPathDefinition.CustomPath(commands, NormalizedPoint(cx, cy - midR * 1.15f))
    }

    private fun rainbowRegions(): List<ArtworkRegion> = listOf(
        ArtworkRegion(1, "Red Stripe", 12f, rainbowStripe(0.44f, 0.385f)),
        ArtworkRegion(2, "Orange Stripe", 12f, rainbowStripe(0.385f, 0.33f)),
        ArtworkRegion(3, "Yellow Stripe", 12f, rainbowStripe(0.33f, 0.275f)),
        ArtworkRegion(4, "Green Stripe", 12f, rainbowStripe(0.275f, 0.22f)),
        ArtworkRegion(5, "Blue Stripe", 12f, rainbowStripe(0.22f, 0.165f)),
        ArtworkRegion(6, "Purple Stripe", 12f, rainbowStripe(0.165f, 0.11f)),
        ArtworkRegion(7, "Sky Background", 28f, fullBackground(), isBackground = true),
    )

    private fun teddyRegions(): List<ArtworkRegion> = listOf(
        ArtworkRegion(
            1, "Body & Head", 38f,
            RegionPathDefinition.MultiShape(
                listOf(RegionPathDefinition.Oval(0.27f, 0.22f, 0.73f, 0.56f), RegionPathDefinition.Oval(0.24f, 0.50f, 0.76f, 0.90f)),
                NormalizedPoint(0.50f, 0.44f)
            )
        ),
        ArtworkRegion(2, "Muzzle", 8f, RegionPathDefinition.Oval(0.39f, 0.39f, 0.61f, 0.52f)),
        ArtworkRegion(
            3, "Ears", 7f,
            RegionPathDefinition.MultiShape(
                listOf(RegionPathDefinition.Circle(0.30f, 0.24f, 0.105f), RegionPathDefinition.Circle(0.70f, 0.24f, 0.105f)),
                NormalizedPoint(0.30f, 0.24f)
            )
        ),
        ArtworkRegion(
            4, "Heart", 6f,
            RegionPathDefinition.CustomPath(
                commands = listOf(
                    PathCommand.MoveTo(0.50f, 0.80f),
                    PathCommand.CubicTo(0.36f, 0.70f, 0.36f, 0.58f, 0.44f, 0.58f),
                    PathCommand.CubicTo(0.47f, 0.58f, 0.50f, 0.61f, 0.50f, 0.64f),
                    PathCommand.CubicTo(0.50f, 0.61f, 0.53f, 0.58f, 0.56f, 0.58f),
                    PathCommand.CubicTo(0.64f, 0.58f, 0.64f, 0.70f, 0.50f, 0.80f),
                    PathCommand.Close
                ),
                targetPoint = NormalizedPoint(0.50f, 0.68f)
            )
        ),
        ArtworkRegion(
            5, "Bow", 5f,
            RegionPathDefinition.MultiShape(
                listOf(RegionPathDefinition.Circle(0.41f, 0.55f, 0.045f), RegionPathDefinition.Circle(0.59f, 0.55f, 0.045f)),
                NormalizedPoint(0.50f, 0.55f)
            )
        ),
        ArtworkRegion(6, "Background", 36f, fullBackground(), isBackground = true),
    )

    private fun pinwheelSlice(index: Int): RegionPathDefinition {
        val cx = 0.50f; val cy = 0.50f; val r = 0.37f
        val startAngle = -PI / 2.0 + index * (PI / 3.0)
        val endAngle = startAngle + (PI / 3.0)
        val pts = mutableListOf(NormalizedPoint(cx, cy))
        for (s in 0..8) {
            val a = startAngle + (endAngle - startAngle) * s / 8
            pts.add(NormalizedPoint(cx + (cos(a) * r).toFloat(), cy + (sin(a) * r * 1.05f).toFloat()))
        }
        val midA = (startAngle + endAngle) / 2.0
        return RegionPathDefinition.Polygon(pts, NormalizedPoint(cx + (cos(midA) * r * 0.58f).toFloat(), cy + (sin(midA) * r * 0.62f).toFloat()))
    }

    private fun pinwheelRegions(): List<ArtworkRegion> = listOf(
        ArtworkRegion(1, "Panel 1", 14f, pinwheelSlice(0)),
        ArtworkRegion(2, "Panel 2", 14f, pinwheelSlice(1)),
        ArtworkRegion(3, "Panel 3", 14f, pinwheelSlice(2)),
        ArtworkRegion(4, "Panel 4", 14f, pinwheelSlice(3)),
        ArtworkRegion(5, "Panel 5", 14f, pinwheelSlice(4)),
        ArtworkRegion(6, "Panel 6", 14f, pinwheelSlice(5)),
        ArtworkRegion(7, "Quilt Frame", 16f, fullBackground(), isBackground = true),
    )

    private fun sunnyMeadowRegions(): List<ArtworkRegion> = listOf(
        ArtworkRegion(1, "Sun", 22f, RegionPathDefinition.Circle(0.50f, 0.36f, 0.16f)),
        ArtworkRegion(
            2, "Sun Rays", 10f,
            RegionPathDefinition.MultiShape(
                (0 until 8).map { i ->
                    val a = i * (PI / 4.0)
                    RegionPathDefinition.Circle(0.50f + (cos(a) * 0.25f).toFloat(), 0.36f + (sin(a) * 0.25f).toFloat(), 0.036f)
                },
                NormalizedPoint(0.50f, 0.14f)
            )
        ),
        ArtworkRegion(
            3, "Meadow Hill", 28f,
            RegionPathDefinition.Oval(-0.08f, 0.62f, 1.08f, 1.25f)
        ),
        ArtworkRegion(4, "Sky", 40f, fullBackground(), isBackground = true),
    )

    private fun sailboatRegions(): List<ArtworkRegion> = listOf(
        ArtworkRegion(
            1, "Hull", 22f,
            RegionPathDefinition.Polygon(
                listOf(NormalizedPoint(0.22f, 0.64f), NormalizedPoint(0.78f, 0.64f), NormalizedPoint(0.68f, 0.78f), NormalizedPoint(0.32f, 0.78f))
            )
        ),
        ArtworkRegion(
            2, "Main Sail", 22f,
            RegionPathDefinition.Polygon(
                listOf(NormalizedPoint(0.50f, 0.18f), NormalizedPoint(0.50f, 0.62f), NormalizedPoint(0.26f, 0.62f))
            )
        ),
        ArtworkRegion(
            3, "Jib Sail", 14f,
            RegionPathDefinition.Polygon(
                listOf(NormalizedPoint(0.52f, 0.26f), NormalizedPoint(0.74f, 0.62f), NormalizedPoint(0.52f, 0.62f))
            )
        ),
        ArtworkRegion(
            4, "Ocean", 18f,
            RegionPathDefinition.Polygon(
                listOf(NormalizedPoint(0f, 0.74f), NormalizedPoint(1f, 0.74f), NormalizedPoint(1f, 1f), NormalizedPoint(0f, 1f))
            )
        ),
        ArtworkRegion(5, "Sky", 24f, fullBackground(), isBackground = true),
    )

    private fun starryOwlRegions(): List<ArtworkRegion> = listOf(
        ArtworkRegion(1, "Body", 30f, RegionPathDefinition.Oval(0.30f, 0.30f, 0.70f, 0.80f)),
        ArtworkRegion(
            2, "Ear Tufts", 8f,
            RegionPathDefinition.MultiShape(
                listOf(
                    RegionPathDefinition.Polygon(listOf(NormalizedPoint(0.32f, 0.42f), NormalizedPoint(0.34f, 0.22f), NormalizedPoint(0.45f, 0.34f))),
                    RegionPathDefinition.Polygon(listOf(NormalizedPoint(0.68f, 0.42f), NormalizedPoint(0.66f, 0.22f), NormalizedPoint(0.55f, 0.34f)))
                ),
                NormalizedPoint(0.34f, 0.24f)
            )
        ),
        ArtworkRegion(
            3, "Eyes", 10f,
            RegionPathDefinition.MultiShape(
                listOf(RegionPathDefinition.Circle(0.41f, 0.46f, 0.075f), RegionPathDefinition.Circle(0.59f, 0.46f, 0.075f)),
                NormalizedPoint(0.41f, 0.46f)
            )
        ),
        ArtworkRegion(4, "Moon", 10f, RegionPathDefinition.Circle(0.20f, 0.22f, 0.095f)),
        ArtworkRegion(
            5, "Branch", 12f,
            RegionPathDefinition.Polygon(
                listOf(NormalizedPoint(0.14f, 0.76f), NormalizedPoint(0.86f, 0.72f), NormalizedPoint(0.86f, 0.82f), NormalizedPoint(0.14f, 0.85f))
            )
        ),
        ArtworkRegion(6, "Night Sky", 30f, fullBackground(), isBackground = true),
    )

    private fun teacupRegions(): List<ArtworkRegion> = listOf(
        ArtworkRegion(1, "Cup Body", 28f, RegionPathDefinition.Oval(0.26f, 0.40f, 0.74f, 0.80f)),
        ArtworkRegion(
            2, "Tea Surface", 12f,
            RegionPathDefinition.Oval(0.29f, 0.37f, 0.71f, 0.49f)
        ),
        ArtworkRegion(
            3, "Saucer", 16f,
            RegionPathDefinition.Oval(0.18f, 0.72f, 0.82f, 0.86f)
        ),
        ArtworkRegion(
            4, "Steam", 10f,
            RegionPathDefinition.MultiShape(
                listOf(
                    RegionPathDefinition.Oval(0.40f, 0.16f, 0.46f, 0.32f),
                    RegionPathDefinition.Oval(0.52f, 0.13f, 0.58f, 0.30f)
                ),
                NormalizedPoint(0.49f, 0.20f)
            )
        ),
        ArtworkRegion(5, "Wall", 34f, fullBackground(), isBackground = true),
    )

    private fun mittenRegions(): List<ArtworkRegion> = listOf(
        ArtworkRegion(1, "Mitten Hand", 34f, RegionPathDefinition.Oval(0.32f, 0.16f, 0.68f, 0.72f)),
        ArtworkRegion(2, "Thumb", 12f, RegionPathDefinition.Oval(0.56f, 0.40f, 0.78f, 0.60f)),
        ArtworkRegion(
            3, "Cuff", 16f,
            RegionPathDefinition.Polygon(
                listOf(NormalizedPoint(0.32f, 0.68f), NormalizedPoint(0.68f, 0.68f), NormalizedPoint(0.68f, 0.86f), NormalizedPoint(0.32f, 0.86f))
            )
        ),
        ArtworkRegion(4, "Snowflake Dot", 6f, RegionPathDefinition.Circle(0.50f, 0.40f, 0.085f)),
        ArtworkRegion(5, "Background", 32f, fullBackground(), isBackground = true),
    )

    private fun balloonRegions(): List<ArtworkRegion> = listOf(
        ArtworkRegion(1, "Balloon Top", 28f, RegionPathDefinition.Circle(0.50f, 0.36f, 0.24f)),
        ArtworkRegion(2, "Stripe Band", 14f, RegionPathDefinition.Oval(0.28f, 0.30f, 0.72f, 0.44f)),
        ArtworkRegion(
            3, "Basket", 14f,
            RegionPathDefinition.Polygon(
                listOf(NormalizedPoint(0.42f, 0.70f), NormalizedPoint(0.58f, 0.70f), NormalizedPoint(0.56f, 0.84f), NormalizedPoint(0.44f, 0.84f))
            )
        ),
        ArtworkRegion(4, "Sun", 10f, RegionPathDefinition.Circle(0.80f, 0.20f, 0.085f)),
        ArtworkRegion(5, "Sky", 34f, fullBackground(), isBackground = true),
    )

    private fun lighthouseRegions(): List<ArtworkRegion> = listOf(
        ArtworkRegion(
            1, "Tower", 26f,
            RegionPathDefinition.Polygon(
                listOf(NormalizedPoint(0.42f, 0.30f), NormalizedPoint(0.58f, 0.30f), NormalizedPoint(0.64f, 0.78f), NormalizedPoint(0.36f, 0.78f))
            )
        ),
        ArtworkRegion(
            2, "Stripe", 14f,
            RegionPathDefinition.Polygon(
                listOf(NormalizedPoint(0.40f, 0.48f), NormalizedPoint(0.60f, 0.48f), NormalizedPoint(0.62f, 0.62f), NormalizedPoint(0.38f, 0.62f))
            )
        ),
        ArtworkRegion(
            3, "Roof", 12f,
            RegionPathDefinition.Polygon(
                listOf(NormalizedPoint(0.39f, 0.30f), NormalizedPoint(0.50f, 0.16f), NormalizedPoint(0.61f, 0.30f))
            )
        ),
        ArtworkRegion(4, "Light Glow", 10f, RegionPathDefinition.Circle(0.50f, 0.26f, 0.075f)),
        ArtworkRegion(
            5, "Sea", 14f,
            RegionPathDefinition.Polygon(
                listOf(NormalizedPoint(0f, 0.76f), NormalizedPoint(1f, 0.76f), NormalizedPoint(1f, 1f), NormalizedPoint(0f, 1f))
            )
        ),
        ArtworkRegion(6, "Sky", 24f, fullBackground(), isBackground = true),
    )

    private fun honeyBeeRegions(): List<ArtworkRegion> = listOf(
        ArtworkRegion(1, "Body", 30f, RegionPathDefinition.Oval(0.28f, 0.38f, 0.74f, 0.70f)),
        ArtworkRegion(
            2, "Wings", 16f,
            RegionPathDefinition.MultiShape(
                listOf(RegionPathDefinition.Oval(0.36f, 0.18f, 0.54f, 0.42f), RegionPathDefinition.Oval(0.52f, 0.20f, 0.68f, 0.42f)),
                NormalizedPoint(0.48f, 0.28f)
            )
        ),
        ArtworkRegion(
            3, "Stripes", 12f,
            RegionPathDefinition.MultiShape(
                listOf(
                    RegionPathDefinition.Polygon(listOf(NormalizedPoint(0.44f, 0.40f), NormalizedPoint(0.49f, 0.40f), NormalizedPoint(0.49f, 0.68f), NormalizedPoint(0.44f, 0.68f))),
                    RegionPathDefinition.Polygon(listOf(NormalizedPoint(0.56f, 0.40f), NormalizedPoint(0.61f, 0.40f), NormalizedPoint(0.61f, 0.68f), NormalizedPoint(0.56f, 0.68f)))
                ),
                NormalizedPoint(0.52f, 0.54f)
            )
        ),
        ArtworkRegion(4, "Flowers", 10f, RegionPathDefinition.MultiShape(listOf(RegionPathDefinition.Circle(0.20f, 0.76f, 0.06f), RegionPathDefinition.Circle(0.80f, 0.76f, 0.06f)), NormalizedPoint(0.20f, 0.76f))),
        ArtworkRegion(5, "Meadow", 32f, fullBackground(), isBackground = true),
    )

    private data class PatternTemplate(
        val baseName: String,
        val regions: List<ArtworkRegion>,
        val palettes: List<List<YarnColor>>
    )

    private fun capacityForDifficulty(difficulty: String): Int = when (difficulty) {
        "Very Easy" -> 6
        "Hard", "Master" -> 4
        else -> 5
    }

    private fun timeLimitForDifficulty(difficulty: String): Int = when (difficulty) {
        "Very Easy" -> 0
        "Easy" -> 95
        "Easy-Med" -> 85
        "Medium" -> 75
        "Med-Hard" -> 70
        "Hard" -> 65
        else -> 55
    }

    private fun mysteryCountForLevel(levelId: Int, difficulty: String): Int = when {
        levelId <= 3 -> 0
        difficulty == "Easy" -> 2
        difficulty == "Easy-Med" -> 3
        difficulty == "Medium" -> 4
        difficulty == "Med-Hard" -> 5
        difficulty == "Hard" -> 6
        else -> 8
    }

    private val first10Levels: List<LevelData> = listOf(
        LevelData(1, "Kitten & Flower", "Very Easy", kittenAndFlowerRegions(), level1YarnItems(), listOf(YarnColor.PINK, YarnColor.ORANGE, YarnColor.GREEN, YarnColor.YELLOW), 800, storageCapacity = 6, timeLimitSeconds = 0),
        LevelData(2, "Flower", "Easy", flowerRegions(), buildDeterministicYarnItems(2, listOf(YarnColor.PINK, YarnColor.YELLOW, YarnColor.GREEN, YarnColor.BLUE), true, 0), listOf(YarnColor.PINK, YarnColor.YELLOW, YarnColor.GREEN, YarnColor.BLUE), 850, storageCapacity = 5, timeLimitSeconds = 95),
        LevelData(3, "Ice Cream", "Easy", iceCreamRegions(), buildDeterministicYarnItems(3, listOf(YarnColor.PINK, YarnColor.PURPLE, YarnColor.BROWN, YarnColor.BLUE), true, 0), listOf(YarnColor.PINK, YarnColor.PURPLE, YarnColor.BROWN, YarnColor.BLUE), 900, storageCapacity = 5, timeLimitSeconds = 95),
        LevelData(4, "Cupcake", "Easy-Med", cupcakeRegions(), buildDeterministicYarnItems(4, listOf(YarnColor.PINK, YarnColor.BROWN, YarnColor.YELLOW, YarnColor.GREEN, YarnColor.BLUE), true, 3), listOf(YarnColor.PINK, YarnColor.BROWN, YarnColor.YELLOW, YarnColor.GREEN, YarnColor.BLUE), 950, storageCapacity = 5, timeLimitSeconds = 85),
        LevelData(5, "Butterfly", "Medium", butterflyRegions(), buildDeterministicYarnItems(5, listOf(YarnColor.PURPLE, YarnColor.ORANGE, YarnColor.BROWN, YarnColor.PINK, YarnColor.BLUE), true, 4), listOf(YarnColor.PURPLE, YarnColor.ORANGE, YarnColor.BROWN, YarnColor.PINK, YarnColor.BLUE), 1000, storageCapacity = 5, timeLimitSeconds = 75),
        LevelData(6, "Cat", "Medium", catRegions(), buildDeterministicYarnItems(6, listOf(YarnColor.ORANGE, YarnColor.PINK, YarnColor.BROWN, YarnColor.TEAL, YarnColor.BLUE), true, 4), listOf(YarnColor.ORANGE, YarnColor.PINK, YarnColor.BROWN, YarnColor.TEAL, YarnColor.BLUE), 1050, storageCapacity = 5, timeLimitSeconds = 75),
        LevelData(7, "House", "Medium", houseRegions(), buildDeterministicYarnItems(7, listOf(YarnColor.RED, YarnColor.CREAM, YarnColor.BROWN, YarnColor.YELLOW, YarnColor.GREEN, YarnColor.BLUE), true, 4), listOf(YarnColor.RED, YarnColor.CREAM, YarnColor.BROWN, YarnColor.YELLOW, YarnColor.GREEN, YarnColor.BLUE), 1100, storageCapacity = 5, timeLimitSeconds = 75),
        LevelData(8, "Rainbow", "Med-Hard", rainbowRegions(), buildDeterministicYarnItems(8, listOf(YarnColor.RED, YarnColor.ORANGE, YarnColor.YELLOW, YarnColor.GREEN, YarnColor.BLUE, YarnColor.PURPLE, YarnColor.TEAL), true, 5), listOf(YarnColor.RED, YarnColor.ORANGE, YarnColor.YELLOW, YarnColor.GREEN, YarnColor.BLUE, YarnColor.PURPLE, YarnColor.TEAL), 1200, storageCapacity = 5, timeLimitSeconds = 70),
        LevelData(9, "Teddy Bear", "Hard", teddyRegions(), buildDeterministicYarnItems(9, listOf(YarnColor.BROWN, YarnColor.CREAM, YarnColor.PINK, YarnColor.RED, YarnColor.TEAL, YarnColor.BLUE), true, 6), listOf(YarnColor.BROWN, YarnColor.CREAM, YarnColor.PINK, YarnColor.RED, YarnColor.TEAL, YarnColor.BLUE), 1300, storageCapacity = 4, timeLimitSeconds = 65),
        LevelData(10, "Pinwheel", "Hard", pinwheelRegions(), buildDeterministicYarnItems(10, listOf(YarnColor.RED, YarnColor.ORANGE, YarnColor.YELLOW, YarnColor.GREEN, YarnColor.BLUE, YarnColor.PURPLE, YarnColor.TEAL), true, 6), listOf(YarnColor.RED, YarnColor.ORANGE, YarnColor.YELLOW, YarnColor.GREEN, YarnColor.BLUE, YarnColor.PURPLE, YarnColor.TEAL), 1500, storageCapacity = 4, timeLimitSeconds = 65),
    )

    private val generatedLevels: List<LevelData> = (11..100).map { id ->
        val art = UniqueArtworkFactory.buildLevelArt(id)
        val reward = 800 + (id - 1) * 25
        LevelData(
            id = id,
            name = art.name,
            difficultyLabel = art.difficultyLabel,
            regions = art.regions,
            yarnItems = buildDeterministicYarnItems(
                levelId = id,
                colors = art.palette,
                shuffle = true,
                mysteryCount = art.mysteryCount
            ),
            recommendedSequence = art.palette,
            coinReward = reward,
            storageCapacity = art.storageCapacity,
            timeLimitSeconds = art.timeLimitSeconds
        )
    }

    val allLevels: List<LevelData> = first10Levels + generatedLevels
}
