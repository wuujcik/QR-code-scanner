package com.wuujcik.qrcodescanner

import com.wuujcik.qrcodescanner.model.QrContent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class QrContentTest {

    @Test
    fun `http and https are parsed as links`() {
        assertIs<QrContent.Link>(QrContent.parse("https://example.com"))
        assertIs<QrContent.Link>(QrContent.parse("http://example.com"))
        assertIs<QrContent.Link>(QrContent.parse("HTTPS://EXAMPLE.COM"))
    }

    @Test
    fun `geo uri is parsed as location`() {
        val content = QrContent.parse("geo:52.2297,21.0122")
        assertIs<QrContent.Location>(content)
        assertEquals(52.2297, content.latitude)
        assertEquals(21.0122, content.longitude)
    }

    @Test
    fun `geo uri with altitude and query is parsed as location`() {
        val content = QrContent.parse("geo:52.2297,21.0122,100?z=15")
        assertIs<QrContent.Location>(content)
        assertEquals(52.2297, content.latitude)
        assertEquals(21.0122, content.longitude)
    }

    @Test
    fun `malformed geo uri falls back to plain text`() {
        assertIs<QrContent.PlainText>(QrContent.parse("geo:not-a-coordinate"))
        assertIs<QrContent.PlainText>(QrContent.parse("geo:52.2297"))
    }

    @Test
    fun `anything else is plain text`() {
        assertIs<QrContent.PlainText>(QrContent.parse("hello world"))
        assertIs<QrContent.PlainText>(QrContent.parse("WIFI:T:WPA;S:network;P:pass;;"))
    }
}
