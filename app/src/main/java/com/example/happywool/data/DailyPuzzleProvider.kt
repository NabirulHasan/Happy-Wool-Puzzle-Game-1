package com.example.happywool.data

import com.example.happywool.model.ArtworkRegion
import com.example.happywool.model.LevelData
import com.example.happywool.model.NormalizedPoint
import com.example.happywool.model.PathCommand
import com.example.happywool.model.RegionPathDefinition
import com.example.happywool.model.YarnColor
import com.example.happywool.model.YarnItemData
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Offline deterministic generator for the 24-hour Daily Knitted Puzzle.
 * Uses local calendar day offset (API 24+ safe without java.time) so each
 * day delivers a unique handcrafted motif, shuffled spool layout, and bonus wool rewards.
 */
object DailyPuzzleProvider {

    const val DAILY_LEVEL_ID = 9001
    const val DAILY_COIN_REWARD = 2500
    const val DAILY_BONUS_YARN_BITS = 10
    private const val MILLIS_PER_DAY = 86_400_000L

    fun currentEpochDay(nowMs: Long = System.currentTimeMillis()): Long {
        val offsetMs = TimeZone.getDefault().getOffset(nowMs).toLong()
        return Math.floorDiv(nowMs + offsetMs, MILLIS_PER_DAY)
    }

    fun millisUntilNextReset(nowMs: Long = System.currentTimeMillis()): Long {
        val offsetMs = TimeZone.getDefault().getOffset(nowMs).toLong()
        val localMs = nowMs + offsetMs
        val dayStart = Math.floorDiv(localMs, MILLIS_PER_DAY) * MILLIS_PER_DAY
        val nextResetLocal = dayStart + MILLIS_PER_DAY
        return (nextResetLocal - localMs).coerceIn(1L, MILLIS_PER_DAY)
    }

    private data class DailyTemplate(
        val name: String,
        val regions: List<ArtworkRegion>,
        val palette: List<YarnColor>,
        val mysteryCount: Int
    )

    private fun fullBackground(): RegionPathDefinition = RegionPathDefinition.Polygon(
        points = listOf(
            NormalizedPoint(0f, 0f),
            NormalizedPoint(1f, 0f),
            NormalizedPoint(1f, 1f),
            NormalizedPoint(0f, 1f)
        ),
        targetPoint = NormalizedPoint(0.18f, 0.22f)
    )

    private fun snowflakeRegions(): List<ArtworkRegion> {
        val cx = 0.50f
        val cy = 0.50f
        val arms = (0 until 6).map { i ->
            val a = i * (PI / 3.0)
            val dx = (cos(a) * 0.28f).toFloat()
            val dy = (sin(a) * 0.28f).toFloat()
            val px = (-sin(a) * 0.045f).toFloat()
            val py = (cos(a) * 0.045f).toFloat()
            RegionPathDefinition.Polygon(
                points = listOf(
                    NormalizedPoint(cx - px, cy - py),
                    NormalizedPoint(cx + dx - px, cy + dy - py),
                    NormalizedPoint(cx + dx + px, cy + dy + py),
                    NormalizedPoint(cx + px, cy + py)
                ),
                targetPoint = NormalizedPoint(cx + dx * 0.6f, cy + dy * 0.6f)
            )
        }
        val tips = (0 until 6).map { i ->
            val a = i * (PI / 3.0)
            RegionPathDefinition.Circle(
                cx + (cos(a) * 0.30f).toFloat(),
                cy + (sin(a) * 0.30f).toFloat(),
                0.055f
            )
        }
        val innerRing = (0 until 6).map { i ->
            val a = i * (PI / 3.0) + (PI / 6.0)
            RegionPathDefinition.Circle(
                cx + (cos(a) * 0.16f).toFloat(),
                cy + (sin(a) * 0.16f).toFloat(),
                0.04f
            )
        }
        return listOf(
            ArtworkRegion(1, "Crystal Arms", 28f, RegionPathDefinition.MultiShape(arms, NormalizedPoint(0.50f, 0.28f))),
            ArtworkRegion(2, "Tip Stars", 16f, RegionPathDefinition.MultiShape(tips, NormalizedPoint(0.50f, 0.20f))),
            ArtworkRegion(3, "Inner Ring", 14f, RegionPathDefinition.MultiShape(innerRing, NormalizedPoint(0.36f, 0.42f))),
            ArtworkRegion(4, "Center Gem", 10f, RegionPathDefinition.Circle(cx, cy, 0.095f)),
            ArtworkRegion(5, "Winter Sky", 32f, fullBackground(), isBackground = true),
        )
    }

