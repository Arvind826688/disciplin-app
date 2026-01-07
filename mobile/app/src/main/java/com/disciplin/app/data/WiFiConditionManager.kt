package com.disciplin.app.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiManager
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

private val Context.wifiConditionDataStore by preferencesDataStore(name = "wifi_condition")

/**
 * WiFi-based Condition Manager
 * Triggers focus sessions and blocks based on connected WiFi network
 */
class WiFiConditionManager(private val context: Context) {
    
    companion object {
        private val KEY_ENABLED = booleanPreferencesKey("wifi_condition_enabled")
        private val KEY_NETWORKS = stringPreferencesKey("saved_networks")
        private val KEY_ACTIVE_NETWORK = stringPreferencesKey("current_active_network")
        
        private val gson = Gson()
    }
    
    data class SavedNetwork(
        val id: String,
        val ssid: String,
        val autoStartFocus: Boolean = true,
        val focusDurationMinutes: Int = 25,
        val profileId: String? = null,
        val blockedApps: List<String> = emptyList(),
        val icon: String = "📶",
        val isTrusted: Boolean = true // Trusted = auto-block distractions
    )
    
    data class WiFiState(
        val enabled: Boolean = false,
        val savedNetworks: List<SavedNetwork> = emptyList(),
        val activeNetworkId: String? = null,
        val currentSsid: String? = null,
        val isConnected: Boolean = false
    )
    
    private val _currentSsid = MutableStateFlow<String?>(null)
    private val _isConnected = MutableStateFlow(false)
    
    val state: Flow<WiFiState> = context.wifiConditionDataStore.data.map { prefs ->
        val networksJson = prefs[KEY_NETWORKS] ?: "[]"
        val networks: List<SavedNetwork> = try {
            val type = object : TypeToken<List<SavedNetwork>>() {}.type
            gson.fromJson(networksJson, type) ?: emptyList()
        } catch (e: Exception) { emptyList() }
        
        WiFiState(
            enabled = prefs[KEY_ENABLED] ?: false,
            savedNetworks = networks,
            activeNetworkId = prefs[KEY_ACTIVE_NETWORK],
            currentSsid = _currentSsid.value,
            isConnected = _isConnected.value
        )
    }
    
    /**
     * Save a network for auto-triggering
     */
    suspend fun saveNetwork(network: SavedNetwork) {
        context.wifiConditionDataStore.edit { prefs ->
            val json = prefs[KEY_NETWORKS] ?: "[]"
            val type = object : TypeToken<MutableList<SavedNetwork>>() {}.type
            val networks: MutableList<SavedNetwork> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) { mutableListOf() }
            
            val index = networks.indexOfFirst { it.id == network.id }
            if (index >= 0) {
                networks[index] = network
            } else {
                networks.add(network)
            }
            
            prefs[KEY_NETWORKS] = gson.toJson(networks)
        }
    }
    
    /**
     * Delete a saved network
     */
    suspend fun deleteNetwork(networkId: String) {
        context.wifiConditionDataStore.edit { prefs ->
            val json = prefs[KEY_NETWORKS] ?: "[]"
            val type = object : TypeToken<MutableList<SavedNetwork>>() {}.type
            val networks: MutableList<SavedNetwork> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) { mutableListOf() }
            
            networks.removeAll { it.id == networkId }
            prefs[KEY_NETWORKS] = gson.toJson(networks)
        }
    }
    
    /**
     * Enable/disable WiFi-based conditions
     */
    suspend fun setEnabled(enabled: Boolean) {
        context.wifiConditionDataStore.edit { prefs ->
            prefs[KEY_ENABLED] = enabled
        }
    }
    
    /**
     * Check if current WiFi matches any saved network
     */
    fun checkNetworkMatch(currentSsid: String?, networks: List<SavedNetwork>): SavedNetwork? {
        if (currentSsid.isNullOrEmpty()) return null
        
        // Remove quotes from SSID if present
        val cleanSsid = currentSsid.trim('"')
        
        return networks.find { 
            it.ssid.equals(cleanSsid, ignoreCase = true)
        }
    }
    
    /**
     * Get current WiFi SSID
     */
    @Suppress("DEPRECATION")
    fun getCurrentSsid(): String? {
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        val connectionInfo = wifiManager?.connectionInfo
        val ssid = connectionInfo?.ssid
        
        // Remove quotes if present
        return ssid?.trim('"')?.takeIf { it != "<unknown ssid>" }
    }
    
    /**
     * Register network callback for automatic detection
     */
    fun registerNetworkCallback(
        onNetworkAvailable: (String?) -> Unit,
        onNetworkLost: () -> Unit
    ) {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        
        val networkRequest = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .build()
        
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                val ssid = getCurrentSsid()
                _currentSsid.value = ssid
                _isConnected.value = true
                onNetworkAvailable(ssid)
            }
            
            override fun onLost(network: Network) {
                _currentSsid.value = null
                _isConnected.value = false
                onNetworkLost()
            }
        }
        
        connectivityManager.registerNetworkCallback(networkRequest, callback)
    }
    
    /**
     * Set currently active network trigger
     */
    suspend fun setActiveNetwork(networkId: String?) {
        context.wifiConditionDataStore.edit { prefs ->
            if (networkId != null) {
                prefs[KEY_ACTIVE_NETWORK] = networkId
            } else {
                prefs.remove(KEY_ACTIVE_NETWORK)
            }
        }
    }
    
    /**
     * Get preset networks
     */
    fun getPresetNetworks(): List<SavedNetwork> {
        return listOf(
            SavedNetwork(
                id = "preset_work",
                ssid = "Work WiFi",
                autoStartFocus = true,
                focusDurationMinutes = 45,
                icon = "💼",
                isTrusted = true
            ),
            SavedNetwork(
                id = "preset_home",
                ssid = "Home WiFi",
                autoStartFocus = false,
                focusDurationMinutes = 25,
                icon = "🏠",
                isTrusted = true
            ),
            SavedNetwork(
                id = "preset_cafe",
                ssid = "Starbucks WiFi",
                autoStartFocus = true,
                focusDurationMinutes = 30,
                icon = "☕",
                isTrusted = false // Public network - stricter blocking
            )
        )
    }
}

