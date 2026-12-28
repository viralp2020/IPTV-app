package com.iptv.data.repository

import com.iptv.data.portal.PortalApiClient
import com.iptv.data.store.PersistentStore
import com.iptv.domain.model.Channel
import com.iptv.domain.model.Category
import com.iptv.domain.model.Program
import com.iptv.domain.model.VOD
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class PortalRepositoryImpl(
    private val apiClient: PortalApiClient,
    private val persistentStore: PersistentStore
) : PortalRepository {

    override fun getChannels(): Flow<List<Channel>> = flow {
        emit(apiClient.getChannels())
    }

    override fun getPrograms(channelId: String): Flow<List<Program>> = flow {
        emit(apiClient.getPrograms(channelId))
    }

    override fun getVodList(): Flow<List<VOD>> = flow {
        emit(apiClient.getVodList())
    }

    override fun getCategories(): Flow<List<Category>> = flow {
        emit(apiClient.getChannels().groupBy { it.category }.map { (name, channels) ->
            Category(id = name, name = name, channelCount = channels.size)
        })
    }

    override suspend fun connect(portalUrl: String, macAddress: String): Boolean {
        return apiClient.connect(portalUrl, macAddress)
    }

    override fun isConnected(): Boolean = apiClient.isConnected()
}
