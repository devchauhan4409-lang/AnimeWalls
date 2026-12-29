package com.animewalls.app.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SafebooruPostDto(
    val id: Long = 0,
    val width: Int = 0,
    val height: Int = 0,
    val directory: String = "",
    val image: String = "",
    val rating: String = "general",
    val score: Int = 0,
    val source: String? = null,
    val owner: String? = null,
    val sample: Boolean = false,
    val tags: String = ""
)
