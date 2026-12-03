package com.famage.skydrop.clipboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ClipboardLinkExtractorTest {

    @Test
    fun extractsPlainHttpsUrl() {
        assertEquals(
            "https://example.com/docs?id=42",
            extractFirstHttpUrl("https://example.com/docs?id=42")
        )
    }

    @Test
    fun extractsUrlFromSentenceAndTrimsTrailingPunctuation() {
        assertEquals(
            "http://192.168.1.10:8080/status",
            extractFirstHttpUrl("Check this out: (http://192.168.1.10:8080/status).")
        )
    }

    @Test
    fun returnsNullForPlainTextAndNonHttpSchemes() {
        assertNull(extractFirstHttpUrl("Just some regular clipboard text"))
        assertNull(extractFirstHttpUrl("file:///home/user/photo.png"))
        assertNull(extractFirstHttpUrl("javascript:alert(1)"))
    }
}
