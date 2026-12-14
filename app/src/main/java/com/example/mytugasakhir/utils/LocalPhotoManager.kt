package com.example.mytugasakhir.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.AtomicFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

class LocalPhotoManager(context: Context) {

    private val appContext = context.applicationContext

    private val resolver = appContext.contentResolver

    private val photoDirectory = File(
        appContext.noBackupFilesDir,
        "user_photos"
    )

    companion object {

        private const val PROFILE_FILE_NAME =
            "profile.jpg"

        private const val MAX_IMAGE_SIZE =
            1024

        private const val PREVIEW_IMAGE_SIZE =
            512

        private const val IMAGE_QUALITY =
            85

        private const val MAX_SOURCE_SIZE =
            20L * 1024L * 1024L
    }

    // =========================================
    // VALIDASI IDENTITAS
    // =========================================

    private fun validateId(id: Long) {

        require(id > 0) {
            "Identitas data tidak valid."
        }
    }

    // =========================================
    // FOLDER FOTO BERDASARKAN AKUN
    // =========================================

    private fun getUserDirectory(
        userId: Long
    ): File {

        validateId(userId)

        return File(
            photoDirectory,
            "user_$userId"
        )
    }

    private fun getProfileFile(
        userId: Long
    ): File {

        return File(
            getUserDirectory(userId),
            PROFILE_FILE_NAME
        )
    }

    private fun getSavingsDirectory(
        userId: Long
    ): File {

        return File(
            getUserDirectory(userId),
            "savings_goals"
        )
    }

    private fun getSavingsFile(
        userId: Long,
        goalId: Long
    ): File {

        validateId(goalId)

        return File(
            getSavingsDirectory(userId),
            "goal_$goalId.jpg"
        )
    }

    // =========================================
    // MENYIMPAN FOTO PROFIL
    // =========================================

    suspend fun saveProfilePhoto(
        userId: Long,
        sourceUri: Uri
    ): Uri = withContext(Dispatchers.IO) {

        val destination = getProfileFile(userId)

        saveImage(
            sourceUri = sourceUri,
            destination = destination
        )

        Uri.fromFile(destination)
    }

    // =========================================
    // MENGAMBIL FOTO PROFIL
    // =========================================

    suspend fun getProfilePhoto(
        userId: Long
    ): Uri? = withContext(Dispatchers.IO) {

        val file = getProfileFile(userId)

        if (file.isFile && file.length() > 0L) {
            Uri.fromFile(file)
        } else {
            null
        }
    }

    // =========================================
    // MENGHAPUS FOTO PROFIL
    // =========================================

    suspend fun deleteProfilePhoto(
        userId: Long
    ) = withContext(Dispatchers.IO) {

        deleteImage(
            getProfileFile(userId)
        )
    }

    // =========================================
    // MENYIMPAN FOTO TARGET TABUNGAN
    // =========================================

    suspend fun saveSavingsPhoto(
        userId: Long,
        goalId: Long,
        sourceUri: Uri
    ): Uri = withContext(Dispatchers.IO) {

        val destination = getSavingsFile(
            userId = userId,
            goalId = goalId
        )

        saveImage(
            sourceUri = sourceUri,
            destination = destination
        )

        Uri.fromFile(destination)
    }

    // =========================================
    // MENGAMBIL FOTO TARGET TABUNGAN
    // =========================================

    suspend fun getSavingsPhoto(
        userId: Long,
        goalId: Long
    ): Uri? = withContext(Dispatchers.IO) {

        val file = getSavingsFile(
            userId = userId,
            goalId = goalId
        )

        if (file.isFile && file.length() > 0L) {
            Uri.fromFile(file)
        } else {
            null
        }
    }

    // =========================================
    // MENGHAPUS FOTO TARGET TABUNGAN
    // =========================================

    suspend fun deleteSavingsPhoto(
        userId: Long,
        goalId: Long
    ) = withContext(Dispatchers.IO) {

        deleteImage(
            getSavingsFile(
                userId = userId,
                goalId = goalId
            )
        )
    }

    // =========================================
    // MEMUAT GAMBAR UNTUK TAMPILAN
    // =========================================

    suspend fun loadPhoto(
        uri: Uri
    ): Bitmap = withContext(Dispatchers.IO) {

        decodeImage(
            uri = uri,
            maxSize = PREVIEW_IMAGE_SIZE
        )
    }

    // =========================================
    // VALIDASI SUMBER GAMBAR
    // =========================================

    private fun validateImageSource(
        uri: Uri
    ) {

        require(uri.scheme == "content") {
            "Sumber foto tidak valid."
        }

        val mimeType = resolver.getType(uri)

        require(
            mimeType == null ||
                    mimeType.startsWith("image/")
        ) {
            "File yang dipilih bukan gambar."
        }

        resolver.openAssetFileDescriptor(
            uri,
            "r"
        )?.use { descriptor ->

            val size = descriptor.length

            require(
                size < 0L || size <= MAX_SOURCE_SIZE
            ) {
                "Ukuran foto maksimal 20 MB."
            }
        }
    }

