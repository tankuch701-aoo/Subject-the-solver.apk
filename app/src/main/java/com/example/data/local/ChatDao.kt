package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_sessions ORDER BY updatedAt DESC")
    fun getAllSessions(): Flow<List<ChatSessionEntity>>

    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY timestamp ASC, id ASC")
    fun getMessagesForSession(sessionId: Long): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY timestamp ASC, id ASC")
    suspend fun getMessagesForSessionOnce(sessionId: Long): List<ChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ChatSessionEntity): Long

    @Query("UPDATE chat_sessions SET title = :title, updatedAt = :updatedAt WHERE id = :sessionId")
    suspend fun updateSessionTitle(sessionId: Long, title: String, updatedAt: Long)

    @Query("UPDATE chat_sessions SET updatedAt = :updatedAt WHERE id = :sessionId")
    suspend fun touchSession(sessionId: Long, updatedAt: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages WHERE sessionId = :sessionId AND id >= :fromMessageId")
    suspend fun deleteMessagesFromId(sessionId: Long, fromMessageId: Long)

    @Query("DELETE FROM chat_sessions WHERE id = :sessionId")
    suspend fun deleteSessionById(sessionId: Long)

    // Local Accounts (without Firebase)
    @Query("SELECT * FROM local_users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): LocalUserEntity?

    @Query("SELECT * FROM local_users WHERE id = :userId LIMIT 1")
    fun observeUserById(userId: Long): Flow<LocalUserEntity?>

    @Query("SELECT * FROM local_users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Long): LocalUserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: LocalUserEntity): Long

    @Query("UPDATE local_users SET name = :name, profileImagePath = :profileImagePath WHERE id = :userId")
    suspend fun updateUserProfile(userId: Long, name: String, profileImagePath: String?)

    // MCP Connectors (Browser Connectors & Custom MCP / Server URL Connectors)
    @Query("SELECT * FROM mcp_connectors ORDER BY createdAt DESC, id DESC")
    fun getAllMcpConnectors(): Flow<List<McpConnectorEntity>>

    @Query("SELECT * FROM mcp_connectors WHERE isEnabled = 1 ORDER BY createdAt DESC, id DESC")
    suspend fun getEnabledMcpConnectorsOnce(): List<McpConnectorEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMcpConnector(connector: McpConnectorEntity): Long

    @Query("UPDATE mcp_connectors SET isEnabled = :enabled WHERE id = :connectorId")
    suspend fun setMcpConnectorEnabled(connectorId: Long, enabled: Boolean)

    @Query("UPDATE mcp_connectors SET lastStatusNote = :statusNote WHERE id = :connectorId")
    suspend fun updateMcpConnectorStatus(connectorId: Long, statusNote: String?)

    @Query(
        "UPDATE mcp_connectors SET lastStatusNote = :statusNote, discoveredToolsJson = :toolsSummary, oauthVerified = :oauthVerified WHERE id = :connectorId"
    )
    suspend fun updateMcpConnectorInspection(
        connectorId: Long,
        statusNote: String?,
        toolsSummary: String,
        oauthVerified: Boolean
    )

    @Query("UPDATE mcp_connectors SET oauthVerified = :oauthVerified WHERE id = :connectorId")
    suspend fun updateMcpConnectorOAuthVerified(connectorId: Long, oauthVerified: Boolean)

    @Query("DELETE FROM mcp_connectors WHERE id = :connectorId")
    suspend fun deleteMcpConnector(connectorId: Long)
}
