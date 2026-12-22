package com.bqsqwad.iqtester.data

import com.bqsqwad.iqtester.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

/**
 * Optional community comment wall backed by a Supabase table (see docs/BACKEND.md).
 * When BQIQ_SUPABASE_URL / BQIQ_SUPABASE_ANON_KEY are not set at build time,
 * comments are kept on the device only.
 */
class RemoteComments {
    val enabled: Boolean get() = BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_ANON_KEY.isNotBlank()

    private fun open(path: String, method: String): HttpURLConnection =
        (URL("${BuildConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/$path").openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 8000; readTimeout = 8000
            setRequestProperty("apikey", BuildConfig.SUPABASE_ANON_KEY)
            setRequestProperty("Authorization", "Bearer ${BuildConfig.SUPABASE_ANON_KEY}")
            setRequestProperty("Content-Type", "application/json")
        }

    suspend fun fetch(testId: String? = null): List<Comment> = withContext(Dispatchers.IO) {
        if (!enabled) return@withContext emptyList()
        runCatching {
            val filter = if (testId != null) "&test_id=eq.$testId" else ""
            val c = open("comments?select=*&order=ts.desc&limit=100$filter", "GET")
            val body = c.inputStream.bufferedReader().use { it.readText() }
            val a = JSONArray(body)
            (0 until a.length()).map { commentFrom(a.getJSONObject(it)) }
        }.getOrDefault(emptyList())
    }

    suspend fun post(cm: Comment): Boolean = withContext(Dispatchers.IO) {
        if (!enabled) return@withContext false
        runCatching {
            val c = open("comments", "POST"); c.doOutput = true
            val o = org.json.JSONObject().apply {
                put("id", cm.id); put("author", cm.author.take(40)); put("text", cm.text.take(500))
                put("rating", cm.rating); put("test_id", cm.testId); put("score_text", cm.scoreText); put("ts", cm.timestamp)
            }
            c.outputStream.use { it.write(o.toString().toByteArray()) }
            c.responseCode in 200..299
        }.getOrDefault(false)
    }
}
