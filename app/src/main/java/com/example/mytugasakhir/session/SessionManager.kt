package com.example.mytugasakhir.session

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

// =========================================
// DATA SESI PENGGUNA
// =========================================

class UserSession(
    val userId: Long,
    val name: String,
    val email: String,
    val accessToken: String,
    val refreshToken: String
)

// =========================================
// SESSION MANAGER
// =========================================

class SessionManager(context: Context) {

    private val appContext =
        context.applicationContext

    private val sessionFile = AtomicFile(
        File(
            appContext.noBackupFilesDir,
            "secure_session.bin"
        )
    )

    private val mutex = Mutex()

    private val _session =
        MutableStateFlow<UserSession?>(null)

    val session: StateFlow<UserSession?> =
        _session.asStateFlow()

    companion object {

        private const val KEYSTORE_PROVIDER =
            "AndroidKeyStore"

        private const val KEY_ALIAS =
            "catatankeuanganku_session_key"

        private const val TRANSFORMATION =
            "AES/GCM/NoPadding"

        private const val GCM_TAG_LENGTH =
            128

        private const val IV_LENGTH =
            12
    }

    // =========================================
    // MENYIMPAN SESI LOGIN
    // =========================================

    suspend fun saveSession(
        userId: Long,
        name: String,
        email: String,
        accessToken: String,
        refreshToken: String
    ) = withContext(Dispatchers.IO) {

        mutex.withLock {

            require(userId > 0) {
                "Identitas pengguna tidak valid."
            }

            require(name.isNotBlank()) {
                "Nama pengguna tidak valid."
            }

            require(email.isNotBlank()) {
                "Email pengguna tidak valid."
            }

            require(accessToken.isNotBlank()) {
                "Access token tidak valid."
            }

            require(refreshToken.isNotBlank()) {
                "Refresh token tidak valid."
            }

            val newSession = UserSession(
                userId = userId,
                name = name.trim(),
                email = email.trim(),
                accessToken = accessToken,
                refreshToken = refreshToken
            )

            persistSession(newSession)

            _session.value = newSession
        }
    }

    // =========================================
    // MEMULIHKAN SESI SAAT APLIKASI DIBUKA
    // =========================================

    suspend fun restoreSession(): UserSession? =
        withContext(Dispatchers.IO) {

            mutex.withLock {

                val restoredSession = try {

                    val encryptedData =
                        sessionFile.readFully()

                    val decryptedData =
                        decrypt(encryptedData)

                    val json = JSONObject(
                        decryptedData.toString(
                            Charsets.UTF_8
                        )
                    )

                    UserSession(
                        userId = json.getLong("user_id"),
                        name = json.getString("name"),
                        email = json.getString("email"),
                        accessToken = json.getString(
                            "access_token"
                        ),
                        refreshToken = json.getString(
                            "refresh_token"
                        )
                    ).takeIf {

                        it.userId > 0 &&
                                it.name.isNotBlank() &&
                                it.email.isNotBlank() &&
                                it.accessToken.isNotBlank() &&
                                it.refreshToken.isNotBlank()
                    }

                } catch (exception: Exception) {

                    null
                }

                if (restoredSession == null) {

                    _session.value = null

                    sessionFile.delete()

                    return@withLock null
                }

                _session.value = restoredSession

                restoredSession
            }
        }

    // =========================================
    // MEMERIKSA SESI LOKAL
    // =========================================

    fun hasLocalSession(): Boolean {

        return _session.value != null
    }

    // =========================================
    // MENGAMBIL IDENTITAS AKUN AKTIF
    // =========================================

    fun getUserId(): Long? {

        return _session.value?.userId
    }

    fun getUserName(): String? {

        return _session.value?.name
    }

    fun getUserEmail(): String? {

        return _session.value?.email
    }

    // =========================================
    // MENGAMBIL TOKEN JWT
    // =========================================

    fun getAccessToken(): String? {

        return _session.value?.accessToken
    }

    fun getRefreshToken(): String? {

        return _session.value?.refreshToken
    }

    // =========================================
    // MEMPERBARUI TOKEN
    // =========================================

    suspend fun updateTokens(
        expectedUserId: Long,
        expectedRefreshToken: String,
        accessToken: String,
        refreshToken: String
    ): Boolean = withContext(Dispatchers.IO) {

        mutex.withLock {

            val currentSession = _session.value
                ?: return@withLock false

            // Mencegah respons akun sebelumnya
            // mengubah sesi akun yang sedang aktif.

            if (
                currentSession.userId != expectedUserId ||
                currentSession.refreshToken !=
                expectedRefreshToken
            ) {

                return@withLock false
            }

            require(accessToken.isNotBlank()) {
                "Access token tidak valid."
            }

            require(refreshToken.isNotBlank()) {
                "Refresh token tidak valid."
            }

            val updatedSession = UserSession(
                userId = currentSession.userId,
                name = currentSession.name,
                email = currentSession.email,
                accessToken = accessToken,
                refreshToken = refreshToken
            )

            persistSession(updatedSession)

            _session.value = updatedSession

            true
        }
    }

