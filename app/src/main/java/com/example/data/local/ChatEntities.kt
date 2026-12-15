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

@Entity(tableName = "mcp_connectors")
data class McpConnectorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val connectorType: String, // "browser" or "custom"
    val url: String,
    val iconKey: String,
    val description: String = "",
    val isEnabled: Boolean = true,
    val lastStatusNote: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val customLogoPath: String? = null,
    val mcpServerUrl: String = "",
    val serverUrl: String = "",
    val useOAuth: Boolean = false,
    val oauthVerified: Boolean = false,
    val discoveredToolsJson: String = ""
) {
    val isBrowserConnector: Boolean
        get() = connectorType.equals("browser", ignoreCase = true)

    val effectiveMcpEndpoint: String
        get() = mcpServerUrl.trim().ifBlank {
            if (!isBrowserConnector && serverUrl.isBlank()) url.trim() else ""
        }

    val effectiveServerEndpoint: String
        get() = serverUrl.trim().ifBlank {
            if (isBrowserConnector) url.trim() else ""
        }

    val primaryDisplayUrl: String
        get() = effectiveMcpEndpoint.ifBlank { effectiveServerEndpoint }.ifBlank { url }
}
