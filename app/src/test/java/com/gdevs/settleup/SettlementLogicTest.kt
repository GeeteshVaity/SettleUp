package com.gdevs.settleup

import com.gdevs.settleup.calculate.calculateSettlements
import com.gdevs.settleup.model.Payment
import com.gdevs.settleup.model.Person
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettlementLogicTest {
    @Test
    fun sixMemberExampleKeepsExpensePayersAndExplainsMutualOffset() {
        val people = listOf(
            Person(
                name = "Stark",
                payments = mutableListOf(
                    Payment(id = 1, amount = 600.0, description = "Shawarma")
                )
            ),
            Person(
                name = "Steve",
                payments = mutableListOf(
                    Payment(id = 2, amount = 200.0, description = "Travel")
                )
            ),
            Person(name = "Thor"),
            Person(name = "Natasha"),
            Person(name = "Bruce"),
            Person(name = "Clint")
        )

        val result = calculateSettlements(people)

        assertEquals(80_000L, result.totalExpensesPaise)
        assertEquals(133.333333, result.fairShare, 0.000001)
        assertEquals(6, result.expenseAllocations.count { it.paymentId == 2L })
        assertEquals(
            20_000L,
            result.expenseAllocations.filter { it.paymentId == 2L }.sumOf { it.amountPaise }
        )

        val cancellation = result.cancellations.single()
        assertEquals("Stark", cancellation.firstPerson)
        assertEquals("Steve", cancellation.secondPerson)
        assertEquals(3_333L, cancellation.cancelledAmountPaise)
        assertEquals("Steve", cancellation.finalFrom)
        assertEquals("Stark", cancellation.finalTo)
        assertEquals(6_667L, cancellation.finalAmountPaise)

        val adjustedTransfer = result.transactions.single {
            it.from == "Steve" && it.to == "Stark"
        }
        assertEquals(6_667L, adjustedTransfer.amountPaise)
        assertEquals("Shawarma", adjustedTransfer.breakdown.single().description)
        assertEquals(10_000L, adjustedTransfer.breakdown.single().originalAmountPaise)
        assertEquals(3_333L, adjustedTransfer.breakdown.single().offsetPaise)
        assertEquals("Travel", adjustedTransfer.adjustments.single().description)

        listOf("Thor", "Natasha", "Bruce", "Clint").forEach { member ->
            assertTrue(
                result.transactions.any {
                    it.from == member && it.to == "Stark" && it.amountPaise == 10_000L
                }
            )
            val travelTransfer = result.transactions.single {
                it.from == member && it.to == "Steve"
            }
            assertTrue(travelTransfer.amountPaise == 3_333L || travelTransfer.amountPaise == 3_334L)
        }
        assertTrue(result.transactions.all { it.from != it.to && it.amountPaise > 0L })
    }

    @Test
    fun leftoverPaiseAreDistributedFromThePayerAndIncludeTheirShare() {
        val result = calculateSettlements(
            listOf(
                Person(name = "A"),
                Person(
                    name = "B",
                    payments = mutableListOf(
                        Payment(id = 10, amount = 1.0, description = "Snack")
                    )
                ),
                Person(name = "C")
            )
        )

        assertEquals(
            listOf(33L, 34L, 33L),
            result.expenseAllocations.map { it.amountPaise }
        )
        assertEquals(100L, result.expenseAllocations.sumOf { it.amountPaise })
        assertEquals(0, result.originalDebts.count { it.fromPersonId == it.toPersonId })
    }

    @Test
    fun mutualDebtsCancelOnlyForTheSamePairAndKeepExpenseReasons() {
        val result = calculateSettlements(
            listOf(
                Person(
                    name = "Alice",
                    payments = mutableListOf(
                        Payment(id = 11, amount = 100.0, description = "Meal")
                    )
                ),
                Person(
                    name = "Blair",
                    payments = mutableListOf(
                        Payment(id = 12, amount = 50.0, description = "Taxi")
                    )
                )
            )
        )

        val cancellation = result.cancellations.single()
        assertEquals(2_500L, cancellation.cancelledAmountPaise)
        assertEquals("Blair", cancellation.finalFrom)
        assertEquals("Alice", cancellation.finalTo)
        assertEquals(2_500L, result.transactions.single().amountPaise)
        assertEquals("Meal", result.transactions.single().breakdown.single().description)
        assertEquals("Taxi", result.transactions.single().adjustments.single().description)
    }

    @Test
    fun oneWayDebtsRemainDirectAndHaveNoCancellation() {
        val result = calculateSettlements(
            listOf(
                Person(
                    name = "Alice",
                    payments = mutableListOf(
                        Payment(id = 13, amount = 100.0, description = "Dinner")
                    )
                ),
                Person(name = "Blair")
            )
        )

        assertTrue(result.cancellations.isEmpty())
        assertEquals(1, result.transactions.size)
        assertEquals("Blair", result.transactions.single().from)
        assertEquals("Alice", result.transactions.single().to)
        assertEquals(5_000L, result.transactions.single().amountPaise)
    }

    @Test
    fun emptyGroupReturnsAnEmptySettlement() {
        val result = calculateSettlements(emptyList())

        assertEquals(0.0, result.fairShare, 0.0)
        assertEquals(0L, result.totalExpensesPaise)
        assertTrue(result.expenseAllocations.isEmpty())
        assertTrue(result.originalDebts.isEmpty())
        assertTrue(result.cancellations.isEmpty())
        assertTrue(result.transactions.isEmpty())
    }

    @Test
    fun equalContributionsNeedNoFinalTransfers() {
        val result = calculateSettlements(
            listOf(
                Person(
                    name = "Alice",
                    payments = mutableListOf(
                        Payment(id = 14, amount = 100.0, description = "Dinner")
                    )
                ),
                Person(
                    name = "Blair",
                    payments = mutableListOf(
                        Payment(id = 15, amount = 100.0, description = "Tickets")
                    )
                )
            )
        )

        assertEquals(100.0, result.fairShare, 0.0)
        assertTrue(result.transactions.isEmpty())
        assertEquals(1, result.cancellations.size)
        assertEquals(5_000L, result.cancellations.single().cancelledAmountPaise)
        assertEquals(0L, result.cancellations.single().finalAmountPaise)
    }

    @Test
    fun tripDayFilterKeepsOnlyThatDaysExpenseDebts() {
        val people = listOf(
            Person(
                name = "Maya",
                payments = mutableListOf(
                    Payment(id = 16, amount = 100.0, description = "Lunch", tripDay = 1),
                    Payment(id = 17, amount = 40.0, description = "Museum", tripDay = 2)
                )
            ),
            Person(
                name = "Arun",
                payments = mutableListOf(
                    Payment(id = 18, amount = 60.0, description = "Taxi", tripDay = 1)
                )
            )
        )

        val dayOne = calculateSettlements(people, tripDay = 1)
        val dayTwo = calculateSettlements(people, tripDay = 2)
        val wholeTrip = calculateSettlements(people)

        assertEquals(16_000L, dayOne.totalExpensesPaise)
        assertEquals(setOf("Lunch", "Taxi"), dayOne.originalDebts.map { it.description }.toSet())
        assertEquals(2_000L, dayOne.transactions.single().amountPaise)
        assertEquals(2_000L, dayTwo.transactions.single().amountPaise)
        assertEquals(20_000L, wholeTrip.totalExpensesPaise)
        assertEquals(4_000L, wholeTrip.transactions.single().amountPaise)
        assertFalse(dayOne.originalDebts.any { it.description == "Museum" })
    }
}
