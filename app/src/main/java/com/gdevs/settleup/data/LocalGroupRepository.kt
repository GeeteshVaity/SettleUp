package com.gdevs.settleup.data

import android.content.Context
import com.gdevs.settleup.model.ExpenseGroup
import com.gdevs.settleup.model.Payment
import com.gdevs.settleup.model.Person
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
                                        }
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
                            } ?: emptyMap()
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
            groupsJson.put(groupJson)
        }
        return preferences.edit().putString(GROUPS_KEY, groupsJson.toString()).commit()
    }

    private companion object {
        const val PREFERENCES_NAME = "settle_up_local_data"
        const val GROUPS_KEY = "expense_groups"
    }
}
