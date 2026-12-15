package com.example.proyectoeva2.ui.estudiante

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectoeva2.model.Pregunta
import com.example.proyectoeva2.network.EnviarRespuestasRequest
import com.example.proyectoeva2.network.RespuestaItemDto
import com.example.proyectoeva2.network.RetrofitClient
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PantallaResponderInstrumento(
    idAplicacion: Int,
    idInstrumento: Int,
    onFinalizado: () -> Unit
) {
    BackHandler(enabled = true) {}

    var preguntas by remember { mutableStateOf<List<Pregunta>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var enviando by remember { mutableStateOf(false) }
    var errorMensaje by remember { mutableStateOf("") }

    val respuestas = remember { mutableStateMapOf<Int, String>() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(idInstrumento) {
        try {
            preguntas = RetrofitClient.api.obtenerPreguntas(idInstrumento)
        } catch (e: Exception) {
            errorMensaje = "Error al cargar las preguntas desde el servidor"
        } finally {
            cargando = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Actividad Supervisada", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(
            "Respondidas: ${respuestas.size} de ${preguntas.size}",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(12.dp))

        when {
            cargando -> {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            errorMensaje.isNotEmpty() -> {
                Text(errorMensaje, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(preguntas) { pregunta ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(pregunta.textoPregunta, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                                pregunta.opciones.forEach { opcion ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        RadioButton(
                                            selected = (respuestas[pregunta.id] == opcion),
                                            onClick = { respuestas[pregunta.id] = opcion }
                                        )
                                        Text(opcion, modifier = Modifier.padding(start = 8.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                if (respuestas.size == preguntas.size && preguntas.isNotEmpty()) {
                    scope.launch {
                        enviando = true
                        errorMensaje = ""
                        try {
                            val fechaFin = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                            val itemsDto = respuestas.map { RespuestaItemDto(it.key, it.value) }
                            val response = RetrofitClient.api.enviarRespuestas(
                                EnviarRespuestasRequest(
                                    idAplicacion = idAplicacion,
                                    fechaFin = fechaFin,
                                    respuestas = itemsDto
                                )
                            )
                            if (response.isSuccessful) {
                                onFinalizado()
                            } else {
                                errorMensaje = "No se pudieron guardar las respuestas en el servidor"
                            }
                        } catch (e: Exception) {
                            errorMensaje = "Error de conexión al enviar respuestas"
                        } finally {
                            enviando = false
                        }
                    }
                }
            },
            enabled = respuestas.size == preguntas.size && preguntas.isNotEmpty() && !enviando,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            if (enviando) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            } else {
                Text("Finalizar y Enviar Respuestas")
            }
        }
    }
}