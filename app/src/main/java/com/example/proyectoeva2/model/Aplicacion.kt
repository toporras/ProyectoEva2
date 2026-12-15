package com.example.proyectoeva2.model

data class Aplicacion(
    val id: Int = 0,
    val idEstudiante: Int,
    val idInstrumento: Int,
    val codigoAcceso: String,
    val estado: String, // "Pendiente", "En desarrollo", "Finalizada", "Revisada"
    val fechaInicio: String,
    val fechaFin: String? = null,
    val puntajeTotal: Int? = null,
    val observacionProfesional: String? = null,
    val usuarioProfesional: String = "Psicólogo PIE",
val fechaModificacion: String? = null
)