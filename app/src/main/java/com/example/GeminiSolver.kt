package com.example

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiSolver {
    private const val TAG = "GeminiSolver"
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Solves a calculus or symbolic math problem using Gemini.
     * Returns a Pair: first is the short symbolic answer, second is the step-by-step explanation.
     */
    suspend fun solveMath(
        operation: String, // "derivative", "integral", "limit", "generic"
        expression: String,
        variable: String = "x",
        bounds: Pair<String, String>? = null, // for definite integrals (lower, upper)
        limitPoint: String? = null // for limits
    ): Pair<String, String> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext Pair(
                "API Key Error",
                "Gemini API key is missing. Please set it in your environment using AI Studio Secrets."
            )
        }

        // Build the system instructions and user prompt
        val systemInstructionText = """
            You are Aether CAS, a precise symbolic Computer Algebra System (CAS).
            Your goal is to solve symbolic math operations (derivatives, integrals, limits, algebra) with perfect precision.
            You must format your response into TWO EXACT SECTIONS separated by three dashes (---) with NOTHING else in between or before:
            1. Section 1 (A single, short, clear, mathematical plain-spaced expression representing the final symbolic answer. Do NOT use LaTeX raw command markup. Keep it readable like: "3*x^2 + C" or "-sin(x)").
            2. Section 2 (A detailed, step-by-step explanation of the solution, showing rules applied, like Power Rule or Integration by Parts. Use clean plaintext bullet points).
            
            Example Format:
            x^3 + C
            ---
            Step-by-Step Derivation:
            1. Identify the rule: We use the anti-derivative power rule ...
            2. Apply the rule: Integral of x^n dx is (x^(n+1))/(n+1) ...
            3. Simplify: x^3 + C.
        """.trimIndent()

        val operationExplanation = when (operation) {
            "derivative" -> "Calculate the derivative of f($variable) = $expression with respect to $variable."
            "integral" -> {
                if (bounds != null) {
                    "Calculate the definite integral of f($variable) = $expression with respect to $variable, from lower bound x = ${bounds.first} to upper bound x = ${bounds.second}."
                } else {
                    "Calculate the indefinite integral of f($variable) = $expression with respect to $variable. Don't forget the constant + C."
                }
            }
            "limit" -> "Calculate the limit of f($variable) = $expression as $variable approaches $limitPoint."
            else -> "Solve this mathematical query: $expression"
        }

        val prompt = """
            Solve this math operation:
            $operationExplanation
        """.trimIndent()

        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

        try {
            // Build direct JSON body inside standard Android org.json to avoid Kotlin Serialization dependencies mismatch
            val contentObj = JSONObject()
            val partsArray = JSONArray()
            partsArray.put(JSONObject().put("text", prompt))
            contentObj.put("parts", partsArray)

            val systemInstructionObj = JSONObject()
            val systemPartsArray = JSONArray()
            systemPartsArray.put(JSONObject().put("text", systemInstructionText))
            systemInstructionObj.put("parts", systemPartsArray)

            val rootObj = JSONObject()
            rootObj.put("contents", JSONArray().put(contentObj))
            rootObj.put("systemInstruction", systemInstructionObj)

            // Adjust configuration for more strict deterministic outputs
            val genConfig = JSONObject()
            genConfig.put("temperature", 0.1)
            rootObj.put("generationConfig", genConfig)

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = rootObj.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "Request failed: ${response.code} -> $errBody")
                    return@withContext Pair("Error", "API failure (${response.code}). Please double check your key.")
                }

                val responseBodyStr = response.body?.string()
                if (responseBodyStr.isNullOrEmpty()) {
                    return@withContext Pair("No Response", "Received empty response from server.")
                }

                val jsonResponse = JSONObject(responseBodyStr)
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates == null || candidates.length() == 0) {
                    return@withContext Pair("No Response", "No candidate response generated by model.")
                }

                val candidate = candidates.getJSONObject(0)
                val content = candidate.optJSONObject("content") ?: return@withContext Pair("Empty content", "No content found.")
                val parts = content.optJSONArray("parts") ?: return@withContext Pair("Empty parts", "No parts found in content.")
                if (parts.length() == 0) {
                    return@withContext Pair("Empty response", "No parts generated.")
                }

                val fullText = parts.getJSONObject(0).optString("text", "")
                
                // Parse the separated sections on ---
                if (fullText.contains("---")) {
                    val sections = fullText.split("---", limit = 2)
                    val symbolicResult = sections[0].trim()
                    val stepsResult = sections[1].trim()
                    Pair(symbolicResult, stepsResult)
                } else {
                    Pair("Solved", fullText.trim())
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Network or JSON error", e)
            Pair("Error", "Failed to connect to Aether CAS server.\nReason: ${e.localizedMessage}")
        }
    }
}
