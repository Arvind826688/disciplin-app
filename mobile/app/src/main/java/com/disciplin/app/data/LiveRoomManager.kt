package com.disciplin.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.liveRoomDataStore by preferencesDataStore(name = "live_room")

// Types at package level for better visibility
enum class ParticipantStatus(val displayName: String, val emoji: String) {
    FOCUSING("Focusing", "🎯"),
    ON_BREAK("On Break", "☕"),
    COMPLETED("Completed", "✅"),
    LEFT("Left", "👋")
}

data class RoomParticipant(
    val id: String,
    val username: String,
    val avatarEmoji: String = "👤",
    val elapsedMinutes: Int = 0,
    val status: ParticipantStatus = ParticipantStatus.FOCUSING,
    val joinedAt: Long = System.currentTimeMillis()
)

data class RoomState(
    val roomId: String? = null,
    val roomCode: String? = null,
    val isHost: Boolean = false,
    val isActive: Boolean = false,
    val participants: List<RoomParticipant> = emptyList(),
    val startTime: Long = 0L,
    val durationMinutes: Int = 25
)

/**
 * Live Room Manager
 * Handles real-time focus room state, participants, sync
 */
class LiveRoomManager(private val context: Context) {
    
    companion object {
        private val KEY_ROOM_ID = stringPreferencesKey("current_room_id")
        private val KEY_ROOM_CODE = stringPreferencesKey("room_code")
        private val KEY_IS_HOST = booleanPreferencesKey("is_host")
        private val KEY_ROOM_ACTIVE = booleanPreferencesKey("room_active")
        private val KEY_PARTICIPANTS = stringPreferencesKey("participants_json")
        private val KEY_ROOM_START_TIME = longPreferencesKey("room_start_time")
        private val KEY_ROOM_DURATION = intPreferencesKey("room_duration_minutes")
        private val KEY_LAST_HEARTBEAT = longPreferencesKey("last_heartbeat")
        
        private val gson = Gson()
        
        // Heartbeat interval (30 seconds)
        const val HEARTBEAT_INTERVAL = 30_000L
    }
    
    val roomState: Flow<RoomState> = context.liveRoomDataStore.data.map { prefs ->
        val participantsJson = prefs[KEY_PARTICIPANTS] ?: "[]"
        val participants: List<RoomParticipant> = try {
            val type = object : TypeToken<List<RoomParticipant>>() {}.type
            gson.fromJson(participantsJson, type) ?: emptyList()
        } catch (e: Exception) { emptyList() }
        
        RoomState(
            roomId = prefs[KEY_ROOM_ID],
            roomCode = prefs[KEY_ROOM_CODE],
            isHost = prefs[KEY_IS_HOST] ?: false,
            isActive = prefs[KEY_ROOM_ACTIVE] ?: false,
            participants = participants,
            startTime = prefs[KEY_ROOM_START_TIME] ?: 0L,
            durationMinutes = prefs[KEY_ROOM_DURATION] ?: 25
        )
    }
    
    /**
     * Create a new room (user becomes host)
     */
    suspend fun createRoom(durationMinutes: Int, username: String): String {
        val roomId = UUID.randomUUID().toString()
        val roomCode = generateRoomCode()
        
        val hostParticipant = RoomParticipant(
            id = "host",
            username = username,
            avatarEmoji = "👑",
            status = ParticipantStatus.FOCUSING
        )
        
        context.liveRoomDataStore.edit { prefs ->
            prefs[KEY_ROOM_ID] = roomId
            prefs[KEY_ROOM_CODE] = roomCode
            prefs[KEY_IS_HOST] = true
            prefs[KEY_ROOM_ACTIVE] = true
            prefs[KEY_PARTICIPANTS] = gson.toJson(listOf(hostParticipant))
            prefs[KEY_ROOM_START_TIME] = System.currentTimeMillis()
            prefs[KEY_ROOM_DURATION] = durationMinutes
            prefs[KEY_LAST_HEARTBEAT] = System.currentTimeMillis()
        }
        
        return roomCode
    }
    
