package com.example.trabajorobertmultimedia

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// Extensión de Context para crear un único DataStore ("pedido_rapido_prefs") en toda la app.
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pedido_rapido_prefs"
)

/**
 * Repositorio de preferencias encargado de persistir la última elección realizada.
 *
 * Relación con otras partes:
 * - Recibe el [Context] (o applicationContext) desde [PedidoViewModel] / [MainActivity].
 * - Expone [ultimaEleccionFlow] como flujo continuo para que el ViewModel mantenga
 *   actualizado el estado de la UI incluso tras cerrar y reabrir la app.
 * - Ofrece [guardarUltimaEleccion] cuando el usuario pulsa "Elegir" en un producto.
 */
class EleccionRepository(private val context: Context) {

    companion object {
        private val KEY_ULTIMA_ELECCION = stringPreferencesKey("ultima_eleccion")
        const val VALOR_SIN_ELECCION = "Ninguna"
    }

    /**
     * Flujo reactivo con el nombre del último producto elegido,
     * o "Ninguna" si todavía no existe ninguna elección guardada.
     */
    val ultimaEleccionFlow: Flow<String> = context.dataStore.data
        .catch { exception ->
            // Si ocurre un error de E/S al leer DataStore, emitimos preferencias vacías
            // para no tumbar la app y caer en el valor por defecto ("Ninguna").
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val guardada = preferences[KEY_ULTIMA_ELECCION]
            if (guardada.isNullOrBlank()) VALOR_SIN_ELECCION else guardada
        }

    /**
     * Guarda de forma asíncrona el nombre del producto seleccionado.
     */
    suspend fun guardarUltimaEleccion(nombreProducto: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_ULTIMA_ELECCION] = nombreProducto
        }
    }
}