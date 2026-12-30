package com.example.happywool.game

import com.example.happywool.model.YarnColor
import com.example.happywool.model.YarnItem

sealed class MatchResult {
    data class Stored(
        val item: YarnItem,
        val updatedShelf: List<YarnItem>,
        val updatedStorage: List<YarnItem>
    ) : MatchResult()

    data class TripleMatched(
        val color: YarnColor,
        val matchedItems: List<YarnItem>,
        val updatedShelf: List<YarnItem>,
        val updatedStorage: List<YarnItem>
    ) : MatchResult()

    data object StorageFull : MatchResult()
    data object InvalidMove : MatchResult()
}

class MatchEngine(private val maxStorageCapacity: Int = 6) {

    fun selectShelfItem(
        itemId: Int,
        shelfItems: List<YarnItem>,
        storageItems: List<YarnItem>,
        capacity: Int = maxStorageCapacity
    ): MatchResult {
        val target = shelfItems.firstOrNull { it.id == itemId && !it.isRemoved }
            ?: return MatchResult.InvalidMove

        val sameInStorage = storageItems.filter { it.color == target.color && !it.isRemoved }
        if (sameInStorage.size >= 2) {
            // Completing a triple immediately with 2 already in storage (safe even if storage is full)
            val matchedFromStorage = sameInStorage.take(2)
            val matchedIds = matchedFromStorage.map { it.id }.toSet()
            val updatedShelf = shelfItems.filterNot { it.id == target.id }
            val updatedStorage = storageItems.filterNot { it.id in matchedIds }
            return MatchResult.TripleMatched(
                color = target.color,
                matchedItems = matchedFromStorage + target,
                updatedShelf = updatedShelf,
                updatedStorage = updatedStorage
            )
        }

        // Check if storage has room to hold the unmatched yarn
        if (storageItems.size >= capacity) {
            return MatchResult.StorageFull
        }

        val moved = target.copy(isInStorage = true, isMystery = false)
        val updatedShelf = shelfItems.filterNot { it.id == target.id }
        val updatedStorage = storageItems + moved

        // Defensive check: if storage now contains 3 of the same color, trigger a real triple match
        val tripleInStorage = updatedStorage
            .groupBy { it.color }
            .entries
            .firstOrNull { it.value.size >= 3 }

        if (tripleInStorage != null) {
            val matched = tripleInStorage.value.take(3)
            val matchedIds = matched.map { it.id }.toSet()
            return MatchResult.TripleMatched(
                color = tripleInStorage.key,
                matchedItems = matched,
                updatedShelf = updatedShelf,
                updatedStorage = updatedStorage.filterNot { it.id in matchedIds }
            )
        }

        return MatchResult.Stored(
            item = moved,
            updatedShelf = updatedShelf,
            updatedStorage = updatedStorage
        )
    }

    /**
     * True when holding rail is completely full and no reachable front shelf spool can finish a pair in storage.
     */
    fun isDeadlocked(
        shelfItems: List<YarnItem>,
        storageItems: List<YarnItem>,
        capacity: Int = maxStorageCapacity,
        shelfColumnCount: Int = 6
    ): Boolean {
        val activeStorage = storageItems.filter { !it.isRemoved }
        if (activeStorage.size < capacity) return false
        val pairColors = activeStorage
            .groupingBy { it.color }
            .eachCount()
            .filterValues { it >= 2 }
            .keys
        if (pairColors.isEmpty()) return true
        val activeShelf = shelfItems.filter { !it.isRemoved }
        if (activeShelf.isEmpty()) return false
        val reachableFrontItems = if (shelfColumnCount > 0) {
            activeShelf
                .sortedBy { it.id }
                .groupBy { it.id.mod(shelfColumnCount) }
                .values
                .mapNotNull { it.firstOrNull() }
        } else {
            activeShelf
        }
        return reachableFrontItems.none { it.color in pairColors }
    }

    fun checkForPendingTriple(storageItems: List<YarnItem>): Pair<YarnColor, List<YarnItem>>? {
        val entry = storageItems
            .filter { !it.isRemoved }
            .groupBy { it.color }
            .entries
            .firstOrNull { it.value.size >= 3 }
            ?: return null
        return entry.key to entry.value.take(3)
    }
}
