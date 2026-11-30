package com.example.trabajorobertmultimedia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme

/**
 * Actividad principal de PedidoRapido.
 *
 * Relación con otras partes:
 * - Instancia y retiene [PedidoViewModel] mediante el delegado `by viewModels()`.
 * - Pasa el ViewModel a [PedidoRapidoScreen] dentro de un tema de Material 3.
 */
class MainActivity : ComponentActivity() {

    private val pedidoViewModel: PedidoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                PedidoRapidoScreen(viewModel = pedidoViewModel)
            }
        }
    }
}