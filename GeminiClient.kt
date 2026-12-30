package com.loghostz.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object GeminiClient {
 suspend fun ask(apiKey: String, prompt: String): String = withContext(Dispatchers.IO) {
  val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=$apiKey")
  val body = JSONObject().put("contents", JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))))
  val c = url.openConnection() as HttpURLConnection
  try {
   c.requestMethod = "POST"; c.connectTimeout = 20000; c.readTimeout = 60000; c.doOutput = true
   c.setRequestProperty("Content-Type", "application/json")
   c.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
   val code = c.responseCode
   val stream = if (code in 200..299) c.inputStream else c.errorStream
   val raw = stream.bufferedReader().use { it.readText() }
   if (code !in 200..299) throw IllegalStateException("HTTP $code: $raw")
   JSONObject(raw).getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).optString("text", "لا يوجد نص في الرد")
  } finally { c.disconnect() }
 }
}
