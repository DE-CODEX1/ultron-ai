package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String, // "user" or "model"
    val text: String,
    val attachmentUri: String? = null,
    val attachmentLabel: String? = null,
    val isError: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "workflow_memories")
data class WorkflowMemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val stepsCount: Int,
    val isBuiltIn: Boolean = false,
    val description: String,
    val category: String = "Automation",
    val lastRunResult: String? = null,
    val lastRunAt: Long? = null
)

@Entity(tableName = "ultron_rules")
data class RuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "skills")
data class SkillEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val category: String,
    val installed: Boolean,
    val enabled: Boolean
)

@Entity(tableName = "mood_entries")
data class MoodEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mood: String,
    val subtitle: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "whatsapp_groups")
data class WhatsAppGroupEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val groupName: String,
    val autoReportEnabled: Boolean = true
)

@Entity(tableName = "report_formats")
data class ReportFormatEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val template: String
)

@Entity(tableName = "notification_alerts")
data class NotificationAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val category: String = "SYSTEM",
    val unread: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface UltronDao {
    // Chats
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun observeMessages(): Flow<List<ChatMessageEntity>>

    @Insert
    suspend fun insertMessage(msg: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages")
    suspend fun clearMessages()

    // Workflows / Memories
    @Query("SELECT * FROM workflow_memories ORDER BY isBuiltIn DESC, id ASC")
    fun observeWorkflows(): Flow<List<WorkflowMemoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkflow(workflow: WorkflowMemoryEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWorkflows(workflows: List<WorkflowMemoryEntity>)

    @Query("UPDATE workflow_memories SET lastRunResult = :result, lastRunAt = :at WHERE id = :id")
    suspend fun updateWorkflowRun(id: Long, result: String, at: Long)

    @Delete
    suspend fun deleteWorkflow(workflow: WorkflowMemoryEntity)

    // Rules
    @Query("SELECT * FROM ultron_rules ORDER BY createdAt DESC")
    fun observeRules(): Flow<List<RuleEntity>>

    @Insert
    suspend fun insertRule(rule: RuleEntity)

    @Query("UPDATE ultron_rules SET enabled = :enabled WHERE id = :id")
    suspend fun toggleRule(id: Long, enabled: Boolean)

    @Delete
    suspend fun deleteRule(rule: RuleEntity)

    // Skills
    @Query("SELECT * FROM skills ORDER BY installed DESC, name ASC")
    fun observeSkills(): Flow<List<SkillEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSkills(skills: List<SkillEntity>)

    @Query("UPDATE skills SET enabled = :enabled WHERE id = :id")
    suspend fun setSkillEnabled(id: String, enabled: Boolean)

    @Query("UPDATE skills SET installed = 1, enabled = 1 WHERE id = :id")
    suspend fun installSkill(id: String)

    @Query("UPDATE skills SET installed = 1")
    suspend fun installAllSkills()

    // Mood
    @Query("SELECT * FROM mood_entries ORDER BY timestamp DESC LIMIT 10")
    fun observeMoods(): Flow<List<MoodEntryEntity>>

    @Insert
    suspend fun insertMood(mood: MoodEntryEntity)

    // WhatsApp Groups & Report Formats
    @Query("SELECT * FROM whatsapp_groups ORDER BY id DESC")
    fun observeWhatsAppGroups(): Flow<List<WhatsAppGroupEntity>>

    @Insert
    suspend fun insertWhatsAppGroup(group: WhatsAppGroupEntity)

    @Delete
    suspend fun deleteWhatsAppGroup(group: WhatsAppGroupEntity)

    @Query("SELECT * FROM report_formats ORDER BY id DESC")
    fun observeReportFormats(): Flow<List<ReportFormatEntity>>

    @Insert
    suspend fun insertReportFormat(format: ReportFormatEntity)

    @Delete
    suspend fun deleteReportFormat(format: ReportFormatEntity)

    // Notifications
    @Query("SELECT * FROM notification_alerts ORDER BY timestamp DESC")
    fun observeNotifications(): Flow<List<NotificationAlertEntity>>

    @Insert
    suspend fun insertNotification(alert: NotificationAlertEntity)

    @Query("UPDATE notification_alerts SET unread = 0")
    suspend fun markAllNotificationsRead()

    @Query("DELETE FROM notification_alerts")
    suspend fun clearNotifications()

    // Backup helpers
    @Query("SELECT COUNT(*) FROM workflow_memories")
    suspend fun countWorkflows(): Int

    @Query("SELECT COUNT(*) FROM skills")
    suspend fun countSkills(): Int

    @Query("SELECT COUNT(*) FROM notification_alerts")
    suspend fun countNotifications(): Int
}

@Database(
    entities = [
        ChatMessageEntity::class,
        WorkflowMemoryEntity::class,
        RuleEntity::class,
        SkillEntity::class,
        MoodEntryEntity::class,
        WhatsAppGroupEntity::class,
        ReportFormatEntity::class,
        NotificationAlertEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class UltronDatabase : RoomDatabase() {
    abstract fun dao(): UltronDao

    companion object {
        @Volatile
        private var INSTANCE: UltronDatabase? = null

        fun getInstance(context: Context): UltronDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    UltronDatabase::class.java,
                    "ultron_ai_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object UltronSeedData {
    val builtInWorkflows = listOf(
        WorkflowMemoryEntity(
            title = "gemini se poochho",
            stepsCount = 8,
            isBuiltIn = true,
            category = "Research",
            description = "Open reasoning flow, parse user query in Hinglish/English, gather structured facts, summarize key takeaways, and prepare spoken reply."
        ),
        WorkflowMemoryEntity(
            title = "chatgpt se poochho",
            stepsCount = 8,
            isBuiltIn = true,
            category = "Research",
            description = "Cross-verify topic with structured comparative bullets, pros/cons breakdown, and crisp action checklist."
        ),
        WorkflowMemoryEntity(
            title = "gemini video",
            stepsCount = 16,
            isBuiltIn = true,
            category = "Media",
            description = "Draft video concept, hook line, scene-by-scene storyboard, voiceover script, camera cues, and SEO description tags."
        ),
        WorkflowMemoryEntity(
            title = "gemini image",
            stepsCount = 17,
            isBuiltIn = true,
            category = "Creative",
            description = "Construct high-precision visual prompt with lighting, composition, style tokens, aspect ratio, and negative cues."
        ),
        WorkflowMemoryEntity(
            title = "chatgpt image",
            stepsCount = 14,
            isBuiltIn = true,
            category = "Creative",
            description = "Build clean editorial art direction prompt with color harmony, focal subject, camera lens notes, and caption pair."
        )
    )

    val allSkills = listOf(
        // 10 Installed & Enabled by default
        SkillEntity("pro-email", "pro-email", "Drafts executive emails, subject lines, and SMTP replies.", "Work", true, true),
        SkillEntity("group-report", "group-report", "Formats daily WhatsApp team reports with template tokens.", "Work", true, true),
        SkillEntity("pro-whatsapp", "pro-whatsapp", "Smart reply drafting and message summary automation.", "Messaging", true, true),
        SkillEntity("youtube-script", "youtube-script", "Writes engaging YouTube hooks, scripts, and pacing cues.", "Creator", true, true),
        SkillEntity("youtube-title-thumbnail", "youtube-title-thumbnail", "Generates high-CTR titles and thumbnail visual prompts.", "Creator", true, true),
        SkillEntity("youtube-upload", "youtube-upload", "Prepares SEO descriptions, tags, chapters, and upload checklist.", "Creator", true, true),
        SkillEntity("web-design", "web-design", "Creates responsive landing layouts, CSS tokens, and UX specs.", "Coding", true, true),
        SkillEntity("coding-agent", "coding-agent", "Debugs Kotlin, Python, JS, and builds modular code blueprints.", "Coding", true, true),
        SkillEntity("code-publish", "code-publish", "Drafts commit messages, release notes, and PR checklists.", "Coding", true, true),
        SkillEntity("voice-guardian", "voice-guardian", "Filters sensitive spoken commands and enforces PIN-safe actions.", "Security", true, true),

        // 15 Store / Additional Skills (some installed=false per Screen 24/25)
        SkillEntity("daily-briefing", "daily-briefing", "Morning weather, tasks, energy, and headline briefing.", "Productivity", false, false),
        SkillEntity("whatsapp-pro", "whatsapp-pro", "Bulk status captions, scheduled summaries, and smart filters.", "Messaging", false, false),
        SkillEntity("call-secretary", "call-secretary", "Prepares caller context and auto-reply SMS templates.", "Calls", false, false),
        SkillEntity("photo-share", "photo-share", "Smart captions, alt-text, and resize suggestions for photos.", "Media", false, false),
        SkillEntity("music-dj", "music-dj", "Mood-matched playlists for YT Music, Spotify, and YouTube.", "Media", false, false),
        SkillEntity("phone-care", "phone-care", "Battery tips, storage hygiene, and permission safety audits.", "System", false, false),
        SkillEntity("study-focus", "study-focus", "Pomodoro study plans, flashcards, and whiteboard explainers.", "Study", false, false),
        SkillEntity("chatgpt-image-gen", "chatgpt-image-gen", "Generates ultra-detailed art direction prompts for visuals.", "Creative", false, false),
        SkillEntity("market-pulse", "market-pulse", "Summarizes sector trends, watchlists, and risk checklists.", "Markets", false, false),
        SkillEntity("social-story", "social-story", "Creates daily morning motivational posters and Reel captions.", "Social", false, false),
        SkillEntity("doc-summarizer", "doc-summarizer", "Extracts key clauses, tables, and action items from PDFs.", "Docs", false, false),
        SkillEntity("touch-guard", "touch-guard", "Flags risky UI actions and enforces confirmation steps.", "Security", false, false),
        SkillEntity("pc-bridge", "pc-bridge", "Syncs clipboard snippets and task prompts between phone and PC.", "System", false, false),
        SkillEntity("travel-planner", "travel-planner", "Builds day-wise itineraries, budgets, and packing lists.", "Life", false, false),
        SkillEntity("fitness-coach", "fitness-coach", "Quick home workouts, hydration nudges, and habit streaks.", "Life", false, false)
    )

    val starterNotifications = listOf(
        NotificationAlertEntity(
            title = "Ultron Core Initialized",
            message = "Neural engine v5.1.9 ready. Configure permissions or start chatting right away.",
            category = "SYSTEM"
        ),
        NotificationAlertEntity(
            title = "Built-in Workflows Loaded",
            message = "5 trained memory workflows are ready to run from the Memories tab.",
            category = "WORKFLOW"
        )
    )
}
