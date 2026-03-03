package org.delcom.helpers

import kotlinx.coroutines.Dispatchers
import org.delcom.dao.PlantDAO
import org.delcom.dao.MountainDAO
import org.delcom.entities.Plant
import org.delcom.entities.Mountain
import org.jetbrains.exposed.sql.Transaction
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

suspend fun <T> suspendTransaction(block: Transaction.() -> T): T =
    newSuspendedTransaction(Dispatchers.IO, statement = block)

// ✅ mapping Plants
fun daoToModel(dao: PlantDAO) = Plant(
    dao.id.value.toString(),
    dao.nama,
    dao.pathGambar,
    dao.deskripsi,
    dao.manfaat,
    dao.efekSamping,
    dao.createdAt,
    dao.updatedAt
)

// ✅ mapping Mountains
fun daoToModel(dao: MountainDAO) = Mountain(
    id = dao.id.value.toString(),
    name = dao.name,
    province = dao.province,
    heightMdpl = dao.heightMdpl,
    difficulty = dao.difficulty,
    description = dao.description,
    pathGambar = dao.pathGambar,
    createdAt = dao.createdAt,
    updatedAt = dao.updatedAt
)