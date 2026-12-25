package com.gdevs.settleup

import com.gdevs.settleup.data.formatTripDaySummary
import com.gdevs.settleup.data.PasswordHasher
import com.gdevs.settleup.calculate.calculateSettlements
import com.gdevs.settleup.data.currentTripDay
import com.gdevs.settleup.data.startOfLocalDay
import com.gdevs.settleup.data.tripDayDateMillis
import com.gdevs.settleup.model.ExpenseGroup
import com.gdevs.settleup.model.Payment
import com.gdevs.settleup.model.Person
import org.junit.Test

import org.junit.Assert.*
import java.util.Calendar

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun tripDaySummaryIncludesExpenseDetailsAndDailyTotals() {
        val group = ExpenseGroup(
            name = "Lake trip",
            members = listOf(
                Person(
                    name = "Maya",
                    payments = mutableListOf(
                        Payment(amount = 120.0, description = "Lunch", tripDay = 1),
                        Payment(amount = 50.0, description = "Snacks", tripDay = 2)
                    )
                ),
                Person(
                    name = "Arun",
                    payments = mutableListOf(
                        Payment(amount = 80.0, description = "Taxi", tripDay = 1)
                    )
                )
            )
        )

        val summary = formatTripDaySummary(group, 1, "June 10, 2026")

        assertTrue(summary.contains("Day 1 — June 10, 2026"))
        assertTrue(summary.contains("Maya paid ₹120.00 for Lunch"))
        assertTrue(summary.contains("Arun paid ₹80.00 for Taxi"))
        assertTrue(summary.contains("TOTAL SPENT: ₹200.00"))
        assertTrue(summary.contains("Maya: ₹120.00"))
        assertFalse(summary.contains("Snacks"))
    }

    @Test
    fun tripDatesAdvanceByLocalCalendarDays() {
        val start = Calendar.getInstance().apply {
            set(2026, Calendar.JUNE, 10, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val startOfDay = startOfLocalDay(start)
        val secondDay = tripDayDateMillis(startOfDay, 2)

        assertEquals(2, currentTripDay(startOfDay, 3, secondDay + 12 * 60 * 60 * 1000))
    }

    @Test
    fun passwordHashesAreSaltedAndOnlyMatchTheOriginalSecret() {
        val firstHash = PasswordHasher.hash("correct horse")
        val secondHash = PasswordHasher.hash("correct horse")

        assertNotEquals(firstHash, secondHash)
        assertTrue(PasswordHasher.verify("correct horse", firstHash))
        assertFalse(PasswordHasher.verify("incorrect horse", firstHash))
        assertFalse(PasswordHasher.verify("correct horse", "invalid"))
    }

    @Test
    fun tripSettlementCanBeScopedToOneDayOrTheEntireTrip() {
        val people = listOf(
            Person(
                name = "Maya",
                payments = mutableListOf(
                    Payment(amount = 100.0, tripDay = 1),
                    Payment(amount = 100.0, tripDay = 2)
                )
            ),
            Person(
                name = "Arun",
                payments = mutableListOf(Payment(amount = 50.0, tripDay = 1))
            )
        )

        val daySettlement = calculateSettlements(people, tripDay = 1)
        val emptyDaySettlement = calculateSettlements(people, tripDay = 3)
        val finalSettlement = calculateSettlements(people)

        assertEquals(0.0, emptyDaySettlement.fairShare, 0.001)
        assertTrue(emptyDaySettlement.transactions.isEmpty())
        assertEquals(75.0, daySettlement.fairShare, 0.001)
        assertEquals("Arun", daySettlement.transactions.single().from)
        assertEquals("Maya", daySettlement.transactions.single().to)
        assertEquals(25.0, daySettlement.transactions.single().amount, 0.001)
        assertEquals(125.0, finalSettlement.fairShare, 0.001)
        assertEquals(75.0, finalSettlement.transactions.single().amount, 0.001)
    }
}