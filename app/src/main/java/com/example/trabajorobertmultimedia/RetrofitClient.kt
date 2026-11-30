package com.example.trabajorobertmultimedia

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

/**
 * Interfaz de Retrofit que describe las operaciones REST disponibles.
 *
 * Relación con otras partes:
 * - Implementada internamente por Retrofit a partir de [RetrofitClient].
 * - Invocada desde [PedidoViewModel] dentro de una corrutina (`viewModelScope`)
 *   al pulsar el botón "Cargar productos".
 */
interface ApiService {
    // La baseUrl tendrá formato "http://IP:5000/", por lo que "api/productos"
    // completa exactamente la ruta requerida: http://<<IP_del_PC>>:5000/api/productos
    @GET("api/productos")
    suspend fun obtenerProductos(): List<Producto>
}

/**
 * Fábrica encargada de construir el cliente Retrofit según la URL base indicada.
 *
 * Relación con otras partes:
 * - Lee la IP configurada en [PedidoViewModel] (o la IP por defecto) y genera
 *   una instancia lista para realizar peticiones GET.
 */
object RetrofitClient {

    const val PUERTO_SERVIDOR = 5000
    const val IP_POR_DEFECTO = "172.23.107.76" // Sustituir por la IP del PC del profesor

    fun normalizarBaseUrl(ipOrHost: String): String {
        var limpio = ipOrHost.trim()
        if (limpio.isEmpty()) {
            return "http://$IP_POR_DEFECTO:$PUERTO_SERVIDOR/"
        }
        if (!limpio.startsWith("http://") && !limpio.startsWith("https://")) {
            limpio = "http://$limpio"
        }

        // Intenta parsear la URI para extraer host y puerto correctamente
        val uri = runCatching { java.net.URI(limpio) }.getOrNull()
        if (uri != null && !uri.host.isNullOrEmpty()) {
            val scheme = uri.scheme ?: "http"
            val host = uri.host
            val port = if (uri.port != -1) uri.port else PUERTO_SERVIDOR
            return "$scheme://$host:$port/"
        }

        val sinBarraFinal = limpio.trimEnd('/')
        return if (sinBarraFinal.substringAfter("://", "").contains(":")) {
            "$sinBarraFinal/"
        } else {
            "$sinBarraFinal:$PUERTO_SERVIDOR/"
        }
    }

    fun create(ipOrHost: String): ApiService {
        val baseUrl = normalizarBaseUrl(ipOrHost)
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}