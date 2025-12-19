package com.hydroplant.app.data.model

import java.io.Serializable

data class TipGuia(
    val titulo: String,
    val descripcion: String, // Resumen corto para la lista
    val contenido: String,   // Texto largo y detallado para la vista de lectura
    val categoria: String,
    val iconoResId: Int
) : Serializable