package com.iptv.ui.tv

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iptv.data.repository.PortalRepository
import com.iptv.data.store.PersistentStore
import com.iptv.domain.model.Channel
import com.iptv.domain.model.Program
import com.iptv.domain.model.VOD
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class IPTVViewModel(private val repository: PortalRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    data class UiState(
        val isConnected: Boolean = false,
        val isConnecting: Boolean = false,
        val channels: List<Channel> = emptyList(),
        val programs: List<Program> = emptyList(),
        val vodList: List<VOD> = emptyList(),
        val categories: List<String> = emptyList(),
        val selectedChannel: Channel? = null,
        val error: String? = null,
        val showDetail: Boolean = false,
        val showLogin: Boolean = true
    )

    val isConnected: Boolean = _uiState.value.isConnected

    fun markConnected() {
        _uiState.value = _uiState.value.copy(isConnected = true, showLogin = false)
    }

    fun showError(error: String) {
        _uiState.value = _uiState.value.copy(error = error, isConnecting = false)
    }

    fun connect(portalUrl: String, macAddress: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isConnecting = true, error = null)
            PersistentStore.savePortalUrl(portalUrl)
            PersistentStore.saveMacAddress(macAddress)
            val success = repository.connect(portalUrl, macAddress)
            if (success) {
                loadChannels()
                loadVod()
                loadCategories()
                _uiState.value = _uiState.value.copy(
                    isConnected = true,
                    isConnecting = false,
                    showLogin = false
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isConnected = false,
                    isConnecting = false,
                    error = "Failed to connect. Check URL and MAC address."
                )
            }
        }
    }

    private fun loadChannels() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isConnecting = true)
            val channels = repository.getChannels().first()
            _uiState.value = _uiState.value.copy(
                channels = channels,
                isConnecting = false
            )
        }
    }

    fun loadVod() {
        viewModelScope.launch {
            val vod = repository.getVodList().first()
            _uiState.value = _uiState.value.copy(vodList = vod)
        }
    }

    fun loadCategories() {
        viewModelScope.launch {
            val cats = repository.getCategories().first()
            _uiState.value = _uiState.value.copy(categories = cats.map { it.name })
        }
    }

    fun loadPrograms(channelId: String) {
        viewModelScope.launch {
            val programs = repository.getPrograms(channelId).first()
            _uiState.value = _uiState.value.copy(programs = programs)
        }
    }

    fun selectChannel(channel: Channel) {
        _uiState.value = _uiState.value.copy(
            selectedChannel = channel,
            showDetail = true
        )
    }

    fun closeDetail() {
        _uiState.value = _uiState.value.copy(showDetail = false, selectedChannel = null)
    }
}
