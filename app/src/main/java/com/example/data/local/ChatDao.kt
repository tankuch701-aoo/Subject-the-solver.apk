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

    @Query("SELECT * FROM lesson_memories ORDER BY createdAt DESC")
    fun getAllLessonMemories(): Flow<List<LessonMemoryEntity>>

    @Query("SELECT * FROM lesson_memories ORDER BY createdAt DESC")
    suspend fun getAllLessonMemoriesOnce(): List<LessonMemoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessonMemory(memory: LessonMemoryEntity): Long

    @Query("DELETE FROM lesson_memories WHERE id = :memoryId")
    suspend fun deleteLessonMemory(memoryId: Long)

    @Query("DELETE FROM lesson_memories")
    suspend fun clearAllLessonMemories()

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

    @Query("UPDATE created_lesson_posts SET authorName = :authorName, authorAvatarPath = :authorAvatarPath WHERE authorUserId = :userId")
    suspend fun syncAuthorProfileOnPosts(userId: Long, authorName: String, authorAvatarPath: String?)

    // Created Lessons / Online Public List
    @Query("SELECT * FROM created_lesson_posts WHERE isPublic = 1 ORDER BY createdAt DESC")
    fun getPublicCreatedPosts(): Flow<List<CreatedLessonPostEntity>>

    @Query("SELECT * FROM created_lesson_posts WHERE authorUserId = :userId ORDER BY createdAt DESC")
    fun getCreatedPostsByAuthor(userId: Long): Flow<List<CreatedLessonPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCreatedPost(post: CreatedLessonPostEntity): Long

    @Query("UPDATE created_lesson_posts SET isPublic = :isPublic WHERE id = :postId AND authorUserId = :authorUserId")
    suspend fun updateCreatedPostVisibility(postId: Long, authorUserId: Long, isPublic: Boolean)

    @Query("DELETE FROM created_lesson_posts WHERE id = :postId AND authorUserId = :authorUserId")
    suspend fun deleteCreatedPost(postId: Long, authorUserId: Long)
}
