package com.disciplin.app.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.core.app.ActivityCompat
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.locationScheduleDataStore by preferencesDataStore(name = "location_schedule")

/**
 * Location-based Schedule Manager
 * Triggers focus sessions and blocks based on user's location
 * Uses geofencing for automatic activation
 */
class LocationScheduleManager(private val context: Context) {
    
    companion object {
        private val KEY_ENABLED = booleanPreferencesKey("location_schedule_enabled")
        private val KEY_LOCATIONS = stringPreferencesKey("saved_locations")
        private val KEY_ACTIVE_LOCATION = stringPreferencesKey("current_active_location")
        
        private val gson = Gson()
        
        // Default geofence radius in meters
        const val DEFAULT_RADIUS_METERS = 100f
    }
    
    data class SavedLocation(
        val id: String,
        val name: String,
        val latitude: Double,
        val longitude: Double,
        val radiusMeters: Float = DEFAULT_RADIUS_METERS,
        val autoStartFocus: Boolean = true,
        val focusDurationMinutes: Int = 25,
        val profileId: String? = null,
        val blockedApps: List<String> = emptyList(),
        val icon: String = "📍"
    )
    
    data class LocationState(
        val enabled: Boolean = false,
        val savedLocations: List<SavedLocation> = emptyList(),
        val activeLocationId: String? = null
    )
    
    val state: Flow<LocationState> = context.locationScheduleDataStore.data.map { prefs ->
        val locationsJson = prefs[KEY_LOCATIONS] ?: "[]"
        val locations: List<SavedLocation> = try {
            val type = object : TypeToken<List<SavedLocation>>() {}.type
            gson.fromJson(locationsJson, type) ?: emptyList()
        } catch (e: Exception) { emptyList() }
        
        LocationState(
            enabled = prefs[KEY_ENABLED] ?: false,
            savedLocations = locations,
            activeLocationId = prefs[KEY_ACTIVE_LOCATION]
        )
    }
    
    /**
     * Save a new location trigger
     */
    suspend fun saveLocation(location: SavedLocation) {
        context.locationScheduleDataStore.edit { prefs ->
            val json = prefs[KEY_LOCATIONS] ?: "[]"
            val type = object : TypeToken<MutableList<SavedLocation>>() {}.type
            val locations: MutableList<SavedLocation> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) { mutableListOf() }
            
            // Update or add
            val index = locations.indexOfFirst { it.id == location.id }
            if (index >= 0) {
                locations[index] = location
            } else {
                locations.add(location)
            }
            
            prefs[KEY_LOCATIONS] = gson.toJson(locations)
        }
    }
    
    /**
     * Delete a saved location
     */
    suspend fun deleteLocation(locationId: String) {
        context.locationScheduleDataStore.edit { prefs ->
            val json = prefs[KEY_LOCATIONS] ?: "[]"
            val type = object : TypeToken<MutableList<SavedLocation>>() {}.type
            val locations: MutableList<SavedLocation> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) { mutableListOf() }
            
            locations.removeAll { it.id == locationId }
            prefs[KEY_LOCATIONS] = gson.toJson(locations)
        }
    }
    
    /**
     * Enable/disable location-based scheduling
     */
    suspend fun setEnabled(enabled: Boolean) {
        context.locationScheduleDataStore.edit { prefs ->
            prefs[KEY_ENABLED] = enabled
        }
    }
    
    /**
     * Check if current location matches any saved location
     */
    fun checkLocationMatch(
        currentLat: Double,
        currentLng: Double,
        savedLocations: List<SavedLocation>
    ): SavedLocation? {
        for (location in savedLocations) {
            val distance = calculateDistance(
                currentLat, currentLng,
                location.latitude, location.longitude
            )
            
            if (distance <= location.radiusMeters) {
                return location
            }
        }
        return null
    }
    
    /**
     * Calculate distance between two coordinates (Haversine formula)
     */
    private fun calculateDistance(
        lat1: Double, lng1: Double,
        lat2: Double, lng2: Double
    ): Float {
        val earthRadius = 6371000.0 // meters
        
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLng / 2) * Math.sin(dLng / 2)
        
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        
        return (earthRadius * c).toFloat()
    }
    
    /**
     * Set currently active location
     */
    suspend fun setActiveLocation(locationId: String?) {
        context.locationScheduleDataStore.edit { prefs ->
            if (locationId != null) {
                prefs[KEY_ACTIVE_LOCATION] = locationId
            } else {
                prefs.remove(KEY_ACTIVE_LOCATION)
            }
        }
    }
    
    /**
     * Get preset locations
     */
    fun getPresetLocations(): List<SavedLocation> {
        return listOf(
            SavedLocation(
                id = "preset_library",
                name = "Library",
                latitude = 0.0,
                longitude = 0.0,
                autoStartFocus = true,
                focusDurationMinutes = 60,
                icon = "📚"
            ),
            SavedLocation(
                id = "preset_office",
                name = "Office",
                latitude = 0.0,
                longitude = 0.0,
                autoStartFocus = true,
                focusDurationMinutes = 45,
                icon = "💼"
            ),
            SavedLocation(
                id = "preset_cafe",
                name = "Cafe",
                latitude = 0.0,
                longitude = 0.0,
                autoStartFocus = true,
                focusDurationMinutes = 30,
                icon = "☕"
            ),
            SavedLocation(
                id = "preset_home",
                name = "Home",
                latitude = 0.0,
                longitude = 0.0,
                autoStartFocus = false, // Just block, don't auto-start
                focusDurationMinutes = 25,
                icon = "🏠"
            )
        )
    }
    
    /**
     * Check if location permission is granted
     */
    fun hasLocationPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
}

