package com.example.happywool.model

import androidx.compose.runtime.Immutable

@Immutable
data class YarnItemData(
    val id: Int,
    val color: YarnColor,
    val shelfIndex: Int,
    val slotIndex: Int,
    val isMystery: Boolean = false
)

@Immutable
data class YarnItem(
    val id: Int,
    val color: YarnColor,
    val shelfIndex: Int,
    val slotIndex: Int,
    val isInStorage: Boolean = false,
    val isRemoved: Boolean = false,
    val isMystery: Boolean = false
) {
    companion object {
        fun fromData(data: YarnItemData): YarnItem = YarnItem(
            id = data.id,
            color = data.color,
            shelfIndex = data.shelfIndex,
            slotIndex = data.slotIndex,
            isMystery = data.isMystery
        )
    }
}
