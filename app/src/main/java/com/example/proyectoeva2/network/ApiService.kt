package com.example.proyectoeva2.network

import com.example.proyectoeva2.model.*
import retrofit2.Response
import retrofit2.http.*

data class LoginRequest(val usuario: String, val clave: String)
data class ProfesionalDto(val id: Int, val usuario: String, val nombreProfesional: String)
data class LoginResponse(val autenticado: Boolean, val profesional: ProfesionalDto?)

data class InstrumentoRequest(
    val titulo: String,
    val descripcion: String,
    val rangoEdad: String,
    val tiempoEstimado: Int,
    val estadoInstrumento: String
)

data class PreguntaRequest(
    val idInstrumento: Int? = null,
    val textoPregunta: String,
    val opciones: String,
    val valorPuntos: String
)

data class CrearAplicacionRequest(
    val idEstudiante: Int,
    val idInstrumento: Int,
    val codigoAcceso: String,
    val fechaInicio: String
)

data class RespuestaItemDto(val idPregunta: Int, val valor: String)
data class EnviarRespuestasRequest(
    val idAplicacion: Int,
    val fechaFin: String,
    val respuestas: List<RespuestaItemDto>
)

data class DetalleResultadoResponse(
    val respuestas: List<Respuesta>,
    val puntajeCalculado: Int
)

data class RevisionRequest(
    val puntajeTotal: Int,
    val observacionProfesional: String,
    val fechaModificacion: String
)

interface ApiService {

    @POST("api/auth/login")
    suspend fun loginPsicologo(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/estudiantes")
    suspend fun obtenerEstudiantes(): List<Estudiante>

    @POST("api/estudiantes")
    suspend fun crearEstudiante(@Body estudiante: Map<String, String>): Response<Estudiante>

    @GET("api/instrumentos")
    suspend fun obtenerInstrumentos(@Query("todos") todos: Boolean? = null): List<Instrumento>

    @GET("api/instrumentos/{id}")
    suspend fun obtenerInstrumentoPorId(@Path("id") id: Int): Instrumento

    @POST("api/instrumentos")
    suspend fun crearInstrumento(@Body request: InstrumentoRequest): Response<Instrumento>

    @PUT("api/instrumentos/{id}")
    suspend fun actualizarInstrumento(
        @Path("id") id: Int,
        @Body request: InstrumentoRequest
    ): Response>

    @GET("api/preguntas/instrumento/{idInstrumento}")
    suspend fun obtenerPreguntas(@Path("idInstrumento") idInstrumento: Int): List<Pregunta>

    @POST("api/preguntas")
    suspend fun crearPregunta(@Body request: PreguntaRequest): Response>

    @PUT("api/preguntas/{id}")
    suspend fun actualizarPregunta(
        @Path("id") id: Int,
        @Body request: PreguntaRequest
    ): Response>

    @DELETE("api/preguntas/{id}")
    suspend fun eliminarPregunta(@Path("id") id: Int): Response>

    @POST("api/aplicaciones")
    suspend fun crearAplicacion(@Body request: CrearAplicacionRequest): Response<Aplicacion>

    @GET("api/aplicaciones")
    suspend fun obtenerAplicaciones(@Query("estado") estado: String? = null): List<Aplicacion>

    @GET("api/aplicaciones/codigo/{codigo}")
    suspend fun validarCodigoEstudiante(@Path("codigo") codigo: String): Response<Aplicacion>

    @POST("api/respuestas")
    suspend fun enviarRespuestas(@Body request: EnviarRespuestasRequest): Response>

    @GET("api/aplicaciones/{id}/detalle")
    suspend fun obtenerDetalleAplicacion(@Path("id") idAplicacion: Int): DetalleResultadoResponse

    @PUT("api/aplicaciones/{id}/revision")
    suspend fun guardarRevision(
        @Path("id") idAplicacion: Int,
        @Body request: RevisionRequest
    ): Response>>
}