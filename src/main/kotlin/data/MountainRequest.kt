package org.delcom.data

import kotlinx.serialization.Serializable
import org.delcom.entities.Mountain

@Serializable
data class MountainRequest(
    var name: String = "",
    var province: String = "",
    var heightMdpl: Int = 0,
    var difficulty: String? = null,
    var description: String? = null,
    var pathGambar: String? = null,
) {

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "name" to name,
            "province" to province,
            "heightMdpl" to heightMdpl,
            "difficulty" to difficulty,
            "description" to description,
            "pathGambar" to pathGambar
        )
    }

    fun toEntity(): Mountain {
        return Mountain(
            name = name,
            province = province,
            heightMdpl = heightMdpl,
            difficulty = difficulty,
            description = description,
            pathGambar = pathGambar
        )
    }
}