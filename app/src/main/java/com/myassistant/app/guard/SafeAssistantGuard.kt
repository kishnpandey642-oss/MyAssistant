package com.myassistant.app.guard

enum class ActionType {
    OPEN_YOUTUBE,
    OPEN_CAMERA,
    OPEN_SETTINGS,
    SEARCH_WEB,
    ASK_AI
}

data class GuardDecision(
    val allowed: Boolean,
    val requiresConfirmation: Boolean,
    val reason: String
)

object SafeAssistantGuard {
    private val directAllowlist = setOf(
        ActionType.OPEN_YOUTUBE,
        ActionType.OPEN_CAMERA,
        ActionType.OPEN_SETTINGS,
        ActionType.SEARCH_WEB,
        ActionType.ASK_AI
    )

    fun evaluate(action: ActionType): GuardDecision {
        return if (action in directAllowlist) {
            GuardDecision(
                allowed = true,
                requiresConfirmation = false,
                reason = "Safe allowlisted action"
            )
        } else {
            GuardDecision(
                allowed = false,
                requiresConfirmation = true,
                reason = "Confirmation required for sensitive action"
            )
        }
    }
}
