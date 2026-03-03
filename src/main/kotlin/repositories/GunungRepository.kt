package org.delcom.repositories

import org.delcom.dao.MountainDAO
import org.delcom.entities.Mountain
import org.delcom.helpers.daoToModel
import org.delcom.helpers.suspendTransaction
import org.delcom.tables.MountainTable
import org.jetbrains.exposed.sql.SqlExpressionBuilder.like
import org.jetbrains.exposed.sql.SqlExpressionBuilder
import org.jetbrains.exposed.sql.or
import java.util.UUID

class MountainRepository : IMountainRepository {

    override suspend fun getMountains(search: String): List<Mountain> =
        suspendTransaction {
            if (search.isBlank()) {
                MountainDAO.all().map { daoToModel(it) }
            } else {
                val q = "%$search%"

                MountainDAO.find(
                    SqlExpressionBuilder.run {
                        (MountainTable.name like q) or
                                (MountainTable.province like q) or
                                (MountainTable.difficulty like q)
                    }
                ).map { daoToModel(it) }
            }
        }

    override suspend fun getMountainById(id: String): Mountain? =
        suspendTransaction {
            MountainDAO.findById(UUID.fromString(id))
                ?.let { daoToModel(it) }
        }

    override suspend fun getMountainByName(name: String): Mountain? =
        suspendTransaction {
            MountainDAO.find {
                MountainTable.name eq name
            }.firstOrNull()?.let { daoToModel(it) }
        }

    override suspend fun addMountain(mountain: Mountain): String =
        suspendTransaction {
            val newDao = MountainDAO.new(UUID.fromString(mountain.id)) {
                this.name = mountain.name
                this.province = mountain.province
                this.heightMdpl = mountain.heightMdpl
                this.difficulty = mountain.difficulty
                this.description = mountain.description
                this.pathGambar = mountain.pathGambar
                this.createdAt = mountain.createdAt
                this.updatedAt = mountain.updatedAt
            }
            newDao.id.value.toString()
        }

    override suspend fun updateMountain(id: String, newMountain: Mountain): Boolean =
        suspendTransaction {
            val dao = MountainDAO.findById(UUID.fromString(id))
                ?: return@suspendTransaction false

            dao.apply {
                name = newMountain.name
                province = newMountain.province
                heightMdpl = newMountain.heightMdpl
                difficulty = newMountain.difficulty
                description = newMountain.description
                pathGambar = newMountain.pathGambar
                updatedAt = newMountain.updatedAt
            }
            true
        }

    override suspend fun removeMountain(id: String): Boolean =
        suspendTransaction {
            val dao = MountainDAO.findById(UUID.fromString(id))
                ?: return@suspendTransaction false

            dao.delete()
            true
        }
}