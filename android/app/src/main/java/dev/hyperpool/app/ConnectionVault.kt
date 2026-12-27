package dev.hyperpool.app

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal data class StoredConnection(
    val providerId: String,
    val endpoint: String,
    val accessToken: String,
)

/** Stores provider endpoints and bearer tokens encrypted with an Android Keystore AES key. */
internal class ConnectionVault(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    fun read(): List<StoredConnection> {
        val encrypted = preferences.getString(KEY_CIPHERTEXT, null) ?: return emptyList()
        val iv = preferences.getString(KEY_IV, null)?.let { Base64.decode(it, Base64.NO_WRAP) }
            ?: throw IllegalStateException("Saved provider credentials are incomplete.")
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(TAG_BITS, iv))
        val bytes = cipher.doFinal(Base64.decode(encrypted, Base64.NO_WRAP))
        val payload = JSONArray(String(bytes, StandardCharsets.UTF_8))
        return (0 until payload.length()).mapNotNull { index ->
            val item = payload.optJSONObject(index) ?: return@mapNotNull null
            StoredConnection(
                providerId = item.optString("providerId"),
                endpoint = item.optString("endpoint"),
                accessToken = item.optString("accessToken"),
            ).takeIf { it.providerId.isNotBlank() && it.endpoint.isNotBlank() }
        }
    }

    fun write(connections: Map<String, McpConnection>) {
        writeStored(
            connections.map { (providerId, connection) ->
                StoredConnection(providerId, connection.endpoint, connection.accessToken)
            },
        )
    }

    fun remove(providerId: String) {
        writeStored(read().filterNot { it.providerId == providerId })
    }

    private fun writeStored(connections: List<StoredConnection>) {
        if (connections.isEmpty()) {
            check(preferences.edit().clear().commit()) { "Could not remove saved provider credentials." }
            return
        }
        val payload = JSONArray()
        connections.forEach { connection ->
            payload.put(
                JSONObject()
                    .put("providerId", connection.providerId)
                    .put("endpoint", connection.endpoint)
                    .put("accessToken", connection.accessToken),
            )
        }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val encrypted = Base64.encodeToString(cipher.doFinal(payload.toString().toByteArray(StandardCharsets.UTF_8)), Base64.NO_WRAP)
        val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        check(preferences.edit().putString(KEY_IV, iv).putString(KEY_CIPHERTEXT, encrypted).commit()) {
            "Could not save encrypted provider credentials on this device."
        }
    }

    fun clear() {
        check(preferences.edit().clear().commit()) { "Could not remove saved provider credentials." }
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        if (keyStore.containsAlias(KEY_ALIAS)) keyStore.deleteEntry(KEY_ALIAS)
    }

    private fun secretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build(),
        )
        return generator.generateKey()
    }

    private companion object {
        const val FILE_NAME = "hyperpool_encrypted_connections"
        const val KEY_ALIAS = "hyperpool.provider.credentials.v1"
        const val KEY_IV = "iv"
        const val KEY_CIPHERTEXT = "ciphertext"
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val TAG_BITS = 128
    }
}
