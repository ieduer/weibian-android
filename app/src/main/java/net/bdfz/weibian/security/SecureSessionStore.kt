package net.bdfz.weibian.security

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.core.content.edit
import net.bdfz.weibian.auth.PendingSignIn
import net.bdfz.weibian.auth.PendingSignInStore
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class AppSession(
    val slug: String,
    val displayName: String,
    /** `bdfz_uc_session=...`，原样作为 Cookie 头发送 */
    val cookie: String,
)

/**
 * 会话安全存储。
 *
 * 会话 Cookie 等同于用户身份，绝不明文落盘：密钥由 AndroidKeyStore 持有并且
 * 不可导出，App 只拿到句柄。解密失败一律清空重登，不做降级读取——
 * 一个读不出来的会话，最坏的处理方式是猜。
 *
 * 论坛登录的待完成尝试（state、PKCE verifier、开始时间）用同一把密钥加密后
 * 存在同一个偏好文件里：它同样不进备份，进程在浏览器前台期间被回收也还在。
 */
class SecureSessionStore(context: Context) : PendingSignInStore {
    private val prefs = context.applicationContext
        .getSharedPreferences("weibian_secure_session", Context.MODE_PRIVATE)

    fun read(): AppSession? = synchronized(SESSION_LOCK) {
        val encoded = prefs.getString(KEY_SESSION, null) ?: return@synchronized null
        runCatching {
            val json = JSONObject(decrypt(encoded))
            AppSession(
                slug = json.getString("slug"),
                displayName = json.optString("displayName", json.getString("slug")),
                cookie = json.getString("cookie"),
            )
        }.getOrElse {
            clearLocked()
            null
        }
    }

    fun write(session: AppSession) = synchronized(SESSION_LOCK) {
        val clearText = JSONObject()
            .put("slug", session.slug)
            .put("displayName", session.displayName)
            .put("cookie", session.cookie)
            .toString()
        prefs.edit()
            .putString(KEY_SESSION, encrypt(clearText))
            .apply()
    }

    fun replaceIfUnchanged(
        expected: AppSession,
        replacement: AppSession,
    ): Boolean = synchronized(SESSION_LOCK) {
        if (read() != expected) return@synchronized false
        write(replacement)
        true
    }

    fun clearIfUnchanged(expected: AppSession): Boolean = synchronized(SESSION_LOCK) {
        if (read() != expected) return@synchronized false
        clearLocked()
        true
    }

    fun clear() = synchronized(SESSION_LOCK) {
        clearLocked()
    }

    private fun clearLocked() {
        prefs.edit().remove(KEY_SESSION).apply()
    }

    override fun readPendingSignIn(): PendingSignIn? = synchronized(SESSION_LOCK) {
        val encoded = prefs.getString(KEY_PENDING_SIGN_IN, null) ?: return@synchronized null
        val pending = runCatching { PendingSignIn.fromJsonOrNull(decrypt(encoded)) }.getOrNull()
        // 解不开或格式不对的尝试同样不猜：丢掉，让用户重新点一次登录。
        if (pending == null) clearPendingLocked()
        pending
    }

    /** 同步落盘（commit）：接下来就要打开浏览器，本进程未必能活到它回来。 */
    override fun writePendingSignIn(pending: PendingSignIn): Unit = synchronized(SESSION_LOCK) {
        val saved = prefs.edit()
            .putString(KEY_PENDING_SIGN_IN, encrypt(pending.toJson()))
            .commit()
        check(saved) { "Pending sign-in could not be saved." }
    }

    override fun clearPendingSignIn(): Unit = synchronized(SESSION_LOCK) {
        clearPendingLocked()
    }

    private fun clearPendingLocked() {
        prefs.edit { remove(KEY_PENDING_SIGN_IN) }
    }

    private fun encrypt(clearText: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val encrypted = cipher.doFinal(clearText.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(cipher.iv + encrypted, Base64.NO_WRAP)
    }

    private fun decrypt(encoded: String): String {
        val bytes = Base64.decode(encoded, Base64.NO_WRAP)
        require(bytes.size > IV_SIZE)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            secretKey(),
            GCMParameterSpec(TAG_SIZE_BITS, bytes.copyOfRange(0, IV_SIZE)),
        )
        return String(cipher.doFinal(bytes.copyOfRange(IV_SIZE, bytes.size)), Charsets.UTF_8)
    }

    private fun secretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE).run {
            init(
                KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .apply {
                        // 锁屏后仍需后台同步，故不要求解锁；API 24 起可用。
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            setUserAuthenticationRequired(false)
                        }
                    }
                    .build(),
            )
            generateKey()
        }
    }

    private companion object {
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val KEY_ALIAS = "weibian_session_key"
        const val KEY_SESSION = "session"
        const val KEY_PENDING_SIGN_IN = "pending_forum_sign_in"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_SIZE = 12
        const val TAG_SIZE_BITS = 128
        val SESSION_LOCK = Any()
    }
}
