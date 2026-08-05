package com.example.data.ai

import android.util.Log
import com.example.BuildConfig
import com.example.data.SurgicalGuide
import com.example.data.SurgicalKnowledgeGuide
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object ClinicalAssistantService {

    private const val TAG = "ClinicalAssistantService"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun analyzeDiagnosisWithGemini(
        diagnosis: String,
        patientContext: String? = null
    ): SurgicalGuide = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "null") {
            Log.d(TAG, "Gemini API key not configured or placeholder. Using curated textbook guide fallback.")
            return@withContext SurgicalKnowledgeGuide.getGuideForDiagnosis(diagnosis)
        }

        try {
            val promptText = """
                You are a Senior Consultant General Surgeon and Clinical Professor evaluating a patient's case.
                Diagnosis / Indication: "$diagnosis"
                ${patientContext?.let { "Patient Details: $it" } ?: ""}
                
                Please generate evidence-based clinical evaluation guidance, surgical operative steps, clinical decision scores, and citations from standard surgical textbooks (Bailey & Love's Short Practice of Surgery 28th Ed, Sabiston Textbook of Surgery 21st Ed, Maingot's Abdominal Operations).
                
                Respond in valid JSON format matching this structure exactly:
                {
                  "diagnosisName": "$diagnosis",
                  "textbookReferences": ["Citation 1 with chapter/page", "Citation 2", "Citation 3"],
                  "furtherEvaluation": ["Step 1 lab/imaging detail", "Step 2", "Step 3", "Step 4"],
                  "clinicalScoresAndCriteria": ["Score/Criteria 1 with threshold", "Score 2"],
                  "operativeSteps": ["Step 1: Preparation", "Step 2: Incision", "Step 3: Dissection", "Step 4: Closure"],
                  "juniorResidentPearls": ["JR Pearl 1 (Pitfall to avoid)", "JR Pearl 2", "JR Pearl 3"]
                }
            """.trimIndent()

            val requestJson = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", promptText)
                            })
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.2)
                    put("responseMimeType", "application/json")
                })
            }

            val requestBody = requestJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                Log.e(TAG, "Gemini API error code: ${response.code}")
                return@withContext SurgicalKnowledgeGuide.getGuideForDiagnosis(diagnosis)
            }

            val responseStr = response.body?.string() ?: ""
            val jsonResp = JSONObject(responseStr)
            val candidates = jsonResp.optJSONArray("candidates")
            val firstCandidate = candidates?.optJSONObject(0)
            val content = firstCandidate?.optJSONObject("content")
            val parts = content?.optJSONArray("parts")
            val rawText = parts?.optJSONObject(0)?.optString("text") ?: ""

            if (rawText.isBlank()) {
                return@withContext SurgicalKnowledgeGuide.getGuideForDiagnosis(diagnosis)
            }

            val parsedObj = JSONObject(rawText)
            fun jsonArrayToList(arr: JSONArray?): List<String> {
                if (arr == null) return emptyList()
                val list = mutableListOf<String>()
                for (i in 0 until arr.length()) {
                    list.add(arr.getString(i))
                }
                return list
            }

            SurgicalGuide(
                diagnosisName = parsedObj.optString("diagnosisName", diagnosis),
                textbookReferences = jsonArrayToList(parsedObj.optJSONArray("textbookReferences")),
                furtherEvaluation = jsonArrayToList(parsedObj.optJSONArray("furtherEvaluation")),
                clinicalScoresAndCriteria = jsonArrayToList(parsedObj.optJSONArray("clinicalScoresAndCriteria")),
                operativeSteps = jsonArrayToList(parsedObj.optJSONArray("operativeSteps")),
                juniorResidentPearls = jsonArrayToList(parsedObj.optJSONArray("juniorResidentPearls"))
            )
        } catch (e: Exception) {
            Log.e(TAG, "Gemini API request failed: ${e.message}", e)
            SurgicalKnowledgeGuide.getGuideForDiagnosis(diagnosis)
        }
    }
}
