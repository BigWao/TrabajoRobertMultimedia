package com.example.trabajorobertmultimedia

import com.google.gson.annotations.SerializedName
import java.util.Locale

/**
 * Modelo de dominio/DTO que representa un producto de la cafetería.
 *
 * Relación con otras partes:
 * - Lo utiliza [ApiService] como tipo de respuesta de Retrofit (`List<Producto>`).
 * - Lo almacena y expone [PedidoViewModel] dentro del estado de la UI.
 * - Lo recibe cada item de la lista en la capa de Compose para pintar nombre, precio y acción "Elegir".
 */
data class Producto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("nombre")
    val nombre: String,

    @SerializedName("precio")
    val precio: Double
) {
    /**
     * Formatea el precio con dos decimales y símbolo de euro para mostrarlo
     * con mejor presencia en la interfaz que un Double en crudo (ej. "3,50 €").
     */
    fun precioFormateado(): String {
        return String.format(Locale("es", "ES"), "%.2f €", precio)
    }
}