    // =========================================
    // MENYIMPAN GAMBAR SECARA AMAN
    // =========================================

    private fun saveImage(
        sourceUri: Uri,
        destination: File
    ) {

        validateImageSource(sourceUri)

        val parentDirectory = destination.parentFile
            ?: throw IOException(
                "Folder penyimpanan tidak ditemukan."
            )

        if (
            !parentDirectory.exists() &&
            !parentDirectory.mkdirs()
        ) {
            throw IOException(
                "Folder foto tidak dapat dibuat."
            )
        }

        val bitmap = decodeImage(
            uri = sourceUri,
            maxSize = MAX_IMAGE_SIZE
        )

        try {

            val atomicFile = AtomicFile(destination)

            val outputStream = atomicFile.startWrite()

            try {

                val compressed = bitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    IMAGE_QUALITY,
                    outputStream
                )

                if (!compressed) {

                    throw IOException(
                        "Foto gagal disimpan."
                    )
                }

                atomicFile.finishWrite(outputStream)

            } catch (exception: Exception) {

                atomicFile.failWrite(outputStream)

                throw exception
            }

        } finally {

            bitmap.recycle()
        }
    }

    // =========================================
    // DECODE DAN OPTIMASI UKURAN GAMBAR
    // =========================================

    private fun decodeImage(
        uri: Uri,
        maxSize: Int
    ): Bitmap {

        require(maxSize > 0) {
            "Ukuran gambar tidak valid."
        }

        return if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
        ) {

            decodeModernImage(
                uri = uri,
                maxSize = maxSize
            )

        } else {

            decodeLegacyImage(
                uri = uri,
                maxSize = maxSize
            )
        }
    }

    // =========================================
    // ANDROID 9 DAN VERSI LEBIH BARU
    // =========================================

    @androidx.annotation.RequiresApi(
        Build.VERSION_CODES.P
    )
    private fun decodeModernImage(
        uri: Uri,
        maxSize: Int
    ): Bitmap {

        val source = if (uri.scheme == "file") {

            val path = uri.path
                ?: throw IOException(
                    "Lokasi foto tidak ditemukan."
                )

            ImageDecoder.createSource(
                File(path)
            )

        } else {

            ImageDecoder.createSource(
                resolver,
                uri
            )
        }

        return ImageDecoder.decodeBitmap(source) {
                decoder,
                info,
                _ ->

            decoder.allocator =
                ImageDecoder.ALLOCATOR_SOFTWARE

            decoder.setOnPartialImageListener {
                false
            }

            val width = info.size.width
            val height = info.size.height

            require(width > 0 && height > 0) {
                "Dimensi gambar tidak valid."
            }

            val largestSide = maxOf(width, height)

            if (largestSide > maxSize) {

                val scale =
                    maxSize.toFloat() /
                            largestSide.toFloat()

                val targetWidth =
                    (width * scale)
                        .toInt()
                        .coerceAtLeast(1)

                val targetHeight =
                    (height * scale)
                        .toInt()
                        .coerceAtLeast(1)

                decoder.setTargetSize(
                    targetWidth,
                    targetHeight
                )
            }
        }
    }

    // =========================================
    // KOMPATIBILITAS ANDROID LAMA
    // =========================================

    private fun decodeLegacyImage(
        uri: Uri,
        maxSize: Int
    ): Bitmap {

        val boundsOptions =
            BitmapFactory.Options().apply {

                inJustDecodeBounds = true
            }

        resolver.openInputStream(uri)?.use { stream ->

            BitmapFactory.decodeStream(
                stream,
                null,
                boundsOptions
            )

        } ?: throw IOException(
            "Foto tidak dapat dibuka."
        )

        val width = boundsOptions.outWidth
        val height = boundsOptions.outHeight

        require(width > 0 && height > 0) {
            "File gambar tidak valid."
        }

        val largestSide = maxOf(width, height)

        var sampleSize = 1

        while (
            largestSide / sampleSize > maxSize
        ) {

            sampleSize *= 2
        }

        val decodeOptions =
            BitmapFactory.Options().apply {

                inSampleSize = sampleSize

                inPreferredConfig =
                    Bitmap.Config.ARGB_8888
            }

        return resolver.openInputStream(uri)
            ?.use { stream ->

                BitmapFactory.decodeStream(
                    stream,
                    null,
                    decodeOptions
                )

            } ?: throw IOException(
            "Foto gagal diproses."
        )
    }

    // =========================================
    // MENGHAPUS FILE GAMBAR
    // =========================================

    private fun deleteImage(file: File) {

        val atomicFile = AtomicFile(file)

        atomicFile.delete()

        if (file.exists()) {

            throw IOException(
                "Foto gagal dihapus."
            )
        }
    }
}
