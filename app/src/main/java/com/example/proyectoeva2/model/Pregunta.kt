package com.example.proyectoeva2.model

data class Pregunta(
    val id: Int = 0,
    val idInstrumento: Int,
    val textoPregunta: String,
    val opciones: List<String>,
    val valorPuntos: List<Int> = emptyList()
)