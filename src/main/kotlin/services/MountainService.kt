package org.delcom.services

import io.ktor.http.*
import io.ktor.http.content.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.util.cio.*
import io.ktor.utils.io.copyAndClose
import org.delcom.data.AppException
import org.delcom.data.DataResponse
import org.delcom.data.MountainRequest
import org.delcom.helpers.ValidatorHelper
import org.delcom.repositories.IMountainRepository
import java.io.File
import java.util.UUID

class MountainService(private val mountainRepository: IMountainRepository) {

    // =============================
    // GET ALL
    // =============================
    suspend fun getAllMountains(call: ApplicationCall) {
        val search = call.request.queryParameters["search"] ?: ""

        val mountains = mountainRepository.getMountains(search)

        val response = DataResponse(
            "success",
            "Berhasil mengambil daftar gunung",
            mapOf(Pair("mountains", mountains))
        )
        call.respond(response)
    }

    // =============================
    // GET BY ID
    // =============================
    suspend fun getMountainById(call: ApplicationCall) {
        val id = call.parameters["id"]
            ?: throw AppException(400, "ID gunung tidak boleh kosong!")

        val mountain = mountainRepository.getMountainById(id)
            ?: throw AppException(404, "Data gunung tidak tersedia!")

        val response = DataResponse(
            "success",
            "Berhasil mengambil data gunung",
            mapOf(Pair("mountain", mountain))
        )
        call.respond(response)
    }

    // =============================
    // MULTIPART REQUEST
    // =============================
    private suspend fun getMountainRequest(call: ApplicationCall): MountainRequest {
        val req = MountainRequest()

        val multipartData = call.receiveMultipart(formFieldLimit = 1024 * 1024 * 5)

        multipartData.forEachPart { part ->
            when (part) {

                is PartData.FormItem -> {
                    when (part.name) {
                        "name" -> req.name = part.value.trim()
                        "province" -> req.province = part.value.trim()
                        "heightMdpl" -> req.heightMdpl = part.value.trim().toIntOrNull() ?: 0
                        "difficulty" -> req.difficulty = part.value.trim().ifBlank { null }
                        "description" -> req.description = part.value
                    }
                }

                is PartData.FileItem -> {
                    val ext = part.originalFileName
                        ?.substringAfterLast('.', "")
                        ?.let { if (it.isNotEmpty()) ".$it" else "" }
                        ?: ""

                    val fileName = UUID.randomUUID().toString() + ext
                    val filePath = "uploads/mountains/$fileName"

                    val file = File(filePath)
                    file.parentFile.mkdirs()

                    part.provider().copyAndClose(file.writeChannel())
                    req.pathGambar = filePath
                }

                else -> {}
            }
            part.dispose()
        }

        return req
    }

    // =============================
    // VALIDATION
    // =============================
    private fun validateMountainRequest(req: MountainRequest) {
        val validator = ValidatorHelper(req.toMap())

        validator.required("name", "Nama gunung tidak boleh kosong")
        validator.required("province", "Provinsi tidak boleh kosong")
        validator.required("pathGambar", "Gambar tidak boleh kosong")

        validator.validate()

        if (req.heightMdpl <= 0) {
            throw AppException(400, "heightMdpl: Ketinggian (mdpl) harus lebih dari 0")
        }

        val file = File(req.pathGambar ?: "")
        if (!file.exists()) {
            throw AppException(400, "Gambar gunung gagal diupload!")
        }
    }

    // =============================
    // CREATE
    // =============================
    suspend fun createMountain(call: ApplicationCall) {

        val req = getMountainRequest(call)
        validateMountainRequest(req)

        val exist = mountainRepository.getMountainByName(req.name)
        if (exist != null) {
            val tmpFile = File(req.pathGambar!!)
            if (tmpFile.exists()) tmpFile.delete()

            throw AppException(409, "Gunung dengan nama ini sudah terdaftar!")
        }

        val id = mountainRepository.addMountain(req.toEntity())

        val response = DataResponse(
            "success",
            "Berhasil menambahkan data gunung",
            mapOf(Pair("mountainId", id))
        )

        call.respond(response)
    }

    // =============================
    // UPDATE
    // =============================
    suspend fun updateMountain(call: ApplicationCall) {

        val id = call.parameters["id"]
            ?: throw AppException(400, "ID gunung tidak boleh kosong!")

        val old = mountainRepository.getMountainById(id)
            ?: throw AppException(404, "Data gunung tidak tersedia!")

        val req = getMountainRequest(call)

        if (req.pathGambar.isNullOrEmpty()) {
            req.pathGambar = old.pathGambar
        }

        // kalau user tidak isi heightMdpl di form, bisa kebaca 0 -> pakai data lama
        if (req.heightMdpl <= 0) {
            req.heightMdpl = old.heightMdpl
        }

        validateMountainRequest(req)

        if (req.name != old.name) {
            val exist = mountainRepository.getMountainByName(req.name)
            if (exist != null) {
                throw AppException(409, "Gunung dengan nama ini sudah terdaftar!")
            }
        }

        if (req.pathGambar != old.pathGambar) {
            val oldFile = File(old.pathGambar ?: "")
            if (oldFile.exists()) oldFile.delete()
        }

        val isUpdated = mountainRepository.updateMountain(id, req.toEntity())

        if (!isUpdated) {
            throw AppException(400, "Gagal memperbarui data gunung!")
        }

        val response = DataResponse(
            "success",
            "Berhasil mengubah data gunung",
            null
        )

        call.respond(response)
    }

    // =============================
    // DELETE
    // =============================
    suspend fun deleteMountain(call: ApplicationCall) {

        val id = call.parameters["id"]
            ?: throw AppException(400, "ID gunung tidak boleh kosong!")

        val old = mountainRepository.getMountainById(id)
            ?: throw AppException(404, "Data gunung tidak tersedia!")

        val oldFile = File(old.pathGambar ?: "")

        val isDeleted = mountainRepository.removeMountain(id)
        if (!isDeleted) {
            throw AppException(400, "Gagal menghapus data gunung!")
        }

        if (oldFile.exists()) {
            oldFile.delete()
        }

        val response = DataResponse(
            "success",
            "Berhasil menghapus data gunung",
            null
        )

        call.respond(response)
    }

    // =============================
    // GET IMAGE
    // =============================
    suspend fun getMountainImage(call: ApplicationCall) {

        val id = call.parameters["id"]
            ?: return call.respond(HttpStatusCode.BadRequest)

        val mountain = mountainRepository.getMountainById(id)
            ?: return call.respond(HttpStatusCode.NotFound)

        val file = File(mountain.pathGambar ?: "")
        if (!file.exists()) {
            return call.respond(HttpStatusCode.NotFound)
        }

        call.respondFile(file)
    }
}