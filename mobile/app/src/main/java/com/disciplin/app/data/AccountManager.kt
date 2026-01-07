package com.disciplin.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.accountDataStore by preferencesDataStore(name = "user_account")

/**
 * Account & Backup Manager
 * Handles user sign-in, data backup, and sync
 */
class AccountManager(private val context: Context) {
    
    private val gson = Gson()
    
    companion object {
        private val KEY_USER_ID = stringPreferencesKey("user_id")
        private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_IS_SIGNED_IN = booleanPreferencesKey("is_signed_in")
        private val KEY_LAST_BACKUP = longPreferencesKey("last_backup")
        private val KEY_AUTO_BACKUP = booleanPreferencesKey("auto_backup")
        private val KEY_CLOUD_SYNC = booleanPreferencesKey("cloud_sync")
        private val KEY_LOCAL_ONLY = booleanPreferencesKey("local_only_mode")
        private val KEY_BACKUP_DATA = stringPreferencesKey("backup_data_json")
    }
    
    data class UserAccount(
        val userId: String = "",
        val email: String = "",
        val displayName: String = "",
        val isSignedIn: Boolean = false,
        val lastBackup: Long = 0,
        val autoBackup: Boolean = true,
        val cloudSync: Boolean = false,
        val localOnlyMode: Boolean = true
    )
    
    data class BackupData(
        val focusSessions: Int = 0,
        val totalFocusMinutes: Int = 0,
        val currentStreak: Int = 0,
        val longestStreak: Int = 0,
        val disciplineScore: Float = 50f,
        val achievements: List<String> = emptyList(),
        val appLimits: String = "{}",
        val schedules: String = "[]",
        val settings: String = "{}",
        val backupTimestamp: Long = System.currentTimeMillis()
    )
    
    val account: Flow<UserAccount> = context.accountDataStore.data.map { prefs ->
        UserAccount(
            userId = prefs[KEY_USER_ID] ?: "",
            email = prefs[KEY_USER_EMAIL] ?: "",
            displayName = prefs[KEY_USER_NAME] ?: "",
            isSignedIn = prefs[KEY_IS_SIGNED_IN] ?: false,
            lastBackup = prefs[KEY_LAST_BACKUP] ?: 0,
            autoBackup = prefs[KEY_AUTO_BACKUP] ?: true,
            cloudSync = prefs[KEY_CLOUD_SYNC] ?: false,
            localOnlyMode = prefs[KEY_LOCAL_ONLY] ?: true
        )
    }
    
    val isSignedIn: Flow<Boolean> = context.accountDataStore.data.map { prefs ->
        prefs[KEY_IS_SIGNED_IN] ?: false
    }
    
    /**
     * Get account info synchronously (returns default values)
     * For use in ViewModels that need immediate access
     */
    fun getAccountInfo(): UserAccount {
        return UserAccount() // Returns default values, ViewModel should use Flow for live updates
    }
    
    /**
     * Sign in with email (placeholder - integrate with Firebase/Google)
     */
    suspend fun signIn(email: String, displayName: String) {
        context.accountDataStore.edit { prefs ->
            prefs[KEY_USER_ID] = UUID.randomUUID().toString()
            prefs[KEY_USER_EMAIL] = email
            prefs[KEY_USER_NAME] = displayName
            prefs[KEY_IS_SIGNED_IN] = true
        }
    }
    
    /**
     * Sign out
     */
    suspend fun signOut() {
        context.accountDataStore.edit { prefs ->
            prefs[KEY_IS_SIGNED_IN] = false
            // Keep user data for potential re-sign-in
        }
    }
    
    /**
     * Update display name
     */
    suspend fun updateDisplayName(name: String) {
        context.accountDataStore.edit { prefs ->
            prefs[KEY_USER_NAME] = name
        }
    }
    
    /**
     * Set local-only mode (no cloud sync)
     */
    suspend fun setLocalOnlyMode(enabled: Boolean) {
        context.accountDataStore.edit { prefs ->
            prefs[KEY_LOCAL_ONLY] = enabled
            if (enabled) {
                prefs[KEY_CLOUD_SYNC] = false
            }
        }
    }
    
    /**
     * Enable/disable cloud sync
     */
    suspend fun setCloudSync(enabled: Boolean) {
        context.accountDataStore.edit { prefs ->
            prefs[KEY_CLOUD_SYNC] = enabled
            if (enabled) {
                prefs[KEY_LOCAL_ONLY] = false
            }
        }
    }
    
    /**
     * Create local backup
     */
    suspend fun createBackup(backupData: BackupData) {
        context.accountDataStore.edit { prefs ->
            prefs[KEY_BACKUP_DATA] = gson.toJson(backupData)
            prefs[KEY_LAST_BACKUP] = System.currentTimeMillis()
        }
    }
    
    /**
     * Restore from backup
     */
    suspend fun restoreBackup(): BackupData? {
        var backup: BackupData? = null
        context.accountDataStore.data.collect { prefs ->
            val json = prefs[KEY_BACKUP_DATA]
            backup = if (json != null) {
                try {
                    gson.fromJson(json, BackupData::class.java)
                } catch (e: Exception) {
                    null
                }
            } else null
        }
        return backup
    }
    
    /**
     * Export all data as JSON
     */
    suspend fun exportData(): String {
        var exportJson = ""
        context.accountDataStore.data.collect { prefs ->
            val backup = BackupData(
                // In production, gather from all managers
                backupTimestamp = System.currentTimeMillis()
            )
            exportJson = gson.toJson(backup)
        }
        return exportJson
    }
    
    /**
     * Delete all user data
     */
    suspend fun deleteAllData() {
        context.accountDataStore.edit { prefs ->
            prefs.clear()
        }
    }
    
    /**
     * Set auto-backup
     */
    suspend fun setAutoBackup(enabled: Boolean) {
        context.accountDataStore.edit { prefs ->
            prefs[KEY_AUTO_BACKUP] = enabled
        }
    }
}

