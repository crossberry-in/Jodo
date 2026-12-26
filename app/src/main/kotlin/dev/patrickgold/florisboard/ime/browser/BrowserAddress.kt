/*
 * Copyright (C) 2026 Crossberry
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at http://www.apache.org/licenses/LICENSE-2.0
 */
package dev.patrickgold.florisboard.ime.browser

import java.net.IDN
import java.net.URI
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/** Only an explicitly submitted HTTPS page or search is allowed to leave the IME. */
object BrowserAddress {
    enum class SearchEngine(val baseUrl: String) {
        DUCK_DUCK_GO("https://duckduckgo.com/?q="),
        GOOGLE("https://www.google.com/search?q="),
        BING("https://www.bing.com/search?q="),
        BRAVE("https://search.brave.com/search?q=");
    }

    fun isSafePage(url: String): Boolean = try {
        val uri = URI(url)
        uri.scheme.equals("https", ignoreCase = true) &&
            !uri.host.isNullOrBlank() && uri.rawUserInfo == null &&
            uri.port in -1..65535 && !uri.host.contains(' ') &&
            uri.host.all { it.code >= 33 }
    } catch (_: Exception) {
        false
    }

    fun resolve(text: String, engine: SearchEngine = SearchEngine.DUCK_DUCK_GO): String? {
        val input = text.trim()
        if (input.isEmpty() || input.length > 2048 || input.any { it.code < 32 }) return null
        if (input.startsWith("https://", ignoreCase = true)) return input.takeIf(::isSafePage)
        // Never turn a supplied non-HTTPS scheme (http, file, javascript, intent, etc.) into a search.
        if (Regex("^[A-Za-z][A-Za-z0-9+.-]*:").containsMatchIn(input)) return null
        if (!input.contains(' ') && !input.contains('@') && !input.contains('/') && input.contains('.')) {
            val host = input.substringBefore(':')
            val safeHost = runCatching { IDN.toASCII(host) }.getOrNull()
            if (safeHost != null && safeHost.length <= 253 && safeHost.contains('.') &&
                safeHost.split('.').all { it.isNotEmpty() && it.length <= 63 &&
                    it.first().isLetterOrDigit() && it.last().isLetterOrDigit() &&
                    it.all { c -> c.isLetterOrDigit() || c == '-' } }) {
                val url = "https://$input"
                if (isSafePage(url)) return url
            }
        }
        return engine.baseUrl + URLEncoder.encode(input, StandardCharsets.UTF_8.toString())
    }
}
