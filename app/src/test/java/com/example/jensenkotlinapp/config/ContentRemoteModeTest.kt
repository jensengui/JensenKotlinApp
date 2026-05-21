package com.example.jensenkotlinapp.config

import org.junit.Assert.assertEquals
import org.junit.Test

class ContentRemoteModeTest {

    @Test
    fun `from fake returns Fake`() {
        assertEquals(ContentRemoteMode.Fake, ContentRemoteMode.from("fake"))
    }

    @Test
    fun `from retrofit returns Retrofit`() {
        assertEquals(ContentRemoteMode.Retrofit, ContentRemoteMode.from("retrofit"))
    }

    @Test
    fun `from FAKE returns Fake`() {
        assertEquals(ContentRemoteMode.Fake, ContentRemoteMode.from("FAKE"))
    }

    @Test
    fun `from RETROFIT returns Retrofit`() {
        assertEquals(ContentRemoteMode.Retrofit, ContentRemoteMode.from("RETROFIT"))
    }

    @Test
    fun `from unknown returns Fake`() {
        assertEquals(ContentRemoteMode.Fake, ContentRemoteMode.from("unknown"))
    }

    @Test
    fun `from empty returns Fake`() {
        assertEquals(ContentRemoteMode.Fake, ContentRemoteMode.from(""))
    }
}
