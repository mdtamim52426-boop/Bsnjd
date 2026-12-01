package com.example.data

import android.content.Context
import android.content.SharedPreferences
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

data class BlockedLogItem(
    val timestamp: Long,
    val reason: String,
    val sourceApp: String
)

class SecurityPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("pureshield_security_prefs", Context.MODE_PRIVATE)

    companion object {
        @Volatile
        private var INSTANCE: SecurityPreferences? = null

        fun getInstance(context: Context): SecurityPreferences {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SecurityPreferences(context).also { INSTANCE = it }
            }
        }

        private const val KEY_PASSWORD_HASH = "key_password_hash"
        private const val KEY_SECURITY_Q = "key_security_q"
        private const val KEY_SECURITY_A_HASH = "key_security_a_hash"
        private const val KEY_PROTECTION_ENABLED = "key_protection_enabled"
        private const val KEY_UNINSTALL_SHIELD_ENABLED = "key_uninstall_shield_enabled"
        private const val KEY_ADULT_APPS_BLOCKED = "key_adult_apps_blocked"
        private const val KEY_STREAK_START_TIME = "key_streak_start_time"
        private const val KEY_BLOCKED_COUNT = "key_blocked_count"
        private const val KEY_BLOCKED_LOGS = "key_blocked_logs"
        private const val KEY_CUSTOM_KEYWORDS = "key_custom_keywords"
        private const val KEY_LANGUAGE = "key_language"
        private const val KEY_GRACE_UNTIL = "key_grace_until"
    }

    private fun hashString(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(input.trim().toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { "%02x".format(it) }
    }

    fun isPasswordSet(): Boolean {
        val hash = prefs.getString(KEY_PASSWORD_HASH, null)
        return !hash.isNullOrEmpty()
    }

    fun setPassword(password: String) {
        val hash = hashString(password)
        prefs.edit().putString(KEY_PASSWORD_HASH, hash).apply()
        // If streak has not started yet, start it now
        if (getStreakStartTimestamp() == 0L) {
            prefs.edit().putLong(KEY_STREAK_START_TIME, System.currentTimeMillis()).apply()
        }
    }

    fun verifyPassword(password: String): Boolean {
        val storedHash = prefs.getString(KEY_PASSWORD_HASH, null) ?: return false
        return storedHash == hashString(password)
    }

    fun setSecurityQuestion(question: String, answer: String) {
        prefs.edit()
            .putString(KEY_SECURITY_Q, question)
            .putString(KEY_SECURITY_A_HASH, hashString(answer.lowercase()))
            .apply()
    }

    fun getSecurityQuestion(): String {
        return prefs.getString(KEY_SECURITY_Q, "") ?: ""
    }

    fun verifySecurityAnswer(answer: String): Boolean {
        val storedHash = prefs.getString(KEY_SECURITY_A_HASH, null) ?: return false
        return storedHash == hashString(answer.lowercase())
    }

    fun isProtectionEnabled(): Boolean {
        return prefs.getBoolean(KEY_PROTECTION_ENABLED, true)
    }

    fun setProtectionEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PROTECTION_ENABLED, enabled).apply()
    }

    fun isUninstallProtectionEnabled(): Boolean {
        return prefs.getBoolean(KEY_UNINSTALL_SHIELD_ENABLED, true)
    }

    fun setUninstallProtectionEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_UNINSTALL_SHIELD_ENABLED, enabled).apply()
    }

    fun isAdultAppsBlocked(): Boolean {
        return prefs.getBoolean(KEY_ADULT_APPS_BLOCKED, true)
    }

    fun setAdultAppsBlocked(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ADULT_APPS_BLOCKED, enabled).apply()
    }

    fun getStreakStartTimestamp(): Long {
        return prefs.getLong(KEY_STREAK_START_TIME, 0L)
    }

    fun resetStreak() {
        prefs.edit().putLong(KEY_STREAK_START_TIME, System.currentTimeMillis()).apply()
    }

    fun getCleanDays(): Int {
        val start = getStreakStartTimestamp()
        if (start == 0L) return 0
        val diff = System.currentTimeMillis() - start
        val days = TimeUnit.MILLISECONDS.toDays(diff).toInt()
        return if (days < 0) 0 else days
    }

    fun getBlockedCount(): Int {
        return prefs.getInt(KEY_BLOCKED_COUNT, 0)
    }

    fun incrementBlockedCount(reason: String, sourceApp: String) {
        val current = getBlockedCount()
        val newCount = current + 1
        
        // Append log (max 30 entries)
        val logs = getBlockedLogs().toMutableList()
        logs.add(0, BlockedLogItem(System.currentTimeMillis(), reason, sourceApp))
        val trimmed = logs.take(30)
        
        // Encode logs as simple string format: "timestamp|reason|sourceApp\n"
        val encoded = trimmed.joinToString(";;;") { "${it.timestamp}|||${it.reason}|||${it.sourceApp}" }

        prefs.edit()
            .putInt(KEY_BLOCKED_COUNT, newCount)
            .putString(KEY_BLOCKED_LOGS, encoded)
            .apply()
    }

    fun getBlockedLogs(): List<BlockedLogItem> {
        val raw = prefs.getString(KEY_BLOCKED_LOGS, null) ?: return emptyList()
        if (raw.isEmpty()) return emptyList()
        return raw.split(";;;").mapNotNull { entry ->
            val parts = entry.split("|||")
            if (parts.size >= 3) {
                BlockedLogItem(
                    timestamp = parts[0].toLongOrNull() ?: System.currentTimeMillis(),
                    reason = parts[1],
                    sourceApp = parts[2]
                )
            } else null
        }
    }

    fun getCustomKeywords(): Set<String> {
        return prefs.getStringSet(KEY_CUSTOM_KEYWORDS, emptySet()) ?: emptySet()
    }

    fun addCustomKeyword(keyword: String) {
        val cleaned = keyword.trim().lowercase()
        if (cleaned.isNotEmpty()) {
            val set = getCustomKeywords().toMutableSet()
            set.add(cleaned)
            prefs.edit().putStringSet(KEY_CUSTOM_KEYWORDS, set).apply()
        }
    }

    fun removeCustomKeyword(keyword: String) {
        val set = getCustomKeywords().toMutableSet()
        set.remove(keyword.trim().lowercase())
        prefs.edit().putStringSet(KEY_CUSTOM_KEYWORDS, set).apply()
    }

    fun getLanguage(): String {
        return prefs.getString(KEY_LANGUAGE, "bn") ?: "bn"
    }

    fun setLanguage(lang: String) {
        prefs.edit().putString(KEY_LANGUAGE, lang).apply()
    }

    fun grantTemporaryGrace(durationMinutes: Int = 3) {
        val until = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(durationMinutes.toLong())
        prefs.edit().putLong(KEY_GRACE_UNTIL, until).apply()
    }

    fun isGraceActive(): Boolean {
        val until = prefs.getLong(KEY_GRACE_UNTIL, 0L)
        return System.currentTimeMillis() < until
    }

    fun clearGrace() {
        prefs.edit().remove(KEY_GRACE_UNTIL).apply()
    }
}
