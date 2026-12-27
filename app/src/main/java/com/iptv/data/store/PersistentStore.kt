package com.iptv.data.store

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PersistentStore {

    private const val PREFS_NAME = "iptv_app_prefs"
    private const val KEY_PORTAL_URL = "portal_url"
    private const val KEY_MAC_ADDRESS = "mac_address"

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun savePortalUrl(url: String) {
        prefs?.edit()?.putString(KEY_PORTAL_URL, url)?.apply()
    }

    fun saveMacAddress(mac: String) {
        prefs?.edit()?.putString(KEY_MAC_ADDRESS, mac)?.apply()
    }

    fun getPortalUrl(): String? = prefs?.getString(KEY_PORTAL_URL, null)

    fun getMacAddress(): String? = prefs?.getString(KEY_MAC_ADDRESS, null)

    fun hasCredentials(): Boolean =
        getPortalUrl()?.isNotEmpty() == true && getMacAddress()?.isNotEmpty() == true

    suspend fun savePortalUrlAsync(url: String, dispatcher: CoroutineDispatcher = Dispatchers.IO) {
        withContext(dispatcher) { savePortalUrl(url) }
    }

    suspend fun saveMacAddressAsync(mac: String, dispatcher: CoroutineDispatcher = Dispatchers.IO) {
        withContext(dispatcher) { saveMacAddress(mac) }
    }
}
