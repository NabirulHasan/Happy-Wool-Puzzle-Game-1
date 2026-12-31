package com.example

import com.example.happywool.data.LevelRepository
import com.example.happywool.data.LevelValidationResult
import com.example.happywool.data.LevelValidator
import com.example.happywool.game.ArtworkEngine
import com.example.happywool.game.MatchEngine
import com.example.happywool.game.MatchResult
import com.example.happywool.game.RewardEngine
import com.example.happywool.model.YarnColor
import com.example.happywool.model.YarnItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HappyWoolEngineTest {

    private val repo = LevelRepository()
    private val matchEngine = MatchEngine(maxStorageCapacity = 6)
    private val artworkEngine = ArtworkEngine()
    private val rewardEngine = RewardEngine()

    @Test
    fun allOneHundredLevels_passStrictValidation() {
        val levels = repo.getAllLevels()
        assertEquals(100, levels.size)
        levels.forEach { level ->
            val result = LevelValidator.validate(level)
            assertTrue(
                "Level ${level.id} (${level.name}) failed validation: $result",
                result is LevelValidationResult.Valid
            )
        }
    }

    @Test
    fun level1_exactProgression_0_25_55_80_100() {
        val level1 = repo.getLevel(1)!!
        assertEquals("Kitten & Flower", level1.name)
        var regions = artworkEngine.initializeRegions(level1)
        assertEquals(0f, artworkEngine.calculateProgress(regions), 0.001f)

        val step1 = artworkEngine.applyYarnColor(YarnColor.PINK, regions)
        regions = step1.updatedRegions
        assertEquals(25f, step1.progressPercent, 0.01f)
        assertEquals(YarnColor.PINK, regions[0].assignedColor)
        assertFalse(step1.isComplete)

        val step2 = artworkEngine.applyYarnColor(YarnColor.ORANGE, regions)
        regions = step2.updatedRegions
        assertEquals(55f, step2.progressPercent, 0.01f)
        assertEquals(YarnColor.ORANGE, regions[1].assignedColor)
        assertFalse(step2.isComplete)

        val step3 = artworkEngine.applyYarnColor(YarnColor.GREEN, regions)
        regions = step3.updatedRegions
        assertEquals(80f, step3.progressPercent, 0.01f)
        assertEquals(YarnColor.GREEN, regions[2].assignedColor)
        assertFalse(step3.isComplete)

        val step4 = artworkEngine.applyYarnColor(YarnColor.YELLOW, regions)
        regions = step4.updatedRegions
        assertEquals(100f, step4.progressPercent, 0.01f)
        assertEquals(YarnColor.YELLOW, regions[3].assignedColor)
        assertTrue(step4.isComplete)
    }

    @Test
    fun matchEngine_rejectsMixedTriple_andMatchesThreeIdentical() {
        val items = listOf(
            YarnItem(1, YarnColor.YELLOW, 0, 0),
            YarnItem(2, YarnColor.BLUE, 0, 1),
            YarnItem(3, YarnColor.YELLOW, 0, 2),
            YarnItem(4, YarnColor.YELLOW, 1, 0),
        )
        val r1 = matchEngine.selectShelfItem(1, items, emptyList()) as MatchResult.Stored
        val r2 = matchEngine.selectShelfItem(2, r1.updatedShelf, r1.updatedStorage) as MatchResult.Stored
        assertEquals(2, r2.updatedStorage.size)

        // Third tap is Yellow (only 2 yellow + 1 blue in storage -> NOT a match)
        val r3 = matchEngine.selectShelfItem(3, r2.updatedShelf, r2.updatedStorage) as MatchResult.Stored
        assertEquals(3, r3.updatedStorage.size)

        // Fourth tap is Yellow (completes 3 Yellows -> MATCH!)
        val r4 = matchEngine.selectShelfItem(4, r3.updatedShelf, r3.updatedStorage)
        assertTrue(r4 is MatchResult.TripleMatched)
        val matched = r4 as MatchResult.TripleMatched
        assertEquals(YarnColor.YELLOW, matched.color)
        assertEquals(3, matched.matchedItems.size)
        // Blue remains in storage
        assertEquals(1, matched.updatedStorage.size)
        assertEquals(YarnColor.BLUE, matched.updatedStorage[0].color)
    }

    @Test
    fun matchEngine_storageFull_blocksUnmatchedItem_butAllowsCompletingTriple() {
        val storage = listOf(
            YarnItem(1, YarnColor.RED, 0, 0, isInStorage = true),
            YarnItem(2, YarnColor.RED, 0, 1, isInStorage = true),
            YarnItem(3, YarnColor.BLUE, 0, 2, isInStorage = true),
            YarnItem(4, YarnColor.GREEN, 1, 0, isInStorage = true),
            YarnItem(5, YarnColor.PINK, 1, 1, isInStorage = true),
            YarnItem(6, YarnColor.PURPLE, 1, 2, isInStorage = true),
        )
        val shelf = listOf(
            YarnItem(7, YarnColor.TEAL, 2, 0),
            YarnItem(8, YarnColor.RED, 2, 1),
        )
        val blocked = matchEngine.selectShelfItem(7, shelf, storage)
        assertTrue(blocked is MatchResult.StorageFull)

        val allowed = matchEngine.selectShelfItem(8, shelf, storage)
        assertTrue(allowed is MatchResult.TripleMatched)
    }

    @Test
    fun allTenLevels_canBeClearedTo100Percent() {
        repo.getAllLevels().forEach { level ->
            var shelf = level.yarnItems.map { YarnItem.fromData(it) }
            var storage = emptyList<YarnItem>()
            var regions = artworkEngine.initializeRegions(level)
            var matches = 0

            // Strategy: pick colors in triples directly from shelf (guaranteed valid play)
            val colorOrder = level.recommendedSequence
            colorOrder.forEach { color ->
                val targetIds = shelf.filter { it.color == color }.map { it.id }
                assertEquals(3, targetIds.size)
                targetIds.forEach { id ->
                    when (val res = matchEngine.selectShelfItem(id, shelf, storage)) {
                        is MatchResult.Stored -> {
                            shelf = res.updatedShelf
                            storage = res.updatedStorage
                        }
                        is MatchResult.TripleMatched -> {
                            shelf = res.updatedShelf
                            storage = res.updatedStorage
                            matches++
                            val out = artworkEngine.applyYarnColor(res.color, regions)
                            regions = out.updatedRegions
                        }
                        else -> throw AssertionError("Unexpected result $res in level ${level.id}")
                    }
                }
            }
            assertEquals(0, shelf.size)
            assertEquals(0, storage.size)
            assertEquals(level.regions.size, matches)
            assertEquals(100f, artworkEngine.calculateProgress(regions), 0.01f)
            assertTrue(regions.all { it.completed })
        }
    }

    @Test
    fun rewardEngine_calculatesTripleBonusExtraCoins() {
        val level1 = repo.getLevel(1)!!
        assertEquals(800, rewardEngine.baseCoinReward(level1))
        assertEquals(1600, rewardEngine.extraBonusCoins(level1, multiplier = 3))
    }

    @Test
    fun matchEngine_isDeadlocked_detectsFullRailWithNoMatch() {
        val stuckStorage = listOf(
            YarnItem(1, YarnColor.RED, 0, 0, isInStorage = true),
            YarnItem(2, YarnColor.BLUE, 0, 1, isInStorage = true),
            YarnItem(3, YarnColor.GREEN, 0, 2, isInStorage = true),
            YarnItem(4, YarnColor.PINK, 1, 0, isInStorage = true),
        )
        val shelf = listOf(
            YarnItem(5, YarnColor.YELLOW, 1, 1),
            YarnItem(6, YarnColor.RED, 1, 2),
        )
        assertTrue(matchEngine.isDeadlocked(shelf, stuckStorage, capacity = 4))

        val recoverableStorage = listOf(
            YarnItem(1, YarnColor.RED, 0, 0, isInStorage = true),
            YarnItem(2, YarnColor.RED, 0, 1, isInStorage = true),
            YarnItem(3, YarnColor.GREEN, 0, 2, isInStorage = true),
            YarnItem(4, YarnColor.PINK, 1, 0, isInStorage = true),
        )
        assertFalse(matchEngine.isDeadlocked(shelf, recoverableStorage, capacity = 4))
    }

    @Test
    fun harderLevels_haveTighterRailCapacityAndTimers() {
        val level1 = repo.getLevel(1)!!
        val level5 = repo.getLevel(5)!!
        val level9 = repo.getLevel(9)!!
        val level80 = repo.getLevel(80)!!

        assertEquals(6, level1.storageCapacity)
        assertEquals(0, level1.timeLimitSeconds)
        assertEquals(5, level5.storageCapacity)
        assertTrue(level5.timeLimitSeconds > 0)
        assertEquals(4, level9.storageCapacity)
        assertTrue(level9.timeLimitSeconds < level5.timeLimitSeconds)
        assertEquals(4, level80.storageCapacity)
        assertTrue(level80.yarnItems.any { it.isMystery })
    }

    @Test
    fun dailyPuzzle_allSevenDaysValidateAndRotateUniquePatterns() {
        val names = mutableSetOf<String>()
        val baseDay = 20_500L
        for (offset in 0L until 7L) {
            val daily = com.example.happywool.data.DailyPuzzleProvider.buildDailyPuzzle(baseDay + offset)
            val validation = LevelValidator.validate(daily)
            assertTrue("Daily pattern ${daily.name} failed validation: $validation", validation is LevelValidationResult.Valid)
            assertEquals(com.example.happywool.data.DailyPuzzleProvider.DAILY_COIN_REWARD, daily.coinReward)
            assertTrue(daily.timeLimitSeconds > 0)
            names.add(daily.name)
        }
        assertEquals(7, names.size)
        val resetMs = com.example.happywool.data.DailyPuzzleProvider.millisUntilNextReset()
        assertTrue(resetMs in 1L..86_400_000L)
    }

    @Test
    fun uniqueLevels_allHundredHaveDistinctNamesAndScaleHarder() {
        val levels = repo.getAllLevels()
        assertEquals(100, levels.size)
        val uniqueNames = levels.map { it.name }.toSet()
        assertEquals("Expected all 100 levels to have unique names", 100, uniqueNames.size)

        val lv11 = repo.getLevel(11)!!
        val lv50 = repo.getLevel(50)!!
        val lv90 = repo.getLevel(90)!!
        assertTrue("Expected Lv50 (${lv50.regions.size}) harder than Lv11 (${lv11.regions.size})", lv50.regions.size > lv11.regions.size)
        assertTrue("Expected Lv90 (${lv90.regions.size}) harder than Lv50 (${lv50.regions.size})", lv90.regions.size > lv50.regions.size)
        assertTrue("Expected Lv90 timer tighter than Lv11", lv90.timeLimitSeconds < lv11.timeLimitSeconds)
    }
}
