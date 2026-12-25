package com.gdevs.settleup

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gdevs.settleup.data.LocalGroupRepository
import com.gdevs.settleup.model.ExpenseGroup
import com.gdevs.settleup.model.Payment
import com.gdevs.settleup.model.Person

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.gdevs.settleup", appContext.packageName)
    }

    @Test
    fun groupsAndPaymentsSurviveRepositoryRecreation() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        val preferences = appContext.getSharedPreferences("settle_up_local_data", 0)
        preferences.edit().clear().commit()
        try {
            val savedGroups = listOf(
                ExpenseGroup(
                    id = "trip",
                    name = "Weekend trip",
                    createdAt = 123L,
                    tripDurationDays = 2,
                    tripStartDateMillis = 456L,
                    dailySummaries = mapOf(1 to "Day 1 summary"),
                    members = listOf(
                        Person(
                            id = "alice",
                            name = "Alice",
                            payments = mutableListOf(
                                Payment(
                                    id = 456L,
                                    amount = 125.5,
                                    description = "Lunch",
                                    tripDay = 1
                                )
                            )
                        )
                    )
                )
            )

            assertTrue(LocalGroupRepository(appContext).saveGroups(savedGroups))
            assertEquals(savedGroups, LocalGroupRepository(appContext).loadGroups())
        } finally {
            preferences.edit().clear().commit()
        }
    }

    @Test
    fun existingGroupDataLoadsWithoutTripFields() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        val preferences = appContext.getSharedPreferences("settle_up_local_data", 0)
        preferences.edit().putString(
            "expense_groups",
            """[{"id":"old","name":"Old group","createdAt":1,"members":[{"id":"member","name":"Sam","payments":[{"id":2,"amount":40.0}]}]}]"""
        ).commit()
        try {
            val group = LocalGroupRepository(appContext).loadGroups().single()

            assertNull(group.tripDurationDays)
            assertNull(group.tripStartDateMillis)
            assertTrue(group.dailySummaries.isEmpty())
            assertEquals("", group.members.single().payments.single().description)
            assertNull(group.members.single().payments.single().tripDay)
        } finally {
            preferences.edit().clear().commit()
        }
    }
}