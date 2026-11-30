package com.example.trabajorobertmultimedia

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Representa el estado visual de la pantalla principal de PedidoRapido.
 *
 * Relación con otras partes:
 * - Generado y actualizado por [PedidoViewModel].
 * - Observado por [PedidoRapidoScreen] mediante `collectAsState()`.
 */
data class PedidoUiState(
    val ipServidor: String = RetrofitClient.IP_POR_DEFECTO,
    val productos: List<Producto> = emptyList(),
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val haIntentadoCargar: Boolean = false
)

/**
 * ViewModel principal de la aplicación.
 *
 * Relación con otras partes:
 * - Usa [EleccionRepository] para leer ("Ninguna" por defecto o última guardada)
 *   y escribir la última elección al pulsar "Elegir".
 * - Usa [RetrofitClient] / [ApiService] para ejecutar la petición GET a `/api/productos`.
 * - Expone [uiState] y [ultimaEleccion] a [MainActivity] / [PedidoRapidoScreen].
 */
class PedidoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = EleccionRepository(application.applicationContext)

    // Última elección persistida en DataStore, convertida a StateFlow para Compose.
    // Al iniciar por primera vez, su valor inicial y emitido será "Ninguna".
    val ultimaEleccion: StateFlow<String> = repository.ultimaEleccionFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = EleccionRepository.VALOR_SIN_ELECCION
        )

    private val _uiState = MutableStateFlow(PedidoUiState())
    val uiState: StateFlow<PedidoUiState> = _uiState.asStateFlow()

    fun onIpChange(nuevaIp: String) {
        _uiState.update { it.copy(ipServidor = nuevaIp) }
    }

    /**
     * Realiza la petición REST GET a http://<<IP_del_PC>>:5000/api/productos.
     * Si falla (sin red, IP incorrecta, servidor apagado, JSON inválido...),
     * muestra el mensaje de error requerido.
     */
    fun cargarProductos() {
        val ipActual = _uiState.value.ipServidor
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    cargando = true,
                    mensajeError = null,
                    haIntentadoCargar = true
                )
            }

            try {
                val apiService = RetrofitClient.create(ipActual)
                val listaObtenida = apiService.obtenerProductos()
                _uiState.update {
                    it.copy(
                        productos = listaObtenida,
                        cargando = false,
                        mensajeError = null
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        productos = emptyList(),
                        cargando = false,
                        mensajeError = "No se han podido cargar los productos"
                    )
                }
            }
        }
    }

    /**
     * Guarda el nombre del producto elegido en Preferences DataStore.
     * Al completarse, `ultimaEleccion` se actualiza automáticamente y persiste
     * aunque se cierre por completo la aplicación.
     */
    fun elegirProducto(producto: Producto) {
        viewModelScope.launch {
            repository.guardarUltimaEleccion(producto.nombre)
        }
    }
}