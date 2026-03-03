package org.delcom.repositories

import org.delcom.entities.Mountain

interface IMountainRepository {

    suspend fun getMountains(search: String): List<Mountain>

    suspend fun getMountainById(id: String): Mountain?

    suspend fun getMountainByName(name: String): Mountain?

    suspend fun addMountain(mountain: Mountain): String

    suspend fun updateMountain(id: String, newMountain: Mountain): Boolean

    suspend fun removeMountain(id: String): Boolean
}