    /**
     * Join an existing room
     */
    suspend fun joinRoom(roomCode: String, username: String): Boolean {
        // In real app, this would validate with server
        // For now, simulate joining
        
        val newParticipant = RoomParticipant(
            id = UUID.randomUUID().toString().take(8),
            username = username,
            avatarEmoji = getRandomAvatar(),
            status = ParticipantStatus.FOCUSING
        )
        
        context.liveRoomDataStore.edit { prefs ->
            prefs[KEY_ROOM_CODE] = roomCode
            prefs[KEY_ROOM_ID] = "room_$roomCode"
            prefs[KEY_IS_HOST] = false
            prefs[KEY_ROOM_ACTIVE] = true
            
            // Add self to participants (in real app, sync with server)
            val existing = try {
                val json = prefs[KEY_PARTICIPANTS] ?: "[]"
                val type = object : TypeToken<MutableList<RoomParticipant>>() {}.type
                gson.fromJson<MutableList<RoomParticipant>>(json, type) ?: mutableListOf()
            } catch (e: Exception) { mutableListOf() }
            
            existing.add(newParticipant)
            prefs[KEY_PARTICIPANTS] = gson.toJson(existing)
            prefs[KEY_ROOM_START_TIME] = System.currentTimeMillis()
            prefs[KEY_LAST_HEARTBEAT] = System.currentTimeMillis()
        }
        
        return true
    }
    
    /**
     * Leave current room
     */
    suspend fun leaveRoom() {
        context.liveRoomDataStore.edit { prefs ->
            prefs[KEY_ROOM_ACTIVE] = false
            prefs.remove(KEY_ROOM_ID)
            prefs.remove(KEY_ROOM_CODE)
            prefs[KEY_PARTICIPANTS] = "[]"
        }
    }
    
    /**
     * Update participant status
     */
    suspend fun updateParticipantStatus(participantId: String, status: ParticipantStatus) {
        context.liveRoomDataStore.edit { prefs ->
            val json = prefs[KEY_PARTICIPANTS] ?: "[]"
            val type = object : TypeToken<MutableList<RoomParticipant>>() {}.type
            val participants: MutableList<RoomParticipant> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) { mutableListOf() }
            
            val index = participants.indexOfFirst { it.id == participantId }
            if (index >= 0) {
                participants[index] = participants[index].copy(status = status)
            }
            
            prefs[KEY_PARTICIPANTS] = gson.toJson(participants)
        }
    }
    
    /**
     * Send heartbeat to keep room active
     */
    suspend fun heartbeat() {
        context.liveRoomDataStore.edit { prefs ->
            prefs[KEY_LAST_HEARTBEAT] = System.currentTimeMillis()
        }
    }
    
    /**
     * Add simulated participants (for demo/offline)
     */
    suspend fun addSimulatedParticipants(count: Int) {
        val names = listOf("Alex", "Jordan", "Sam", "Taylor", "Casey", "Morgan", "Riley", "Quinn")
        val emojis = listOf("🎓", "📚", "💻", "🎯", "⭐", "🚀", "💪", "🧠")
        
        context.liveRoomDataStore.edit { prefs ->
            val json = prefs[KEY_PARTICIPANTS] ?: "[]"
            val type = object : TypeToken<MutableList<RoomParticipant>>() {}.type
            val participants: MutableList<RoomParticipant> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) { mutableListOf() }
            
            repeat(count.coerceAtMost(5)) { i ->
                participants.add(RoomParticipant(
                    id = "sim_$i",
                    username = names.random(),
                    avatarEmoji = emojis.random(),
                    elapsedMinutes = (0..15).random(),
                    status = ParticipantStatus.FOCUSING
                ))
            }
            
            prefs[KEY_PARTICIPANTS] = gson.toJson(participants)
        }
    }
    
    private fun generateRoomCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..6).map { chars.random() }.joinToString("")
    }
    
    private fun getRandomAvatar(): String {
        val avatars = listOf("😊", "🎓", "📚", "💻", "🎯", "⭐", "🚀", "💪", "🧠", "🔥")
        return avatars.random()
    }
}

