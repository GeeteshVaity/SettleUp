package com.gdevs.settleup

import com.gdevs.settleup.screens.cancellationListKey
import com.gdevs.settleup.screens.transferListKey
import org.junit.Assert.assertNotEquals
import org.junit.Test

class SettlementListKeyTest {
    @Test
    fun cancellationAndTransferRowsHaveDistinctKeysForTheSamePair() {
        assertNotEquals(
            cancellationListKey(0, "Alice", "Blair"),
            transferListKey(0, "Alice", "Blair")
        )
    }

    @Test
    fun sameNamedPairsHaveDistinctKeysAtDifferentPositions() {
        assertNotEquals(
            cancellationListKey(0, "Alice", "Blair"),
            cancellationListKey(1, "Alice", "Blair")
        )
        assertNotEquals(
            transferListKey(0, "Alice", "Blair"),
            transferListKey(1, "Alice", "Blair")
        )
    }
}
