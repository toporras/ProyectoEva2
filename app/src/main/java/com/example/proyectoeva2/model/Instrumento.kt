package com.example.proyectoeva2.model

data class Instrumento(
    val id: Int = 0,
    val titulo: String,
    val descripcion: String,
    val rangoEdad: String,
    val tiempoEstimado: Int,
    val estadoInstrumento: String = "Disponible"
)