    // =========================================
    // MEMPERBARUI INFORMASI PROFIL
    // =========================================

    suspend fun updateProfile(
        expectedSession: UserSession,
        name: String,
        email: String
    ): Boolean = withContext(Dispatchers.IO) {

        mutex.withLock {

            val currentSession = _session.value
                ?: return@withLock false

            if (currentSession !== expectedSession) {

                return@withLock false
            }

            require(name.isNotBlank()) {
                "Nama tidak boleh kosong."
            }

            require(email.isNotBlank()) {
                "Email tidak boleh kosong."
            }

            val updatedSession = UserSession(
                userId = currentSession.userId,
                name = name.trim(),
                email = email.trim(),
                accessToken =
                    currentSession.accessToken,
                refreshToken =
                    currentSession.refreshToken
            )

            persistSession(updatedSession)

            _session.value = updatedSession

            true
        }
    }

    // =========================================
    // MEMBERSIHKAN SESI SAAT LOGOUT
    // =========================================

    suspend fun clearSession() =
        withContext(Dispatchers.IO) {

            mutex.withLock {

                _session.value = null

                sessionFile.delete()

                if (sessionFile.baseFile.exists()) {

                    throw IOException(
                        "Sesi lokal gagal dihapus."
                    )
                }
            }
        }

    // =========================================
    // PENYIMPANAN SESI TERENKRIPSI
    // =========================================

    private fun persistSession(
        userSession: UserSession
    ) {

        val json = JSONObject().apply {

            put(
                "user_id",
                userSession.userId
            )

            put(
                "name",
                userSession.name
            )

            put(
                "email",
                userSession.email
            )

            put(
                "access_token",
                userSession.accessToken
            )

            put(
                "refresh_token",
                userSession.refreshToken
            )
        }

        val encryptedData = encrypt(
            json.toString().toByteArray(
                Charsets.UTF_8
            )
        )

        val outputStream =
            sessionFile.startWrite()

        try {

            outputStream.write(
                encryptedData
            )

            sessionFile.finishWrite(
                outputStream
            )

        } catch (exception: Exception) {

            sessionFile.failWrite(
                outputStream
            )

            throw exception
        }
    }

    // =========================================
    // ANDROID KEYSTORE
    // =========================================

    private fun getOrCreateSecretKey(): SecretKey {

        val keyStore = KeyStore.getInstance(
            KEYSTORE_PROVIDER
        ).apply {

            load(null)
        }

        val existingKey = keyStore.getKey(
            KEY_ALIAS,
            null
        ) as? SecretKey

        if (existingKey != null) {

            return existingKey
        }

        val keyGenerator =
            KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                KEYSTORE_PROVIDER
            )

        val keySpecification =
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or
                        KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(
                    KeyProperties.BLOCK_MODE_GCM
                )
                .setEncryptionPaddings(
                    KeyProperties.ENCRYPTION_PADDING_NONE
                )
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build()

        keyGenerator.init(
            keySpecification
        )

        return keyGenerator.generateKey()
    }

    // =========================================
    // ENKRIPSI DATA SESI
    // =========================================

    private fun encrypt(
        plainData: ByteArray
    ): ByteArray {

        val cipher = Cipher.getInstance(
            TRANSFORMATION
        )

        cipher.init(
            Cipher.ENCRYPT_MODE,
            getOrCreateSecretKey()
        )

        val iv = cipher.iv

        require(iv.size == IV_LENGTH) {
            "Parameter enkripsi tidak valid."
        }

        val encryptedData =
            cipher.doFinal(plainData)

        return iv + encryptedData
    }

    // =========================================
    // DEKRIPSI DATA SESI
    // =========================================

    private fun decrypt(
        encryptedData: ByteArray
    ): ByteArray {

        require(
            encryptedData.size >= IV_LENGTH + 16
        ) {
            "Data sesi tidak valid."
        }

        val iv = encryptedData.copyOfRange(
            0,
            IV_LENGTH
        )

        val cipherData =
            encryptedData.copyOfRange(
                IV_LENGTH,
                encryptedData.size
            )

        val cipher = Cipher.getInstance(
            TRANSFORMATION
        )

        val parameterSpec =
            GCMParameterSpec(
                GCM_TAG_LENGTH,
                iv
            )

        cipher.init(
            Cipher.DECRYPT_MODE,
            getOrCreateSecretKey(),
            parameterSpec
        )

        return cipher.doFinal(
            cipherData
        )
    }
}
