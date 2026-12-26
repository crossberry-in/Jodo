/* Copyright (C) 2026 Crossberry. Licensed under the Apache License, Version 2.0. */
package dev.patrickgold.florisboard.ime.browser

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BrowserAddressTest {
    @Test fun urlsAndSearches() {
        assertEquals("https://example.com", BrowserAddress.resolve(" example.com "))
        assertEquals("https://example.com/path", BrowserAddress.resolve("https://example.com/path"))
        assertEquals("https://duckduckgo.com/?q=weather+tomorrow", BrowserAddress.resolve("weather tomorrow"))
        assertEquals("https://www.google.com/search?q=github", BrowserAddress.resolve("github", BrowserAddress.SearchEngine.GOOGLE))
        assertEquals("https://www.bing.com/search?q=a%2Bb", BrowserAddress.resolve("a+b", BrowserAddress.SearchEngine.BING))
        assertEquals("https://search.brave.com/search?q=search", BrowserAddress.resolve("search", BrowserAddress.SearchEngine.BRAVE))
    }

    @Test fun rejectsUntrustedSchemesAndMalformedAddresses() {
        assertNull(BrowserAddress.resolve("http://example.com"))
        assertNull(BrowserAddress.resolve("javascript:alert(1)"))
        assertNull(BrowserAddress.resolve("file:///private/data"))
        assertNull(BrowserAddress.resolve("https://user:password@example.com"))
        assertNull(BrowserAddress.resolve("  "))
        assertFalse(BrowserAddress.isSafePage("https://example.com@evil.example"))
        assertFalse(BrowserAddress.isSafePage("data:text/html,<h1>x</h1>"))
        assertTrue(BrowserAddress.isSafePage("https://example.com/path?q=1"))
    }
}
