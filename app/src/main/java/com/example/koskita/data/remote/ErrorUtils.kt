package com.example.koskita.data.remote

import org.json.JSONObject

/** Ambil field "message" dari body error backend, kalau gagal pakai fallback. */
fun parseErrorMessage(body: String?, fallback: String): String {
    if (body.isNullOrBlank()) return fallback
    return try {
        val json = JSONObject(body)
        json.optString("message").ifBlank { json.optString("title").ifBlank { fallback } }
    } catch (e: Exception) {
        fallback
    }
}