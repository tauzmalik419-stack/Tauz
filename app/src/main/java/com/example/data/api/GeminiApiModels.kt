package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ExtractedData(
    @Json(name = "full_name") val fullName: String? = null,
    @Json(name = "id_number") val idNumber: String? = null,
    @Json(name = "dob") val dob: String? = null,
    @Json(name = "bill_amount") val billAmount: Double? = null,
    @Json(name = "bill_due_date") val billDueDate: String? = null,
    @Json(name = "consumer_number") val consumerNumber: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiDocumentResponse(
    @Json(name = "document_type") val documentType: String,
    @Json(name = "is_valid") val isValid: Boolean,
    @Json(name = "reason_if_invalid") val reasonIfInvalid: String? = null,
    @Json(name = "extracted_data") val extractedData: ExtractedData? = null,
    @Json(name = "confidence_score") val confidenceScore: Double = 1.0
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null,
    @Json(name = "inlineData") val inlineData: InlineData? = null
)

@JsonClass(generateAdapter = true)
data class InlineData(
    @Json(name = "mimeType") val mimeType: String,
    val data: String
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    @Json(name = "responseMimeType") val responseMimeType: String = "application/json",
    val temperature: Double = 0.1
)

// Gemini API REST response wrapper
@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<Candidate>? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: ResponseContent? = null
)

@JsonClass(generateAdapter = true)
data class ResponseContent(
    val parts: List<ResponsePart>? = null
)

@JsonClass(generateAdapter = true)
data class ResponsePart(
    val text: String? = null
)