    private fun lanternRegions(): List<ArtworkRegion> = listOf(
        ArtworkRegion(
            1, "Lantern Frame", 22f,
            RegionPathDefinition.Polygon(
                listOf(
                    NormalizedPoint(0.30f, 0.34f), NormalizedPoint(0.70f, 0.34f),
                    NormalizedPoint(0.65f, 0.78f), NormalizedPoint(0.35f, 0.78f)
                ),
                NormalizedPoint(0.50f, 0.56f)
            )
        ),
        ArtworkRegion(
            2, "Dome Cap", 14f,
            RegionPathDefinition.CustomPath(
                commands = listOf(
                    PathCommand.MoveTo(0.26f, 0.35f),
                    PathCommand.CubicTo(0.28f, 0.16f, 0.72f, 0.16f, 0.74f, 0.35f),
                    PathCommand.Close
                ),
                targetPoint = NormalizedPoint(0.50f, 0.25f)
            )
        ),
        ArtworkRegion(3, "Warm Glow", 16f, RegionPathDefinition.Oval(0.38f, 0.42f, 0.62f, 0.72f)),
        ArtworkRegion(4, "Candle Flame", 8f, RegionPathDefinition.Circle(0.50f, 0.54f, 0.075f)),
        ArtworkRegion(
            5, "Base Stand", 10f,
            RegionPathDefinition.Polygon(
                listOf(
                    NormalizedPoint(0.28f, 0.78f), NormalizedPoint(0.72f, 0.78f),
                    NormalizedPoint(0.76f, 0.87f), NormalizedPoint(0.24f, 0.87f)
                )
            )
        ),
        ArtworkRegion(6, "Evening Dusk", 30f, fullBackground(), isBackground = true),
    )

    private fun alpinePineRegions(): List<ArtworkRegion> = listOf(
        ArtworkRegion(
            1, "Top Bough", 16f,
            RegionPathDefinition.Polygon(listOf(NormalizedPoint(0.50f, 0.14f), NormalizedPoint(0.33f, 0.40f), NormalizedPoint(0.67f, 0.40f)))
        ),
        ArtworkRegion(
            2, "Mid Bough", 20f,
            RegionPathDefinition.Polygon(listOf(NormalizedPoint(0.50f, 0.32f), NormalizedPoint(0.26f, 0.60f), NormalizedPoint(0.74f, 0.60f)))
        ),
        ArtworkRegion(
            3, "Lower Bough", 22f,
            RegionPathDefinition.Polygon(listOf(NormalizedPoint(0.50f, 0.48f), NormalizedPoint(0.20f, 0.78f), NormalizedPoint(0.80f, 0.78f)))
        ),
        ArtworkRegion(
            4, "Trunk", 8f,
            RegionPathDefinition.Polygon(
                listOf(NormalizedPoint(0.44f, 0.76f), NormalizedPoint(0.56f, 0.76f), NormalizedPoint(0.56f, 0.90f), NormalizedPoint(0.44f, 0.90f))
            )
        ),
        ArtworkRegion(5, "Star Topper", 6f, RegionPathDefinition.Circle(0.50f, 0.13f, 0.055f)),
        ArtworkRegion(6, "Alpine Sky", 28f, fullBackground(), isBackground = true),
    )

    private fun crescentMoonRegions(): List<ArtworkRegion> = listOf(
        ArtworkRegion(1, "Moon Body", 26f, RegionPathDefinition.Circle(0.48f, 0.46f, 0.25f)),
        ArtworkRegion(
            2, "Night Cloud", 16f,
            RegionPathDefinition.MultiShape(
                listOf(
                    RegionPathDefinition.Circle(0.34f, 0.72f, 0.10f),
                    RegionPathDefinition.Circle(0.50f, 0.70f, 0.13f),
                    RegionPathDefinition.Circle(0.66f, 0.73f, 0.10f)
                ),
                NormalizedPoint(0.50f, 0.72f)
            )
        ),
        ArtworkRegion(
            3, "Stars", 12f,
            RegionPathDefinition.MultiShape(
                listOf(
                    RegionPathDefinition.Circle(0.24f, 0.24f, 0.045f),
                    RegionPathDefinition.Circle(0.76f, 0.26f, 0.05f),
                    RegionPathDefinition.Circle(0.80f, 0.48f, 0.04f)
                ),
                NormalizedPoint(0.76f, 0.26f)
            )
        ),
        ArtworkRegion(4, "Inner Crescent", 14f, RegionPathDefinition.Circle(0.56f, 0.43f, 0.18f)),
        ArtworkRegion(5, "Twilight Sky", 32f, fullBackground(), isBackground = true),
    )

