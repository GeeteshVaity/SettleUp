package com.gdevs.settleup.data

import android.content.Context
import com.gdevs.settleup.model.ExpenseGroup
import com.gdevs.settleup.model.Payment
import com.gdevs.settleup.model.Person
import com.gdevs.settleup.model.SettledTransfer
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class LocalGroupRepository(context: Context) {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    @Throws(JSONException::class)
    fun loadGroups(): List<ExpenseGroup> {
        val savedData = preferences.getString(GROUPS_KEY, null) ?: return emptyList()
        val groupsJson = JSONArray(savedData)
        return buildList {
            for (groupIndex in 0 until groupsJson.length()) {
                val groupJson = groupsJson.getJSONObject(groupIndex)
                val membersJson = groupJson.getJSONArray("members")
                val members = buildList {
                    for (memberIndex in 0 until membersJson.length()) {
                        val memberJson = membersJson.getJSONObject(memberIndex)
                        val paymentsJson = memberJson.getJSONArray("payments")
                        val payments = buildList {
                            for (paymentIndex in 0 until paymentsJson.length()) {
                                val paymentJson = paymentsJson.getJSONObject(paymentIndex)
                                add(
                                    Payment(
                                        id = paymentJson.getLong("id"),
                                        amount = paymentJson.getDouble("amount"),
                                        description = paymentJson.optString("description", ""),
                                        tripDay = if (paymentJson.has("tripDay")) {
                                            paymentJson.getInt("tripDay")
                                        } else {
                                            null
                                        },
                                        participantIds = paymentJson
                                            .optJSONArray("participantIds")
                                            ?.let { idsJson ->
                                                buildList {
                                                    for (idIndex in 0 until idsJson.length()) {
                                                        add(idsJson.getString(idIndex))
                                                    }
                                                }
                                            } ?: emptyList()
                                    )
                                )
                            }
                        }
                        add(
                            Person(
                                id = memberJson.getString("id"),
                                name = memberJson.getString("name"),
                                payments = payments.toMutableList()
                            )
                        )
                    }
                }
                add(
                    ExpenseGroup(
                        id = groupJson.getString("id"),
                        name = groupJson.getString("name"),
                        createdAt = groupJson.getLong("createdAt"),
                        members = members,
                        tripDurationDays = groupJson.optInt("tripDurationDays")
                            .takeIf { it > 0 },
                        tripStartDateMillis = if (groupJson.has("tripStartDateMillis")) {
                            groupJson.getLong("tripStartDateMillis")
                        } else {
                            null
                        },
                        dailySummaries = groupJson.optJSONObject("dailySummaries")
                            ?.let { summariesJson ->
                                buildMap {
                                    val keys = summariesJson.keys()
                                    while (keys.hasNext()) {
                                        val day = keys.next().toIntOrNull() ?: continue
                                        put(day, summariesJson.getString(day.toString()))
                                    }
                                }
                            } ?: emptyMap(),
                        settledTransfers = groupJson.optJSONArray("settledTransfers")?.let { transfersJson ->
                            buildList {
                                for (transferIndex in 0 until transfersJson.length()) {
                                    val transferJson = transfersJson.getJSONObject(transferIndex)
                                    add(
                                        SettledTransfer(
                                            scopeDay = if (
                                                transferJson.has("scopeDay") &&
                                                !transferJson.isNull("scopeDay")
                                            ) {
                                                transferJson.getInt("scopeDay")
                                            } else {
                                                null
                                            },
                                            from = transferJson.getString("from"),
                                            to = transferJson.getString("to"),
                                            amountPaise = transferJson.getLong("amountPaise"),
                                            settledAt = transferJson.optLong("settledAt", 0L)
                                        )
                                    )
                                }
                            }
                        } ?: emptyList()
                    )
                )
            }
        }
    }

    fun saveGroups(groups: List<ExpenseGroup>): Boolean {
        val groupsJson = JSONArray()
        groups.forEach { group ->
            val membersJson = JSONArray()
            group.members.forEach { member ->
                val paymentsJson = JSONArray()
                member.payments.forEach { payment ->
                    paymentsJson.put(
                        JSONObject()
                            .put("id", payment.id)
                            .put("amount", payment.amount)
                            .put("description", payment.description)
                            .apply {
                                payment.tripDay?.let { put("tripDay", it) }
                                if (payment.participantIds.isNotEmpty()) {
                                    put("participantIds", JSONArray(payment.participantIds))
                                }
                            }
                    )
                }
                membersJson.put(
                    JSONObject()
                        .put("id", member.id)
                        .put("name", member.name)
                        .put("payments", paymentsJson)
                )
            }
            val groupJson = JSONObject()
                    .put("id", group.id)
                    .put("name", group.name)
                    .put("createdAt", group.createdAt)
                    .put("members", membersJson)
            group.tripDurationDays?.let { groupJson.put("tripDurationDays", it) }
            group.tripStartDateMillis?.let { groupJson.put("tripStartDateMillis", it) }
            val summariesJson = JSONObject()
            group.dailySummaries.forEach { (day, summary) ->
                summariesJson.put(day.toString(), summary)
            }
            groupJson.put("dailySummaries", summariesJson)
            val settledJson = JSONArray()
            group.settledTransfers.forEach { transfer ->
                val transferJson = JSONObject()
                    .put("from", transfer.from)
                    .put("to", transfer.to)
                    .put("amountPaise", transfer.amountPaise)
                    .put("settledAt", transfer.settledAt)
                // Only save scopeDay when it has a value, so old and new data load safely.
                transfer.scopeDay?.let { transferJson.put("scopeDay", it) }
                settledJson.put(transferJson)
            }
            groupJson.put("settledTransfers", settledJson)
            groupsJson.put(groupJson)
        }
        // apply() saves in the background so the screen never waits for disk writes.
        preferences.edit().putString(GROUPS_KEY, groupsJson.toString()).apply()
        return true
    }

    private companion object {
        const val PREFERENCES_NAME = "settle_up_local_data"
        const val GROUPS_KEY = "expense_groups"
    }
}
