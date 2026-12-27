package com.iptv.domain.model

data class Channel(
    val id: String,
    val name: String,
    val number: Int,
    val logoUrl: String?,
    val category: String,
    val isFavorites: Boolean = false
)

data class Program(
    val id: String,
    val title: String,
    val description: String?,
    val startTime: Long,
    val endTime: Long,
    val channelId: String,
    val posterUrl: String?,
    val isLive: Boolean = false
)

data class VOD(
    val id: String,
    val title: String,
    val description: String?,
    val posterUrl: String?,
    val durationMs: Long,
    val category: String,
    val streamUrl: String?
)

data class Category(
    val id: String,
    val name: String,
    val channelCount: Int
)
