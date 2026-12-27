package com.example.data

import org.json.JSONArray
import org.json.JSONObject

object UltronBackupManager {
    fun buildBackupJson(
        settings: UltronSettingsState,
        rules: List<RuleEntity>,
        workflows: List<WorkflowMemoryEntity>,
        messages: List<ChatMessageEntity>
    ): String {
        val root = JSONObject()
        root.put("version", "5.1.9")
        root.put("exportedAt", System.currentTimeMillis())

        val profileObj = JSONObject().apply {
            put("userName", settings.userName)
            put("assistantName", settings.assistantName)
            put("personaVibe", settings.personaVibe)
            put("companionMode", settings.companionMode)
            put("language", settings.language)
            put("defaultMusicPlayer", settings.defaultMusicPlayer)
            put("favoriteSong", settings.favoriteSong)
        }
        root.put("profile", profileObj)

        val rulesArr = JSONArray()
        rules.forEach { r ->
            rulesArr.put(JSONObject().apply {
                put("text", r.text)
                put("enabled", r.enabled)
            })
        }
        root.put("rules", rulesArr)

        val wfArr = JSONArray()
        workflows.filter { !it.isBuiltIn }.forEach { w ->
            wfArr.put(JSONObject().apply {
                put("title", w.title)
                put("stepsCount", w.stepsCount)
                put("description", w.description)
                put("category", w.category)
            })
        }
        root.put("customWorkflows", wfArr)

        val msgArr = JSONArray()
        messages.takeLast(100).forEach { m ->
            msgArr.put(JSONObject().apply {
                put("role", m.role)
                put("text", m.text)
                put("timestamp", m.timestamp)
            })
        }
        root.put("messages", msgArr)
        return root.toString(2)
    }

    data class ParsedBackup(
        val assistantName: String?,
        val userName: String?,
        val language: String?,
        val rules: List<Pair<String, Boolean>>,
        val customWorkflows: List<WorkflowMemoryEntity>
    )

    fun parseBackupJson(jsonText: String): Result<ParsedBackup> = runCatching {
        val root = JSONObject(jsonText)
        val profile = root.optJSONObject("profile")
        val rulesList = mutableListOf<Pair<String, Boolean>>()
        val rulesArr = root.optJSONArray("rules") ?: JSONArray()
        for (i in 0 until rulesArr.length()) {
            val item = rulesArr.getJSONObject(i)
            val txt = item.optString("text")
            if (txt.isNotBlank()) rulesList.add(txt to item.optBoolean("enabled", true))
        }
        val wfList = mutableListOf<WorkflowMemoryEntity>()
        val wfArr = root.optJSONArray("customWorkflows") ?: JSONArray()
        for (i in 0 until wfArr.length()) {
            val item = wfArr.getJSONObject(i)
            val title = item.optString("title")
            if (title.isNotBlank()) {
                wfList.add(
                    WorkflowMemoryEntity(
                        title = title,
                        stepsCount = item.optInt("stepsCount", 4),
                        isBuiltIn = false,
                        description = item.optString("description", "Imported workflow"),
                        category = item.optString("category", "Custom")
                    )
                )
            }
        }
        ParsedBackup(
            assistantName = profile?.optString("assistantName")?.takeIf { it.isNotBlank() },
            userName = profile?.optString("userName")?.takeIf { it.isNotBlank() },
            language = profile?.optString("language")?.takeIf { it.isNotBlank() },
            rules = rulesList,
            customWorkflows = wfList
        )
    }
}
