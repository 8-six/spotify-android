package com.quackify.backend.core.net

import org.junit.Assert.assertEquals
import org.junit.Test

class NetBearerTest {

    @Test
    fun bearerOfExtractsTheTokenAfterBearerPrefix() {
        assertEquals("tok123", Net.bearerOf(mapOf("Authorization" to "Bearer tok123")))
    }

    @Test
    fun bearerOfIgnoresHeaderNameCaseAndTrims() {
        assertEquals("tok", Net.bearerOf(mapOf("aUtHoRiZaTiOn" to "Bearer  tok ")))
    }

    @Test
    fun bearerOfIsBlankWhenNoAuthorizationHeaderWasSent() {
        // A cookie-only request carries no bearer: the 401 path must not
        // consult the refresh hook for the active account's token.
        assertEquals("", Net.bearerOf(mapOf("Cookie" to "sp_dc=x")))
        assertEquals("", Net.bearerOf(emptyMap()))
    }

    @Test
    fun withBearerSwapsOnlyAuthorizationAndPreservesOtherHeaders() {
        val headers = mapOf(
            "Authorization" to "Bearer old",
            "Cookie" to "sp_dc=x",
            "X-Other" to "1",
        )

        assertEquals(
            mapOf(
                "Authorization" to "Bearer new",
                "Cookie" to "sp_dc=x",
                "X-Other" to "1",
            ),
            Net.withBearer(headers, "new"),
        )
    }

    @Test
    fun withBearerKeepsTheOriginalKeyCasing() {
        assertEquals(
            mapOf("authorization" to "Bearer new"),
            Net.withBearer(mapOf("authorization" to "Bearer old"), "new"),
        )
    }

    @Test
    fun withBearerBlankTokenLeavesHeadersUntouched() {
        val headers = mapOf("Authorization" to "Bearer old")
        assertEquals(headers, Net.withBearer(headers, ""))
        assertEquals(headers, Net.withBearer(headers, "  "))
    }

    @Test
    fun withBearerNeverAddsABearerToARequestThatSentNone() {
        // A request that went out without credentials must not silently
        // retry under the active account's bearer on a 401.
        val headers = mapOf("Cookie" to "sp_dc=x")
        assertEquals(headers, Net.withBearer(headers, "tok"))
    }
}