    private fun acornRegions(): List<ArtworkRegion> = listOf(
        ArtworkRegion(1, "Acorn Nut", 26f, RegionPathDefinition.Oval(0.28f, 0.36f, 0.72f, 0.84f)),
        ArtworkRegion(
            2, "Knit Cap", 18f,
            RegionPathDefinition.CustomPath(
                commands = listOf(
                    PathCommand.MoveTo(0.23f, 0.42f),
                    PathCommand.CubicTo(0.24f, 0.18f, 0.76f, 0.18f, 0.77f, 0.42f),
                    PathCommand.QuadTo(0.50f, 0.48f, 0.23f, 0.42f),
                    PathCommand.Close
                ),
                targetPoint = NormalizedPoint(0.50f, 0.30f)
            )
        ),
        ArtworkRegion(
            3, "Stem", 8f,
            RegionPathDefinition.Polygon(
                listOf(NormalizedPoint(0.47f, 0.12f), NormalizedPoint(0.53f, 0.12f), NormalizedPoint(0.52f, 0.24f), NormalizedPoint(0.48f, 0.24f))
            )
        ),
        ArtworkRegion(
            4, "Oak Leaves", 16f,
            RegionPathDefinition.MultiShape(
                listOf(
                    RegionPathDefinition.Oval(0.10f, 0.56f, 0.30f, 0.74f),
                    RegionPathDefinition.Oval(0.70f, 0.52f, 0.90f, 0.70f)
                ),
                NormalizedPoint(0.20f, 0.65f)
            )
        ),
        ArtworkRegion(5, "Autumn Linen", 32f, fullBackground(), isBackground = true),
    )

    private fun craneRegions(): List<ArtworkRegion> = listOf(
        ArtworkRegion(
            1, "Left Wing", 22f,
            RegionPathDefinition.Polygon(listOf(NormalizedPoint(0.46f, 0.46f), NormalizedPoint(0.12f, 0.24f), NormalizedPoint(0.28f, 0.60f)))
        ),
        ArtworkRegion(
            2, "Right Wing", 22f,
            RegionPathDefinition.Polygon(listOf(NormalizedPoint(0.54f, 0.46f), NormalizedPoint(0.88f, 0.24f), NormalizedPoint(0.72f, 0.60f)))
        ),
        ArtworkRegion(
            3, "Body", 14f,
            RegionPathDefinition.Polygon(listOf(NormalizedPoint(0.36f, 0.56f), NormalizedPoint(0.64f, 0.56f), NormalizedPoint(0.50f, 0.78f)))
        ),
        ArtworkRegion(
            4, "Tail & Neck", 10f,
            RegionPathDefinition.MultiShape(
                listOf(
                    RegionPathDefinition.Polygon(listOf(NormalizedPoint(0.46f, 0.44f), NormalizedPoint(0.50f, 0.14f), NormalizedPoint(0.54f, 0.44f))),
                    RegionPathDefinition.Polygon(listOf(NormalizedPoint(0.46f, 0.72f), NormalizedPoint(0.50f, 0.90f), NormalizedPoint(0.54f, 0.72f)))
                ),
                NormalizedPoint(0.50f, 0.28f)
            )
        ),
        ArtworkRegion(5, "Morning Sky", 32f, fullBackground(), isBackground = true),
    )

    private fun wreathRegions(): List<ArtworkRegion> {
        val ring = (0 until 8).map { i ->
            val a = i * (PI / 4.0)
            RegionPathDefinition.Circle(
                0.50f + (cos(a) * 0.26f).toFloat(),
                0.50f + (sin(a) * 0.26f).toFloat(),
                0.105f
            )
        }
        val berries = (0 until 6).map { i ->
            val a = i * (PI / 3.0) + 0.3
            RegionPathDefinition.Circle(
                0.50f + (cos(a) * 0.26f).toFloat(),
                0.50f + (sin(a) * 0.26f).toFloat(),
                0.036f
            )
        }
        val bow = RegionPathDefinition.MultiShape(
            listOf(
                RegionPathDefinition.Polygon(listOf(NormalizedPoint(0.50f, 0.74f), NormalizedPoint(0.32f, 0.66f), NormalizedPoint(0.34f, 0.84f))),
                RegionPathDefinition.Polygon(listOf(NormalizedPoint(0.50f, 0.74f), NormalizedPoint(0.68f, 0.66f), NormalizedPoint(0.66f, 0.84f))),
                RegionPathDefinition.Circle(0.50f, 0.74f, 0.055f)
            ),
            NormalizedPoint(0.50f, 0.74f)
        )
        return listOf(
            ArtworkRegion(1, "Evergreen Ring", 30f, RegionPathDefinition.MultiShape(ring, NormalizedPoint(0.50f, 0.24f))),
            ArtworkRegion(2, "Winter Berries", 12f, RegionPathDefinition.MultiShape(berries, NormalizedPoint(0.74f, 0.56f))),
            ArtworkRegion(3, "Ribbon Bow", 14f, bow),
            ArtworkRegion(4, "Center Glow", 12f, RegionPathDefinition.Circle(0.50f, 0.50f, 0.14f)),
            ArtworkRegion(5, "Cream Door", 32f, fullBackground(), isBackground = true),
        )
    }

