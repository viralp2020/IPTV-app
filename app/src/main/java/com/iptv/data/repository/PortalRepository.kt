package com.iptv.data.repository

import com.iptv.domain.model.Channel
import com.iptv.domain.model.Program
import com.iptv.domain.model.VOD
import kotlinx.coroutines.flow.Flow

interface PortalRepository {
    fun getChannels(): Flow<List<Channel>>
    fun getPrograms(channelId: String): Flow<List<Program>>
    fun getVodList(): Flow<List<VOD>>
    fun getCategories(): Flow<List<com.iptv.domain.model.Category>>
    suspend fun connect(portalUrl: String, macAddress: String): Boolean
    fun isConnected(): Boolean
}
