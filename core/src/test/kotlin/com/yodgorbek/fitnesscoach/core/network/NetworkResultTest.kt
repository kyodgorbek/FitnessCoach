package com.yodgorbek.fitnesscoach.core.network

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for [NetworkResult] sealed class and map() extension.
 */
class NetworkResultTest {

    // ─── Success ──────────────────────────────────────────────────────────────

    @Test
    fun `Success holds data correctly`() {
        val result = NetworkResult.Success(data = 42)
        assertEquals(42, result.data)
    }

    @Test
    fun `Success map transforms data`() {
        val result = NetworkResult.Success(data = "hello")
        val mapped = result.map { it.uppercase() }
        assertTrue(mapped is NetworkResult.Success)
        assertEquals("HELLO", (mapped as NetworkResult.Success).data)
    }

    @Test
    fun `Success map can change type`() {
        val result: NetworkResult<String> = NetworkResult.Success("42")
        val mapped: NetworkResult<Int>    = result.map { it.toInt() }
        assertEquals(42, (mapped as NetworkResult.Success).data)
    }

    // ─── Error ────────────────────────────────────────────────────────────────

    @Test
    fun `Error holds message and optional code`() {
        val result = NetworkResult.Error(code = 429, message = "Rate limit exceeded")
        assertEquals(429, result.code)
        assertEquals("Rate limit exceeded", result.message)
    }

    @Test
    fun `Error code can be null`() {
        val result = NetworkResult.Error(message = "Unknown error")
        assertNull(result.code)
    }

    @Test
    fun `Error map returns same error unchanged`() {
        val error: NetworkResult<String> = NetworkResult.Error(code = 500, message = "Server error")
        val mapped: NetworkResult<Int>   = error.map { it.length }
        assertTrue(mapped is NetworkResult.Error)
        assertEquals(500, (mapped as NetworkResult.Error).code)
        assertEquals("Server error", mapped.message)
    }

    // ─── Loading ──────────────────────────────────────────────────────────────

    @Test
    fun `Loading is singleton object`() {
        val a: NetworkResult<String> = NetworkResult.Loading
        val b: NetworkResult<Int>    = NetworkResult.Loading
        assertSame(a, b)
    }

    @Test
    fun `Loading map returns Loading`() {
        val loading: NetworkResult<String> = NetworkResult.Loading
        val mapped: NetworkResult<Int>     = loading.map { it.length }
        assertTrue(mapped is NetworkResult.Loading)
    }

    // ─── Type discrimination ──────────────────────────────────────────────────

    @Test
    fun `when expression correctly discriminates all types`() {
        val results: List<NetworkResult<String>> = listOf(
            NetworkResult.Success("ok"),
            NetworkResult.Error(message = "fail"),
            NetworkResult.Loading
        )

        val labels = results.map { result ->
            when (result) {
                is NetworkResult.Success -> "success"
                is NetworkResult.Error   -> "error"
                is NetworkResult.Loading -> "loading"
            }
        }

        assertEquals(listOf("success", "error", "loading"), labels)
    }
}