    private val templates: List<DailyTemplate> = listOf(
        DailyTemplate("Nordic Snowflake", snowflakeRegions(), listOf(YarnColor.BLUE, YarnColor.CREAM, YarnColor.TEAL, YarnColor.YELLOW, YarnColor.PURPLE), 4),
        DailyTemplate("Hearth Lantern", lanternRegions(), listOf(YarnColor.BROWN, YarnColor.RED, YarnColor.ORANGE, YarnColor.YELLOW, YarnColor.CREAM, YarnColor.PURPLE), 4),
        DailyTemplate("Alpine Pine", alpinePineRegions(), listOf(YarnColor.GREEN, YarnColor.TEAL, YarnColor.GREEN, YarnColor.BROWN, YarnColor.YELLOW, YarnColor.BLUE), 4),
        DailyTemplate("Moonlit Crescent", crescentMoonRegions(), listOf(YarnColor.YELLOW, YarnColor.CREAM, YarnColor.ORANGE, YarnColor.BLUE, YarnColor.PURPLE), 4),
        DailyTemplate("Autumn Acorn", acornRegions(), listOf(YarnColor.BROWN, YarnColor.ORANGE, YarnColor.CREAM, YarnColor.GREEN, YarnColor.YELLOW), 4),
        DailyTemplate("Paper Crane", craneRegions(), listOf(YarnColor.PINK, YarnColor.PURPLE, YarnColor.CREAM, YarnColor.TEAL, YarnColor.BLUE), 4),
        DailyTemplate("Woven Wreath", wreathRegions(), listOf(YarnColor.GREEN, YarnColor.RED, YarnColor.PINK, YarnColor.YELLOW, YarnColor.CREAM), 4),
    )

    fun buildDailyPuzzle(epochDay: Long = currentEpochDay()): LevelData {
        val idx = ((epochDay % templates.size) + templates.size).toInt() % templates.size
        val template = templates[idx]
        val palette = ensureDistinctPalette(template.palette)

        val pool = mutableListOf<YarnColor>()
        palette.forEach { color -> repeat(3) { pool.add(color) } }
        val rng = Random(epochDay * 7919L + 101L)
        pool.shuffle(rng)
        // Anti-cluster pass so matching spools stay nicely separated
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
        val mysteryIndices = pool.indices.toMutableList()
            .also { it.shuffle(Random(epochDay * 313L + 19L)) }
            .take(template.mysteryCount)
            .toSet()

        val counts = IntArray(4)
        val yarnItems = pool.mapIndexed { i, color ->
            val shelfIdx = i % 4
            val slotIdx = counts[shelfIdx]++
            YarnItemData(
                id = DAILY_LEVEL_ID * 10 + i + 1,
                color = color,
                shelfIndex = shelfIdx,
                slotIndex = slotIdx,
                isMystery = i in mysteryIndices
            )
        }

        return LevelData(
            id = DAILY_LEVEL_ID,
            name = template.name,
            difficultyLabel = "Daily",
            regions = template.regions,
            yarnItems = yarnItems,
            recommendedSequence = palette,
            coinReward = DAILY_COIN_REWARD,
            storageCapacity = 5,
            timeLimitSeconds = 85
        )
    }

    /**
     * Guarantees every region uses a distinct color in recommendedSequence for crisp tests & palette variety.
     */
    private fun ensureDistinctPalette(raw: List<YarnColor>): List<YarnColor> {
        val result = mutableListOf<YarnColor>()
        val all = YarnColor.entries
        raw.forEach { candidate ->
            if (candidate !in result) {
                result.add(candidate)
            } else {
                result.add(all.first { it !in result })
            }
        }
        return result
    }
}
