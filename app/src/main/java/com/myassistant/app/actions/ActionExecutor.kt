package com.myassistant.app.actions

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.provider.Settings
import com.myassistant.app.guard.ActionType
import com.myassistant.app.guard.SafeAssistantGuard

class ActionExecutor(private val context: Context) {

    fun tryLocalCommand(rawText: String): String? {
        val text = rawText.lowercase().trim()

        return when {
            text.contains("youtube") && (text.contains("khol") || text.contains("open")) -> {
                val guard = SafeAssistantGuard.evaluate(ActionType.OPEN_YOUTUBE)
                if (!guard.allowed) return guard.reason
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                "YouTube khol raha hoon."
            }

            text.contains("camera") && (text.contains("khol") || text.contains("open")) -> {
                val guard = SafeAssistantGuard.evaluate(ActionType.OPEN_CAMERA)
                if (!guard.allowed) return guard.reason
                val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                "Camera khol raha hoon."
            }

            text.contains("settings") && (text.contains("khol") || text.contains("open")) -> {
                val guard = SafeAssistantGuard.evaluate(ActionType.OPEN_SETTINGS)
                if (!guard.allowed) return guard.reason
                val intent = Intent(Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                "Settings khol raha hoon."
            }

            else -> null
        }
    }
}
