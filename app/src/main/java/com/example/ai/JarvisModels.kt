package com.example.ai

import java.util.UUID

enum class LanguagePreference(
    val displayLabel: String,
    val shortLabel: String,
    val description: String,
    val promptGuidance: String
) {
    AUTO(
        displayLabel = "Auto (Match User)",
        shortLabel = "Auto",
        description = "Automatically reply in English, Hindi, or Hinglish based on your message.",
        promptGuidance = "Match the user's language naturally: reply in English for English, clear Devanagari Hindi for Hindi, and natural Hinglish for Hinglish."
    ),
    ENGLISH(
        displayLabel = "English",
        shortLabel = "English",
        description = "Always respond in clear, natural English.",
        promptGuidance = "Respond in clear, natural English unless the user explicitly asks for a translation."
    ),
    HINDI(
        displayLabel = "Hindi (हिन्दी)",
        shortLabel = "हिन्दी",
        description = "Respond in natural Devanagari Hindi.",
        promptGuidance = "Respond in natural, conversational Hindi written in Devanagari script (हिन्दी). Keep technical terms clear."
    ),
    HINGLISH(
        displayLabel = "Hinglish",
        shortLabel = "Hinglish",
        description = "Respond in conversational Hindi written in Roman script.",
        promptGuidance = "Respond in natural, friendly Hinglish (Hindi mixed with everyday English words written in Roman script)."
    )
}

enum class ResponseStyle(
    val displayLabel: String,
    val description: String,
    val promptGuidance: String
) {
    CONCISE(
        displayLabel = "Concise",
        description = "Short, direct answers with minimal fluff.",
        promptGuidance = "Keep answers crisp, concise, and immediately actionable."
    ),
    BALANCED(
        displayLabel = "Balanced",
        description = "Natural conversational detail with clear structure.",
        promptGuidance = "Provide clear, well-structured, naturally conversational answers."
    ),
    DETAILED(
        displayLabel = "Detailed",
        description = "In-depth reasoning, examples, and step-by-step breakdowns.",
        promptGuidance = "Provide thorough step-by-step explanations, examples, and nuanced reasoning."
    )
}

enum class GeminiModel(
    val modelId: String,
    val displayLabel: String,
    val description: String
) {
    GEMINI_1_5_FLASH(
        modelId = "gemini-1.5-flash",
        displayLabel = "Gemini 1.5 Flash",
        description = "Official Google AI Studio model for fast, efficient assistant tasks."
    ),
    GEMINI_1_5_PRO(
        modelId = "gemini-1.5-pro",
        displayLabel = "Gemini 1.5 Pro",
        description = "Advanced reasoning model for complex queries and analysis."
    )
}

enum class AssistantActivityState {
    IDLE,
    THINKING,
    RESPONDING,
    ERROR
}

sealed interface ConnectionState {
    data object Connecting : ConnectionState
    data class Connected(
        val modelName: String,
        val latencyMs: Long,
        val verifiedAtMs: Long
    ) : ConnectionState

    data class ConnectionFailed(
        val reason: String,
        val checkedAtMs: Long
    ) : ConnectionState
}

enum class MessageSender {
    USER,
    ASSISTANT
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: MessageSender,
    val text: String,
    val timestampMs: Long = System.currentTimeMillis(),
    val isStreaming: Boolean = false,
    val isError: Boolean = false
)

data class QuickPrompt(
    val id: String,
    val title: String,
    val subtitle: String,
    val prompt: String,
    val badge: String
)

data class PhaseRoadmapItem(
    val phaseNumber: Int,
    val title: String,
    val summary: String,
    val statusLabel: String,
    val isActive: Boolean
)

object JarvisCatalog {
    val quickPrompts: List<QuickPrompt> = listOf(
        QuickPrompt(
            id = "hinglish_study",
            title = "Study Plan (Hinglish)",
            subtitle = "Create a focused 2-hour revision plan",
            prompt = "Mujhe aaj shaam ke liye ek practical 2-hour study plan bana kar do with short breaks.",
            badge = "HINGLISH"
        ),
        QuickPrompt(
            id = "hindi_explain",
            title = "हिन्दी में समझाएं",
            subtitle = "AI और मशीन लर्निंग में अंतर",
            prompt = "आसान हिन्दी में बताओ कि AI और Machine Learning में क्या अंतर है, एक रोज़मर्रा के उदाहरण के साथ।",
            badge = "हिन्दी"
        ),
        QuickPrompt(
            id = "reasoning_math",
            title = "Step-by-Step Math",
            subtitle = "Compound interest calculation",
            prompt = "Calculate the compound interest on ₹25,000 at 8% annual interest compounded yearly for 3 years. Show each step clearly.",
            badge = "REASONING"
        ),
        QuickPrompt(
            id = "translate_summarize",
            title = "Translate & Polish",
            subtitle = "Professional email drafting",
            prompt = "Write a polite, concise message requesting a project deadline extension by two days, and also give me a Hindi version.",
            badge = "BILINGUAL"
        )
    )

    val roadmap: List<PhaseRoadmapItem> = listOf(
        PhaseRoadmapItem(
            phaseNumber = 1,
            title = "Core App & Gemini Chat",
            summary = "Black & crimson UI, verified Gemini connection, streaming English/Hindi/Hinglish chat, and local settings.",
            statusLabel = "ACTIVE",
            isActive = true
        ),
        PhaseRoadmapItem(
            phaseNumber = 2,
            title = "Voice Assistant",
            summary = "Speech-to-text, natural Hindi/English text-to-speech, auto spoken replies, and interrupt controls.",
            statusLabel = "NEXT",
            isActive = false
        ),
        PhaseRoadmapItem(
            phaseNumber = 3,
            title = "Memory & Personal Tools",
            summary = "Persistent memory management, notes, reminders, and personal task lists.",
            statusLabel = "PLANNED",
            isActive = false
        ),
        PhaseRoadmapItem(
            phaseNumber = 4,
            title = "Hands-Free & Wake Word",
            summary = "Foreground microphone service with persistent notification and supported wake-word detection.",
            statusLabel = "PLANNED",
            isActive = false
        ),
        PhaseRoadmapItem(
            phaseNumber = 5,
            title = "Autonomous Task Agent",
            summary = "Multi-step task planning, tool execution, internet search with source links, and confirmation gates.",
            statusLabel = "PLANNED",
            isActive = false
        ),
        PhaseRoadmapItem(
            phaseNumber = 6,
            title = "Vision System",
            summary = "Single-image and screenshot analysis, text reading, and opt-in camera input.",
            statusLabel = "PLANNED",
            isActive = false
        ),
        PhaseRoadmapItem(
            phaseNumber = 7,
            title = "Mobile & PC Integrations",
            summary = "Supported Android intents and a separately paired, authorized computer companion.",
            statusLabel = "PLANNED",
            isActive = false
        ),
        PhaseRoadmapItem(
            phaseNumber = 8,
            title = "Smart Home & IoT",
            summary = "Opt-in control for verified smart home platforms once authorized.",
            statusLabel = "PLANNED",
            isActive = false
        )
    )
}
