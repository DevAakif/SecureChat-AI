package com.example.chatapplication

interface SafetyService {
    fun analyzeText(text: String): String
    fun shutdown()
}