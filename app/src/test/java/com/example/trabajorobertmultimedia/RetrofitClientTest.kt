package com.example.trabajorobertmultimedia

import org.junit.Assert.assertEquals
import org.junit.Test

class RetrofitClientTest {

    @Test
    fun testNormalizarBaseUrl_conIpVacia() {
        val resultado = RetrofitClient.normalizarBaseUrl("")
        assertEquals("http://192.168.1.100:5000/", resultado)
    }

    @Test
    fun testNormalizarBaseUrl_soloIp() {
        val resultado = RetrofitClient.normalizarBaseUrl("192.168.1.50")
        assertEquals("http://192.168.1.50:5000/", resultado)
    }

    @Test
    fun testNormalizarBaseUrl_conEsquema() {
        val resultado = RetrofitClient.normalizarBaseUrl("http://192.168.1.50")
        assertEquals("http://192.168.1.50:5000/", resultado)
    }

    @Test
    fun testNormalizarBaseUrl_conPuertoPersonalizado() {
        val resultado = RetrofitClient.normalizarBaseUrl("192.168.1.50:8080")
        assertEquals("http://192.168.1.50:8080/", resultado)
    }

    @Test
    fun testNormalizarBaseUrl_conRuta() {
        val resultado = RetrofitClient.normalizarBaseUrl("http://192.168.1.50:5000/api/productos")
        assertEquals("http://192.168.1.50:5000/", resultado)
    }
}