package org.delcom.dao

import org.delcom.tables.MountainTable
import org.jetbrains.exposed.dao.Entity
import org.jetbrains.exposed.dao.EntityClass
import org.jetbrains.exposed.dao.id.EntityID
import java.util.UUID

class MountainDAO(id: EntityID<UUID>) : Entity<UUID>(id) {

    companion object : EntityClass<UUID, MountainDAO>(MountainTable)

    var name by MountainTable.name
    var province by MountainTable.province
    var heightMdpl by MountainTable.heightMdpl
    var difficulty by MountainTable.difficulty
    var description by MountainTable.description
    var pathGambar by MountainTable.pathGambar
    var createdAt by MountainTable.createdAt
    var updatedAt by MountainTable.updatedAt
}