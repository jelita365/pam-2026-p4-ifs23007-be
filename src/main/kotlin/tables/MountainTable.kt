package org.delcom.tables

import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.kotlin.datetime.timestamp

object MountainTable : UUIDTable("mountains") {

    val name = varchar("name", 120)
    val province = varchar("province", 120)
    val heightMdpl = integer("height_mdpl")

    val difficulty = varchar("difficulty", 50).nullable()
    val description = text("description").nullable()
    val pathGambar = varchar("path_gambar", 255).nullable()

    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at")
}