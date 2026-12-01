package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "chat_sessions")
data class ChatSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val countryCode: String,
    val languageCode: String,
    val subjectId: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "chat_messages",
    foreignKeys = [
        ForeignKey(
            entity = ChatSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId")]
)
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val role: String, // "user" or "assistant"
    val text: String,
    val attachmentPath: String? = null,
    val attachmentMimeType: String? = null,
    val attachmentName: String? = null,
    val curriculumBadge: String? = null,
    val isError: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "lesson_memories")
data class LessonMemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val sourceType: String, // "file" or "url"
    val sourceRef: String,
    val subjectId: String,
    val extractedText: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "local_users",
    indices = [Index(value = ["email"], unique = true)]
)
data class LocalUserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val passwordHash: String,
    val profileImagePath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "created_lesson_posts",
    indices = [Index(value = ["authorUserId"]), Index(value = ["isPublic"])]
)
data class CreatedLessonPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorUserId: Long,
    val authorName: String,
    val authorAvatarPath: String? = null,
    val title: String,
    val subjectId: String,
    val sourceNotes: String,
    val imagePathsJoined: String, // JSON array string of local attachment paths
    val generatedPagesContent: String,
    val pageCount: Int,
    val isPublic: Boolean,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun imagePathsList(): List<String> = decodeImagePaths(imagePathsJoined)

    companion object {
        private const val DELIMITER = "\u001F"

        fun encodeImagePaths(paths: List<String>): String =
            paths.map { it.replace(DELIMITER, "").trim() }
                .filter { it.isNotBlank() }
                .joinToString(DELIMITER)

        fun decodeImagePaths(encoded: String): List<String> {
            if (encoded.isBlank()) return emptyList()
            return if (encoded.contains(DELIMITER)) {
                encoded.split(DELIMITER).filter { it.isNotBlank() }
            } else {
                encoded.lines().filter { it.isNotBlank() }
            }
        }
    }
}
