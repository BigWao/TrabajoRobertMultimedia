package com.example.trabajorobertmultimedia

import org.junit.Assert.assertEquals
import org.junit.Test

class ProductoTest {

    @Test
    fun testPrecioFormateado() {
        val producto = Producto(id = 1, nombre = "Café solo", precio = 1.5)
        assertEquals("1,50 €", producto.precioFormateado())
    }

    @Test
    fun testPrecioFormateadoConCeros() {
        val producto = Producto(id = 2, nombre = "Tostada con aceite", precio = 2.0)
        assertEquals("2,00 €", producto.precioFormateado())
    }
}