package com.bqsqwad.iqtester.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.store by preferencesDataStore("bqiq")

class Repository(private val context: Context) {
    private val kResults = stringPreferencesKey("results")
    private val kComments = stringPreferencesKey("comments")
    private val kOnboarded = booleanPreferencesKey("onboarded")
    private val kName = stringPreferencesKey("name")
    private fun kCredits(product: String) = androidx.datastore.preferences.core.intPreferencesKey("credits_$product")

    val remote = RemoteComments()

    val onboarded: Flow<Boolean?> = context.store.data.map { it[kOnboarded] ?: false }
    val name: Flow<String> = context.store.data.map { it[kName] ?: "" }
    val results: Flow<List<TestResult>> = context.store.data.map { decodeResults(it) }
    val localComments: Flow<List<Comment>> = context.store.data.map { decodeComments(it) }

    suspend fun setOnboarded(name: String) = context.store.edit {
        it[kOnboarded] = true
        if (name.isNotBlank()) it[kName] = name.trim()
    }

    /** Paid unlocks that arrived while no result was waiting (e.g. a delayed payment). */
    suspend fun addCredit(product: String) = context.store.edit { it[kCredits(product)] = (it[kCredits(product)] ?: 0) + 1 }
    suspend fun useCredit(product: String): Boolean {
        var used = false
        context.store.edit { val k = kCredits(product); val c = it[k] ?: 0; if (c > 0) { it[k] = c - 1; used = true } }
        return used
    }

    suspend fun setName(name: String) = context.store.edit { it[kName] = name.trim() }

    suspend fun saveResult(r: TestResult) = context.store.edit { p ->
        val list = decodeResults(p).filterNot { it.id == r.id } + r
        p[kResults] = JSONArray(list.map { encode(it) }).toString()
    }

    suspend fun unlock(resultId: String) = context.store.edit { p ->
        val list = decodeResults(p).map { if (it.id == resultId) it.copy(unlocked = true) else it }
        p[kResults] = JSONArray(list.map { encode(it) }).toString()
    }

    suspend fun result(id: String): TestResult? = results.first().firstOrNull { it.id == id }

    suspend fun clearAll() = context.store.edit { it.clear() }

    /** Saves a comment on the device and, when a backend is configured, shares it with the community. */
    suspend fun addComment(c: Comment): Boolean {
        context.store.edit { p ->
            val list = listOf(c) + decodeComments(p)
            p[kComments] = JSONArray(list.take(300).map { encode(it) }).toString()
        }
        return remote.post(c)
    }

    suspend fun deleteComment(id: String) = context.store.edit { p ->
        p[kComments] = JSONArray(decodeComments(p).filterNot { it.id == id }.map { encode(it) }).toString()
    }

    private fun decodeResults(p: Preferences): List<TestResult> = runCatching {
        val a = JSONArray(p[kResults] ?: "[]")
        (0 until a.length()).map { i ->
            val o = a.getJSONObject(i)
            val cats = o.optJSONObject("cats") ?: JSONObject()
            TestResult(
                id = o.getString("id"), testId = o.getString("testId"), timestamp = o.getLong("ts"),
                points = o.getInt("points"), maxPoints = o.getInt("max"), correct = o.getInt("correct"),
                total = o.getInt("total"), seconds = o.optInt("secs"),
                categoryScores = cats.keys().asSequence().associateWith { cats.getDouble(it).toFloat() },
                unlocked = o.optBoolean("unlocked"),
            )
        }.sortedByDescending { it.timestamp }
    }.getOrDefault(emptyList())

    private fun encode(r: TestResult) = JSONObject().apply {
        put("id", r.id); put("testId", r.testId); put("ts", r.timestamp); put("points", r.points)
        put("max", r.maxPoints); put("correct", r.correct); put("total", r.total); put("secs", r.seconds)
        put("cats", JSONObject(r.categoryScores.mapValues { it.value.toDouble() })); put("unlocked", r.unlocked)
    }

    private fun decodeComments(p: Preferences): List<Comment> = runCatching {
        val a = JSONArray(p[kComments] ?: "[]")
        (0 until a.length()).map { i -> commentFrom(a.getJSONObject(i)).copy(mine = true) }
    }.getOrDefault(emptyList())

    private fun encode(c: Comment) = JSONObject().apply {
        put("id", c.id); put("author", c.author); put("text", c.text); put("rating", c.rating)
        put("test_id", c.testId); put("score_text", c.scoreText); put("ts", c.timestamp)
    }
}

fun commentFrom(o: JSONObject) = Comment(
    id = o.optString("id"), author = o.optString("author", "Anonymous"), text = o.optString("text"),
    rating = o.optInt("rating", 5), testId = o.optString("test_id"), scoreText = o.optString("score_text"),
    timestamp = o.optLong("ts", System.currentTimeMillis()),
)
