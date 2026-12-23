package com.meu.bloqueador

import android.content.Context

/**
 * Persists and normalizes the list of blocked domains in SharedPreferences.
 */
object BlockedDomainsStore {

    private const val PREFS_NAME = "blocker_prefs"
    private const val KEY_DOMAINS = "blocked_domains"
    private const val KEY_IS_DISABLED = "is_disabled"

    private val defaultDomains = setOf(
        "instagram.com",
        "x.com",
        "twitter.com"
    )

    fun isDisabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_IS_DISABLED, false)
    }

    fun setDisabled(context: Context, disabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_IS_DISABLED, disabled).apply()
    }

    fun getDomains(context: Context): List<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val stored = if (prefs.contains(KEY_DOMAINS)) {
            prefs.getStringSet(KEY_DOMAINS, emptySet()) ?: emptySet()
        } else {
            defaultDomains
        }
        return stored.sorted()
    }

    fun addDomain(context: Context, rawInput: String): String? {
        val normalized = normalizeDomain(rawInput) ?: return null
        val updated = getDomains(context).toMutableSet()
        updated.add(normalized)
        saveDomains(context, updated)
        return normalized
    }

    fun removeDomain(context: Context, domain: String) {
        val updated = getDomains(context).toMutableSet()
        updated.remove(domain)
        saveDomains(context, updated)
    }

    private fun saveDomains(context: Context, domains: Set<String>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        // Always pass a fresh copy so SharedPreferences detects the change.
        prefs.edit().putStringSet(KEY_DOMAINS, domains.toSet()).apply()
    }

    private fun normalizeDomain(rawInput: String): String? {
        var value = rawInput.trim().lowercase()
        if (value.isEmpty()) return null

        value = value
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")

        val slashIndex = value.indexOf('/')
        if (slashIndex >= 0) {
            value = value.substring(0, slashIndex)
        }

        value = value.trim()
        return value.ifEmpty { null }
    }
}
